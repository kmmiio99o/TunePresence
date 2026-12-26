package dev.zaveqo.tunepresence.ui.screens.home

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.data.CurrentMedia
import dev.zaveqo.tunepresence.data.MediaTransportActions
import dev.zaveqo.tunepresence.ui.components.BatteryOptimizationCard
import dev.zaveqo.tunepresence.ui.components.NowPlayingContent

@Composable
internal fun HomeScreen(
    media: CurrentMedia,
    mediaControls: MediaTransportActions?,
    notificationAccessEnabled: Boolean,
    onOpenNotificationAccess: () -> Unit,
    batteryOptimizationDisabled: Boolean,
    onManageBatteryOptimization: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface
    ) { contentPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        ) {
                val compactWidth = maxWidth < 600.dp
                val compactHeight = maxHeight < 620.dp
                val wideLayout = !compactWidth
                val useScroll = compactHeight || LocalDensity.current.fontScale >= 1.4f
                val horizontalPadding = if (compactWidth) 16.dp else 24.dp
                val sectionSpacing = when {
                    maxWidth >= 840.dp -> 32.dp
                    wideLayout -> 24.dp
                    else -> 16.dp
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 920.dp)
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .then(
                        if (useScroll) {
                            Modifier.verticalScroll(rememberScrollState())
                        } else {
                            Modifier.fillMaxHeight()
                        }
                    )
                    .padding(
                        horizontal = horizontalPadding,
                        vertical = if (compactHeight) 8.dp else 12.dp
                    )
                    .padding(bottom = 104.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                NowPlayingContent(
                    media = media,
                    mediaControls = mediaControls,
                    wideLayout = wideLayout,
                    notificationAccessEnabled = notificationAccessEnabled,
                    onOpenNotificationAccess = onOpenNotificationAccess,
                    sectionSpacing = sectionSpacing,
                    modifier = if (useScroll) {
                        Modifier.fillMaxWidth()
                    } else {
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    }
                )
                if (!batteryOptimizationDisabled) {
                    BatteryOptimizationCard(
                        onClick = onManageBatteryOptimization,
                        compact = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = sectionSpacing)
                    )
                }
            }
        }
    }
}
