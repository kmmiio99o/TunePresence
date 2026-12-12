package dev.zaveqo.tunepresence.ui.screens.onboarding

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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

@Composable
internal fun OnboardingPage(
    page: Int,
    isCurrentPage: Boolean,
    reducedMotion: Boolean,
    notificationAccessEnabled: Boolean,
    discordAuthorized: Boolean,
    discordAuthorizing: Boolean,
    discordErrorMessage: String?,
    batteryOptimizationDisabled: Boolean,
    isHuaweiDevice: Boolean,
    onOpenNotificationAccess: () -> Unit,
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
    val icon = when (page) {
        0 -> Icons.Rounded.MusicNote
        1 -> if (notificationAccessEnabled) {
            Icons.Rounded.CheckCircle
        } else {
            Icons.Rounded.NotificationsActive
        }
        2 -> if (discordAuthorized) {
            Icons.Rounded.CheckCircle
        } else {
            Icons.AutoMirrored.Rounded.Login
        }
        else -> if (batteryOptimizationDisabled && !isHuaweiDevice) {
            Icons.Rounded.CheckCircle
        } else {
            Icons.Rounded.BatterySaver
        }
    }
    val title = when (page) {
        0 -> stringResource(R.string.onboarding_welcome_title)
        1 -> stringResource(R.string.onboarding_access_title)
        2 -> stringResource(R.string.onboarding_discord_title)
        else -> stringResource(R.string.onboarding_background_title)
    }
    val body = when (page) {
        0 -> stringResource(R.string.onboarding_welcome_body)
        1 -> stringResource(
            if (notificationAccessEnabled) R.string.onboarding_access_granted
            else R.string.onboarding_access_body
        )
        2 -> stringResource(R.string.onboarding_discord_body)
        else -> when {
            isHuaweiDevice -> stringResource(R.string.onboarding_huawei_body)
            batteryOptimizationDisabled -> stringResource(R.string.home_battery_disabled_body)
            else -> stringResource(R.string.onboarding_background_body)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 12.dp, bottom = 8.dp)
            .animateContentSize(
                if (reducedMotion) snap() else spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = 360f
                )
            ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(116.dp)
                .scale(iconScale.value),
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(58.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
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
            discordAuthorized = discordAuthorized,
            discordAuthorizing = discordAuthorizing,
            discordErrorMessage = discordErrorMessage,
            batteryOptimizationDisabled = batteryOptimizationDisabled,
            isHuaweiDevice = isHuaweiDevice,
            onOpenNotificationAccess = onOpenNotificationAccess,
            onAuthorizeDiscord = onAuthorizeDiscord,
            onOpenHuaweiSettings = onOpenHuaweiSettings,
            onOpenBatterySettings = onOpenBatterySettings
        )
    }
}
