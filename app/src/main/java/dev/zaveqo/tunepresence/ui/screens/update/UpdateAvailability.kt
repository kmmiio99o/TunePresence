package dev.zaveqo.tunepresence.ui.screens.update

import android.Manifest
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import dev.zaveqo.tunepresence.integration.update.AppUpdateNotifications
import dev.zaveqo.tunepresence.integration.update.AppUpdateRelease
import dev.zaveqo.tunepresence.integration.update.AppUpdateRepository
import dev.zaveqo.tunepresence.integration.update.UpdateCheckResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

internal data class UpdateAvailability(
    val release: AppUpdateRelease?,
    val onChecked: (AppUpdateRelease?) -> Unit
)

@Composable
internal fun rememberUpdateAvailability(allowNotifications: Boolean): UpdateAvailability {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val repository = remember(context) { AppUpdateRepository(context) }
    var release by remember { mutableStateOf<AppUpdateRelease?>(null) }
    var lastCheckedAt by remember { mutableLongStateOf(0L) }
    var pendingPermissionRelease by remember { mutableStateOf<AppUpdateRelease?>(null) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        pendingPermissionRelease?.let { available ->
            if (granted) AppUpdateNotifications.showUpdateAvailable(context, available)
        }
        pendingPermissionRelease = null
    }

    fun onReleaseAvailable(available: AppUpdateRelease?) {
        release = available
        if (available == null || !allowNotifications) return
        when {
            AppUpdateNotifications.canPostNotifications(context) ->
                AppUpdateNotifications.showUpdateAvailable(context, available)
            AppUpdateNotifications.shouldRequestNotificationPermission(context) -> {
                pendingPermissionRelease = available
                AppUpdateNotifications.markNotificationPermissionRequested(context)
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(allowNotifications, release) {
        if (allowNotifications && release != null) onReleaseAvailable(release)
    }

    LaunchedEffect(lifecycle, repository) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                if (System.currentTimeMillis() - lastCheckedAt >= CHECK_INTERVAL_MS) {
                    try {
                        val result = withContext(Dispatchers.IO) {
                            repository.checkForUpdate()
                        }
                        onReleaseAvailable(
                            (result as? UpdateCheckResult.Available)?.release
                        )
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

    return UpdateAvailability(release) { availableRelease ->
        onReleaseAvailable(availableRelease)
        lastCheckedAt = System.currentTimeMillis()
    }
}

private const val CHECK_INTERVAL_MS = 24 * 60 * 60 * 1000L
private const val TAG = "TunePresenceUpdates"
