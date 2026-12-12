package dev.zaveqo.tunepresence.ui.screens.update

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import dev.zaveqo.tunepresence.integration.update.AppUpdateException
import dev.zaveqo.tunepresence.integration.update.AppUpdateRepository
import dev.zaveqo.tunepresence.integration.update.UpdateCheckResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

internal data class UpdateAvailability(
    val versionName: String?,
    val onChecked: (String?) -> Unit
)

@Composable
internal fun rememberUpdateAvailability(): UpdateAvailability {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val repository = remember(context) { AppUpdateRepository(context) }
    var versionName by remember { mutableStateOf<String?>(null) }
    var lastCheckedAt by remember { mutableLongStateOf(0L) }

    LaunchedEffect(lifecycle, repository) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                if (System.currentTimeMillis() - lastCheckedAt >= CHECK_INTERVAL_MS) {
                    try {
                        val result = withContext(Dispatchers.IO) {
                            repository.checkForUpdate()
                        }
                        versionName = (result as? UpdateCheckResult.Available)
                            ?.release
                            ?.versionName
                    } catch (exception: AppUpdateException) {
                        Log.w(TAG, "Could not check for app updates", exception)
                    }
                    lastCheckedAt = System.currentTimeMillis()
                }
                val wait = (CHECK_INTERVAL_MS - (System.currentTimeMillis() - lastCheckedAt))
                    .coerceAtLeast(1L)
                delay(wait)
            }
        }
    }

    return UpdateAvailability(versionName) { availableVersion ->
        versionName = availableVersion
        lastCheckedAt = System.currentTimeMillis()
    }
}

private const val CHECK_INTERVAL_MS = 24 * 60 * 60 * 1000L
private const val TAG = "TunePresenceUpdates"
