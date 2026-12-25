package dev.zaveqo.tunepresence.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val LocalGroupedRowShape = compositionLocalOf<Shape?> { null }

private val GroupOuter = 28.dp
private val GroupInner = 6.dp

internal fun groupedRowShape(index: Int, count: Int): Shape = when {
    count == 1 -> RoundedCornerShape(GroupOuter)
    index == 0 -> RoundedCornerShape(GroupOuter, GroupOuter, GroupInner, GroupInner)
    index == count - 1 -> RoundedCornerShape(GroupInner, GroupInner, GroupOuter, GroupOuter)
    else -> RoundedCornerShape(GroupInner)
}

@Composable
internal fun GroupedRowGroup(items: List<@Composable () -> Unit>) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        items.forEachIndexed { index, item ->
            CompositionLocalProvider(
                LocalGroupedRowShape provides groupedRowShape(index, items.size)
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
    shape: Shape? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val rowShape = shape ?: LocalGroupedRowShape.current
    val resolvedShape = rowShape ?: MaterialTheme.shapes.large
    val shadowElevation = if (rowShape != null) 0.dp else 1.dp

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
            shadowElevation = shadowElevation
        ) {
            content()
        }
    }
}

@Composable
internal fun GroupedActionRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    selected: Boolean = false,
    trailingContent: @Composable () -> Unit = {
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
) {
    GroupedRowSurface(modifier = modifier) {
        ListItem(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            leadingContent = icon?.let {
                {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            supportingContent = subtitle?.takeIf(String::isNotBlank)?.let { supportingText ->
                {
                    Text(
                        text = supportingText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            trailingContent = trailingContent,
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
