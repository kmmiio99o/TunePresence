package dev.zaveqo.tunepresence.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.data.CurrentMedia
import dev.zaveqo.tunepresence.data.MediaTransportActions
import dev.zaveqo.tunepresence.ui.rememberSystemReducedMotionEnabled

@Composable
internal fun NowPlayingContent(
    media: CurrentMedia,
    mediaControls: MediaTransportActions?,
    wideLayout: Boolean,
    notificationAccessEnabled: Boolean,
    onOpenNotificationAccess: () -> Unit,
    sectionSpacing: Dp,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberSystemReducedMotionEnabled()
    val identity = artworkIdentity(media)
    val metadata = TrackMetadata(
        identity = identity,
        title = media.title
    )

    if (media.hasTrack && wideLayout) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(sectionSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumArtwork(
                bitmap = media.artwork,
                identity = identity,
                modifier = Modifier.weight(1f, fill = false)
            )
            Column(
                modifier = Modifier.weight(1.2f),
                verticalArrangement = Arrangement.spacedBy(sectionSpacing)
            ) {
                TrackMetadataContent(
                    metadata = metadata,
                    reducedMotion = reducedMotion
                )
                PlaybackControls(
                    media = media,
                    actions = mediaControls,
                    reducedMotion = reducedMotion,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    } else if (media.hasTrack) {
        Column(
            modifier = modifier
                .fillMaxHeight()
                .padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            AlbumArtwork(
                bitmap = media.artwork,
                identity = identity,
                modifier = Modifier.weight(1f, fill = false)
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TrackMetadataContent(
                    metadata = metadata,
                    reducedMotion = reducedMotion
                )
                PlaybackControls(
                    media = media,
                    actions = mediaControls,
                    reducedMotion = reducedMotion,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    } else {
        EmptyPlayerContent(
            notificationAccessEnabled = notificationAccessEnabled,
            onOpenNotificationAccess = onOpenNotificationAccess,
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = if (wideLayout) 20.dp else 8.dp)
        )
    }
}
