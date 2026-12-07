package dev.zaveqo.tunepresence.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R

private data class TrackArtwork(
    val identity: ArtworkIdentity?,
    val bitmap: Bitmap?,
    val shapeToken: ArtworkShapeToken
)

@Composable
internal fun AlbumArtwork(
    bitmap: Bitmap?,
    identity: ArtworkIdentity?,
    shapeToken: ArtworkShapeToken,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(176.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = TrackArtwork(identity, bitmap, shapeToken),
            contentKey = { it.identity },
            transitionSpec = {
                if (reducedMotion) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    (
                        fadeIn(tween(180, easing = LinearOutSlowInEasing)) +
                            scaleIn(
                                initialScale = 0.86f,
                                animationSpec = spring(
                                    dampingRatio = 0.88f,
                                    stiffness = 360f
                                )
                            ) +
                            slideInHorizontally(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = 420f
                                )
                            ) { it / 8 }
                        ) togetherWith
                        (
                            fadeOut(tween(140, easing = FastOutLinearInEasing)) +
                                scaleOut(
                                    targetScale = 0.92f,
                                    animationSpec = tween(150, easing = FastOutLinearInEasing)
                                )
                            )
                }
            },
            label = "track-artwork"
        ) { artwork ->
            val artworkShape = when (artwork.shapeToken) {
                ArtworkShapeToken.EXTRA_SMALL -> MaterialTheme.shapes.extraSmall
                ArtworkShapeToken.SMALL -> MaterialTheme.shapes.small
                ArtworkShapeToken.MEDIUM -> MaterialTheme.shapes.medium
                ArtworkShapeToken.LARGE -> MaterialTheme.shapes.large
                ArtworkShapeToken.EXTRA_LARGE -> MaterialTheme.shapes.extraLarge
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(artworkShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                if (artwork.bitmap != null && artwork.identity != null) {
                    Image(
                        bitmap = artwork.bitmap.asImageBitmap(),
                        contentDescription = stringResource(R.string.album_artwork),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}
