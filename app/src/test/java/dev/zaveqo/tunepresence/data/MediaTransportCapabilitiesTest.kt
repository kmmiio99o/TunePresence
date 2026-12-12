package dev.zaveqo.tunepresence.data

import android.media.session.PlaybackState
import org.junit.Assert.assertEquals
import org.junit.Test

class MediaTransportCapabilitiesTest {
    @Test
    fun exposesOnlyActionsAdvertisedByTheMediaSession() {
        val capabilities = MediaTransportCapabilities.from(
            PlaybackState.ACTION_PLAY or PlaybackState.ACTION_SKIP_TO_NEXT
        )

        assertEquals(true, capabilities.canPlay)
        assertEquals(false, capabilities.canPause)
        assertEquals(false, capabilities.canPlayPause)
        assertEquals(false, capabilities.canSkipToPrevious)
        assertEquals(true, capabilities.canSkipToNext)
        assertEquals(false, capabilities.canSeek)
    }

    @Test
    fun playPauseActionEnablesBothPlaybackDirections() {
        val capabilities = MediaTransportCapabilities.from(PlaybackState.ACTION_PLAY_PAUSE)

        assertEquals(true, capabilities.canPlayPause)
    }

    @Test
    fun exposesSeekWhenTheSessionAdvertisesIt() {
        val capabilities = MediaTransportCapabilities.from(PlaybackState.ACTION_SEEK_TO)

        assertEquals(true, capabilities.canSeek)
    }
}
