package dev.zaveqo.tunepresence.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.data.CurrentMedia
import dev.zaveqo.tunepresence.ui.rememberSystemReducedMotionEnabled

@Composable
fun NowPlayingCard(media: CurrentMedia, modifier: Modifier = Modifier) {
    val reducedMotion = rememberSystemReducedMotionEnabled()
    val identity = artworkIdentity(media)
    val artworkShapeToken = remember(identity) { ArtworkShapeToken.entries.random() }
    val metadata = TrackMetadata(
        identity = identity,
        title = media.title,
        artist = media.artist,
        album = media.album,
        sourceApp = media.sourceApp,
        hasTrack = media.hasTrack
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = 360f
                )
            ),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(32.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.now_playing),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                PlaybackBadge(
                    isPlaying = media.isPlaying,
                    hasTrack = media.hasTrack,
                    reducedMotion = reducedMotion
                )
            }

            AlbumArtwork(
                bitmap = media.artwork,
                identity = identity,
                shapeToken = artworkShapeToken,
                reducedMotion = reducedMotion,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            TrackMetadataContent(metadata = metadata, reducedMotion = reducedMotion)
            PlaybackProgressIndicator(media)
        }
    }
}
