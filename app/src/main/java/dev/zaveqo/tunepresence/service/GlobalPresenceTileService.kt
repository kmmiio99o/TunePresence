package dev.zaveqo.tunepresence.service

import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.data.AppSettingsStore
import dev.zaveqo.tunepresence.integration.discord.DiscordPresencePublisher

class GlobalPresenceTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        AppSettingsStore.initialize(this)
        updateTileState()
    }

    override fun onClick() {
        super.onClick()
        AppSettingsStore.initialize(this)
        DiscordPresencePublisher.initialize(this)
        DiscordPresencePublisher.setPresenceEnabled(
            !AppSettingsStore.settings.value.presenceEnabled
        )
        updateTileState()
    }

    private fun updateTileState() {
        val enabled = AppSettingsStore.settings.value.presenceEnabled
        qsTile.state = if (enabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        qsTile.label = getString(R.string.tile_presence)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            qsTile.contentDescription = getString(
                if (enabled) R.string.tile_presence_on else R.string.tile_presence_off
            )
        }
        qsTile.updateTile()
    }

    companion object {
        fun requestRefresh(context: Context) {
            TileService.requestListeningState(
                context.applicationContext,
                ComponentName(context, GlobalPresenceTileService::class.java)
            )
        }
    }
}
