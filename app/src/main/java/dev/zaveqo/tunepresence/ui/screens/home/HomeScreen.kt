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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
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
            val compact = maxHeight < 620.dp
            val wideLayout = maxWidth >= 600.dp && maxHeight >= 320.dp
            val useScroll = compact || LocalDensity.current.fontScale >= 1.4f
            val artworkWidth = if (wideLayout) {
                minOf(maxWidth * 0.38f, maxHeight * 0.72f, 320.dp)
            } else {
                minOf(
                    maxWidth - 32.dp,
                    maxHeight * if (compact) 0.32f else 0.48f,
                    dimensionResource(R.dimen.now_playing_artwork_size)
                )
            }
            val sectionSpacing = if (compact) 16.dp else 24.dp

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
                        horizontal = if (wideLayout) 32.dp else 16.dp,
                        vertical = if (compact) 8.dp else 12.dp
                    )
                    .padding(bottom = 104.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                NowPlayingContent(
                    media = media,
                    mediaControls = mediaControls,
                    artworkWidth = artworkWidth,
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
