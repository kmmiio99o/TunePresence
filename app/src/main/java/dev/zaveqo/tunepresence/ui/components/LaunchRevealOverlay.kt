package dev.zaveqo.tunepresence.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.ui.rememberSystemReducedMotionEnabled
import kotlinx.coroutines.delay

@Composable
internal fun LaunchRevealOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberSystemReducedMotionEnabled()
    val revealProgress = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }
    val splashBackground = MaterialTheme.colorScheme.surface

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            onFinished()
            return@LaunchedEffect
        }

        revealProgress.animateTo(
            1f,
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = 420f
            )
        )
        delay(80)
        overlayAlpha.animateTo(
            0f,
            tween(160, easing = FastOutLinearInEasing)
        )
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clearAndSetSemantics {}
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(splashBackground),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(196.dp)
                .graphicsLayer {
                    val progress = revealProgress.value
                    val scale = 0.78f + 0.52f * progress
                    scaleX = scale
                    scaleY = scale
                    alpha = (1f - progress).coerceIn(0f, 1f) * 0.28f
                }
                .background(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = CircleShape
                )
        )
        Surface(
            modifier = Modifier
                .size(144.dp)
                .graphicsLayer {
                    val progress = revealProgress.value
                    scaleX = 0.86f + 0.14f * progress
                    scaleY = 0.86f + 0.14f * progress
                    rotationZ = -12f * (1f - progress)
                },
            shape = RoundedCornerShape(48.dp - 24.dp * revealProgress.value),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {}
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .size(112.dp)
                .scale(0.82f + 0.18f * revealProgress.value)
                .graphicsLayer {
                    rotationZ = -7f * (1f - revealProgress.value)
                }
        )
    }
}
