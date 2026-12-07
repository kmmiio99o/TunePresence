package dev.zaveqo.tunepresence.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun Equalizer(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val heights = if (isPlaying) {
        val transition = rememberInfiniteTransition(label = "equalizer")
        (0..3).map { index ->
            transition.animateFloat(
                initialValue = 5f,
                targetValue = 16f + (index % 2) * 5f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 600 + index * 50,
                        easing = FastOutSlowInEasing,
                        delayMillis = index * 75
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar-$index"
            )
        }
    } else {
        emptyList()
    }
    Canvas(modifier = modifier.size(width = 23.dp, height = 20.dp)) {
        val barWidth = size.width / 7f
        heights.forEachIndexed { index, value ->
            val barHeight = if (isPlaying) value.value.dp.toPx() else 5.dp.toPx()
            drawRoundRect(
                color = color,
                topLeft = Offset(
                    x = index * barWidth * 2f,
                    y = (size.height - barHeight) / 2f
                ),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f)
            )
        }
    }
}
