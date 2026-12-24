package dev.zaveqo.tunepresence.ui.components

import android.os.SystemClock
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.data.CurrentMedia
import dev.zaveqo.tunepresence.data.MediaTransportActions
import dev.zaveqo.tunepresence.data.formatPlaybackTimestamp
import dev.zaveqo.tunepresence.data.playbackProgressAt
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlaybackProgressSlider(
    media: CurrentMedia,
    mediaControls: MediaTransportActions?,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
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
                delay(250L)
                value = SystemClock.elapsedRealtime()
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
    val canSeek = progress != null && mediaControls?.capabilities?.canSeek == true
    val sliderState = rememberSliderState(value = progress?.fraction ?: 0f)
    LaunchedEffect(progress?.fraction, isSeeking) {
        if (!isSeeking) {
            sliderState.value = progress?.fraction ?: 0f
        }
    }
    val displayedPositionMs = if (isSeeking && progress != null) {
        (progress.durationMs * sliderState.value).roundToLong()
    } else {
        progress?.positionMs
    }
    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val playedColor = MaterialTheme.colorScheme.primary
    val sliderColors = SliderDefaults.colors()
    val sliderInteractionSource = remember { MutableInteractionSource() }
    val shouldAnimateWave = media.isPlaying &&
        media.playbackSpeed.isFinite() &&
        media.playbackSpeed != 0f
    val wavelength = WavyProgressIndicatorDefaults.LinearDeterminateWavelength
    val waveAnimationSpec = if (reducedMotion) {
        snap<Float>()
    } else {
        spring<Float>(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        )
    }
    val waveSpeedAnimationSpec = if (reducedMotion) {
        snap<Dp>()
    } else {
        spring<Dp>(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        )
    }
    val waveAmplitude by animateFloatAsState(
        targetValue = if (shouldAnimateWave && !reducedMotion) 1f else 0f,
        animationSpec = waveAnimationSpec,
        label = "playback-wave-amplitude"
    )
    val waveSpeed by animateDpAsState(
        targetValue = if (shouldAnimateWave && !reducedMotion) wavelength else 0.dp,
        animationSpec = waveSpeedAnimationSpec,
        label = "playback-wave-speed"
    )

    fun commitSeek() {
        val currentProgress = progress
        if (currentProgress != null && canSeek && isSeeking) {
            val durationMs = currentProgress.durationMs
            mediaControls.seekTo((durationMs * sliderState.value).roundToLong())
        }
        isSeeking = false
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        if (progress != null) {
            Slider(
                state = sliderState,
                onValueChange = { value ->
                    if (canSeek) {
                        sliderState.value = value
                        isSeeking = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .semantics {
                        contentDescription = sliderContentDescription
                    },
                enabled = canSeek,
                colors = sliderColors,
                interactionSource = sliderInteractionSource,
                onValueChangeFinished = ::commitSeek,
                thumb = {
                    SliderDefaults.Thumb(
                        interactionSource = sliderInteractionSource,
                        colors = sliderColors,
                        enabled = canSeek,
                        thumbSize = DpSize(width = 4.dp, height = 32.dp)
                    )
                },
                track = { state ->
                    LinearWavyProgressIndicator(
                        progress = { state.coercedValueAsFraction },
                        modifier = Modifier.fillMaxWidth(),
                        color = playedColor,
                        trackColor = trackColor,
                        amplitude = { waveAmplitude },
                        wavelength = wavelength,
                        waveSpeed = waveSpeed
                    )
                }
            )
        } else {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            )
        }

        if (progress != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatPlaybackTimestamp(displayedPositionMs ?: progress.positionMs),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = formatPlaybackTimestamp(progress.durationMs),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
