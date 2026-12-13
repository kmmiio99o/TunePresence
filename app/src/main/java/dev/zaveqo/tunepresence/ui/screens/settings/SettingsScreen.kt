package dev.zaveqo.tunepresence.ui.screens.settings

import android.util.Log
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.data.ActivityNameMode
import dev.zaveqo.tunepresence.data.AppSettings
import dev.zaveqo.tunepresence.data.InstalledDiscordClient
import dev.zaveqo.tunepresence.data.InstalledDiscordClients
import dev.zaveqo.tunepresence.integration.discord.DiscordPresenceStatus
import dev.zaveqo.tunepresence.integration.discord.DiscordAccountProfile
import dev.zaveqo.tunepresence.integration.discord.DiscordAccountProfileRepository
import dev.zaveqo.tunepresence.integration.discord.DiscordAuthTokenStore
import dev.zaveqo.tunepresence.ui.components.CollapsingTitleAppBar
import dev.zaveqo.tunepresence.ui.components.IconBubble
import dev.zaveqo.tunepresence.ui.components.rememberPressMorphButtonShape
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.security.GeneralSecurityException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    discordStatus: DiscordPresenceStatus,
    notificationAccessEnabled: Boolean,
    batteryOptimizationDisabled: Boolean,
    isHuaweiDevice: Boolean,
    onActivityNameSave: (String) -> Unit,
    onActivityNameModeChange: (ActivityNameMode) -> Unit,
    onDiscordClientChange: (String) -> Unit,
    onAuthorizeDiscord: () -> Unit,
    onPausedActivityChange: (Boolean) -> Unit,
    onPresenceEnabledChange: (Boolean) -> Unit,
    onOpenAbout: () -> Unit,
    onOpenUpdates: () -> Unit,
    updateVersionName: String?,
    onManageNotificationAccess: () -> Unit,
    onOpenHuaweiSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val saveButtonInteractionSource = remember { MutableInteractionSource() }
    val cancelButtonInteractionSource = remember { MutableInteractionSource() }
    var showActivityNameDialog by rememberSaveable { mutableStateOf(false) }
    var showActivityNameModeSheet by rememberSaveable { mutableStateOf(false) }
    var showDiscordClientSheet by rememberSaveable { mutableStateOf(false) }
    var discordClients by remember { mutableStateOf<List<InstalledDiscordClient>?>(null) }
    var discordClientsLoadFailed by remember { mutableStateOf(false) }
    var activityNameDraft by rememberSaveable { mutableStateOf(settings.activityName) }
    var discordProfile by remember { mutableStateOf<DiscordAccountProfile?>(null) }
    var discordProfileLoading by remember { mutableStateOf(false) }
    var discordProfileLoadFailed by remember { mutableStateOf(false) }
    val savedMessage = stringResource(R.string.settings_saved)
    val discordAuthorizedMessage = stringResource(R.string.settings_discord_authorized)
    var wasDiscordAuthorized by remember { mutableStateOf(discordStatus.authorized) }
    val context = LocalContext.current
    val discordClientChangedMessage = stringResource(R.string.settings_discord_client_changed)
    val discordClientErrorMessage = stringResource(R.string.settings_discord_client_error)
    val selectedDiscordClientLabel = discordClients
        ?.firstOrNull { it.packageName == settings.discordClientPackage }
        ?.label
        ?: settings.discordClientPackage

    LaunchedEffect(showActivityNameDialog, settings.activityName) {
        if (showActivityNameDialog) activityNameDraft = settings.activityName
    }
    LaunchedEffect(context) {
        try {
            discordClients = withContext(Dispatchers.IO) {
                InstalledDiscordClients.query(context.packageManager, context.packageName)
            }
        } catch (_: SecurityException) {
            discordClientsLoadFailed = true
        }
    }
    LaunchedEffect(discordStatus.authorized) {
        if (discordStatus.authorized && !wasDiscordAuthorized) {
            snackbarHostState.showSnackbar(discordAuthorizedMessage)
        }
        wasDiscordAuthorized = discordStatus.authorized
    }
    LaunchedEffect(discordStatus.authorized) {
        if (!discordStatus.authorized) {
            discordProfile = null
            discordProfileLoading = false
            discordProfileLoadFailed = false
            return@LaunchedEffect
        }

        discordProfileLoading = true
        discordProfileLoadFailed = false
        try {
            val tokens = withContext(Dispatchers.IO) {
                DiscordAuthTokenStore.load(context)
            } ?: throw IllegalStateException("Discord authorization tokens are unavailable")
            discordProfile = DiscordAccountProfileRepository.load(tokens.accessToken)
        } catch (error: GeneralSecurityException) {
            Log.e("TunePresenceSettings", "Could not decrypt Discord authorization", error)
            discordProfileLoadFailed = true
        } catch (error: IOException) {
            Log.w("TunePresenceSettings", "Could not load the Discord account profile", error)
            discordProfileLoadFailed = true
        } catch (error: IllegalStateException) {
            Log.e("TunePresenceSettings", "Discord authorization tokens are invalid", error)
            discordProfileLoadFailed = true
        } catch (error: IllegalArgumentException) {
            Log.e("TunePresenceSettings", "Discord authorization data is invalid", error)
            discordProfileLoadFailed = true
        } finally {
            discordProfileLoading = false
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            CollapsingTitleAppBar(
                title = stringResource(R.string.settings_title),
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 96.dp)
            )
        }
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            contentPadding = PaddingValues(
                start = 20.dp,
                top = dimensionResource(R.dimen.screen_content_top_spacing),
                end = 20.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.settings_group_presence),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.settings_activity_name_support),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item {
                SettingsGroup {
                    SettingsSwitchTile(
                        icon = Icons.Rounded.GraphicEq,
                        title = stringResource(R.string.settings_presence_enabled_title),
                        subtitle = stringResource(R.string.settings_presence_enabled_summary),
                        checked = settings.presenceEnabled,
                        onCheckedChange = onPresenceEnabledChange
                    )
                    SettingsDivider()
                    SettingsTile(
                        icon = Icons.Rounded.GraphicEq,
                        title = stringResource(R.string.settings_activity_mode),
                        subtitle = stringResource(settings.activityNameMode.labelResource()),
                        onClick = { showActivityNameModeSheet = true }
                    )
                    if (settings.activityNameMode == ActivityNameMode.CUSTOM) {
                        SettingsDivider()
                        SettingsTile(
                            icon = Icons.Rounded.SportsEsports,
                            title = stringResource(R.string.settings_activity_name),
                            subtitle = settings.activityName,
                            onClick = { showActivityNameDialog = true }
                        )
                    }
                    SettingsDivider()
                    SettingsTile(
                        icon = Icons.Rounded.SportsEsports,
                        title = stringResource(R.string.settings_discord_client),
                        subtitle = selectedDiscordClientLabel,
                        onClick = { showDiscordClientSheet = true }
                    )
                    SettingsDivider()
                    if (discordStatus.authorized) {
                        DiscordAccountCard(
                            profile = discordProfile,
                            loading = discordProfileLoading,
                            loadFailed = discordProfileLoadFailed,
                            onReauthorize = onAuthorizeDiscord
                        )
                    } else {
                        SettingsTile(
                            icon = Icons.AutoMirrored.Rounded.Login,
                            title = stringResource(R.string.settings_discord_authorize),
                            subtitle = when {
                                discordStatus.authorizing ->
                                    stringResource(R.string.settings_discord_authorizing)
                                discordStatus.errorMessage != null -> discordStatus.errorMessage
                                else -> stringResource(R.string.settings_discord_authorize_summary)
                            },
                            onClick = onAuthorizeDiscord,
                            selected = false,
                            trailingIcon = {
                                if (discordStatus.authorizing) {
                                    androidx.compose.material3.CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        )
                    }
                    SettingsDivider()
                    SettingsSwitchTile(
                        icon = Icons.Rounded.PauseCircle,
                        title = stringResource(R.string.settings_paused_title),
                        subtitle = stringResource(R.string.settings_paused_summary),
                        checked = settings.showPausedActivity,
                        onCheckedChange = onPausedActivityChange
                    )
                }
            }
            item {
                Text(
                    text = stringResource(R.string.settings_group_permissions),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            item {
                SettingsGroup {
                    SettingsTile(
                        icon = Icons.Rounded.NotificationsActive,
                        title = stringResource(R.string.settings_access_title),
                        subtitle = stringResource(
                            if (notificationAccessEnabled) R.string.settings_access_enabled
                            else R.string.settings_access_disabled
                        ),
                        onClick = onManageNotificationAccess,
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = stringResource(R.string.settings_open_access),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                    if (isHuaweiDevice) {
                        SettingsDivider()
                        SettingsTile(
                            icon = Icons.Rounded.BatterySaver,
                            title = stringResource(R.string.settings_huawei_title),
                            subtitle = stringResource(R.string.settings_huawei_summary),
                            onClick = onOpenHuaweiSettings,
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = stringResource(R.string.onboarding_open_app_settings),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )
                    }
                    if (!batteryOptimizationDisabled) {
                        SettingsDivider()
                        SettingsTile(
                            icon = Icons.Rounded.BatterySaver,
                            title = stringResource(R.string.settings_battery_action),
                            subtitle = stringResource(R.string.settings_battery_summary),
                            onClick = onOpenBatterySettings,
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = stringResource(R.string.settings_battery_action),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )
                    }
                }
            }
            item {
                SettingsGroup {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        IconBubble(icon = Icons.Rounded.PrivacyTip, selected = true)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(R.string.settings_group_privacy),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = stringResource(R.string.privacy_note),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            item {
                SettingsGroup {
                    SettingsTile(
                        icon = Icons.Rounded.Update,
                        title = stringResource(R.string.about_update_title),
                        subtitle = updateVersionName?.let {
                            stringResource(R.string.about_update_available, it)
                        }.orEmpty(),
                        onClick = onOpenUpdates
                    )
                    SettingsDivider()
                    SettingsTile(
                        icon = Icons.Rounded.Info,
                        title = stringResource(R.string.settings_about_title),
                        subtitle = stringResource(R.string.settings_about_summary),
                        onClick = onOpenAbout
                    )
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }

    if (showActivityNameModeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showActivityNameModeSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.settings_activity_mode),
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                SettingsGroup {
                    ActivityNameMode.entries.forEachIndexed { index, mode ->
                        if (index > 0) SettingsDivider()
                        SettingsTile(
                            icon = Icons.Rounded.GraphicEq,
                            title = stringResource(mode.labelResource()),
                            onClick = {
                                onActivityNameModeChange(mode)
                                showActivityNameModeSheet = false
                            },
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
            }
        }
    }

    if (showDiscordClientSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDiscordClientSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 560.dp),
                contentPadding = PaddingValues(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_discord_client_picker_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.settings_discord_client_picker_summary),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                when {
                    discordClientsLoadFailed -> item {
                        Text(
                            text = stringResource(R.string.settings_discord_clients_error),
                            modifier = Modifier.padding(horizontal = 8.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    discordClients == null -> item {
                        Text(
                            text = stringResource(R.string.settings_discord_clients_loading),
                            modifier = Modifier.padding(horizontal = 8.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    discordClients.isNullOrEmpty() -> item {
                        Text(
                            text = stringResource(R.string.settings_discord_clients_empty),
                            modifier = Modifier.padding(horizontal = 8.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    else -> item {
                        SettingsGroup {
                            discordClients.orEmpty().forEachIndexed { index, client ->
                                if (index > 0) SettingsDivider()
                                SettingsTile(
                                    icon = Icons.Rounded.SportsEsports,
                                    title = client.label,
                                    subtitle = client.packageName,
                                    onClick = {
                                        if (client.packageName == settings.discordClientPackage) {
                                            showDiscordClientSheet = false
                                        } else {
                                            try {
                                                onDiscordClientChange(client.packageName)
                                                showDiscordClientSheet = false
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(
                                                        discordClientChangedMessage
                                                    )
                                                }
                                            } catch (_: IllegalStateException) {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(
                                                        discordClientErrorMessage
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    selected = client.packageName == settings.discordClientPackage,
                                    trailingIcon = {
                                        RadioButton(
                                            selected = client.packageName == settings.discordClientPackage,
                                            onClick = null
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showActivityNameDialog) {
        AlertDialog(
            onDismissRequest = { showActivityNameDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.settings_activity_name),
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.settings_activity_name_support),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = activityNameDraft,
                        onValueChange = { activityNameDraft = it.take(64) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(stringResource(R.string.settings_activity_name_hint)) },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onActivityNameSave(activityNameDraft.trim())
                        showActivityNameDialog = false
                        scope.launch { snackbarHostState.showSnackbar(savedMessage) }
                    },
                    enabled = activityNameDraft.isNotBlank(),
                    shape = rememberPressMorphButtonShape(saveButtonInteractionSource),
                    interactionSource = saveButtonInteractionSource
                ) {
                    Text(stringResource(R.string.settings_save))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showActivityNameDialog = false },
                    shape = rememberPressMorphButtonShape(cancelButtonInteractionSource),
                    interactionSource = cancelButtonInteractionSource
                ) {
                    Text(stringResource(R.string.settings_cancel))
                }
            },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            shape = RoundedCornerShape(32.dp)
        )
    }
}

