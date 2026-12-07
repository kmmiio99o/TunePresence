package dev.zaveqo.tunepresence.data

import java.text.Normalizer
import java.util.Locale

internal object ItunesArtworkQuery {
    fun firstArtist(artist: String): String {
        val first = artist.split(
            Regex(
                """\s*(?:•|·|;|/|,|&|\bfeat\.?|\bft\.?|\bfeaturing\b|\bx\b|\bwith\b)\s*""",
                RegexOption.IGNORE_CASE
            )
        ).firstOrNull()?.trim()
        return first?.takeIf(String::isNotBlank) ?: artist.trim()
    }

    fun songFromVideo(artist: String, title: String): String {
        val cleanTitle = title.trim()
        val dash = Regex("""^(.+?)\s+[-–—]\s+(.+)$""").matchEntire(cleanTitle) ?: return cleanTitle
        val expectedArtist = normalized(artist)
        val titleArtist = normalized(dash.groupValues[1])
        if (
            titleArtist.isNotBlank() &&
            (titleArtist == expectedArtist ||
                (minOf(titleArtist.length, expectedArtist.length) >= 3 &&
                    (titleArtist.contains(expectedArtist) || expectedArtist.contains(titleArtist))))
        ) {
            return dash.groupValues[2].trim()
        }
        return cleanTitle
    }

    fun plainTitle(title: String): String =
        title
            .replace(
                Regex(
                    """\s*[\[(【][^)\]】]*(?:feat|ft\.|with|remaster|version|edit|mix|official|video|audio|lyrics?|visuali[sz]er|\bmv\b|m/v|\bhd\b|\b4k\b)[^)\]】]*[)\]】]""",
                    RegexOption.IGNORE_CASE
                ),
                ""
            )
            .replace(Regex("""\s+[|｜]\s.*$"""), "")
            .trim()

    fun normalized(value: String): String =
        Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace(Regex("""\p{Mn}+"""), "")
            .lowercase(Locale.ROOT)
            .replace(Regex("""[^\p{L}\p{N}]+"""), " ")
            .trim()

    fun matchesArtist(result: String, artist: String, leadArtist: String): Boolean {
        if (result.isBlank()) return false
        return listOf(artist, leadArtist).any { requested ->
            if (requested.isBlank()) return@any false
            if (result == requested || result.replace(" ", "") == requested.replace(" ", "")) {
                return@any true
            }
            val (shorter, longer) = if (requested.length < result.length) {
                requested to result
            } else {
                result to requested
            }
            shorter.length >= 3 && " $longer ".contains(" $shorter ")
        }
    }
}
