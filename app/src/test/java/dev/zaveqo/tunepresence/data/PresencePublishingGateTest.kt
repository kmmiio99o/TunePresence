package dev.zaveqo.tunepresence.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PresencePublishingGateTest {
    @Test
    fun globalSwitchBlocksPresenceWithoutChangingAuthorizationSettings() {
        val media = CurrentMedia(
            hasTrack = true,
            isPlaying = true,
            sourcePackageName = "player"
        )

        assertTrue(shouldPublishPresence(media, AppSettings(presenceEnabled = true)))
        assertFalse(shouldPublishPresence(media, AppSettings(presenceEnabled = false)))
    }

    @Test
    fun existingExcludedAndPausedRulesStillApply() {
        val media = CurrentMedia(
            hasTrack = true,
            isPaused = true,
            sourcePackageName = "player"
        )

        assertFalse(
            shouldPublishPresence(
                media,
                AppSettings(showPausedActivity = false)
            )
        )
        assertFalse(
            shouldPublishPresence(
                media.copy(isPaused = false, isPlaying = true),
                AppSettings(excludedPackages = setOf("player"))
            )
        )
    }

    @Test
    fun stoppedTrackIsNotPublishedEvenWhenMetadataRemains() {
        val stoppedMedia = CurrentMedia(
            hasTrack = true,
            sourcePackageName = "player"
        )

        assertFalse(shouldPublishPresence(stoppedMedia, AppSettings()))
        assertFalse(
            shouldPublishPresence(
                stoppedMedia.copy(isPaused = true),
                AppSettings(showPausedActivity = false)
            )
        )
    }
}
