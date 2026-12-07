package dev.zaveqo.tunepresence.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaybackProgressTest {
    @Test
    fun advancesFromMediaSessionPositionAndClampsToDuration() {
        val progress = playbackProgressAt(
            positionMs = 5_000L,
            durationMs = 20_000L,
            positionUpdatedAtRealtimeMs = 1_000L,
            isPlaying = true,
            playbackSpeed = 1f,
            nowRealtimeMs = 4_000L
        )

        assertEquals(8_000L, progress?.positionMs)
        assertEquals(0.4f, progress?.fraction ?: 0f)

        val completed = playbackProgressAt(
            positionMs = 19_500L,
            durationMs = 20_000L,
            positionUpdatedAtRealtimeMs = 1_000L,
            isPlaying = true,
            playbackSpeed = 1f,
            nowRealtimeMs = 4_000L
        )
        assertEquals(20_000L, completed?.positionMs)
    }

    @Test
    fun pausedProgressRemainsAtReportedPosition() {
        val progress = playbackProgressAt(
            positionMs = 5_000L,
            durationMs = 20_000L,
            positionUpdatedAtRealtimeMs = 1_000L,
            isPlaying = false,
            playbackSpeed = 1f,
            nowRealtimeMs = 10_000L
        )

        assertEquals(5_000L, progress?.positionMs)
    }

    @Test
    fun missingOrInvalidPositionAndDurationHaveNoProgress() {
        assertNull(
            playbackProgressAt(
                positionMs = null,
                durationMs = 20_000L,
                positionUpdatedAtRealtimeMs = 1_000L,
                isPlaying = true,
                playbackSpeed = 1f,
                nowRealtimeMs = 2_000L
            )
        )
        assertNull(
            playbackProgressAt(
                positionMs = 5_000L,
                durationMs = 0L,
                positionUpdatedAtRealtimeMs = 1_000L,
                isPlaying = false,
                playbackSpeed = 0f,
                nowRealtimeMs = 2_000L
            )
        )
    }

    @Test
    fun formatsTimestampsWithHoursWhenNeeded() {
        assertEquals("3:07", formatPlaybackTimestamp(187_000L))
        assertEquals("1:03:07", formatPlaybackTimestamp(3_787_000L))
    }
}
