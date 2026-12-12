package dev.zaveqo.tunepresence.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    batteryOptimizationDisabled: Boolean,
    onManageBatteryOptimization: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val compact = maxHeight < 740.dp
        val veryCompact = maxHeight < 480.dp

        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .align(Alignment.Center)
                .padding(
                    start = 24.dp,
                    top = when {
                        veryCompact -> 4.dp
                        compact -> 12.dp
                        else -> dimensionResource(R.dimen.home_content_top_spacing)
                    },
                    end = 24.dp,
                    bottom = when {
                        veryCompact -> 80.dp
                        compact -> 96.dp
                        else -> 112.dp
                    }
                ),
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NowPlayingContent(
                media = media,
                mediaControls = mediaControls,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            if (!batteryOptimizationDisabled) {
                BatteryOptimizationCard(
                    onClick = onManageBatteryOptimization,
                    compact = compact
                )
            }
        }
    }
}
