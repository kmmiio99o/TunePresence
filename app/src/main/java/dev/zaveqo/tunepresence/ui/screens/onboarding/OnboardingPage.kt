package dev.zaveqo.tunepresence.ui.screens.onboarding

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.ui.components.OnboardingCookieIcon

@Composable
internal fun OnboardingPage(
    page: Int,
    isCurrentPage: Boolean,
    reducedMotion: Boolean,
    notificationAccessEnabled: Boolean,
    updateNotificationsEnabled: Boolean,
    discordAuthorized: Boolean,
    discordAuthorizing: Boolean,
    discordErrorMessage: String?,
    batteryOptimizationDisabled: Boolean,
    isHuaweiDevice: Boolean,
    onOpenNotificationAccess: () -> Unit,
    onManageUpdateNotifications: () -> Unit,
    onAuthorizeDiscord: () -> Unit,
    onOpenHuaweiSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit
) {
    val iconScale = remember { Animatable(0.82f) }
    LaunchedEffect(page, isCurrentPage, reducedMotion) {
        if (isCurrentPage) {
            if (reducedMotion) {
                iconScale.snapTo(1f)
            } else {
                iconScale.snapTo(0.82f)
                iconScale.animateTo(
                    1f,
                    spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = 320f
                    )
                )
            }
        }
    }
    val completed = when (page) {
        0 -> false
        1 -> notificationAccessEnabled
        2 -> discordAuthorized
        3 -> updateNotificationsEnabled
        else -> batteryOptimizationDisabled && !isHuaweiDevice
    }
    val icon = when (page) {
        0 -> Icons.Rounded.MusicNote
        1 -> if (completed) {
            Icons.Rounded.Check
        } else {
            Icons.Rounded.NotificationsActive
        }
        2 -> if (completed) {
            Icons.Rounded.Check
        } else {
            Icons.AutoMirrored.Rounded.Login
        }
        3 -> if (completed) {
            Icons.Rounded.Check
        } else {
            Icons.Rounded.NotificationsActive
        }
        else -> if (completed) {
            Icons.Rounded.Check
        } else {
            Icons.Rounded.BatterySaver
        }
    }
    val title = when (page) {
        0 -> stringResource(R.string.onboarding_welcome_title)
        1 -> stringResource(R.string.onboarding_access_title)
        2 -> stringResource(R.string.onboarding_discord_title)
        3 -> stringResource(R.string.onboarding_notifications_title)
        else -> stringResource(R.string.onboarding_background_title)
    }
    val body = when (page) {
        0 -> stringResource(R.string.onboarding_welcome_body)
        1 -> stringResource(
            if (notificationAccessEnabled) R.string.onboarding_access_granted
            else R.string.onboarding_access_body
        )
        2 -> stringResource(R.string.onboarding_discord_body)
        3 -> stringResource(
            if (updateNotificationsEnabled) {
                R.string.onboarding_notifications_enabled
            } else {
                R.string.onboarding_notifications_body
            }
        )
        else -> when {
            isHuaweiDevice -> stringResource(R.string.onboarding_huawei_body)
            batteryOptimizationDisabled -> stringResource(R.string.home_battery_disabled_body)
            else -> stringResource(R.string.onboarding_background_body)
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(top = 12.dp, bottom = 8.dp)
                .animateContentSize(
                    if (reducedMotion) snap() else spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = 360f
                    )
                ),
            verticalArrangement = Arrangement.spacedBy(
                18.dp,
                alignment = Alignment.CenterVertically
            )
        ) {
            OnboardingCookieIcon(
                reducedMotion = reducedMotion || !isCurrentPage,
                size = 116.dp,
                icon = icon,
                completed = completed,
                subtleCookie = page == 0,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.scale(iconScale.value)
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 38.sp
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OnboardingPageActions(
                page = page,
                reducedMotion = reducedMotion,
                notificationAccessEnabled = notificationAccessEnabled,
                updateNotificationsEnabled = updateNotificationsEnabled,
                discordAuthorized = discordAuthorized,
                discordAuthorizing = discordAuthorizing,
                discordErrorMessage = discordErrorMessage,
                batteryOptimizationDisabled = batteryOptimizationDisabled,
                isHuaweiDevice = isHuaweiDevice,
                onOpenNotificationAccess = onOpenNotificationAccess,
                onManageUpdateNotifications = onManageUpdateNotifications,
                onAuthorizeDiscord = onAuthorizeDiscord,
                onOpenHuaweiSettings = onOpenHuaweiSettings,
                onOpenBatterySettings = onOpenBatterySettings
            )
        }
    }
}
