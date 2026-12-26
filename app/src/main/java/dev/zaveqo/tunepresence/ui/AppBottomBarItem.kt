package dev.zaveqo.tunepresence.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

@Composable
internal fun AppBottomBarItem(
    selected: Boolean,
    label: String,
    icon: ImageVector,
    showBadge: Boolean = false,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spatialAnimation = if (reducedMotion) {
        tween<IntSize>(durationMillis = 0)
    } else {
        MaterialTheme.motionScheme.fastSpatialSpec<IntSize>()
    }
    val effectsAnimation = if (reducedMotion) {
        tween<Float>(durationMillis = 0)
    } else {
        MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    }
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(56.dp)
            .widthIn(min = 56.dp)
            .semantics {
                this.selected = selected
                role = Role.Tab
            },
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.surfaceContainer,
        contentColor = if (selected) MaterialTheme.colorScheme.onSecondaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (selected) 18.dp else 0.dp),
            horizontalArrangement = if (selected) {
                androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
            } else {
                androidx.compose.foundation.layout.Arrangement.Center
            },
            verticalAlignment = Alignment.CenterVertically
        ) {
            BadgedBox(badge = { if (showBadge) Badge() }) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
            }
            AnimatedVisibility(
                visible = selected,
                enter = expandHorizontally(
                    animationSpec = spatialAnimation,
                    expandFrom = Alignment.Start
                ) + fadeIn(effectsAnimation),
                exit = shrinkHorizontally(
                    animationSpec = spatialAnimation,
                    shrinkTowards = Alignment.Start
                ) + fadeOut(effectsAnimation)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}
