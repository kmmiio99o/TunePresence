package dev.zaveqo.tunepresence.ui.components

import dev.zaveqo.tunepresence.data.CurrentMedia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArtworkIdentityTest {
    @Test
    fun identityIsStableForTheSameTrackAndChangesWithTrackMetadata() {
        val media = CurrentMedia(
            hasTrack = true,
            sourcePackageName = "player",
            title = "Song",
            artist = "Artist",
            album = "Album"
        )

        assertEquals(artworkIdentity(media), artworkIdentity(media.copy(positionMs = 10_000L)))
        assertNotEquals(
            artworkIdentity(media),
            artworkIdentity(media.copy(title = "Another song"))
        )
        assertNull(artworkIdentity(CurrentMedia()))
    }

    @Test
    fun artworkShapeIsStableForATrackAndVariesAcrossTracks() {
        val first = ArtworkIdentity("player", "Song", "Artist", "Album")
        val second = first.copy(title = "Another song")
        val firstShape = artworkShapeFor(first)
        val shapesAcrossTracks = (1..20)
            .map { artworkShapeFor(first.copy(title = "Track $it")) }
            .toSet()

        assertEquals(firstShape, artworkShapeFor(first.copy()))
        assertNotEquals(firstShape, artworkShapeFor(second, firstShape))
        assertNotEquals(first, second)
        assertTrue(shapesAcrossTracks.size >= 4)
        assertEquals(MaterialArtworkShape.COOKIE, artworkShapeFor(null))
    }
}
