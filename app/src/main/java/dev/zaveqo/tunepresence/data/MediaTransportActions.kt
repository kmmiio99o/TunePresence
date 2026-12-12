package dev.zaveqo.tunepresence.data

import android.media.session.MediaController
import android.media.session.PlaybackState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal data class MediaTransportCapabilities(
    val canPlay: Boolean,
    val canPause: Boolean,
    val canPlayPause: Boolean,
    val canSkipToPrevious: Boolean,
    val canSkipToNext: Boolean,
    val canSeek: Boolean
) {
    companion object {
        fun from(actions: Long) = MediaTransportCapabilities(
            canPlay = (actions and PlaybackState.ACTION_PLAY) != 0L,
            canPause = (actions and PlaybackState.ACTION_PAUSE) != 0L,
            canPlayPause = (actions and PlaybackState.ACTION_PLAY_PAUSE) != 0L,
            canSkipToPrevious = (actions and PlaybackState.ACTION_SKIP_TO_PREVIOUS) != 0L,
            canSkipToNext = (actions and PlaybackState.ACTION_SKIP_TO_NEXT) != 0L,
            canSeek = (actions and PlaybackState.ACTION_SEEK_TO) != 0L
        )
    }
}

internal data class MediaTransportActions(
    private val controller: MediaController,
    val capabilities: MediaTransportCapabilities
) {
    fun play() {
        if (capabilities.canPlay || capabilities.canPlayPause) {
            controller.transportControls.play()
        }
    }

    fun pause() {
        if (capabilities.canPause || capabilities.canPlayPause) {
            controller.transportControls.pause()
        }
    }

    fun skipToPrevious() {
        if (capabilities.canSkipToPrevious) {
            controller.transportControls.skipToPrevious()
        }
    }

    fun skipToNext() {
        if (capabilities.canSkipToNext) {
            controller.transportControls.skipToNext()
        }
    }

    fun seekTo(positionMs: Long) {
        if (capabilities.canSeek) {
            controller.transportControls.seekTo(positionMs.coerceAtLeast(0L))
        }
    }

    companion object {
        fun from(controller: MediaController): MediaTransportActions {
            val actions = controller.playbackState?.actions ?: 0L
            return MediaTransportActions(
                controller = controller,
                capabilities = MediaTransportCapabilities.from(actions)
            )
        }
    }
}

internal object MediaTransportStore {
    private val mutableActions = MutableStateFlow<MediaTransportActions?>(null)
    internal val actions = mutableActions.asStateFlow()

    internal fun update(controller: MediaController) {
        mutableActions.value = MediaTransportActions.from(controller)
    }

    internal fun clear() {
        mutableActions.value = null
    }
}
