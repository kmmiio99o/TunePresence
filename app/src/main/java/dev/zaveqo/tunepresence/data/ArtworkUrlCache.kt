package dev.zaveqo.tunepresence.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.LinkedHashMap
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

internal object ArtworkUrlCache {
    private const val TAG = "ArtworkUrlCache"
    private const val PREFERENCES = "tunepresence_artwork"
    private const val CACHE_KEY = "resolved_artwork_urls"
    private const val MAX_ENTRIES = 256
    private const val CACHE_KEY_PATTERN = "[0-9a-f]{64}"
    private val cache = object : LinkedHashMap<String, String>(MAX_ENTRIES, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?): Boolean {
            return size > MAX_ENTRIES
        }
    }
    private var preferences: SharedPreferences? = null

    @Synchronized
    fun initialize(context: Context) {
        if (preferences != null) return
        val store = context.applicationContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        preferences = store
        val savedCache = store.getString(CACHE_KEY, null) ?: return
        try {
            val entries = JSONArray(savedCache)
            for (index in 0 until entries.length()) {
                val entry = entries.optJSONObject(index) ?: continue
                val key = entry.optString("key").takeIf { it.matches(Regex(CACHE_KEY_PATTERN)) }
                    ?: continue
                val artworkUrl = mediaArtworkUrl(entry.optString("url"), null) ?: continue
                cache[key] = artworkUrl
            }
        } catch (error: JSONException) {
            Log.w(TAG, "Saved artwork URL cache is invalid; clearing it", error)
            store.edit().remove(CACHE_KEY).apply()
        }
    }

    @Synchronized
    fun get(artist: String, album: String, title: String): String? =
        cache[cacheKey(artist, album, title)]?.let { mediaArtworkUrl(it, null) }

    @Synchronized
    fun put(artist: String, album: String, title: String, artworkUrl: String) {
        val validUrl = mediaArtworkUrl(artworkUrl, null) ?: return
        cache[cacheKey(artist, album, title)] = validUrl
        persist()
    }

    private fun cacheKey(artist: String, album: String, title: String): String {
        val knownArtist = artist
            .replace(Regex("""\s*-\s*topic$|\s*vevo$|\s+official$""", RegexOption.IGNORE_CASE), "")
            .trim()
        val plainSong = ItunesArtworkQuery.plainTitle(
            ItunesArtworkQuery.songFromVideo(knownArtist, title)
        )
        val normalized = listOf(knownArtist, album.trim(), plainSong)
            .joinToString("|") { ItunesArtworkQuery.normalized(it) }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(normalized.toByteArray(StandardCharsets.UTF_8))
        val hexDigits = "0123456789abcdef"
        return buildString(digest.size * 2) {
            digest.forEach { byte ->
                val value = byte.toInt() and 0xff
                append(hexDigits[value ushr 4])
                append(hexDigits[value and 0x0f])
            }
        }
    }

    private fun persist() {
        val store = preferences ?: return
        try {
            val entries = JSONArray()
            cache.forEach { (key, url) ->
                entries.put(JSONObject().put("key", key).put("url", url))
            }
            store.edit().putString(CACHE_KEY, entries.toString()).apply()
        } catch (error: JSONException) {
            Log.e(TAG, "Could not persist artwork URL cache", error)
        }
    }
}
