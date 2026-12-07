package dev.zaveqo.tunepresence.data

import android.graphics.Bitmap

data class CurrentMedia(
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val sourceApp: String = "",
    val sourcePackageName: String = "",
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val hasTrack: Boolean = false,
    val positionMs: Long? = null,
    val durationMs: Long? = null,
    val positionUpdatedAtRealtimeMs: Long? = null,
    val playbackSpeed: Float = 0f,
    val startedAtEpochSeconds: Long? = null,
    val endsAtEpochSeconds: Long? = null,
    val artwork: Bitmap? = null,
    val artworkUrl: String? = null
)
