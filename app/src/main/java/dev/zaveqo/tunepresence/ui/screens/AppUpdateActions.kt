package dev.zaveqo.tunepresence.ui.screens

import java.io.File
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.integration.update.AppUpdateRelease

@Composable
internal fun AppUpdateActions(
    state: UpdateUiState,
    canInstallUpdates: Boolean,
    onCheckAgain: () -> Unit,
    onDownload: (AppUpdateRelease) -> Unit,
    onInstall: (File) -> Unit,
    onReleaseNotes: (String) -> Unit
) {
    when (val current = state) {
        UpdateUiState.Checking,
        UpdateUiState.Downloading -> Unit
        UpdateUiState.UpToDate,
        is UpdateUiState.Failed -> {
            TextButton(onClick = onCheckAgain) {
                Text(stringResource(R.string.about_update_check))
            }
        }
        is UpdateUiState.Available -> {
            Button(onClick = { onDownload(current.release) }) {
                Text(stringResource(R.string.about_update_download))
            }
            TextButton(onClick = { onReleaseNotes(current.release.releaseUrl) }) {
                Text(stringResource(R.string.about_update_release_notes))
            }
        }
        is UpdateUiState.Ready -> {
            Button(onClick = { onInstall(current.apk) }) {
                Text(
                    stringResource(
                        if (canInstallUpdates) {
                            R.string.about_update_install
                        } else {
                            R.string.about_update_allow_install
                        }
                    )
                )
            }
        }
    }
}
