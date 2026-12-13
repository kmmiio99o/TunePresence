package dev.zaveqo.tunepresence.ui.screens.update

import android.content.ActivityNotFoundException
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.zaveqo.tunepresence.integration.update.AppUpdateException
import dev.zaveqo.tunepresence.integration.update.AppUpdateNotifications
import dev.zaveqo.tunepresence.integration.update.AppUpdateRepository
import dev.zaveqo.tunepresence.integration.update.AppUpdateRelease
import dev.zaveqo.tunepresence.integration.update.UpdateCheckResult
import dev.zaveqo.tunepresence.integration.update.UpdateFailure
import dev.zaveqo.tunepresence.integration.update.UpdateInstaller
import dev.zaveqo.tunepresence.integration.update.UpdateInstallResult
import dev.zaveqo.tunepresence.integration.update.UpdateNotificationAction
import dev.zaveqo.tunepresence.integration.update.UpdateNotificationActionType
import dev.zaveqo.tunepresence.ui.rememberSystemReducedMotionEnabled
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun AppUpdateSection(
    onUpdateAvailabilityChanged: (AppUpdateRelease?) -> Unit,
    notificationAction: UpdateNotificationAction?,
    onNotificationActionHandled: (UpdateNotificationAction) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uriHandler = LocalUriHandler.current
    val repository = remember(context) { AppUpdateRepository(context) }
    val coroutineScope = rememberCoroutineScope()
    val reducedMotion = rememberSystemReducedMotionEnabled()
    var checkRequest by remember { mutableIntStateOf(0) }
    var canInstallUpdates by remember(context) {
        mutableStateOf(UpdateInstaller.canInstall(context))
    }
    var state by remember { mutableStateOf<UpdateUiState>(UpdateUiState.Checking) }

    suspend fun downloadUpdate(release: AppUpdateRelease): File? {
        state = UpdateUiState.Downloading
        return try {
            val apk = withContext(Dispatchers.IO) {
                repository.downloadAndVerify(release) { bytesDownloaded, totalBytes ->
                    AppUpdateNotifications.showDownloadProgress(
                        context,
                        release,
                        bytesDownloaded,
                        totalBytes
                    )
                }
            }
            state = UpdateUiState.Ready(release, apk)
            AppUpdateNotifications.showDownloadComplete(context, release)
            apk
        } catch (exception: AppUpdateException) {
            state = UpdateUiState.Failed(exception.failure)
            AppUpdateNotifications.showDownloadFailed(context, release, exception.failure)
            null
        }
    }

    fun install(apk: File) {
        try {
            val result = UpdateInstaller.install(context, apk)
            canInstallUpdates = result == UpdateInstallResult.INSTALLER_OPENED
        } catch (_: ActivityNotFoundException) {
            state = UpdateUiState.Failed(UpdateFailure.INSTALLER_UNAVAILABLE)
        } catch (_: SecurityException) {
            state = UpdateUiState.Failed(UpdateFailure.INSTALLER_UNAVAILABLE)
        }
    }

    suspend fun checkForUpdate(action: UpdateNotificationAction?) {
        state = UpdateUiState.Checking
        val result = if (action?.release != null) {
            val release = action.release
            try {
                if (withContext(Dispatchers.IO) { repository.isInstalledOrNewer(release) }) {
                    UpdateCheckResult.UpToDate
                } else {
                    UpdateCheckResult.Available(release)
                }
            } catch (exception: AppUpdateException) {
                state = UpdateUiState.Failed(exception.failure)
                onNotificationActionHandled(action)
                return
            }
        } else try {
            withContext(Dispatchers.IO) { repository.checkForUpdate() }
        } catch (exception: AppUpdateException) {
            state = UpdateUiState.Failed(exception.failure)
            action?.let(onNotificationActionHandled)
            return
        }
        val available = (result as? UpdateCheckResult.Available)?.release
        onUpdateAvailabilityChanged(available)
        state = when (result) {
            UpdateCheckResult.UpToDate -> UpdateUiState.UpToDate
            is UpdateCheckResult.Available -> UpdateUiState.Available(result.release)
        }
        if (action == null) return
        val release = available?.takeIf(action::matches)
        if (release == null) {
            onNotificationActionHandled(action)
            return
        }
        when (action.type) {
            UpdateNotificationActionType.OPEN -> Unit
            UpdateNotificationActionType.DOWNLOAD -> downloadUpdate(release)
            UpdateNotificationActionType.INSTALL -> {
                val cached = try {
                    withContext(Dispatchers.IO) { repository.verifiedCachedUpdate(release) }
                } catch (exception: AppUpdateException) {
                    state = UpdateUiState.Failed(exception.failure)
                    AppUpdateNotifications.showDownloadFailed(context, release, exception.failure)
                    null
                }
                val apk = cached ?: if (state !is UpdateUiState.Failed) {
                    downloadUpdate(release)
                } else {
                    null
                }
                if (apk != null) {
                    state = UpdateUiState.Ready(release, apk)
                    install(apk)
                }
            }
        }
        onNotificationActionHandled(action)
    }

    DisposableEffect(context, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canInstallUpdates = UpdateInstaller.canInstall(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(checkRequest) {
        if (notificationAction == null) checkForUpdate(null)
    }
    LaunchedEffect(notificationAction) {
        notificationAction?.let { checkForUpdate(it) }
    }

    AppUpdateContent(
        state = state,
        canInstallUpdates = canInstallUpdates,
        reducedMotion = reducedMotion,
        onCheckAgain = { checkRequest++ },
        onDownload = { release -> coroutineScope.launch { downloadUpdate(release) } },
        onInstall = ::install,
        onReleaseNotes = uriHandler::openUri
    )
}
