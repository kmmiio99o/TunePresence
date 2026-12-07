package dev.zaveqo.tunepresence.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.integration.discord.DiscordPresenceStatus
import dev.zaveqo.tunepresence.integration.discord.PresenceDetail
import dev.zaveqo.tunepresence.integration.discord.PresenceTitle

@Composable
fun DiscordCard(
    status: DiscordPresenceStatus,
    modifier: Modifier = Modifier
) {
    val titleResource = when (status.title) {
        PresenceTitle.AUTH_REQUIRED -> R.string.discord_status_auth_required
        PresenceTitle.AUTHORIZING -> R.string.discord_status_authorizing
        PresenceTitle.SDK_READY -> R.string.discord_status_ready
        PresenceTitle.SHARING_MUSIC -> R.string.discord_status_sharing
        PresenceTitle.SHARING_PAUSED -> R.string.discord_status_paused
        PresenceTitle.DISCORD_UNAVAILABLE -> R.string.discord_status_unavailable
        PresenceTitle.SDK_UNAVAILABLE -> R.string.discord_status_error
    }
    val detailResource = when (status.detail) {
        PresenceDetail.WAITING -> R.string.discord_waiting
        PresenceDetail.UPDATING -> R.string.discord_updating
        PresenceDetail.ACTIVE -> R.string.discord_presence_active
        PresenceDetail.SIGN_IN -> R.string.discord_sign_in
        PresenceDetail.SDK_INITIALIZATION -> R.string.discord_native_unavailable
        PresenceDetail.SDK_LIBRARY -> R.string.discord_library_unavailable
        PresenceDetail.ERROR -> R.string.discord_generic_error
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            IconBubble(
                icon = if (status.error) Icons.Rounded.ErrorOutline else Icons.Rounded.GraphicEq,
                selected = status.connected
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AnimatedContent(
                    targetState = titleResource,
                    transitionSpec = {
                        fadeIn(tween(200, easing = LinearOutSlowInEasing)) togetherWith
                            fadeOut(tween(150, easing = FastOutLinearInEasing))
                    },
                    label = "discord-status-title"
                ) { resource ->
                    Text(
                        text = stringResource(resource),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = status.errorMessage ?: stringResource(detailResource),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
