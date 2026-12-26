package dev.zaveqo.tunepresence.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.ui.rememberSystemReducedMotionEnabled

private data class ArtworkFrame(
    val identity: ArtworkIdentity?,
    val bitmap: Bitmap?
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AlbumArtwork(
    bitmap: Bitmap?,
    identity: ArtworkIdentity? = null,
    modifier: Modifier = Modifier
) {
    val artworkShape = MaterialShapes.Puffy.toShape()
    val reducedMotion = rememberSystemReducedMotionEnabled()
    val enterAnimation = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val exitAnimation = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    Box(
        modifier = modifier.aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = ArtworkFrame(identity, bitmap),
            modifier = Modifier.fillMaxSize(),
            contentKey = { it.identity },
            transitionSpec = {
                if (reducedMotion) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    fadeIn(enterAnimation) togetherWith fadeOut(exitAnimation)
                }
            },
            label = "album-artwork"
        ) { artwork ->
            val targetBitmap = artwork.bitmap
            if (targetBitmap != null) {
                Image(
                    bitmap = targetBitmap.asImageBitmap(),
                    contentDescription = stringResource(R.string.album_artwork),
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(artworkShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                MaterialArtworkPlaceholder(
                    shape = artworkShape,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
