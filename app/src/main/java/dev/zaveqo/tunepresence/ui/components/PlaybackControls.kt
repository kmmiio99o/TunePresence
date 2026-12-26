package dev.zaveqo.tunepresence.ui.components

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.data.CurrentMedia
import dev.zaveqo.tunepresence.data.MediaTransportActions

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PlaybackControls(
    media: CurrentMedia,
    actions: MediaTransportActions?,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val capabilities = actions?.capabilities
    val canToggle = if (media.isPlaying) {
        capabilities?.canPause == true || capabilities?.canPlayPause == true
    } else {
        capabilities?.canPlay == true || capabilities?.canPlayPause == true
    }
    val controlSize = 80.dp
    val transportButtonWidth = 104.dp
    val playbackAnimation = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val playbackInteractionSource = remember { MutableInteractionSource() }
    val restingCornerRadius = if (media.isPlaying) {
        24.dp
    } else {
        controlSize / 2f
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    if (media.isPlaying) actions?.pause() else actions?.play()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(controlSize),
                enabled = canToggle,
                shape = rememberPressMorphButtonShape(
                    interactionSource = playbackInteractionSource,
                    restingCornerRadius = restingCornerRadius
                ),
                interactionSource = playbackInteractionSource,
                contentPadding = PaddingValues(horizontal = 20.dp)
            ) {
                AnimatedContent(
                    targetState = media.isPlaying,
                    transitionSpec = {
                        if (reducedMotion) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            fadeIn(playbackAnimation) togetherWith fadeOut(playbackAnimation)
                        }
                    },
                    label = "playback-action"
                ) { isPlaying ->
                    Text(
                        text = stringResource(
                            if (isPlaying) R.string.control_pause else R.string.control_play
                        ).uppercase(),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }
            FilledTonalIconButton(
                onClick = { actions?.skipToPrevious() },
                modifier = Modifier
                    .width(transportButtonWidth)
                    .height(controlSize),
                enabled = capabilities?.canSkipToPrevious == true,
                shapes = IconButtonDefaults.shapes(
                    shape = CircleShape,
                    pressedShape = MaterialTheme.shapes.medium
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = stringResource(R.string.control_previous),
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalIconButton(
                onClick = { actions?.skipToNext() },
                modifier = Modifier
                    .width(transportButtonWidth)
                    .height(controlSize),
                enabled = capabilities?.canSkipToNext == true,
                shapes = IconButtonDefaults.shapes(
                    shape = CircleShape,
                    pressedShape = MaterialTheme.shapes.medium
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = stringResource(R.string.control_next),
                    modifier = Modifier.size(32.dp)
                )
            }
            PlaybackProgressSlider(
                media = media,
                mediaControls = actions,
                reducedMotion = reducedMotion,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
