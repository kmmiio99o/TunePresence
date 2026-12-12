package dev.zaveqo.tunepresence.ui.components

import android.os.SystemClock
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.data.CurrentMedia
import dev.zaveqo.tunepresence.data.MediaTransportActions
import dev.zaveqo.tunepresence.data.formatPlaybackTimestamp
import dev.zaveqo.tunepresence.data.playbackProgressAt
import kotlinx.coroutines.isActive
import kotlin.math.roundToLong

@Composable
internal fun PlaybackProgressSlider(
    media: CurrentMedia,
    mediaControls: MediaTransportActions?,
    modifier: Modifier = Modifier,
    veryCompact: Boolean = false
) {
    val sliderContentDescription = stringResource(R.string.playback_seek)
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
    var isSeeking by remember(
        media.title,
        media.artist,
        media.album,
        media.durationMs
    ) {
        mutableStateOf(false)
    }
    var seekFraction by remember(
        media.title,
        media.artist,
        media.album,
        media.durationMs
    ) {
        mutableFloatStateOf(0f)
    }
    val canSeek = progress != null && mediaControls?.capabilities?.canSeek == true
    val sliderState = rememberSliderState(value = progress?.fraction ?: 0f)
    val interactionSource = remember { MutableInteractionSource() }
    val sliderColors = SliderDefaults.colors()
    LaunchedEffect(progress?.fraction, isSeeking) {
        if (!isSeeking) {
            sliderState.value = progress?.fraction ?: 0f
        }
    }
    val displayedPositionMs = if (isSeeking && progress != null) {
        (progress.durationMs * seekFraction).roundToLong()
    } else {
        progress?.positionMs
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (progress != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatPlaybackTimestamp(displayedPositionMs ?: progress.positionMs),
                    style = (if (veryCompact) {
                        MaterialTheme.typography.labelSmall
                    } else {
                        MaterialTheme.typography.labelMedium
                    }).copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = formatPlaybackTimestamp(progress.durationMs),
                    style = (if (veryCompact) {
                        MaterialTheme.typography.labelSmall
                    } else {
                        MaterialTheme.typography.labelMedium
                    }).copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (progress != null) {
                Slider(
                    state = sliderState,
                    onValueChange = { value ->
                        sliderState.value = value
                        seekFraction = value
                        isSeeking = true
                    },
                    onValueChangeFinished = {
                        if (canSeek) {
                            mediaControls?.seekTo(
                                (progress.durationMs * seekFraction).roundToLong()
                            )
                        }
                        isSeeking = false
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics {
                            contentDescription = sliderContentDescription
                        },
                    interactionSource = interactionSource,
                    enabled = canSeek,
                    colors = sliderColors
                )
            }
        }
    }
}
