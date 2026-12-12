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
import dev.zaveqo.tunepresence.integration.update.AppUpdateRepository
import dev.zaveqo.tunepresence.integration.update.UpdateCheckResult
import dev.zaveqo.tunepresence.integration.update.UpdateFailure
import dev.zaveqo.tunepresence.integration.update.UpdateInstaller
import dev.zaveqo.tunepresence.integration.update.UpdateInstallResult
import dev.zaveqo.tunepresence.ui.rememberSystemReducedMotionEnabled
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun AppUpdateSection(
    onUpdateAvailabilityChanged: (String?) -> Unit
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
        state = UpdateUiState.Checking
        state = try {
            val result = withContext(Dispatchers.IO) { repository.checkForUpdate() }
            val nextState = when (result) {
                UpdateCheckResult.UpToDate -> UpdateUiState.UpToDate
                is UpdateCheckResult.Available -> UpdateUiState.Available(result.release)
            }
            onUpdateAvailabilityChanged((result as? UpdateCheckResult.Available)?.release?.versionName)
            nextState
        } catch (exception: AppUpdateException) {
            UpdateUiState.Failed(exception.failure)
        }
    }

    AppUpdateContent(
        state = state,
        canInstallUpdates = canInstallUpdates,
        reducedMotion = reducedMotion,
        onCheckAgain = { checkRequest++ },
        onDownload = { release ->
            coroutineScope.launch {
                state = UpdateUiState.Downloading
                state = try {
                    val apk = withContext(Dispatchers.IO) {
                        repository.downloadAndVerify(release)
                    }
                    UpdateUiState.Ready(release, apk)
                } catch (exception: AppUpdateException) {
                    UpdateUiState.Failed(exception.failure)
                }
            }
        },
        onInstall = { apk ->
            try {
                val result = UpdateInstaller.install(context, apk)
                canInstallUpdates = result == UpdateInstallResult.INSTALLER_OPENED
            } catch (_: ActivityNotFoundException) {
                state = UpdateUiState.Failed(UpdateFailure.INSTALLER_UNAVAILABLE)
            } catch (_: SecurityException) {
                state = UpdateUiState.Failed(UpdateFailure.INSTALLER_UNAVAILABLE)
            }
        },
        onReleaseNotes = uriHandler::openUri
    )
}
