package dev.zaveqo.tunepresence.ui.screens.update

import java.io.File
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.integration.update.AppUpdateRelease
import dev.zaveqo.tunepresence.integration.update.UpdateFailure

internal sealed interface UpdateUiState {
    data object Checking : UpdateUiState
    data object UpToDate : UpdateUiState
    data object Downloading : UpdateUiState
    data class Available(val release: AppUpdateRelease) : UpdateUiState
    data class Ready(val release: AppUpdateRelease, val apk: File) : UpdateUiState
    data class Failed(val failure: UpdateFailure) : UpdateUiState
}

internal val UpdateUiState.isBusy: Boolean
    get() = this == UpdateUiState.Checking || this == UpdateUiState.Downloading

@Composable
internal fun UpdateUiState.message(canInstall: Boolean): String = when (this) {
    UpdateUiState.Checking -> stringResource(R.string.about_update_checking)
    UpdateUiState.UpToDate -> stringResource(R.string.about_update_current)
    UpdateUiState.Downloading -> stringResource(R.string.about_update_downloading)
    is UpdateUiState.Available ->
        stringResource(R.string.about_update_available, release.versionName)
    is UpdateUiState.Ready -> stringResource(
        if (canInstall) R.string.about_update_ready else R.string.about_update_allow_install_summary
    )
    is UpdateUiState.Failed -> stringResource(
        when (failure) {
            UpdateFailure.CHECKSUM_MISMATCH -> R.string.about_update_checksum_error
            UpdateFailure.INCOMPATIBLE_PACKAGE -> R.string.about_update_incompatible
            UpdateFailure.SIGNATURE_MISMATCH -> R.string.about_update_signature_error
            UpdateFailure.INSTALLER_UNAVAILABLE -> R.string.about_update_installer_error
            UpdateFailure.INSTALLED_APK_UNAVAILABLE -> R.string.about_update_installed_apk_error
            UpdateFailure.INVALID_RELEASE,
            UpdateFailure.NETWORK -> R.string.about_update_error
        }
    )
}
