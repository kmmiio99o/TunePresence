package dev.zaveqo.tunepresence.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import dev.zaveqo.tunepresence.ui.rememberSystemReducedMotionEnabled

@Composable
internal fun ExpressiveCheckbox(
    checked: Boolean,
    contentDescription: String,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberSystemReducedMotionEnabled()
    val cornerRadius by animateDpAsState(
        targetValue = if (checked) 12.dp else 8.dp,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            MaterialTheme.motionScheme.fastSpatialSpec()
        },
        label = "expressive-checkbox-shape"
    )
    val checkedProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            MaterialTheme.motionScheme.fastEffectsSpec()
        },
        label = "expressive-checkbox-check"
    )
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .size(48.dp)
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(24.dp)) {
            val strokeWidth = 2.dp.toPx()
            val radius = cornerRadius.toPx()
            val canvasSize = size

            drawRoundRect(
                color = colorScheme.primary,
                cornerRadius = CornerRadius(radius),
                alpha = checkedProgress
            )
            drawRoundRect(
                color = colorScheme.onSurfaceVariant,
                topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f),
                size = Size(
                    width = canvasSize.width - strokeWidth,
                    height = canvasSize.height - strokeWidth
                ),
                cornerRadius = CornerRadius((radius - strokeWidth / 2f).coerceAtLeast(0f)),
                style = Stroke(width = strokeWidth),
                alpha = 1f - checkedProgress
            )

            val checkmark = Path().apply {
                moveTo(canvasSize.width * 0.22f, canvasSize.height * 0.52f)
                lineTo(canvasSize.width * 0.43f, canvasSize.height * 0.70f)
                lineTo(canvasSize.width * 0.78f, canvasSize.height * 0.32f)
            }
            drawPath(
                path = checkmark,
                color = colorScheme.onPrimary,
                style = Stroke(
                    width = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                ),
                alpha = checkedProgress
            )
        }
    }
}
