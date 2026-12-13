package dev.zaveqo.tunepresence

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.zaveqo.tunepresence.data.AppSettingsStore
import dev.zaveqo.tunepresence.data.MediaPresenceStore
import dev.zaveqo.tunepresence.integration.discord.DiscordPresencePublisher
import dev.zaveqo.tunepresence.integration.update.AppUpdateNotifications
import dev.zaveqo.tunepresence.integration.update.UpdateNotificationAction
import dev.zaveqo.tunepresence.ui.TunePresenceApp
import dev.zaveqo.tunepresence.ui.theme.TunePresenceTheme

class MainActivity : ComponentActivity() {
    private var updateNotificationAction by mutableStateOf<UpdateNotificationAction?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        updateNotificationAction = AppUpdateNotifications.parseAction(this, intent)
        enableEdgeToEdge()
        AppSettingsStore.initialize(this)
        DiscordPresencePublisher.initialize(this, this)
        DiscordPresencePublisher.publish(MediaPresenceStore.media.value)
        setContent {
            TunePresenceTheme {
                TunePresenceApp(
                    updateNotificationAction = updateNotificationAction,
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
    }
}
