package dev.zaveqo.tunepresence.ui.components

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R

internal data class TrackMetadata(
    val identity: ArtworkIdentity?,
    val title: String,
    val artist: String,
    val album: String,
    val sourceApp: String,
    val hasTrack: Boolean
)

@Composable
internal fun TrackMetadataContent(metadata: TrackMetadata, reducedMotion: Boolean) {
    AnimatedContent(
        targetState = metadata,
        contentKey = { it.identity },
        transitionSpec = {
            if (reducedMotion) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                (
                    fadeIn(tween(180, easing = LinearOutSlowInEasing)) +
                        scaleIn(
                            initialScale = 0.92f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = 420f
                            )
                        ) +
                        slideInVertically(
                            animationSpec = tween(200, easing = LinearOutSlowInEasing)
                        ) { it / 10 }
                    ) togetherWith
                    (
                        fadeOut(tween(150, easing = FastOutLinearInEasing)) +
                            scaleOut(
                                targetScale = 0.97f,
                                animationSpec = tween(150, easing = FastOutLinearInEasing)
                            )
                        )
            }
        },
        label = "track-metadata"
    ) { track ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = track.title.ifBlank { stringResource(R.string.nothing_playing) },
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = track.artist.ifBlank {
                    if (track.hasTrack) track.sourceApp else stringResource(R.string.play_something)
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (track.hasTrack && track.album.isNotBlank()) {
                Text(
                    text = track.album,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
