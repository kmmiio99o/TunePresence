package dev.zaveqo.tunepresence.ui.screens

import java.io.File
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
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
        AppUpdateHero(state, canInstallUpdates)
        Text(
            text = stringResource(R.string.about_update_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (!reducedMotion && state.isBusy) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        AppUpdateActions(
            state = state,
            canInstallUpdates = canInstallUpdates,
            onCheckAgain = onCheckAgain,
            onDownload = onDownload,
            onInstall = onInstall,
            onReleaseNotes = onReleaseNotes
        )
    }
}
