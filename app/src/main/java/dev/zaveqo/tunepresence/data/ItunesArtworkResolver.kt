package dev.zaveqo.tunepresence.data

import android.util.Log
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.LinkedHashMap
import java.util.Locale
import org.json.JSONException
import org.json.JSONObject

internal object ItunesArtworkResolver {
    private const val TAG = "ItunesArtwork"
    private const val MAX_CACHE_SIZE = 128

    private val cache = object : LinkedHashMap<String, String?>(MAX_CACHE_SIZE, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String?>?): Boolean {
            return size > MAX_CACHE_SIZE
        }
    }
    @Synchronized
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
        if (leadArtist.isBlank() && cleanAlbum.isBlank() && plainSong.isBlank()) return null

        val cacheKey = listOf(knownArtist, cleanAlbum, plainSong)
            .joinToString("|") { it.lowercase(Locale.ROOT) }
        if (cache.containsKey(cacheKey)) return cache[cacheKey]

        val terms = listOf(
            listOf(leadArtist, cleanAlbum).filter(String::isNotBlank).joinToString(" "),
            listOf(leadArtist, plainSong).filter(String::isNotBlank).joinToString(" "),
            listOf(cleanAlbum, plainSong).filter(String::isNotBlank).joinToString(" ")
        ).distinct().filter(String::isNotBlank)

        for (term in terms) {
            val artworkUrl = search(term, knownArtist, leadArtist, cleanAlbum, plainSong)
            if (artworkUrl != null) {
                cache[cacheKey] = artworkUrl
                Log.i(TAG, "Resolved public album artwork via iTunes")
                return artworkUrl
            }
        }

        cache[cacheKey] = null
        return null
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
            "https://itunes.apple.com/search?media=music&entity=song&limit=10&term=$encodedTerm"
        ).openConnection() as HttpURLConnection

        return try {
            connection.connectTimeout = 5_000
            connection.readTimeout = 5_000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "TunePresence/1.0 (Android)")
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return null

            val response = connection.inputStream.bufferedReader().use { it.readText() }
            val results = JSONObject(response).optJSONArray("results") ?: return null
            val wantedArtist = ItunesArtworkQuery.normalized(artist)
            val wantedLeadArtist = ItunesArtworkQuery.normalized(leadArtist)
            val wantedAlbum = ItunesArtworkQuery.normalized(album)
            val wantedSong = ItunesArtworkQuery.normalized(song)

            (0 until results.length())
                .mapNotNull(results::optJSONObject)
                .mapNotNull { result ->
                    val artwork = result.optString("artworkUrl100")
                    if (artwork.isBlank()) return@mapNotNull null

                    val resultArtist = ItunesArtworkQuery.normalized(result.optString("artistName"))
                    if (
                        (wantedArtist.isNotBlank() || wantedLeadArtist.isNotBlank()) &&
                        !ItunesArtworkQuery.matchesArtist(
                            resultArtist,
                            wantedArtist,
                            wantedLeadArtist
                        )
                    ) {
                        return@mapNotNull null
                    }

                    var score = 0
                    if (
                        wantedAlbum.isNotBlank() &&
                        ItunesArtworkQuery.normalized(result.optString("collectionName"))
                            .startsWith(wantedAlbum)
                    ) {
                        score += 2
                    }
                    if (
                        wantedSong.isNotBlank() &&
                        ItunesArtworkQuery.normalized(
                            ItunesArtworkQuery.plainTitle(result.optString("trackName"))
                        ) == wantedSong
                    ) {
                        score += 1
                    }
                    if (score == 0 || (wantedArtist.isBlank() && score < 3)) {
                        return@mapNotNull null
                    }
                    score to artwork
                }
                .maxByOrNull { it.first }
                ?.second
                ?.let(::itunesArtworkUrl)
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
