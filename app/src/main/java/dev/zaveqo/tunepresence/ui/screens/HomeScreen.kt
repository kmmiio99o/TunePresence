package dev.zaveqo.tunepresence.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.data.CurrentMedia
import dev.zaveqo.tunepresence.integration.discord.DiscordPresenceStatus
import dev.zaveqo.tunepresence.integration.discord.PresenceTitle
import dev.zaveqo.tunepresence.ui.components.AccessCard
import dev.zaveqo.tunepresence.ui.components.BatteryOptimizationCard
import dev.zaveqo.tunepresence.ui.components.CollapsingTitleAppBar
import dev.zaveqo.tunepresence.ui.components.DiscordCard
import dev.zaveqo.tunepresence.ui.components.NowPlayingCard
import dev.zaveqo.tunepresence.ui.components.SectionLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    media: CurrentMedia,
    discordStatus: DiscordPresenceStatus,
    presenceEnabled: Boolean,
    notificationAccessEnabled: Boolean,
    batteryOptimizationDisabled: Boolean,
    onManageBatteryOptimization: () -> Unit,
    onGrantNotificationAccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            CollapsingTitleAppBar(
                title = stringResource(R.string.home_title),
                scrollBehavior = scrollBehavior,
                leadingIcon = Icons.Rounded.GraphicEq
            )
        }
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            contentPadding = PaddingValues(
                start = 20.dp,
                top = dimensionResource(R.dimen.screen_content_top_spacing),
                end = 20.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                val homeHint = when {
                    !presenceEnabled -> R.string.home_status_disabled
                    !notificationAccessEnabled -> R.string.home_status_access_needed
                    discordStatus.sdkReady && !discordStatus.authorized ->
                        R.string.home_status_authorize
                    discordStatus.error ||
                        discordStatus.title == PresenceTitle.DISCORD_UNAVAILABLE ||
                        discordStatus.title == PresenceTitle.SDK_UNAVAILABLE ->
                        R.string.home_status_disconnected
                    !media.hasTrack -> R.string.home_status_no_media
                    media.isPaused -> R.string.home_status_paused
                    media.isPlaying -> R.string.home_status_playing
                    else -> R.string.home_status_no_media
                }
                Text(
                    text = if (media.hasTrack && (media.isPlaying || media.isPaused)) {
                        stringResource(homeHint, media.sourceApp)
                    } else {
                        stringResource(homeHint)
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item { NowPlayingCard(media) }
            if (!batteryOptimizationDisabled) {
                item {
                    BatteryOptimizationCard(onClick = onManageBatteryOptimization)
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionLabel(stringResource(R.string.section_discord))
                    DiscordCard(discordStatus)
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionLabel(stringResource(R.string.section_phone_access))
                    AccessCard(
                        enabled = notificationAccessEnabled,
                        onClick = onGrantNotificationAccess
                    )
                }
            }
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = MaterialTheme.shapes.large
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.privacy_note),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
