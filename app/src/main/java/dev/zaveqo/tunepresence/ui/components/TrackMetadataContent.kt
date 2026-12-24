package dev.zaveqo.tunepresence.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.ui.theme.TunePresenceDisplayFont

internal data class TrackMetadata(
    val identity: ArtworkIdentity?,
    val title: String,
    val artist: String,
    val hasTrack: Boolean
)

@Composable
internal fun TrackMetadataContent(
    metadata: TrackMetadata,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val enterAnimation = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val exitAnimation = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val spatialAnimation = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    AnimatedContent(
        targetState = metadata,
        contentKey = { it.identity },
        modifier = modifier,
        transitionSpec = {
            if (reducedMotion) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                fadeIn(enterAnimation) +
                    scaleIn(
                        initialScale = 0.96f,
                        animationSpec = spatialAnimation
                    ) togetherWith
                    fadeOut(exitAnimation)
            }
        },
        label = "track-metadata"
    ) { track ->
        val title = track.title.ifBlank { stringResource(R.string.nothing_playing) }
        val artist = track.artist.ifBlank {
            if (track.hasTrack) "" else stringResource(R.string.play_something)
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val titleSize = (maxWidth.value * 2 / (title.length * 0.52f))
                    .coerceIn(48f, 96f)
                Text(
                    text = title,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = TunePresenceDisplayFont,
                        fontStyle = FontStyle.Italic,
                        fontSize = titleSize.sp,
                        lineHeight = (titleSize * 1.04f).sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (artist.isNotBlank()) {
                Text(
                    text = artist,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
