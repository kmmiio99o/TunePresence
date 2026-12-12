package dev.zaveqo.tunepresence.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MediaArtworkUrlTest {
    @Test
    fun usesHttpsArtworkAndFallsBackToAlbumArtwork() {
        assertEquals(
            "https://cdn.example/track.jpg",
            mediaArtworkUrl("https://cdn.example/track.jpg", "https://cdn.example/album.jpg")
        )
        assertEquals(
            "https://cdn.example/album.jpg",
            mediaArtworkUrl("content://media/track-art", "https://cdn.example/album.jpg")
        )
    }

    @Test
    fun rejectsNonPublicOrInvalidArtworkUrls() {
        assertNull(mediaArtworkUrl("content://media/track-art", null))
        assertNull(mediaArtworkUrl("http://cdn.example/track.jpg", null))
        assertNull(mediaArtworkUrl("https://user:pass@cdn.example/track.jpg", null))
        assertNull(mediaArtworkUrl("https://cdn.example/${"a".repeat(300)}", null))
    }

    @Test
    fun upgradesDirectItunesThumbnailUrl() {
        assertEquals(
            "https://is1-ssl.mzstatic.com/image/thumb/Music/600x600bb.jpg",
            itunesArtworkUrl("https://is1-ssl.mzstatic.com/image/thumb/Music/100x100bb.jpg")
        )
        assertEquals(
            "https://cdn.example/cover.jpg",
            itunesArtworkUrl("https://cdn.example/cover.jpg")
        )
        assertNull(itunesArtworkUrl("content://media/track-art"))
    }
}
