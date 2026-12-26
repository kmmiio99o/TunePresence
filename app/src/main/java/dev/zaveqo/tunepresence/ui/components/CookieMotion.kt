package dev.zaveqo.tunepresence.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

private const val CookieLobes = 12
private const val CookiePathPoints = 288
private const val OnboardingCookieRadius = 0.425f
private const val OnboardingSquareRadius = 0.45f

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
internal fun OnboardingCookieIcon(
    reducedMotion: Boolean,
    size: Dp,
    icon: ImageVector,
    completed: Boolean,
    subtleCookie: Boolean,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    val shapeProgress by animateFloatAsState(
        targetValue = if (completed) 1f else 0f,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = 420f
            )
        },
        label = "onboarding-cookie-completion-shape"
    )
    val scallopDepth = if (subtleCookie) 0.024f else 0.045f
    val shape = remember(shapeProgress, scallopDepth) {
        onboardingCookieShape(shapeProgress, scallopDepth)
    }
    val rotation = rememberCookieRotation(reducedMotion, "onboarding-cookie-shape")

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Surface(
            modifier = Modifier
                .size(size * 0.9f)
                .graphicsLayer { rotationZ = rotation },
            color = containerColor,
            shape = shape
        ) {}
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}

private fun onboardingCookieShape(
    completionProgress: Float,
    scallopDepth: Float
) = GenericShape { size, _ ->
    val centerX = size.width / 2f
    val centerY = size.height / 2f
    val radiusScale = minOf(size.width, size.height)
    val cookieRadius = radiusScale * OnboardingCookieRadius
    val squareRadius = radiusScale * OnboardingSquareRadius
    val morph = completionProgress.coerceIn(0f, 1f)
    val points = List(CookiePathPoints) { index ->
        val angle = -PI / 2.0 + 2.0 * PI * index / CookiePathPoints
        val cookieOutline =
            cookieRadius + radiusScale * scallopDepth * cos(angle * CookieLobes).toFloat()
        val absCos = abs(cos(angle))
        val absSin = abs(sin(angle))
        val squareOutline = (
            squareRadius / (absCos.pow(4.5) + absSin.pow(4.5)).pow(1.0 / 4.5)
            ).toFloat()
        val radius = squareOutline + (cookieOutline - squareOutline) * morph
        Offset(
            x = centerX + radius * cos(angle).toFloat(),
            y = centerY + radius * sin(angle).toFloat()
        )
    }

    val first = points.first()
    moveTo(first.x, first.y)
    points.indices.forEach { index ->
        val previous = points[(index - 1 + points.size) % points.size]
        val current = points[index]
        val next = points[(index + 1) % points.size]
        val afterNext = points[(index + 2) % points.size]
        val control1 = current + (next - previous) / 6f
        val control2 = next - (afterNext - current) / 6f
        cubicTo(
            control1.x,
            control1.y,
            control2.x,
            control2.y,
            next.x,
            next.y
        )
    }
    close()
}

@Composable
internal fun RotatingCookieIcon(
    reducedMotion: Boolean,
    size: Dp,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    val rotation = rememberCookieRotation(reducedMotion, "update-cookie-shape")
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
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
