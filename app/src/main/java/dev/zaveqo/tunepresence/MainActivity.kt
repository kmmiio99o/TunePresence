package dev.zaveqo.tunepresence

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.zaveqo.tunepresence.data.AppSettingsStore
import dev.zaveqo.tunepresence.data.MediaPresenceStore
import dev.zaveqo.tunepresence.data.ThemeMode
import dev.zaveqo.tunepresence.integration.discord.DiscordPresencePublisher
import dev.zaveqo.tunepresence.integration.update.AppUpdateNotifications
import dev.zaveqo.tunepresence.integration.update.UpdateNotificationAction
import dev.zaveqo.tunepresence.ui.TunePresenceApp
import dev.zaveqo.tunepresence.ui.theme.TunePresenceTheme

class MainActivity : ComponentActivity() {
    private var updateNotificationAction by mutableStateOf<UpdateNotificationAction?>(null)
    private var showLaunchReveal by mutableStateOf(false)
    private var authorizationPaused = false

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        updateNotificationAction = AppUpdateNotifications.parseAction(this, intent)
        showLaunchReveal = savedInstanceState == null && updateNotificationAction == null
        enableEdgeToEdge()
        AppSettingsStore.initialize(this)
        DiscordPresencePublisher.initialize(this, this)
        DiscordPresencePublisher.publish(MediaPresenceStore.media.value)
        setContent {
            val settings by AppSettingsStore.settings.collectAsState()
            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            TunePresenceTheme(
                darkTheme = darkTheme,
                dynamicColor = settings.dynamicColor
            ) {
                TunePresenceApp(
                    updateNotificationAction = updateNotificationAction,
                    showLaunchReveal = showLaunchReveal,
                    onLaunchRevealFinished = { showLaunchReveal = false },
                    onUpdateNotificationActionHandled = { handled ->
                        if (updateNotificationAction == handled) {
                            updateNotificationAction = null
                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        updateNotificationAction = AppUpdateNotifications.parseAction(this, intent)
        showLaunchReveal = false
    }

    override fun onPause() {
        authorizationPaused = DiscordPresencePublisher.status.value.authorizing
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        if (authorizationPaused) {
            authorizationPaused = false
            window.decorView.postDelayed({
                if (!isFinishing && DiscordPresencePublisher.status.value.authorizing) {
                    DiscordPresencePublisher.onAuthorizationCancelled()
                }
            }, 1_500L)
        }
    }
}
