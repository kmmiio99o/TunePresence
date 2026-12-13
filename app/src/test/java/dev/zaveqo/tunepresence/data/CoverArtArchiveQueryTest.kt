package dev.zaveqo.tunepresence.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CoverArtArchiveQueryTest {
    @Test
    fun choosesReleaseGroupMatchingArtistAndAlbum() {
        val result = CoverArtArchiveQuery.bestReleaseGroupId(
            candidates = listOf(
                releaseGroup(
                    id = "48140466-cff6-3222-bd55-63c27e43190d",
                    title = "Dummy",
                    artist = "Someone Else",
                    score = 100
                ),
                releaseGroup(
                    id = "f529b476-6e32-324f-b0aa-1f3e33d313fc",
                    title = "Dummy",
                    artist = "Portishead",
                    score = 90
                )
            ),
            artist = "Portishead",
            leadArtist = "Portishead",
            album = "Dummy",
            title = "Sour Times"
        )

        assertEquals("f529b476-6e32-324f-b0aa-1f3e33d313fc", result)
    }

    @Test
    fun rejectsMismatchedAlbumAndInvalidReleaseGroupId() {
        val result = CoverArtArchiveQuery.bestReleaseGroupId(
            candidates = listOf(
                releaseGroup("not-an-id", "Dummy", "Portishead", 100),
                releaseGroup(
                    "48140466-cff6-3222-bd55-63c27e43190d",
                    "Different Album",
                    "Portishead",
                    100
                )
            ),
            artist = "Portishead",
            leadArtist = "Portishead",
            album = "Dummy",
            title = "Sour Times"
        )

        assertNull(result)
    }

    @Test
    fun selectsFrontCoverAndUpgradesCoverArtArchiveUrlToHttps() {
        assertEquals(
            "https://coverartarchive.org/front-500.jpg",
            CoverArtArchiveQuery.frontArtworkUrl(
                listOf(
                    artworkImage(front = false, imageUrl = "http://coverartarchive.org/back.jpg"),
                    artworkImage(
                        front = true,
                        imageUrl = "http://coverartarchive.org/front.jpg",
                        thumbnail500Url = "http://coverartarchive.org/front-500.jpg"
                    )
                )
            )
        )
    }

    @Test
    fun doesNotUseTheBackImageWhenNoFrontCoverExists() {
        assertNull(
            CoverArtArchiveQuery.frontArtworkUrl(
                listOf(artworkImage(front = false, imageUrl = "http://coverartarchive.org/back.jpg"))
            )
        )
    }

    private fun releaseGroup(
        id: String,
        title: String,
        artist: String,
        score: Int
    ) = CoverArtArchiveQuery.ReleaseGroupCandidate(id, title, artist, score)

    private fun artworkImage(
        front: Boolean,
        imageUrl: String,
        thumbnail500Url: String? = null,
        largeThumbnailUrl: String? = null
    ) = CoverArtArchiveQuery.ArtworkImage(
        front,
        imageUrl,
        thumbnail500Url,
        largeThumbnailUrl
    )
}
