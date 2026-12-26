package dev.zaveqo.tunepresence.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.dp

@Composable
internal fun MaterialArtworkPlaceholder(
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val edgeColor = colorScheme.scrim
        .copy(alpha = 0.18f)
        .compositeOver(colorScheme.primaryContainer)
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = 8.dp),
            shape = shape,
            color = edgeColor
        ) {}
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = shape,
            color = colorScheme.primaryContainer,
            shadowElevation = 6.dp
        ) {}
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = colorScheme.onPrimaryContainer
        )
    }
}
