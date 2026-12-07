package dev.zaveqo.tunepresence.data

import java.util.Locale
import kotlin.math.roundToLong

data class PlaybackProgress(
    val positionMs: Long,
    val durationMs: Long
) {
    val fraction: Float
        get() = positionMs.toFloat() / durationMs
}

fun playbackProgressAt(
    positionMs: Long?,
    durationMs: Long?,
    positionUpdatedAtRealtimeMs: Long?,
    isPlaying: Boolean,
    playbackSpeed: Float,
    nowRealtimeMs: Long
): PlaybackProgress? {
    val position = positionMs ?: return null
    val duration = durationMs?.takeIf { it > 0L } ?: return null
    if (position < 0L) return null

    val elapsedMs = if (isPlaying && positionUpdatedAtRealtimeMs != null) {
        (nowRealtimeMs - positionUpdatedAtRealtimeMs).coerceAtLeast(0L)
    } else {
        0L
    }
    val estimatedPositionMs = if (isPlaying && playbackSpeed.isFinite()) {
        position.toDouble() + elapsedMs.toDouble() * playbackSpeed.toDouble()
    } else {
        position.toDouble()
    }

    return PlaybackProgress(
        positionMs = estimatedPositionMs.coerceIn(0.0, duration.toDouble()).roundToLong(),
        durationMs = duration
    )
}

fun formatPlaybackTimestamp(positionMs: Long): String {
    val totalSeconds = (positionMs.coerceAtLeast(0L) / 1_000L)
    val seconds = totalSeconds % 60
    val minutes = totalSeconds / 60
    return if (minutes < 60) {
        String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
    } else {
        String.format(
            Locale.getDefault(),
            "%d:%02d:%02d",
            minutes / 60,
            minutes % 60,
            seconds
        )
    }
}
