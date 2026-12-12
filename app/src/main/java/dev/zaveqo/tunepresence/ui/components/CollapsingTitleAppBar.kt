package dev.zaveqo.tunepresence.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollapsingTitleAppBar(
    title: String,
    scrollBehavior: TopAppBarScrollBehavior,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    navigationIcon: ImageVector? = null,
    navigationContentDescription: String? = null,
    navigationIconInCircle: Boolean = false,
    onNavigationClick: (() -> Unit)? = null
) {
    val density = LocalDensity.current
    val expandedHeight = dimensionResource(R.dimen.app_bar_expanded_height)
    val collapsedHeight = dimensionResource(R.dimen.app_bar_collapsed_height)
    val expandedHeightPx = with(density) { expandedHeight.toPx() }
    val collapsedHeightPx = with(density) { collapsedHeight.toPx() }
    val collapsedFraction = scrollBehavior.state.collapsedFraction.coerceIn(0f, 1f)
    val colors = MaterialTheme.colorScheme
    val appBarHeight = with(density) {
        (expandedHeightPx + scrollBehavior.state.heightOffset)
            .coerceIn(collapsedHeightPx, expandedHeightPx)
            .toDp()
    }

    SideEffect {
        scrollBehavior.state.heightOffsetLimit = collapsedHeightPx - expandedHeightPx
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(appBarHeight)
            .background(lerp(colors.surface, colors.surfaceContainer, collapsedFraction))
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = if (navigationIcon == null) 24.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (navigationIcon == null) 12.dp else 4.dp)
        ) {
            if (navigationIcon != null && onNavigationClick != null) {
                IconButton(onClick = onNavigationClick) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .graphicsLayer {
                                val scale = 1f - 0.28f * collapsedFraction
                                scaleX = scale
                                scaleY = scale
                            }
                            .then(
                                if (navigationIconInCircle) {
                                    Modifier.background(colors.secondaryContainer, CircleShape)
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = navigationIcon,
                            contentDescription = navigationContentDescription,
                            tint = if (navigationIconInCircle) {
                                colors.onSecondaryContainer
                            } else {
                                colors.onSurface
                            }
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.graphicsLayer {
                    val scale = 1f - 0.28f * collapsedFraction
                    scaleX = scale
                    scaleY = scale
                    translationX = -8.dp.toPx() * collapsedFraction
                    transformOrigin = TransformOrigin(0f, 0.5f)
                },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (navigationIcon == null) {
                    leadingIcon?.let { icon ->
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = colors.primary
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        HorizontalDivider(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .graphicsLayer { alpha = collapsedFraction },
            color = colors.outlineVariant
        )
    }
}
