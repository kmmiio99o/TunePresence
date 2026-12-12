package dev.zaveqo.tunepresence.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal val CookieShape = GenericShape { size, _ ->
    val centerX = size.width / 2f
    val centerY = size.height / 2f
    val radius = minOf(size.width, size.height) * 0.41f
    val scallopDepth = minOf(size.width, size.height) * 0.045f
    val points = 144

    for (index in 0..points) {
        val angle = -PI / 2.0 + 2.0 * PI * index / points
        val r = radius + scallopDepth * cos(angle * 12.0).toFloat()
        val x = centerX + r * cos(angle).toFloat()
        val y = centerY + r * sin(angle).toFloat()
        if (index == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

@Composable
internal fun RotatingCookieIcon(
    reducedMotion: Boolean,
    size: Dp,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color
) {
    val rotation = rememberCookieRotation(reducedMotion, "update-cookie-shape")
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Surface(
            modifier = Modifier
                .size(size * 0.9f)
                .graphicsLayer { rotationZ = rotation },
            color = containerColor,
            shape = CookieShape
        ) {}
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(size * 0.45f)
        )
    }
}

@Composable
internal fun rememberCookieRotation(reducedMotion: Boolean, label: String): Float =
    if (reducedMotion) {
        0f
    } else {
        rememberInfiniteTransition(label = "$label-transition")
            .animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 9_000, easing = LinearEasing)
                ),
                label = "$label-angle"
            )
            .value
    }
