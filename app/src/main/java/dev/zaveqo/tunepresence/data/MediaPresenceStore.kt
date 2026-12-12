package dev.zaveqo.tunepresence.data

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.PlaybackState
import android.os.SystemClock
import dev.zaveqo.tunepresence.R
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object MediaPresenceStore {
    private val mutableMedia = MutableStateFlow(CurrentMedia())
    private val applicationLabels = ConcurrentHashMap<String, String>()
    val media = mutableMedia.asStateFlow()

    @Synchronized
    fun update(
        context: Context,
        metadata: MediaMetadata?,
        playbackState: PlaybackState?,
        packageName: String
    ) {
        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty()
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            .orEmpty()
            .ifBlank {
                metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST).orEmpty()
            }
        val album = metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM).orEmpty()
        val state = playbackState?.state
        val playing = state == PlaybackState.STATE_PLAYING ||
            state == PlaybackState.STATE_BUFFERING
        val paused = state == PlaybackState.STATE_PAUSED
        val hasTrack = (playing || paused) && (title.isNotBlank() || artist.isNotBlank())
        val durationMs = metadata
            ?.getLong(MediaMetadata.METADATA_KEY_DURATION)
            ?.takeIf { it > 0L }
        val nowMs = System.currentTimeMillis()
        val nowRealtimeMs = SystemClock.elapsedRealtime()
        val reportedPositionMs = playbackState?.position?.takeIf { it >= 0L }
        val lastPositionUpdateTime = playbackState?.lastPositionUpdateTime ?: 0L
        val playbackSpeed = when {
            state == PlaybackState.STATE_PLAYING -> playbackState?.playbackSpeed
                ?.takeIf { it.isFinite() && it != 0f } ?: 1f
            else -> 0f
        }
        val elapsedSinceUpdateMs = if (
            state == PlaybackState.STATE_PLAYING &&
            lastPositionUpdateTime > 0L &&
            playbackSpeed != 0f
        ) {
            ((nowRealtimeMs - lastPositionUpdateTime).coerceAtLeast(0L).toDouble() *
                playbackSpeed.toDouble()).toLong()
        } else {
            0L
        }
        val positionMs = reportedPositionMs?.let { it + elapsedSinceUpdateMs }
            ?.let { position ->
                durationMs?.let { position.coerceIn(0L, it) } ?: position.coerceAtLeast(0L)
            }
        val normalizedPositionMs = positionMs?.coerceAtLeast(0L)
        val positionForPresence = normalizedPositionMs ?: 0L
        val startedAt = if (hasTrack) nowMs / 1_000L - positionForPresence / 1_000L else null
        val endsAt = if (startedAt != null && durationMs != null) {
            startedAt + durationMs / 1_000L
        } else {
            null
        }
        val metadataArtworkUrl = mediaArtworkUrl(
            metadata?.getString(MediaMetadata.METADATA_KEY_ART_URI),
            metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI)
        )
        val previous = mutableMedia.value
        val retainedArtworkUrl = previous.artworkUrl.takeIf {
            previous.hasTrack &&
                previous.title == title &&
                previous.artist == artist &&
                previous.album == album &&
                previous.sourcePackageName == packageName
        }

        mutableMedia.value = CurrentMedia(
            title = title,
            artist = artist,
            album = album,
            sourceApp = applicationLabel(context, packageName),
            sourcePackageName = packageName,
            isPlaying = playing,
            isPaused = paused && hasTrack,
            hasTrack = hasTrack,
            positionMs = normalizedPositionMs,
            durationMs = durationMs,
            positionUpdatedAtRealtimeMs = normalizedPositionMs?.let { nowRealtimeMs },
            playbackSpeed = playbackSpeed,
            startedAtEpochSeconds = startedAt,
            endsAtEpochSeconds = endsAt,
            artwork = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
                ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART),
            artworkUrl = metadataArtworkUrl ?: retainedArtworkUrl
        )
    }

    @Synchronized
    fun applyResolvedArtwork(expected: CurrentMedia, artworkUrl: String): CurrentMedia? {
        val current = mutableMedia.value
        if (
            !matchesTrack(current, expected) ||
            current.artworkUrl != null
        ) {
            return null
        }
        val publicArtworkUrl = mediaArtworkUrl(artworkUrl, null) ?: return null
        return current.copy(artworkUrl = publicArtworkUrl).also {
            mutableMedia.value = it
        }
    }

    @Synchronized
    fun clear() {
        mutableMedia.value = CurrentMedia()
    }

    private fun matchesTrack(current: CurrentMedia, expected: CurrentMedia): Boolean =
        current.hasTrack &&
            current.title == expected.title &&
            current.artist == expected.artist &&
            current.album == expected.album &&
            current.sourcePackageName == expected.sourcePackageName

    private fun applicationLabel(context: Context, packageName: String): String {
        val label = applicationLabels[packageName] ?: try {
            context.packageManager.getApplicationLabel(
                context.packageManager.getApplicationInfo(packageName, 0)
            ).toString().also { applicationLabels.putIfAbsent(packageName, it) }
        } catch (_: PackageManager.NameNotFoundException) {
            context.getString(R.string.music_app_fallback)
                .also { applicationLabels.putIfAbsent(packageName, it) }
        }
        return MediaSourceIdentity.displayLabel(packageName, label)
    }
}
