package dev.zaveqo.tunepresence.ui.screens.settings

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.data.AppSettings
import dev.zaveqo.tunepresence.integration.discord.DiscordPresenceStatus
import dev.zaveqo.tunepresence.ui.components.CollapsingTitleAppBar

enum class SettingsSubpage {
    PRESENCE,
    DISCORD,
    APPEARANCE,
    ACCESS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    discordStatus: DiscordPresenceStatus,
    notificationAccessEnabled: Boolean,
    updateVersionName: String?,
    onOpenSubpage: (SettingsSubpage) -> Unit,
    onOpenAbout: () -> Unit,
    onOpenUpdates: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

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
        }
    ) { contentPadding ->
        SettingsOverviewPage(
            settings = settings,
            discordStatus = discordStatus,
            notificationAccessEnabled = notificationAccessEnabled,
            updateVersionName = updateVersionName,
            onOpenPresence = { onOpenSubpage(SettingsSubpage.PRESENCE) },
            onOpenDiscord = { onOpenSubpage(SettingsSubpage.DISCORD) },
            onOpenAppearance = { onOpenSubpage(SettingsSubpage.APPEARANCE) },
            onOpenAccess = { onOpenSubpage(SettingsSubpage.ACCESS) },
            onOpenUpdates = onOpenUpdates,
            onOpenAbout = onOpenAbout,
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        )
    }
}
