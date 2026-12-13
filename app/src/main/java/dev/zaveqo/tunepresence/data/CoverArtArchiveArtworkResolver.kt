package dev.zaveqo.tunepresence.data

import android.os.SystemClock
import android.util.Log
import dev.zaveqo.tunepresence.BuildConfig
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.LinkedHashMap
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

internal object CoverArtArchiveArtworkResolver {
    private const val TAG = "CoverArtArchive"
    private const val MAX_CACHE_SIZE = 128
    private const val MAX_RESPONSE_BYTES = 512 * 1024
    private const val NETWORK_TIMEOUT_MS = 6_000
    private const val MUSICBRAINZ_MIN_INTERVAL_MS = 1_000L
    private const val USER_AGENT =
        "TunePresence/${BuildConfig.VERSION_NAME} (Android; +https://github.com/kmmiio99o/TunePresence)"

    private val cache = object : LinkedHashMap<String, String>(MAX_CACHE_SIZE, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?): Boolean {
            return size > MAX_CACHE_SIZE
        }
    }
    private val musicBrainzRateLimitLock = Any()
    private var lastMusicBrainzRequestAtMs = 0L

    fun resolve(artist: String, album: String, title: String): String? {
        val knownArtist = artist
            .replace(Regex("""\s*-\s*topic$|\s*vevo$|\s+official$""", RegexOption.IGNORE_CASE), "")
            .trim()
            .takeUnless { it.isBlank() || it.equals("unknown", ignoreCase = true) }
            .orEmpty()
        val leadArtist = ItunesArtworkQuery.firstArtist(knownArtist)
        val plainSong = ItunesArtworkQuery.plainTitle(
            ItunesArtworkQuery.songFromVideo(knownArtist, title)
        )
        val cleanAlbum = album.trim()
        if (leadArtist.isBlank() || (plainSong.isBlank() && cleanAlbum.isBlank())) return null

        val cacheKey = listOf(knownArtist, cleanAlbum, plainSong)
            .joinToString("|") { ItunesArtworkQuery.normalized(it) }
        synchronized(cache) {
            cache[cacheKey]?.let { return it }
        }

        return try {
            val searchName = cleanAlbum.ifBlank { plainSong }
            val releaseGroupId = findReleaseGroup(
                artist = knownArtist,
                leadArtist = leadArtist,
                album = searchName,
                title = plainSong
            ) ?: return null
            val response = requestJson(
                "https://coverartarchive.org/release-group/$releaseGroupId",
                "Cover Art Archive"
            ) ?: return null
            val artworkUrl = frontArtworkUrl(JSONObject(response))
                ?: return null
            synchronized(cache) {
                cache[cacheKey] = artworkUrl
            }
            Log.i(TAG, "Resolved public album artwork via Cover Art Archive")
            artworkUrl
        } catch (error: IOException) {
            Log.w(TAG, "Cover Art Archive lookup failed", error)
            null
        } catch (error: JSONException) {
            Log.w(TAG, "Cover Art Archive returned invalid artwork metadata", error)
            null
        }
    }

    private fun findReleaseGroup(
        artist: String,
        leadArtist: String,
        album: String,
        title: String
    ): String? {
        val query = "artist:${queryPhrase(leadArtist)} AND releasegroup:${queryPhrase(album)}"
        val encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.name())
        val response = requestJson(
            "https://musicbrainz.org/ws/2/release-group/?query=$encodedQuery&fmt=json&limit=5",
            "MusicBrainz",
            rateLimitMusicBrainz = true
        ) ?: return null
        val groups = JSONObject(response).optJSONArray("release-groups") ?: return null
        val candidates = (0 until groups.length())
            .mapNotNull(groups::optJSONObject)
            .mapNotNull(::releaseGroupCandidate)
        return CoverArtArchiveQuery.bestReleaseGroupId(
            candidates = candidates,
            artist = artist,
            leadArtist = leadArtist,
            album = album,
            title = title
        )
    }

    private fun releaseGroupCandidate(group: JSONObject): CoverArtArchiveQuery.ReleaseGroupCandidate? {
        val id = group.optString("id").takeIf(String::isNotBlank) ?: return null
        val title = group.optString("title").takeIf(String::isNotBlank) ?: return null
        val artistCredit = group.optJSONArray("artist-credit") ?: return null
        return CoverArtArchiveQuery.ReleaseGroupCandidate(
            id = id,
            title = title,
            artist = artistCredit(artistCredit),
            score = group.optInt("score", 0)
        )
    }

    private fun artistCredit(credit: JSONArray): String = buildString {
        for (index in 0 until credit.length()) {
            val entry = credit.optJSONObject(index) ?: continue
            val name = entry.optString("name").ifBlank {
                entry.optJSONObject("artist")?.optString("name").orEmpty()
            }
            if (name.isNotBlank()) {
                append(name)
                append(entry.optString("joinphrase"))
            }
        }
    }

    private fun frontArtworkUrl(response: JSONObject): String? {
        val images = response.optJSONArray("images") ?: return null
        val artworkImages = (0 until images.length())
            .mapNotNull(images::optJSONObject)
            .map { image ->
                val thumbnails = image.optJSONObject("thumbnails")
                CoverArtArchiveQuery.ArtworkImage(
                    front = image.optBoolean("front"),
                    imageUrl = image.optString("image"),
                    thumbnail500Url = thumbnails?.optString("500"),
                    largeThumbnailUrl = thumbnails?.optString("large")
                )
            }
        return CoverArtArchiveQuery.frontArtworkUrl(artworkImages)
    }

    private fun queryPhrase(value: String): String =
        "\"${value.replace("\\", "\\\\").replace("\"", "\\\"")}\""

    private fun requestJson(
        url: String,
        source: String,
        rateLimitMusicBrainz: Boolean = false
    ): String? {
        val connection = URL(url).openConnection() as HttpURLConnection
        return try {
            if (rateLimitMusicBrainz) waitForMusicBrainzRateLimit()
            connection.connectTimeout = NETWORK_TIMEOUT_MS
            connection.readTimeout = NETWORK_TIMEOUT_MS
            connection.useCaches = false
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", USER_AGENT)
            val responseCode = connection.responseCode
            if (responseCode !in 200..299) {
                Log.w(TAG, "$source artwork lookup returned HTTP $responseCode")
                return null
            }
            if (connection.contentLengthLong > MAX_RESPONSE_BYTES) {
                Log.w(TAG, "$source response exceeded the size limit")
                return null
            }

            connection.inputStream.use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var totalBytes = 0
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    totalBytes += read
                    if (totalBytes > MAX_RESPONSE_BYTES) {
                        Log.w(TAG, "$source response exceeded the size limit")
                        return null
                    }
                    output.write(buffer, 0, read)
                }
                output.toString(StandardCharsets.UTF_8.name())
            }
        } catch (error: IOException) {
            Log.w(TAG, "$source artwork lookup request failed", error)
            null
        } finally {
            connection.disconnect()
        }
    }

    private fun waitForMusicBrainzRateLimit() {
        synchronized(musicBrainzRateLimitLock) {
            val elapsed = SystemClock.elapsedRealtime() - lastMusicBrainzRequestAtMs
            val waitMs = MUSICBRAINZ_MIN_INTERVAL_MS - elapsed
            if (lastMusicBrainzRequestAtMs != 0L && waitMs > 0) {
                try {
                    Thread.sleep(waitMs)
                } catch (error: InterruptedException) {
                    Thread.currentThread().interrupt()
                    throw IOException("Interrupted while honoring MusicBrainz rate limit", error)
                }
            }
            lastMusicBrainzRequestAtMs = SystemClock.elapsedRealtime()
        }
    }
}
