package dev.zaveqo.tunepresence.ui.screens.onboarding

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R

@Composable
internal fun OnboardingPageActions(
    page: Int,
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
    when (page) {
        0 -> OnboardingNote(
            icon = Icons.Rounded.PrivacyTip,
            text = stringResource(R.string.privacy_note),
            reducedMotion = reducedMotion
        )
        1 -> {
            if (!notificationAccessEnabled) {
                OnboardingNote(
                    icon = Icons.Rounded.NotificationsActive,
                    text = stringResource(R.string.onboarding_access_needed),
                    reducedMotion = reducedMotion
                )
                FilledTonalButton(
                    onClick = onOpenNotificationAccess,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = MaterialTheme.shapes.large
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null)
                    Spacer(Modifier.size(10.dp))
                    Text(stringResource(R.string.onboarding_open_access))
                }
            }
        }
        2 -> {
            OnboardingNote(
                icon = if (discordAuthorized) Icons.Rounded.CheckCircle
                else Icons.AutoMirrored.Rounded.Login,
                text = when {
                    discordAuthorized ->
                        stringResource(R.string.settings_discord_authorized_summary)
                    discordAuthorizing ->
                        stringResource(R.string.settings_discord_authorizing)
                    !discordErrorMessage.isNullOrBlank() -> discordErrorMessage
                    else -> stringResource(R.string.onboarding_discord_required)
                },
                emphasized = discordAuthorized,
                reducedMotion = reducedMotion
            )
            if (!discordAuthorized) {
                FilledTonalButton(
                    onClick = onAuthorizeDiscord,
                    enabled = !discordAuthorizing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = MaterialTheme.shapes.large
                ) {
                    if (discordAuthorizing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null)
                    }
                    Spacer(Modifier.size(10.dp))
                    Text(
                        stringResource(
                            if (discordAuthorizing) R.string.settings_discord_authorizing
                            else R.string.settings_discord_authorize
                        )
                    )
                }
            }
        }
        else -> {
            if (batteryOptimizationDisabled && !isHuaweiDevice) {
                OnboardingNote(
                    icon = Icons.Rounded.CheckCircle,
                    text = stringResource(R.string.home_battery_disabled_title),
                    emphasized = true,
                    reducedMotion = reducedMotion
                )
            }
            if (isHuaweiDevice || !batteryOptimizationDisabled) {
                FilledTonalButton(
                    onClick = if (isHuaweiDevice) onOpenHuaweiSettings else onOpenBatterySettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = MaterialTheme.shapes.large
                ) {
                    Icon(Icons.Rounded.BatterySaver, contentDescription = null)
                    Spacer(Modifier.size(10.dp))
                    Text(
                        stringResource(
                            if (isHuaweiDevice) R.string.onboarding_open_app_settings
                            else R.string.onboarding_open_battery_settings
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingNote(
    icon: ImageVector,
    text: String,
    emphasized: Boolean = false,
    reducedMotion: Boolean
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                if (reducedMotion) snap() else spring(
                    dampingRatio = Spring.DampingRatioNoBouncy
                )
            ),
        color = if (emphasized) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (emphasized) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (emphasized) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}
