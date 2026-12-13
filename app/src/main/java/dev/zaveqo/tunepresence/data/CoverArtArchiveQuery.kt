package dev.zaveqo.tunepresence.data

internal object CoverArtArchiveQuery {
    data class ReleaseGroupCandidate(
        val id: String,
        val title: String,
        val artist: String,
        val score: Int
    )

    data class ArtworkImage(
        val front: Boolean,
        val imageUrl: String,
        val thumbnail500Url: String?,
        val largeThumbnailUrl: String?
    )

    fun bestReleaseGroupId(
        candidates: List<ReleaseGroupCandidate>,
        artist: String,
        leadArtist: String,
        album: String,
        title: String
    ): String? {
        val wantedArtist = ItunesArtworkQuery.normalized(artist)
        val wantedLeadArtist = ItunesArtworkQuery.normalized(leadArtist)
        val wantedAlbum = ItunesArtworkQuery.normalized(album)
        val wantedTitle = ItunesArtworkQuery.normalized(ItunesArtworkQuery.plainTitle(title))

        return candidates.asSequence()
            .filter { UUID_PATTERN.matches(it.id) }
            .filter { candidate ->
                val candidateTitle = ItunesArtworkQuery.normalized(candidate.title)
                val titleMatches = if (wantedAlbum.isNotBlank()) {
                    candidateTitle == wantedAlbum
                } else {
                    candidateTitle == wantedTitle
                }
                titleMatches && ItunesArtworkQuery.matchesArtist(
                    ItunesArtworkQuery.normalized(candidate.artist),
                    wantedArtist,
                    wantedLeadArtist
                )
            }
            .maxByOrNull(ReleaseGroupCandidate::score)
            ?.id
    }

    fun frontArtworkUrl(images: List<ArtworkImage>): String? {
        val front = images.firstOrNull(ArtworkImage::front) ?: return null
        val imageUrl = front.thumbnail500Url?.takeIf(String::isNotBlank)
            ?: front.largeThumbnailUrl?.takeIf(String::isNotBlank)
            ?: front.imageUrl.takeIf(String::isNotBlank)
            ?: return null
        val secureUrl = imageUrl.replaceFirst(
            "http://coverartarchive.org/",
            "https://coverartarchive.org/"
        )
        return mediaArtworkUrl(secureUrl, null)
    }

    private val UUID_PATTERN = Regex(
        """[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}"""
    )
}
