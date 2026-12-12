package dev.zaveqo.tunepresence.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private data class TrackArtwork(
    val identity: ArtworkIdentity?,
    val bitmap: Bitmap?,
    val shape: MaterialArtworkShape
)

@Composable
internal fun AlbumArtwork(
    bitmap: Bitmap?,
    identity: ArtworkIdentity?,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val targetArtwork = remember(identity, bitmap) {
        TrackArtwork(identity, bitmap, artworkShapeFor(identity))
    }
    var displayedArtwork by remember { mutableStateOf(targetArtwork) }
    var morphFrom by remember { mutableStateOf(targetArtwork.shape) }
    var morphTo by remember { mutableStateOf(targetArtwork.shape) }
    val flip = remember { Animatable(0f) }
    val shapeProgress = remember { Animatable(1f) }

    SideEffect {
        if (displayedArtwork.identity == targetArtwork.identity &&
            displayedArtwork.bitmap !== targetArtwork.bitmap
        ) {
            displayedArtwork = displayedArtwork.copy(bitmap = targetArtwork.bitmap)
        }
    }

    LaunchedEffect(targetArtwork.identity, reducedMotion) {
        if (displayedArtwork.identity == targetArtwork.identity) {
            if (reducedMotion) {
                flip.snapTo(0f)
                shapeProgress.snapTo(1f)
                morphFrom = morphTo
            }
            return@LaunchedEffect
        }

        val nextArtwork = targetArtwork.copy(
            shape = artworkShapeFor(targetArtwork.identity, displayedArtwork.shape)
        )
        morphFrom = displayedArtwork.shape
        morphTo = nextArtwork.shape
        shapeProgress.snapTo(0f)
        if (reducedMotion) {
            displayedArtwork = nextArtwork
            flip.snapTo(0f)
            shapeProgress.snapTo(1f)
            morphFrom = morphTo
            return@LaunchedEffect
        }

        flip.animateTo(90f, tween(200, easing = FastOutSlowInEasing))
        displayedArtwork = nextArtwork
        flip.snapTo(-90f)

        coroutineScope {
            val morph = launch {
                shapeProgress.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
            }
            flip.animateTo(0f, tween(200, easing = FastOutSlowInEasing))
            morph.join()
        }
        morphFrom = morphTo
    }

    val shape = remember(morphFrom, morphTo, shapeProgress.value) {
        MaterialArtworkMorphShape(morphFrom, morphTo, shapeProgress.value)
    }
    Box(
        modifier = modifier.size(176.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationY = flip.value
                    cameraDistance = 12 * density
                }
                .clip(shape),
            contentAlignment = Alignment.Center
        ) {
            val artworkBitmap = displayedArtwork.bitmap
            if (artworkBitmap != null) {
                Image(
                    bitmap = artworkBitmap.asImageBitmap(),
                    contentDescription = stringResource(R.string.album_artwork),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                MaterialArtworkPlaceholder(
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
