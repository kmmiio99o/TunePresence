package dev.zaveqo.tunepresence.data

import java.net.URI

internal fun mediaArtworkUrl(primary: String?, fallback: String?): String? {
    return sequenceOf(primary, fallback)
        .mapNotNull { it?.trim()?.takeIf(String::isNotEmpty) }
        .firstOrNull { candidate ->
            if (candidate.length > 300) {
                false
            } else {
                runCatching { URI(candidate) }.getOrNull()?.let { uri ->
                    uri.scheme.equals("https", ignoreCase = true) &&
                        !uri.host.isNullOrBlank() &&
                        uri.userInfo == null
                } == true
            }
        }
}
