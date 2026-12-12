package dev.zaveqo.tunepresence.ui.screens.update

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.URI
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun GitHubCommitAvatar(
    avatarUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val bitmapState = produceState<ImageBitmap?>(initialValue = null, avatarUrl) {
        value = avatarUrl?.let { fetchCommitAvatar(it) }
    }
    Surface(
        modifier = modifier.size(size),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shape = CircleShape
    ) {
        val bitmap = bitmapState.value
        if (bitmap == null) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    modifier = Modifier.size(size * 0.55f)
                )
            }
        } else {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size)
            )
        }
    }
}

private suspend fun fetchCommitAvatar(url: String): ImageBitmap? = withContext(Dispatchers.IO) {
    val uri = try {
        URI(url)
    } catch (_: java.net.URISyntaxException) {
        return@withContext null
    }
    if (
        uri.scheme != "https" ||
        uri.host != AVATAR_HOST ||
        uri.userInfo != null ||
        (uri.port != -1 && uri.port != 443)
    ) {
        return@withContext null
    }

    val connection = (URL(url).openConnection() as HttpsURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = AVATAR_TIMEOUT_MS
        readTimeout = AVATAR_TIMEOUT_MS
        instanceFollowRedirects = false
        setRequestProperty("User-Agent", "TunePresence-Android")
    }
    try {
        if (connection.responseCode !in 200..299) return@withContext null
        if (connection.contentLengthLong > MAX_AVATAR_BYTES) return@withContext null
        val bytes = connection.inputStream.use { input ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            var total = 0
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                total += read
                if (total > MAX_AVATAR_BYTES) return@use null
                output.write(buffer, 0, read)
            }
            output.toByteArray()
        } ?: return@withContext null

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val options = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(bounds, TARGET_AVATAR_PIXELS)
        }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)?.asImageBitmap()
    } catch (_: IOException) {
        null
    } finally {
        connection.disconnect()
    }
}

private fun calculateInSampleSize(options: BitmapFactory.Options, targetPixels: Int): Int {
    var sampleSize = 1
    val largestDimension = maxOf(options.outWidth, options.outHeight)
    while (largestDimension / sampleSize > targetPixels * 2) {
        sampleSize *= 2
    }
    return sampleSize
}

private const val AVATAR_HOST = "avatars.githubusercontent.com"
private const val AVATAR_TIMEOUT_MS = 8_000
private const val MAX_AVATAR_BYTES = 1_000_000
private const val TARGET_AVATAR_PIXELS = 128
