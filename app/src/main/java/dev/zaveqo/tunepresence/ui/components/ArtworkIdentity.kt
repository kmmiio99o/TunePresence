package dev.zaveqo.tunepresence.ui.components

import dev.zaveqo.tunepresence.data.CurrentMedia

data class ArtworkIdentity(
    val sourcePackageName: String,
    val title: String,
    val artist: String,
    val album: String
)

internal enum class ArtworkShapeToken {
    EXTRA_SMALL,
    SMALL,
    MEDIUM,
    LARGE,
    EXTRA_LARGE
}

internal fun artworkIdentity(media: CurrentMedia): ArtworkIdentity? =
    if (media.hasTrack) {
        ArtworkIdentity(
            sourcePackageName = media.sourcePackageName,
            title = media.title,
            artist = media.artist,
            album = media.album
        )
    } else {
        null
    }
