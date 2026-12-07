package dev.zaveqo.tunepresence

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.zaveqo.tunepresence.data.AppSettingsStore
import dev.zaveqo.tunepresence.data.MediaPresenceStore
import dev.zaveqo.tunepresence.integration.discord.DiscordPresencePublisher
import dev.zaveqo.tunepresence.ui.TunePresenceApp
import dev.zaveqo.tunepresence.ui.theme.TunePresenceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AppSettingsStore.initialize(this)
        DiscordPresencePublisher.initialize(this, this)
        DiscordPresencePublisher.publish(MediaPresenceStore.media.value)
        setContent {
            TunePresenceTheme {
                TunePresenceApp()
            }
        }
    }
}
