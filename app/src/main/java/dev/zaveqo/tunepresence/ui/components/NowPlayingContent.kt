package dev.zaveqo.tunepresence.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.data.CurrentMedia
import dev.zaveqo.tunepresence.data.MediaTransportActions
import dev.zaveqo.tunepresence.ui.rememberSystemReducedMotionEnabled

@Composable
internal fun NowPlayingContent(
    media: CurrentMedia,
    mediaControls: MediaTransportActions?,
    artworkWidth: Dp,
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
        title = media.title,
        artist = media.artist,
        hasTrack = media.hasTrack
    )

    if (media.hasTrack && wideLayout) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumArtwork(
                bitmap = media.artwork,
                modifier = Modifier
                    .width(artworkWidth)
                    .aspectRatio(1.62f)
            )
            Column(
                modifier = Modifier.weight(1f),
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
                .padding(top = 64.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            AlbumArtwork(
                bitmap = media.artwork,
                modifier = Modifier
                    .width(artworkWidth)
                    .aspectRatio(1.62f)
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
            artworkWidth = artworkWidth,
            notificationAccessEnabled = notificationAccessEnabled,
            onOpenNotificationAccess = onOpenNotificationAccess,
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = if (wideLayout) 20.dp else 8.dp),
            reducedMotion = reducedMotion
        )
    }
}

@Composable
private fun EmptyPlayerContent(
    artworkWidth: Dp,
    notificationAccessEnabled: Boolean,
    onOpenNotificationAccess: () -> Unit,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        AlbumArtwork(
            bitmap = null,
            modifier = Modifier
                .width(artworkWidth)
                .aspectRatio(1.62f)
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(
                    if (notificationAccessEnabled) {
                        R.string.nothing_playing
                    } else {
                        R.string.onboarding_access_title
                    }
                ),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(
                    if (notificationAccessEnabled) {
                        R.string.play_something
                    } else {
                        R.string.onboarding_access_needed
                    }
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        if (!notificationAccessEnabled) {
            Button(
                onClick = onOpenNotificationAccess,
                shapes = ButtonDefaults.shapes()
            ) {
                Text(stringResource(R.string.onboarding_open_access))
            }
        }
    }
}
