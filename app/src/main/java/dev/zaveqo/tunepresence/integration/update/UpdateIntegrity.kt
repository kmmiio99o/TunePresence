package dev.zaveqo.tunepresence.integration.update

import java.io.InputStream
import java.nio.charset.StandardCharsets
import java.security.MessageDigest

private val SHA256_PATTERN = Regex("[0-9a-fA-F]{64}")
private val APK_CHECKSUM_FILE_PATTERN = Regex("^([0-9a-fA-F]{64})\\s+app-release\\.apk$")

internal fun isValidSha256(value: String): Boolean = SHA256_PATTERN.matches(value)

internal fun matchesSha256(actual: String, expected: String): Boolean =
    isValidSha256(expected) &&
        MessageDigest.isEqual(
            actual.lowercase().toByteArray(StandardCharsets.US_ASCII),
            expected.lowercase().toByteArray(StandardCharsets.US_ASCII)
        )

internal fun parseApkSha256File(contents: String): String? =
    APK_CHECKSUM_FILE_PATTERN.matchEntire(contents.trim())
        ?.groupValues
        ?.get(1)
        ?.lowercase()

internal fun sha256Hex(input: InputStream): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    while (true) {
        val read = input.read(buffer)
        if (read < 0) break
        digest.update(buffer, 0, read)
    }
    val digestBytes = digest.digest()
    val hex = "0123456789abcdef"
    return buildString(digestBytes.size * 2) {
        digestBytes.forEach { byte ->
            val value = byte.toInt() and 0xff
            append(hex[value ushr 4])
            append(hex[value and 0x0f])
        }
    }
}
