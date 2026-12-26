package dev.zaveqo.tunepresence.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import dev.zaveqo.tunepresence.ui.rememberSystemReducedMotionEnabled

internal data class GroupedRowPosition(
    val index: Int,
    val count: Int
)

private val LocalGroupedRowPosition = compositionLocalOf<GroupedRowPosition?> { null }

private val GroupOuter = 24.dp
private val GroupInner = 6.dp

@Composable
internal fun GroupedRowGroup(items: List<@Composable () -> Unit>) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        items.forEachIndexed { index, item ->
            CompositionLocalProvider(
                LocalGroupedRowPosition provides GroupedRowPosition(index, items.size)
            ) {
                item()
            }
        }
    }
}

@Composable
internal fun GroupedRowSurface(
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    modifier: Modifier = Modifier,
    position: GroupedRowPosition? = null,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val rowPosition = position ?: LocalGroupedRowPosition.current ?: GroupedRowPosition(0, 1)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val reducedMotion = rememberSystemReducedMotionEnabled()
    val stateShape = selected || pressed || focused || hovered
    val animatedInnerCorner by animateDpAsState(
        targetValue = if (stateShape) GroupOuter else GroupInner,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            MaterialTheme.motionScheme.fastSpatialSpec()
        },
        label = "grouped-row-corner-radius"
    )
    val resolvedShape = groupedRowShape(rowPosition, animatedInnerCorner)
    val shadowElevation = if (position != null || LocalGroupedRowPosition.current != null) {
        0.dp
    } else {
        1.dp
    }

    if (onClick == null) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            color = color,
            shape = resolvedShape,
            shadowElevation = shadowElevation
        ) {
            content()
        }
    } else {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            color = color,
            shape = resolvedShape,
            shadowElevation = shadowElevation,
            interactionSource = interactionSource
        ) {
            content()
        }
    }
}

private fun groupedRowShape(
    position: GroupedRowPosition,
    innerCorner: Dp
): Shape {
    val isSingle = position.count == 1
    val isFirst = position.index == 0
    val isLast = position.index == position.count - 1
    return RoundedCornerShape(
        topStart = if (isSingle || isFirst) GroupOuter else innerCorner,
        topEnd = if (isSingle || isFirst) GroupOuter else innerCorner,
        bottomEnd = if (isSingle || isLast) GroupOuter else innerCorner,
        bottomStart = if (isSingle || isLast) GroupOuter else innerCorner
    )
}

@Composable
internal fun GroupedActionRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    selected: Boolean = false,
    trailingContent: @Composable () -> Unit = {
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
) {
    GroupedRowSurface(
        modifier = modifier,
        selected = selected,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when {
                leadingContent != null -> leadingContent()
                icon != null -> Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .size(28.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                subtitle?.takeIf(String::isNotBlank)?.let { supportingText ->
                    Text(
                        text = supportingText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            trailingContent()
        }
    }
}
