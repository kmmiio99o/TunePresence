package dev.zaveqo.tunepresence.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AlbumArtwork(
    bitmap: Bitmap?,
    modifier: Modifier = Modifier
) {
    val artworkShape = MaterialShapes.Clover8Leaf.toShape()
    Box(
        modifier = modifier.clip(artworkShape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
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
