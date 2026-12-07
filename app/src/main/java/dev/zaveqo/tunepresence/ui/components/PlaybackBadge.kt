package dev.zaveqo.tunepresence.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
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

@Composable
internal fun PlaybackBadge(isPlaying: Boolean, hasTrack: Boolean, reducedMotion: Boolean) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = if (reducedMotion) Modifier else Modifier.animateContentSize(
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = 420f
            )
        ),
        color = when {
            !hasTrack -> colors.surfaceContainerHighest
            isPlaying -> colors.primaryContainer
            else -> colors.secondaryContainer
        },
        shape = CircleShape
    ) {
        AnimatedContent(
            targetState = hasTrack to isPlaying,
            transitionSpec = {
                if (reducedMotion) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    (
                        fadeIn(tween(180, easing = LinearOutSlowInEasing)) +
                            scaleIn(
                                initialScale = 0.86f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = 420f
                                )
                            ) +
                            slideInVertically(
                                animationSpec = tween(180, easing = LinearOutSlowInEasing)
                            ) { it / 5 }
                        ) togetherWith
                        (
                            fadeOut(tween(140, easing = FastOutLinearInEasing)) +
                                scaleOut(
                                    targetScale = 0.94f,
                                    animationSpec = tween(140, easing = FastOutLinearInEasing)
                                )
                            )
                }
            },
            label = "playback-badge"
        ) { (trackAvailable, playing) ->
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = when {
                        !trackAvailable -> Icons.Rounded.MusicNote
                        playing -> Icons.Rounded.PlayArrow
                        else -> Icons.Rounded.Pause
                    },
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = when {
                        !trackAvailable -> colors.onSurfaceVariant
                        playing -> colors.onPrimaryContainer
                        else -> colors.onSecondaryContainer
                    }
                )
                Text(
                    text = when {
                        !trackAvailable -> stringResource(R.string.playback_idle)
                        playing -> stringResource(R.string.playback_playing)
                        else -> stringResource(R.string.playback_paused)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = when {
                        !trackAvailable -> colors.onSurfaceVariant
                        playing -> colors.onPrimaryContainer
                        else -> colors.onSecondaryContainer
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
