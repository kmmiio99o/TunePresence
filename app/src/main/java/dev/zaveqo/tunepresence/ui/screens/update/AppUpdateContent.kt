package dev.zaveqo.tunepresence.ui.screens.update

import java.io.File
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.integration.update.AppUpdateRelease

@Composable
internal fun AppUpdateContent(
    state: UpdateUiState,
    canInstallUpdates: Boolean,
    reducedMotion: Boolean,
    onCheckAgain: () -> Unit,
    onDownload: (AppUpdateRelease) -> Unit,
    onInstall: (File) -> Unit,
    onReleaseNotes: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        AppUpdateHero(
            state = state,
            canInstallUpdates = canInstallUpdates,
            reducedMotion = reducedMotion,
            onDownload = onDownload,
            onReleaseNotes = onReleaseNotes
        )
        if (!reducedMotion && state.isBusy) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        AppUpdateActions(
            state = state,
            canInstallUpdates = canInstallUpdates,
            onCheckAgain = onCheckAgain,
            onInstall = onInstall,
        )
    }
}
