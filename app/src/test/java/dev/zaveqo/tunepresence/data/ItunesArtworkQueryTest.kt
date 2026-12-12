package dev.zaveqo.tunepresence.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ItunesArtworkQueryTest {
    @Test
    fun choosesExactSongAndAlbumAmongArtistMatches() {
        val result = ItunesArtworkQuery.bestArtworkUrl(
            results = listOf(
                candidate("Artist", "Other Song", "Other Album", "https://art/other.jpg"),
                candidate("Artist", "Target Song (Remastered)", "Target Album", "https://art/target.jpg")
            ),
            artist = "Artist",
            leadArtist = "Artist",
            album = "Target Album",
            title = "Target Song"
        )

        assertEquals("https://art/target.jpg", result)
    }

    @Test
    fun allowsSameSongAndAlbumWhenArtistUsesAnotherScript() {
        val result = ItunesArtworkQuery.bestArtworkUrl(
            results = listOf(
                candidate("KiiiKiii", "Hey Hi", "WhyKiiiKiii - EP", "https://art/cover.jpg")
            ),
            artist = "키키",
            leadArtist = "키키",
            album = "WhyKiiiKiii - EP",
            title = "Hey Hi"
        )

        assertEquals("https://art/cover.jpg", result)
    }

    @Test
    fun rejectsAnUnrelatedArtistWhenAlbumDoesNotMatch() {
        val result = ItunesArtworkQuery.bestArtworkUrl(
            results = listOf(
                candidate("Someone Else", "Target Song", "Different Album", "https://art/wrong.jpg")
            ),
            artist = "Artist",
            leadArtist = "Artist",
            album = "Target Album",
            title = "Target Song"
        )

        assertNull(result)
    }

    private fun candidate(
        artist: String,
        title: String,
        album: String,
        artworkUrl: String
    ) = ItunesArtworkQuery.ArtworkCandidate(artist, title, album, artworkUrl)
}
