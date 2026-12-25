package dev.zaveqo.tunepresence.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R

@Composable
internal fun AccessSettingsScreen(
    onBack: () -> Unit,
    notificationAccessEnabled: Boolean,
    updateNotificationsEnabled: Boolean,
    batteryOptimizationDisabled: Boolean,
    isHuaweiDevice: Boolean,
    onManageNotificationAccess: () -> Unit,
    onManageUpdateNotifications: () -> Unit,
    onOpenHuaweiSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    SettingsSubpageScaffold(
        title = stringResource(R.string.settings_access_page_title),
        onBack = onBack,
        modifier = modifier
    ) { contentPadding ->
        AccessSettingsPage(
            notificationAccessEnabled = notificationAccessEnabled,
            updateNotificationsEnabled = updateNotificationsEnabled,
            batteryOptimizationDisabled = batteryOptimizationDisabled,
            isHuaweiDevice = isHuaweiDevice,
            onManageNotificationAccess = onManageNotificationAccess,
            onManageUpdateNotifications = onManageUpdateNotifications,
            onOpenHuaweiSettings = onOpenHuaweiSettings,
            onOpenBatterySettings = onOpenBatterySettings,
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        )
    }
}

@Composable
internal fun AccessSettingsPage(
    notificationAccessEnabled: Boolean,
    updateNotificationsEnabled: Boolean,
    batteryOptimizationDisabled: Boolean,
    isHuaweiDevice: Boolean,
    onManageNotificationAccess: () -> Unit,
    onManageUpdateNotifications: () -> Unit,
    onOpenHuaweiSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundSettingsRows: List<@Composable () -> Unit> = buildList {
        if (isHuaweiDevice) {
            add {
                SettingsTile(
                    icon = Icons.Rounded.BatterySaver,
                    title = stringResource(R.string.settings_huawei_title),
                    subtitle = stringResource(R.string.settings_huawei_summary),
                    onClick = onOpenHuaweiSettings
                )
            }
        }
        if (!batteryOptimizationDisabled) {
            add {
                SettingsTile(
                    icon = Icons.Rounded.BatterySaver,
                    title = stringResource(R.string.settings_battery_action),
                    subtitle = stringResource(R.string.settings_battery_summary),
                    onClick = onOpenBatterySettings
                )
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = 20.dp,
                top = dimensionResource(R.dimen.screen_content_top_spacing),
                end = 20.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.settings_access_page_summary),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                SettingsGroup(
                    listOf(
                        {
                            SettingsTile(
                                icon = Icons.Rounded.NotificationsActive,
                                title = stringResource(R.string.settings_access_title),
                                subtitle = stringResource(
                                    if (notificationAccessEnabled) {
                                        R.string.settings_access_enabled
                                    } else {
                                        R.string.settings_access_disabled
                                    }
                                ),
                                onClick = onManageNotificationAccess,
                                selected = notificationAccessEnabled,
                                trailingIcon = { SettingsStatusMark(notificationAccessEnabled) }
                            )
                        },
                        {
                            SettingsTile(
                                icon = Icons.Rounded.Update,
                                title = stringResource(R.string.settings_update_notifications),
                                subtitle = stringResource(
                                    if (updateNotificationsEnabled) {
                                        R.string.settings_update_notifications_enabled
                                    } else {
                                        R.string.settings_update_notifications_disabled
                                    }
                                ),
                                onClick = onManageUpdateNotifications,
                                selected = updateNotificationsEnabled,
                                trailingIcon = { SettingsStatusMark(updateNotificationsEnabled) }
                            )
                        }
                    )
                )
            }
            if (isHuaweiDevice || !batteryOptimizationDisabled) {
                item {
                    SettingsSectionHeader(
                        stringResource(R.string.settings_background_title)
                    )
                }
                item {
                    SettingsGroup(backgroundSettingsRows)
                }
            }
        }
    }
}

@Composable
private fun SettingsStatusMark(
    enabled: Boolean
) {
    Icon(
        imageVector = if (enabled) Icons.Rounded.Check else Icons.Rounded.ChevronRight,
        contentDescription = null,
        tint = if (enabled) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant
    )
}
