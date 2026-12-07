package dev.zaveqo.tunepresence.ui.components

import android.os.SystemClock
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.withFrameNanos
import dev.zaveqo.tunepresence.data.CurrentMedia
import dev.zaveqo.tunepresence.data.formatPlaybackTimestamp
import dev.zaveqo.tunepresence.data.playbackProgressAt
import dev.zaveqo.tunepresence.ui.rememberSystemReducedMotionEnabled
import kotlinx.coroutines.isActive

@Composable
fun PlaybackProgressIndicator(
    media: CurrentMedia,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberSystemReducedMotionEnabled()
    val time by produceState(
        initialValue = SystemClock.elapsedRealtime(),
        media.positionMs,
        media.durationMs,
        media.positionUpdatedAtRealtimeMs,
        media.isPlaying,
        media.playbackSpeed
    ) {
        value = SystemClock.elapsedRealtime()
        if (
            media.isPlaying &&
            media.playbackSpeed.isFinite() &&
            media.playbackSpeed != 0f &&
            media.hasTrack &&
            media.positionMs != null &&
            media.durationMs != null
        ) {
            while (isActive) {
                withFrameNanos {
                    value = SystemClock.elapsedRealtime()
                }
            }
        }
    }
    val progress = if (media.hasTrack) {
        playbackProgressAt(
            positionMs = media.positionMs,
            durationMs = media.durationMs,
            positionUpdatedAtRealtimeMs = media.positionUpdatedAtRealtimeMs,
            isPlaying = media.isPlaying,
            playbackSpeed = media.playbackSpeed,
            nowRealtimeMs = time
        )
    } else {
        null
    }
    val isAdvancing = progress != null &&
        media.isPlaying &&
        media.playbackSpeed.isFinite() &&
        media.playbackSpeed != 0f

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (progress != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatPlaybackTimestamp(progress.positionMs),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatPlaybackTimestamp(progress.durationMs),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (isAdvancing && !reducedMotion) {
            LinearWavyProgressIndicator(
                progress = { progress.fraction },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                amplitude = { 1f },
                wavelength = 10.dp
            )
        } else {
            LinearProgressIndicator(
                progress = { progress?.fraction ?: 0f },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        }
    }
}
