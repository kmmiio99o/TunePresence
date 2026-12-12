package dev.zaveqo.tunepresence.service

import android.content.ComponentName
import android.media.session.PlaybackState
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import dev.zaveqo.tunepresence.data.AppSettingsStore
import dev.zaveqo.tunepresence.data.MediaPresenceStore
import dev.zaveqo.tunepresence.data.MediaTransportStore
import dev.zaveqo.tunepresence.integration.discord.DiscordPresencePublisher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

class MusicNotificationListener : NotificationListenerService() {
    private lateinit var sessionManager: MediaSessionManager
    private val controllers = mutableMapOf<MediaController, MediaController.Callback>()
    private val playbackStates = mutableMapOf<MediaController, Int?>()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var settingsObserver: Job? = null

    override fun onListenerConnected() {
        super.onListenerConnected()
        AppSettingsStore.initialize(this)
        DiscordPresencePublisher.initialize(this)
        sessionManager = getSystemService(MediaSessionManager::class.java)
        settingsObserver?.cancel()
        settingsObserver = serviceScope.launch {
            AppSettingsStore.settings.drop(1).collect {
                refreshSessions()
            }
        }
        refreshSessions()
    }

    override fun onListenerDisconnected() {
        settingsObserver?.cancel()
        settingsObserver = null
        unregisterControllers()
        MediaPresenceStore.clear()
        MediaTransportStore.clear()
        DiscordPresencePublisher.clear()
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        serviceScope.cancel()
        MediaTransportStore.clear()
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        refreshSessions()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        refreshSessions()
    }

    private fun refreshSessions() {
        if (!::sessionManager.isInitialized) return

        try {
            val activeControllers = sessionManager.getActiveSessions(
                ComponentName(this, MusicNotificationListener::class.java)
            )
            val activeSet = activeControllers.toSet()

            controllers.keys.filterNot(activeSet::contains).forEach { controller ->
                controllers.remove(controller)?.let(controller::unregisterCallback)
                playbackStates.remove(controller)
            }

            activeControllers.forEach { controller ->
                if (controller !in controllers) {
                    playbackStates[controller] = controller.playbackState?.state
                    val callback = object : MediaController.Callback() {
                        override fun onPlaybackStateChanged(state: PlaybackState?) {
                            val nextState = state?.state
                            if (
                                !playbackStates.containsKey(controller) ||
                                playbackStates[controller] != nextState
                            ) {
                                playbackStates[controller] = nextState
                                Log.i(TAG, "Media playback state changed: ${nextState ?: "unknown"}")
                            }
                            refreshSessions()
                        }

                        override fun onMetadataChanged(metadata: android.media.MediaMetadata?) {
                            refreshSessions()
                        }
                    }
                    controllers[controller] = callback
                    controller.registerCallback(callback)
                }
            }

            val eligibleControllers = activeControllers.filterNot {
                it.packageName in AppSettingsStore.settings.value.excludedPackages
            }
            val current = eligibleControllers.firstOrNull { controller ->
                controller.playbackState?.state == PlaybackState.STATE_PLAYING ||
                    controller.playbackState?.state == PlaybackState.STATE_BUFFERING
            } ?: eligibleControllers.firstOrNull { controller ->
                controller.playbackState?.state == PlaybackState.STATE_PAUSED
            }

            if (current == null) {
                MediaPresenceStore.clear()
                MediaTransportStore.clear()
                DiscordPresencePublisher.clear()
            } else {
                publish(current)
            }
        } catch (exception: SecurityException) {
            Log.w(TAG, "Media sessions are unavailable until notification access is granted", exception)
        }
    }

    private fun publish(controller: MediaController) {
        MediaTransportStore.update(controller)
        MediaPresenceStore.update(
            context = this,
            metadata = controller.metadata,
            playbackState = controller.playbackState,
            packageName = controller.packageName
        )
        DiscordPresencePublisher.publish(MediaPresenceStore.media.value)
    }

    private fun unregisterControllers() {
        controllers.forEach { (controller, callback) ->
            controller.unregisterCallback(callback)
        }
        controllers.clear()
        playbackStates.clear()
    }

    companion object {
        private const val TAG = "MusicNotificationListener"
    }
}
