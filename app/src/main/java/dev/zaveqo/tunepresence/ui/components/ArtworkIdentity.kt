package dev.zaveqo.tunepresence.ui.components

import dev.zaveqo.tunepresence.data.CurrentMedia

data class ArtworkIdentity(
    val sourcePackageName: String,
    val title: String,
    val artist: String,
    val album: String
)

internal enum class MaterialArtworkShape {
    FLOWER,
    COOKIE,
    SUNBURST,
    CLOVER,
    SOFT_BURST
}

internal fun artworkShapeFor(
    identity: ArtworkIdentity?,
    previousShape: MaterialArtworkShape? = null
): MaterialArtworkShape {
    if (identity == null) return MaterialArtworkShape.COOKIE
    val shapes = MaterialArtworkShape.entries
    val selected = shapes[Math.floorMod(identity.hashCode(), shapes.size)]
    return if (selected == previousShape) {
        shapes[(selected.ordinal + 1) % shapes.size]
    } else {
        selected
    }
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
