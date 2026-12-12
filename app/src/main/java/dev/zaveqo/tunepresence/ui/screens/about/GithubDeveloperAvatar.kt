package dev.zaveqo.tunepresence.ui.screens.about

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal const val GITHUB_PROFILE_URL = "https://github.com/kmmiio99o"
internal const val GITHUB_SPONSORS_URL = "https://github.com/sponsors/kmmiio99o"
private const val GITHUB_PROFILE_API_URL = "https://api.github.com/users/kmmiio99o"
private const val GITHUB_AVATAR_HOST = "https://avatars.githubusercontent.com/"

internal suspend fun fetchGithubAvatar(): ImageBitmap = withContext(Dispatchers.IO) {
    val profileConnection = openGithubConnection(GITHUB_PROFILE_API_URL).apply {
        setRequestProperty("Accept", "application/vnd.github+json")
        setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
    }
    val avatarUrl = try {
        if (profileConnection.responseCode !in 200..299) {
            throw IOException("GitHub profile request returned HTTP ${profileConnection.responseCode}")
        }
        profileConnection.inputStream.bufferedReader().use { reader ->
            JSONObject(reader.readText()).getString("avatar_url")
        }
    } finally {
        profileConnection.disconnect()
    }
    if (!avatarUrl.startsWith(GITHUB_AVATAR_HOST)) {
        throw IOException("GitHub returned an unexpected avatar host")
    }

    val avatarConnection = openGithubConnection(avatarUrl)
    try {
        if (avatarConnection.responseCode !in 200..299) {
            throw IOException("GitHub avatar request returned HTTP ${avatarConnection.responseCode}")
        }
        val bitmap = avatarConnection.inputStream.use(BitmapFactory::decodeStream)
            ?: throw IOException("GitHub avatar response could not be decoded")
        bitmap.asImageBitmap()
    } finally {
        avatarConnection.disconnect()
    }
}

private fun openGithubConnection(url: String): HttpURLConnection =
    (URL(url).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 8_000
        readTimeout = 8_000
        instanceFollowRedirects = true
        setRequestProperty("User-Agent", "TunePresence-Android")
    }
