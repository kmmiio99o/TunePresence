package dev.zaveqo.tunepresence.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.ui.rememberSystemReducedMotionEnabled

@Composable
internal fun rememberPressMorphButtonShape(
    interactionSource: MutableInteractionSource,
    restingCornerRadius: Dp = 12.dp
): Shape {
    val pressed by interactionSource.collectIsPressedAsState()
    val reducedMotion = rememberSystemReducedMotionEnabled()
    val cornerRadius by animateDpAsState(
        targetValue = if (pressed) 8.dp else restingCornerRadius,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium
            )
        },
        label = "button-press-corner-radius"
    )
    return RoundedCornerShape(cornerRadius)
}
