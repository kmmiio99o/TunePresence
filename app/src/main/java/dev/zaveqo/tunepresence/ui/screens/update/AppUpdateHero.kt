package dev.zaveqo.tunepresence.ui.screens.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.integration.update.AppUpdateRelease
import dev.zaveqo.tunepresence.ui.components.RotatingCookieIcon

@Composable
internal fun AppUpdateHero(
    state: UpdateUiState,
    canInstallUpdates: Boolean,
    reducedMotion: Boolean,
    onDownload: (AppUpdateRelease) -> Unit,
    onReleaseNotes: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val colors = when (state) {
        is UpdateUiState.Available -> UpdateHeroColors(
            scheme.primaryContainer,
            scheme.onPrimaryContainer,
            scheme.primary,
            scheme.onPrimary
        )
        UpdateUiState.UpToDate,
        is UpdateUiState.Ready -> UpdateHeroColors(
            scheme.tertiaryContainer,
            scheme.onTertiaryContainer,
            scheme.tertiary,
            scheme.onTertiary
        )
        is UpdateUiState.Failed -> UpdateHeroColors(
            scheme.errorContainer,
            scheme.onErrorContainer,
            scheme.error,
            scheme.onError
        )
        UpdateUiState.Checking,
        UpdateUiState.Downloading -> UpdateHeroColors(
            scheme.secondaryContainer,
            scheme.onSecondaryContainer,
            scheme.secondary,
            scheme.onSecondary
        )
    }
    val icon = when (state) {
        UpdateUiState.UpToDate,
        is UpdateUiState.Ready -> Icons.Rounded.Check
        is UpdateUiState.Failed -> Icons.Rounded.Info
        UpdateUiState.Checking,
        UpdateUiState.Downloading,
        is UpdateUiState.Available -> Icons.Rounded.Update
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.container,
        contentColor = colors.content,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state is UpdateUiState.Available) {
                    RotatingCookieIcon(
                        reducedMotion = reducedMotion,
                        size = 96.dp,
                        icon = icon,
                        containerColor = colors.iconContainer,
                        contentColor = colors.iconContent
                    )
                } else {
                    Surface(
                        color = colors.iconContainer,
                        contentColor = colors.iconContent,
                        shape = MaterialTheme.shapes.large
                    ) {
                        Box(
                            modifier = Modifier.size(88.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(40.dp))
                        }
                    }
                }
                Text(
                    text = state.message(canInstallUpdates),
                    style = if (state is UpdateUiState.Failed || state is UpdateUiState.Ready) {
                        MaterialTheme.typography.bodyLarge
                    } else {
                        MaterialTheme.typography.headlineSmall
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (state is UpdateUiState.Available) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onDownload(state.release) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.about_update_download),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    TextButton(
                        onClick = { onReleaseNotes(state.release.releaseUrl) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.about_update_release_notes),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

private data class UpdateHeroColors(
    val container: Color,
    val content: Color,
    val iconContainer: Color,
    val iconContent: Color
)
