package dev.zaveqo.tunepresence.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.data.AppSettings
import dev.zaveqo.tunepresence.integration.discord.DiscordPresenceStatus

@Composable
internal fun SettingsOverviewPage(
    settings: AppSettings,
    discordStatus: DiscordPresenceStatus,
    notificationAccessEnabled: Boolean,
    updateVersionName: String?,
    onOpenPresence: () -> Unit,
    onOpenDiscord: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenAccess: () -> Unit,
    onOpenUpdates: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                    text = stringResource(R.string.settings_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                SettingsSectionHeader(stringResource(R.string.settings_group_presence))
            }
            item {
                SettingsGroup(listOf({
                    SettingsTile(
                        icon = Icons.Rounded.GraphicEq,
                        title = stringResource(R.string.settings_presence_page_title),
                        subtitle = stringResource(
                            if (settings.presenceEnabled) {
                                R.string.settings_presence_summary_on
                            } else {
                                R.string.settings_presence_summary_off
                            }
                        ),
                        selected = settings.presenceEnabled,
                        onClick = onOpenPresence
                    )
                }))
            }
            item {
                SettingsSectionHeader(stringResource(R.string.settings_group_app))
            }
            item {
                SettingsGroup(listOf(
                    {
                        SettingsTile(
                            icon = Icons.Rounded.SportsEsports,
                            title = stringResource(R.string.settings_discord_page_title),
                            subtitle = stringResource(
                                if (discordStatus.authorized) {
                                    R.string.settings_discord_summary_connected
                                } else {
                                    R.string.settings_discord_summary_not_connected
                                }
                            ),
                            selected = discordStatus.authorized,
                            onClick = onOpenDiscord
                        )
                    },
                    {
                        SettingsTile(
                            icon = Icons.Rounded.Palette,
                            title = stringResource(R.string.settings_appearance_title),
                            subtitle = stringResource(
                                R.string.settings_appearance_summary,
                                stringResource(settings.themeMode.labelResource())
                            ),
                            onClick = onOpenAppearance
                        )
                    },
                    {
                        SettingsTile(
                            icon = Icons.Rounded.NotificationsActive,
                            title = stringResource(R.string.settings_access_page_title),
                            subtitle = stringResource(
                                if (notificationAccessEnabled) {
                                    R.string.settings_access_overview_ready
                                } else {
                                    R.string.settings_access_overview_attention
                                }
                            ),
                            selected = notificationAccessEnabled,
                            onClick = onOpenAccess
                        )
                    }
                ))
            }
            item {
                SettingsSectionHeader(stringResource(R.string.settings_group_app_info))
            }
            item {
                SettingsGroup(listOf(
                    {
                        SettingsTile(
                            icon = Icons.Rounded.Update,
                            title = stringResource(R.string.about_update_title),
                            subtitle = updateVersionName?.let {
                                stringResource(R.string.about_update_available, it)
                            } ?: stringResource(R.string.settings_updates_summary),
                            selected = updateVersionName != null,
                            onClick = onOpenUpdates
                        )
                    },
                    {
                        SettingsTile(
                            icon = Icons.Rounded.Info,
                            title = stringResource(R.string.settings_about_title),
                            subtitle = stringResource(R.string.settings_about_summary),
                            onClick = onOpenAbout
                        )
                    }
                ))
            }
        }
    }
}
