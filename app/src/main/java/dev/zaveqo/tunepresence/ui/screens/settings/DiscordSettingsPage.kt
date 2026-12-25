package dev.zaveqo.tunepresence.ui.screens.settings

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.data.AppSettings
import dev.zaveqo.tunepresence.data.InstalledDiscordClient
import dev.zaveqo.tunepresence.data.InstalledDiscordClients
import dev.zaveqo.tunepresence.integration.discord.DiscordAccountProfile
import dev.zaveqo.tunepresence.integration.discord.DiscordAccountProfileRepository
import dev.zaveqo.tunepresence.integration.discord.DiscordAuthTokenStore
import dev.zaveqo.tunepresence.integration.discord.DiscordPresenceStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.security.GeneralSecurityException

@Composable
internal fun DiscordSettingsScreen(
    settings: AppSettings,
    discordStatus: DiscordPresenceStatus,
    onBack: () -> Unit,
    onDiscordClientChange: (String) -> Unit,
    onAuthorizeDiscord: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val discordAuthorizedMessage = stringResource(R.string.settings_discord_authorized)
    val discordClientChangedMessage = stringResource(R.string.settings_discord_client_changed)
    val discordClientErrorMessage = stringResource(R.string.settings_discord_client_error)
    var wasDiscordAuthorized by remember { mutableStateOf(discordStatus.authorized) }

    LaunchedEffect(discordStatus.authorized) {
        if (discordStatus.authorized && !wasDiscordAuthorized) {
            snackbarHostState.showSnackbar(discordAuthorizedMessage)
        }
        wasDiscordAuthorized = discordStatus.authorized
    }

    SettingsSubpageScaffold(
        title = stringResource(R.string.settings_discord_page_title),
        onBack = onBack,
        modifier = modifier,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    ) { contentPadding ->
        DiscordSettingsPage(
            settings = settings,
            discordStatus = discordStatus,
            onDiscordClientChange = { packageName ->
                try {
                    onDiscordClientChange(packageName)
                    scope.launch {
                        snackbarHostState.showSnackbar(discordClientChangedMessage)
                    }
                } catch (_: IllegalStateException) {
                    scope.launch {
                        snackbarHostState.showSnackbar(discordClientErrorMessage)
                    }
                }
            },
            onAuthorizeDiscord = onAuthorizeDiscord,
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        )
    }
}

@Composable
internal fun DiscordSettingsPage(
    settings: AppSettings,
    discordStatus: DiscordPresenceStatus,
    onDiscordClientChange: (String) -> Unit,
    onAuthorizeDiscord: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var discordClients by remember { mutableStateOf<List<InstalledDiscordClient>?>(null) }
    var discordClientsLoadFailed by remember { mutableStateOf(false) }
    var discordProfile by remember { mutableStateOf<DiscordAccountProfile?>(null) }
    var discordProfileLoading by remember { mutableStateOf(false) }
    var discordProfileLoadFailed by remember { mutableStateOf(false) }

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

    val selectedClient = discordClients
        ?.firstOrNull { it.packageName == settings.discordClientPackage }
        ?.label
        ?: settings.discordClientPackage
    val discordClientRows: List<@Composable () -> Unit> =
        discordClients.orEmpty().map { client ->
            {
                SettingsTile(
                    icon = Icons.Rounded.SportsEsports,
                    title = client.label,
                    subtitle = client.packageName,
                    onClick = { onDiscordClientChange(client.packageName) },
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
                    text = stringResource(R.string.settings_discord_page_summary),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (discordStatus.authorized) {
                item {
                    SettingsGroup(
                        listOf({
                            DiscordAccountRow(
                                profile = discordProfile,
                                loading = discordProfileLoading,
                                loadFailed = discordProfileLoadFailed,
                                onReauthorize = onAuthorizeDiscord
                            )
                        })
                    )
                }
            }
            if (!discordStatus.authorized) {
                item {
                    SettingsGroup(
                        listOf({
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
                                trailingIcon = {
                                    if (discordStatus.authorizing) {
                                        CircularProgressIndicator(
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
                        })
                    )
                }
            }
            item {
                SettingsSectionHeader(
                    stringResource(R.string.settings_discord_client)
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(
                            R.string.settings_discord_client_picker_summary
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(
                            R.string.settings_discord_selected_client,
                            selectedClient
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item {
                when {
                    discordClientsLoadFailed -> SettingsMessage(
                        text = stringResource(R.string.settings_discord_clients_error),
                        isError = true
                    )
                    discordClients == null -> SettingsMessage(
                        text = stringResource(R.string.settings_discord_clients_loading),
                        isError = false
                    )
                    discordClients.isNullOrEmpty() -> SettingsMessage(
                        text = stringResource(R.string.settings_discord_clients_empty),
                        isError = false
                    )
                    else -> SettingsGroup(discordClientRows)
                }
            }
        }
    }
}

@Composable
private fun SettingsMessage(
    text: String,
    isError: Boolean
) {
    Text(
        text = text,
        modifier = Modifier.padding(horizontal = 4.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = if (isError) MaterialTheme.colorScheme.error
        else MaterialTheme.colorScheme.onSurfaceVariant
    )
}
