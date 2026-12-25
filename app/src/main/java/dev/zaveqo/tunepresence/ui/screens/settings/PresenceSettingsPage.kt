package dev.zaveqo.tunepresence.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.data.ActivityNameMode
import dev.zaveqo.tunepresence.data.AppSettings
import kotlinx.coroutines.launch

@Composable
internal fun PresenceSettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onPresenceEnabledChange: (Boolean) -> Unit,
    onPausedActivityChange: (Boolean) -> Unit,
    onShowArtistLineChange: (Boolean) -> Unit,
    onActivityNameModeChange: (ActivityNameMode) -> Unit,
    onActivityNameSave: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val savedMessage = stringResource(R.string.settings_saved)

    SettingsSubpageScaffold(
        title = stringResource(R.string.settings_presence_page_title),
        onBack = onBack,
        modifier = modifier,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    ) { contentPadding ->
        PresenceSettingsPage(
            settings = settings,
            onPresenceEnabledChange = onPresenceEnabledChange,
            onPausedActivityChange = onPausedActivityChange,
            onShowArtistLineChange = onShowArtistLineChange,
            onActivityNameModeChange = onActivityNameModeChange,
            onActivityNameSave = { activityName ->
                onActivityNameSave(activityName)
                scope.launch {
                    snackbarHostState.showSnackbar(savedMessage)
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        )
    }
}

@Composable
internal fun PresenceSettingsPage(
    settings: AppSettings,
    onPresenceEnabledChange: (Boolean) -> Unit,
    onPausedActivityChange: (Boolean) -> Unit,
    onShowArtistLineChange: (Boolean) -> Unit,
    onActivityNameModeChange: (ActivityNameMode) -> Unit,
    onActivityNameSave: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activityNameDraft by rememberSaveable(settings.activityName) {
        mutableStateOf(settings.activityName)
    }
    val activityNameModeRows: List<@Composable () -> Unit> =
        ActivityNameMode.entries.map { mode ->
            {
                SettingsTile(
                    icon = Icons.Rounded.GraphicEq,
                    title = stringResource(mode.labelResource()),
                    onClick = { onActivityNameModeChange(mode) },
                    selected = settings.activityNameMode == mode,
                    trailingIcon = {
                        RadioButton(
                            selected = settings.activityNameMode == mode,
                            onClick = null
                        )
                    }
                )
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
                    text = stringResource(R.string.settings_presence_page_summary),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                SettingsGroup(
                    listOf(
                        {
                            SettingsSwitchTile(
                                icon = Icons.Rounded.GraphicEq,
                                title = stringResource(R.string.settings_presence_enabled_title),
                                subtitle = stringResource(R.string.settings_presence_enabled_summary),
                                checked = settings.presenceEnabled,
                                onCheckedChange = onPresenceEnabledChange
                            )
                        },
                        {
                            SettingsSwitchTile(
                                icon = Icons.Rounded.PauseCircle,
                                title = stringResource(R.string.settings_paused_title),
                                subtitle = stringResource(R.string.settings_paused_summary),
                                checked = settings.showPausedActivity,
                                onCheckedChange = onPausedActivityChange
                            )
                        },
                        {
                            SettingsSwitchTile(
                                icon = Icons.Rounded.PrivacyTip,
                                title = stringResource(R.string.settings_artist_line_title),
                                subtitle = stringResource(R.string.settings_artist_line_summary),
                                checked = settings.showArtistLine,
                                onCheckedChange = onShowArtistLineChange
                            )
                        }
                    )
                )
            }
            item {
                SettingsSectionHeader(
                    stringResource(R.string.settings_activity_mode)
                )
            }
            item {
                SettingsGroup(activityNameModeRows)
            }
            if (settings.activityNameMode == ActivityNameMode.CUSTOM) {
                item {
                    SettingsGroup(
                        listOf({
                            SettingsRowSurface {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.settings_activity_name_support),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    OutlinedTextField(
                                        value = activityNameDraft,
                                        onValueChange = { activityNameDraft = it.take(64) },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = {
                                            Text(stringResource(R.string.settings_activity_name))
                                        },
                                        singleLine = true
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Button(
                                            onClick = { onActivityNameSave(activityNameDraft.trim()) },
                                            enabled = activityNameDraft.isNotBlank() &&
                                                activityNameDraft.trim() != settings.activityName
                                        ) {
                                            Text(stringResource(R.string.settings_save))
                                        }
                                    }
                                }
                            }
                        })
                    )
                }
            }
        }
    }
}
