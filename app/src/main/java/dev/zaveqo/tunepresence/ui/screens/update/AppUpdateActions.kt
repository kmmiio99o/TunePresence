package dev.zaveqo.tunepresence.ui.screens.update

import java.io.File
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.ui.components.rememberPressMorphButtonShape

@Composable
internal fun AppUpdateActions(
    state: UpdateUiState,
    canInstallUpdates: Boolean,
    onCheckAgain: () -> Unit,
    onInstall: (File) -> Unit
) {
    val buttonInteractionSource = remember { MutableInteractionSource() }
    when (val current = state) {
        UpdateUiState.Checking,
        UpdateUiState.Downloading -> Unit
        UpdateUiState.UpToDate,
        is UpdateUiState.Failed -> {
            TextButton(
                onClick = onCheckAgain,
                shape = rememberPressMorphButtonShape(buttonInteractionSource),
                interactionSource = buttonInteractionSource
            ) {
                Text(stringResource(R.string.about_update_check))
            }
        }
        is UpdateUiState.Available -> Unit
        is UpdateUiState.Ready -> {
            Button(
                onClick = { onInstall(current.apk) },
                shape = rememberPressMorphButtonShape(buttonInteractionSource),
                interactionSource = buttonInteractionSource
            ) {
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
