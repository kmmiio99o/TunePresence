package dev.zaveqo.tunepresence.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R

@Composable
internal fun AppBottomBar(
    visible: Boolean,
    selectedTab: Int,
    updateAvailable: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    onSelectTab: (Int) -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = tween(
                durationMillis = if (reducedMotion) 0 else 200,
                easing = androidx.compose.animation.core.LinearOutSlowInEasing
            )
        ),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = tween(
                durationMillis = if (reducedMotion) 0 else 200,
                easing = androidx.compose.animation.core.FastOutLinearInEasing
            )
        )
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .widthIn(max = 340.dp)
                .animateContentSize(
                    animationSpec = if (reducedMotion) {
                        tween<IntSize>(durationMillis = 0)
                    } else {
                        MaterialTheme.motionScheme.fastSpatialSpec<IntSize>()
                    },
                    alignment = Alignment.Center
                ),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 3.dp,
            shadowElevation = 6.dp
        ) {
            Box(
                modifier = Modifier.padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppBottomBarItem(
                        selected = selectedTab == 0,
                        label = stringResource(R.string.nav_home),
                        icon = if (selectedTab == 0) Icons.Rounded.Home else Icons.Outlined.Home,
                        reducedMotion = reducedMotion,
                        onClick = { onSelectTab(0) }
                    )
                    AppBottomBarItem(
                        selected = selectedTab == 1,
                        label = stringResource(R.string.nav_settings),
                        icon = if (selectedTab == 1) Icons.Rounded.Settings else Icons.Outlined.Settings,
                        showBadge = updateAvailable,
                        reducedMotion = reducedMotion,
                        onClick = { onSelectTab(1) }
                    )
                    AppBottomBarItem(
                        selected = selectedTab == 2,
                        label = stringResource(R.string.nav_excluded_apps),
                        icon = if (selectedTab == 2) {
                            Icons.Rounded.FilterAlt
                        } else {
                            Icons.Outlined.FilterAlt
                        },
                        reducedMotion = reducedMotion,
                        onClick = { onSelectTab(2) }
                    )
                }
            }
        }
    }
}
