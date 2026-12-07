package dev.zaveqo.tunepresence.integration.update

import java.io.ByteArrayInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateIntegrityTest {
    @Test
    fun sha256MatchesKnownValue() {
        val actual = ByteArrayInputStream("abc".toByteArray()).use(::sha256Hex)

        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            actual
        )
        assertTrue(
            matchesSha256(
                actual,
                "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
            )
        )
        assertFalse(matchesSha256(actual, "0".repeat(64)))
        assertFalse(matchesSha256(actual, "not-a-sha256"))
    }

    @Test
    fun parsesOnlyExpectedApkChecksumAssetContents() {
        val checksum = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"

        assertEquals(checksum, parseApkSha256File("$checksum  app-release.apk\n"))
        assertEquals(null, parseApkSha256File("$checksum  other.apk"))
    }
}
