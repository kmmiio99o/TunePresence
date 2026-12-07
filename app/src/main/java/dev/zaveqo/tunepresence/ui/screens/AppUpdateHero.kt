package dev.zaveqo.tunepresence.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.BuildConfig
import dev.zaveqo.tunepresence.R

@Composable
internal fun AppUpdateHero(state: UpdateUiState, canInstallUpdates: Boolean) {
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
        color = colors.container,
        contentColor = colors.content,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = colors.iconContainer,
                    contentColor = colors.iconContent,
                    shape = MaterialTheme.shapes.large
                ) {
                    Box(
                        modifier = Modifier.size(72.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(32.dp))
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
            Text(
                text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.labelLarge,
                color = colors.content.copy(alpha = 0.8f)
            )
        }
    }
}

private data class UpdateHeroColors(
    val container: Color,
    val content: Color,
    val iconContainer: Color,
    val iconContent: Color
)
