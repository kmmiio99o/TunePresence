package dev.zaveqo.tunepresence.data

import android.util.Log
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.LinkedHashMap
import org.json.JSONException
import org.json.JSONObject

internal object ItunesArtworkResolver {
    private const val TAG = "ItunesArtwork"
    private const val MAX_CACHE_SIZE = 128
    private const val MAX_RESPONSE_BYTES = 512 * 1024
    private const val NETWORK_TIMEOUT_MS = 6_000

    private val cache = object : LinkedHashMap<String, String>(MAX_CACHE_SIZE, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?): Boolean {
            return size > MAX_CACHE_SIZE
        }
    }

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

        val term = listOf(leadArtist, plainSong.ifBlank { cleanAlbum })
            .filter(String::isNotBlank)
            .joinToString(" ")
        val artworkUrl = search(term, knownArtist, leadArtist, cleanAlbum, plainSong)
            ?: return null

        synchronized(cache) {
            cache[cacheKey] = artworkUrl
        }
        Log.i(TAG, "Resolved public album artwork via iTunes")
        return artworkUrl
    }

    private fun search(
        term: String,
        artist: String,
        leadArtist: String,
        album: String,
        song: String
    ): String? {
        val encodedTerm = URLEncoder.encode(term, "UTF-8")
        val connection = URL(
            "https://itunes.apple.com/search?media=music&entity=song&limit=25&term=$encodedTerm"
        ).openConnection() as HttpURLConnection

        return try {
            connection.connectTimeout = NETWORK_TIMEOUT_MS
            connection.readTimeout = NETWORK_TIMEOUT_MS
            connection.useCaches = false
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "TunePresence/1.0 (Android)")
            if (connection.responseCode !in 200..299) {
                Log.w(TAG, "iTunes artwork search returned HTTP ${connection.responseCode}")
                return null
            }
            if (connection.contentLengthLong > MAX_RESPONSE_BYTES) {
                Log.w(TAG, "iTunes artwork response exceeded the size limit")
                return null
            }

            val response = connection.inputStream.use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var totalBytes = 0
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    totalBytes += read
                    if (totalBytes > MAX_RESPONSE_BYTES) {
                        Log.w(TAG, "iTunes artwork response exceeded the size limit")
                        return null
                    }
                    output.write(buffer, 0, read)
                }
                output.toString(StandardCharsets.UTF_8.name())
            }
            val results = JSONObject(response).optJSONArray("results") ?: return null
            val candidates = (0 until results.length())
                .mapNotNull(results::optJSONObject)
                .mapNotNull { result ->
                    val artwork = result.optString("artworkUrl100").takeIf(String::isNotBlank)
                        ?: return@mapNotNull null
                    ItunesArtworkQuery.ArtworkCandidate(
                        artist = result.optString("artistName"),
                        title = result.optString("trackName"),
                        album = result.optString("collectionName"),
                        artworkUrl = artwork
                    )
                }
            ItunesArtworkQuery.bestArtworkUrl(
                results = candidates,
                artist = artist,
                leadArtist = leadArtist,
                album = album,
                title = song
            )?.let(::itunesArtworkUrl)
        } catch (error: java.io.IOException) {
            Log.w(TAG, "iTunes artwork search failed", error)
            null
        } catch (error: JSONException) {
            Log.w(TAG, "iTunes returned invalid artwork metadata", error)
            null
        } finally {
            connection.disconnect()
        }
    }

}

internal fun itunesArtworkUrl(url: String): String? {
    val fullSize = url.replace("100x100", "600x600")
    return mediaArtworkUrl(fullSize, null)
}
