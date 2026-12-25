package dev.zaveqo.tunepresence.ui.components

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.abs

@Composable
internal fun PlaybackWaveProgressTrack(
    progress: Float,
    isWaving: Boolean,
    isSeeking: Boolean,
    reducedMotion: Boolean,
    trackKey: String,
    modifier: Modifier = Modifier
) {
    val wavelength = WavyProgressIndicatorDefaults.LinearDeterminateWavelength
    val waveSpeed = wavelength / 2f
    val periodNanos = (wavelength / waveSpeed * 1_000_000_000f).roundToLong()
    val stroke = WavyProgressIndicatorDefaults.linearIndicatorStroke
    val trackStroke = WavyProgressIndicatorDefaults.linearTrackStroke
    val amplitude = remember(trackKey) { Animatable(0f) }
    val renderedProgress = remember(trackKey) {
        Animatable(progress.coerceIn(0f, 1f))
    }
    val phase = remember(trackKey) { mutableFloatStateOf(0f) }
    var lastProgressUpdateNanos by remember(trackKey) {
        mutableLongStateOf(SystemClock.elapsedRealtimeNanos())
    }
    val path = remember { Path() }
    val color = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.outlineVariant

    LaunchedEffect(amplitude, isWaving, reducedMotion) {
        if (reducedMotion) {
            amplitude.snapTo(0f)
        } else {
            amplitude.animateTo(
                targetValue = if (isWaving) 1f else 0f,
                animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec
            )
        }
    }

    LaunchedEffect(renderedProgress, progress, isSeeking, reducedMotion) {
        val target = progress.coerceIn(0f, 1f)
        if (isSeeking || reducedMotion) {
            renderedProgress.snapTo(target)
            lastProgressUpdateNanos = SystemClock.elapsedRealtimeNanos()
            return@LaunchedEffect
        }

        val nowNanos = SystemClock.elapsedRealtimeNanos()
        val intervalMillis =
            ((nowNanos - lastProgressUpdateNanos) / 1_000_000L).coerceIn(1L, 250L)
        lastProgressUpdateNanos = nowNanos
        if (abs(renderedProgress.value - target) > 0.1f) {
            renderedProgress.snapTo(target)
        } else {
            renderedProgress.animateTo(
                targetValue = target,
                animationSpec = tween(
                    durationMillis = (intervalMillis * 9L / 10L).toInt().coerceAtLeast(1),
                    easing = LinearEasing
                )
            )
        }
    }

    LaunchedEffect(isWaving, reducedMotion, periodNanos, phase) {
        if (!isWaving || reducedMotion) return@LaunchedEffect

        val motionScale = currentCoroutineContext()[MotionDurationScale]
        var previousFrameNanos = 0L
        while (isActive) {
            val scaleFactor = motionScale?.scaleFactor ?: 1f
            if (scaleFactor <= 0f) {
                snapshotFlow { motionScale?.scaleFactor ?: 1f }.first { it > 0f }
                previousFrameNanos = 0L
                continue
            }

            withInfiniteAnimationFrameNanos { frameNanos ->
                if (previousFrameNanos > 0L) {
                    val elapsedNanos =
                        (frameNanos - previousFrameNanos).coerceIn(0L, 100_000_000L)
                    phase.floatValue =
                        (phase.floatValue + elapsedNanos / scaleFactor / periodNanos) % 1f
                }
                previousFrameNanos = frameNanos
            }
        }
    }

    Canvas(
        modifier = modifier
            .height(WavyProgressIndicatorDefaults.LinearContainerHeight)
    ) {
        val centerY = size.height / 2f
        val capRadius = stroke.width / 2f
        val startX = capRadius
        val endX = size.width - capRadius
        if (endX <= startX) return@Canvas

        val barEnd = renderedProgress.value * size.width
        val barHead = barEnd.coerceIn(startX, endX)
        val gapSize = WavyProgressIndicatorDefaults.LinearIndicatorTrackGapSize.toPx()
        val trackStart = if (barHead > startX) {
            (barHead + gapSize + stroke.width).coerceAtMost(endX)
        } else {
            startX
        }
        if (trackStart < endX) {
            drawLine(
                color = trackColor,
                start = Offset(trackStart, centerY),
                end = Offset(endX, centerY),
                strokeWidth = trackStroke.width,
                cap = trackStroke.cap
            )
        }
        if (barHead <= startX) return@Canvas

        val amplitudePx = max(0f, (size.height - stroke.width) / 2f) * amplitude.value
        path.rewind()
        if (amplitudePx <= 0.01f) {
            path.moveTo(startX, centerY)
            path.lineTo(barHead, centerY)
        } else {
            appendWavePath(
                path = path,
                startX = startX,
                endX = barHead,
                centerY = centerY,
                amplitude = amplitudePx,
                wavelength = wavelength.toPx(),
                phase = phase.floatValue
            )
        }
        drawPath(path = path, color = color, style = stroke)
    }
}

private fun appendWavePath(
    path: Path,
    startX: Float,
    endX: Float,
    centerY: Float,
    amplitude: Float,
    wavelength: Float,
    phase: Float
) {
    val angularFrequency = (2.0 * PI / wavelength).toFloat()
    val phaseOffset = phase * wavelength
    val quarterWavelength = wavelength / 4f
    var x = startX
    var angle = (x + phaseOffset) * angularFrequency

    fun yAt(value: Float): Float = centerY + amplitude * sin(value)
    fun slopeAt(value: Float): Float = amplitude * angularFrequency * cos(value)

    path.moveTo(x, yAt(angle))
    while (x < endX) {
        val nextX = min(endX, x + quarterWavelength)
        val distance = nextX - x
        val nextAngle = angle + distance * angularFrequency
        val y = yAt(angle)
        val nextY = yAt(nextAngle)
        path.cubicTo(
            x + distance / 3f,
            y + slopeAt(angle) * distance / 3f,
            nextX - distance / 3f,
            nextY - slopeAt(nextAngle) * distance / 3f,
            nextX,
            nextY
        )
        x = nextX
        angle = nextAngle
    }
}
