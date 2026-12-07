package dev.zaveqo.tunepresence.integration.discord

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import java.io.IOException
import java.math.BigInteger
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

object DiscordAccountProfileRepository {
    private const val TAG = "DiscordAccountProfile"
    private const val USER_ENDPOINT = "https://discord.com/api/v10/users/@me"
    private const val CDN_BASE_URL = "https://cdn.discordapp.com"

    suspend fun load(accessToken: String): DiscordAccountProfile = withContext(Dispatchers.IO) {
        require(accessToken.isNotBlank())
        val response = request(USER_ENDPOINT) {
            setRequestProperty("Authorization", "Bearer $accessToken")
            setRequestProperty("Accept", "application/json")
        }
        val profile = try {
            JSONObject(response)
        } catch (error: JSONException) {
            throw IOException("Discord returned invalid profile data", error)
        }
        val userId = profile.optString("id")
        val username = profile.optString("username")
        if (!userId.matches(Regex("""\d+""")) || username.isBlank()) {
            throw IOException("Discord returned incomplete profile data")
        }
        val displayName = profile.optString("global_name")
            .takeIf { it.isNotBlank() && it != "null" }
        val avatarHash = profile.optString("avatar").takeUnless { it.isBlank() || it == "null" }
        if (avatarHash != null && !avatarHash.matches(Regex("""(?:a_)?[0-9a-fA-F]+"""))) {
            throw IOException("Discord returned an invalid avatar identifier")
        }
        val avatarUrl = avatarHash?.let { hash ->
            val extension = if (hash.startsWith("a_")) "gif" else "png"
            "$CDN_BASE_URL/avatars/$userId/$hash.$extension?size=128"
        } ?: defaultAvatarUrl(userId)
        val avatar = try {
            decodeAvatar(avatarUrl)
        } catch (error: IOException) {
            Log.w(TAG, "Could not load the Discord account avatar", error)
            null
        }

        DiscordAccountProfile(
            userId = userId,
            username = username,
            displayName = displayName,
            avatar = avatar
        )
    }

    private fun defaultAvatarUrl(userId: String): String {
        val index = BigInteger(userId)
            .shiftRight(22)
            .mod(BigInteger.valueOf(6))
        return "$CDN_BASE_URL/embed/avatars/$index.png"
    }

    private fun decodeAvatar(url: String): Bitmap {
        val connection = openConnection(url)
        return try {
            if (connection.responseCode !in 200..299) {
                throw IOException("Discord avatar request returned HTTP ${connection.responseCode}")
            }
            connection.inputStream.use(BitmapFactory::decodeStream)
                ?: throw IOException("Discord avatar response could not be decoded")
        } finally {
            connection.disconnect()
        }
    }

    private fun request(url: String, configure: HttpURLConnection.() -> Unit): String {
        val connection = openConnection(url).apply(configure)
        return try {
            if (connection.responseCode !in 200..299) {
                throw IOException("Discord profile request returned HTTP ${connection.responseCode}")
            }
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun openConnection(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 8_000
            instanceFollowRedirects = false
            setRequestProperty("User-Agent", "TunePresence-Android")
        }
}
