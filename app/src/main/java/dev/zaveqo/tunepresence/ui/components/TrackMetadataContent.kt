package dev.zaveqo.tunepresence.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.zaveqo.tunepresence.R

internal data class TrackMetadata(
    val identity: ArtworkIdentity?,
    val title: String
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
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val autoSize = if (maxWidth < 360.dp) {
                TextAutoSize.StepBased(
                    minFontSize = 30.sp,
                    maxFontSize = 45.sp,
                    stepSize = 1.sp
                )
            } else {
                null
            }
            Text(
                text = title,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 1.16.em
                ),
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                maxLines = 3,
                autoSize = autoSize,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
