package dev.zaveqo.tunepresence.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.data.CurrentMedia
import dev.zaveqo.tunepresence.data.MediaTransportActions
import dev.zaveqo.tunepresence.ui.rememberSystemReducedMotionEnabled

@Composable
internal fun NowPlayingContent(
    media: CurrentMedia,
    mediaControls: MediaTransportActions?,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberSystemReducedMotionEnabled()
    val identity = artworkIdentity(media)
    val metadata = TrackMetadata(identity, media.title, media.artist, media.album, media.hasTrack)

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val veryCompact = maxHeight < 440.dp || maxWidth < 320.dp
        val compact = veryCompact || maxHeight < 560.dp || maxWidth < 380.dp
        val contentSpacing = when {
            veryCompact -> 4.dp
            compact -> 8.dp
            else -> 16.dp
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(contentSpacing)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                AlbumArtwork(
                    bitmap = media.artwork,
                    identity = identity,
                    reducedMotion = reducedMotion,
                    modifier = Modifier.size(
                        minOf(
                            maxWidth,
                            maxHeight,
                            dimensionResource(R.dimen.now_playing_artwork_size)
                        )
                    )
                )
            }
            TrackMetadataContent(
                metadata = metadata,
                reducedMotion = reducedMotion,
                compact = compact,
                veryCompact = veryCompact
            )
            if (media.hasTrack) {
                PlaybackProgressSlider(
                    media = media,
                    mediaControls = mediaControls,
                    veryCompact = veryCompact
                )
                PlaybackControls(
                    media = media,
                    actions = mediaControls,
                    reducedMotion = reducedMotion,
                    compact = veryCompact
                )
            }
        }
    }
}
