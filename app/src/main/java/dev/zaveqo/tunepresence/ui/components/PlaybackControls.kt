package dev.zaveqo.tunepresence.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.data.CurrentMedia
import dev.zaveqo.tunepresence.data.MediaTransportActions
import kotlinx.coroutines.launch

@Composable
internal fun PlaybackControls(
    media: CurrentMedia,
    actions: MediaTransportActions?,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean,
    compact: Boolean = false
) {
    val capabilities = actions?.capabilities
    val scope = rememberCoroutineScope()
    val previousIconOffset = remember { Animatable(0f) }
    val nextIconOffset = remember { Animatable(0f) }
    val canToggle = if (media.isPlaying) {
        capabilities?.canPause == true || capabilities?.canPlayPause == true
    } else {
        capabilities?.canPlay == true || capabilities?.canPlayPause == true
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(
            if (compact) 16.dp else 24.dp,
            Alignment.CenterHorizontally
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilledTonalIconButton(
            onClick = {
                if (!reducedMotion) {
                    scope.launch {
                        previousIconOffset.snapTo(0f)
                        previousIconOffset.animateTo(
                            targetValue = -6f,
                            animationSpec = tween(90, easing = FastOutSlowInEasing)
                        )
                        previousIconOffset.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = 700f
                            )
                        )
                    }
                }
                actions?.skipToPrevious()
            },
            shapes = IconButtonDefaults.shapes(),
            modifier = Modifier.size(if (compact) 52.dp else 64.dp),
            enabled = capabilities?.canSkipToPrevious == true,
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = stringResource(R.string.control_previous),
                modifier = Modifier
                    .size(IconButtonDefaults.largeIconSize)
                    .graphicsLayer {
                        translationX = previousIconOffset.value.dp.toPx()
                    }
            )
        }
        FilledIconToggleButton(
            checked = media.isPlaying,
            onCheckedChange = { shouldPlay ->
                if (shouldPlay) {
                    actions?.play()
                } else {
                    actions?.pause()
                }
            },
            shapes = IconButtonDefaults.toggleableShapes(),
            modifier = Modifier.size(
                if (compact) {
                    DpSize(64.dp, 64.dp)
                } else {
                    IconButtonDefaults.extraLargeContainerSize()
                }
            ),
            enabled = canToggle,
        ) {
            AnimatedContent(
                targetState = media.isPlaying,
                transitionSpec = {
                    if (reducedMotion) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        (
                            fadeIn(tween(130, easing = FastOutSlowInEasing)) +
                                scaleIn(
                                    initialScale = 0.65f,
                                    animationSpec = tween(180, easing = FastOutSlowInEasing)
                                )
                            ) togetherWith
                            (
                                fadeOut(tween(90)) +
                                    scaleOut(
                                        targetScale = 0.65f,
                                        animationSpec = tween(90)
                                    )
                                )
                    }
                },
                label = "playback-toggle-icon"
            ) { isPlaying ->
                Icon(
                    imageVector = if (isPlaying) {
                        Icons.Rounded.Pause
                    } else {
                        Icons.Rounded.PlayArrow
                    },
                    contentDescription = stringResource(
                        if (isPlaying) R.string.control_pause else R.string.control_play
                    ),
                    modifier = Modifier.size(
                        if (compact) 32.dp else IconButtonDefaults.extraLargeIconSize
                    )
                )
            }
        }
        FilledTonalIconButton(
            onClick = {
                if (!reducedMotion) {
                    scope.launch {
                        nextIconOffset.snapTo(0f)
                        nextIconOffset.animateTo(
                            targetValue = 6f,
                            animationSpec = tween(90, easing = FastOutSlowInEasing)
                        )
                        nextIconOffset.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = 700f
                            )
                        )
                    }
                }
                actions?.skipToNext()
            },
            shapes = IconButtonDefaults.shapes(),
            modifier = Modifier.size(if (compact) 52.dp else 64.dp),
            enabled = capabilities?.canSkipToNext == true,
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = stringResource(R.string.control_next),
                modifier = Modifier
                    .size(IconButtonDefaults.largeIconSize)
                    .graphicsLayer {
                        translationX = nextIconOffset.value.dp.toPx()
                    }
            )
        }
    }
}
