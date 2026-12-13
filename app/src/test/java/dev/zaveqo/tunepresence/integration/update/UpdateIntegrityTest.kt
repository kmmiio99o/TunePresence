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

        assertEquals(
            checksum,
            parseApkSha256File("$checksum  app-release.apk\n", "app-release.apk")
        )
        assertEquals(
            checksum,
            parseApkSha256File(
                "$checksum  app-release-arm64-v8a.apk\n",
                "app-release-arm64-v8a.apk"
            )
        )
        assertEquals(
            null,
            parseApkSha256File("$checksum  other.apk", "app-release.apk")
        )
    }

    @Test
    fun selectsPreferredAbiAndFallsBackToUniversalWhenUnavailable() {
        val universalHash = "a".repeat(64)
        val arm64Hash = "b".repeat(64)
        val assets = mapOf(
            "app-release.apk" to "https://release/universal.apk",
            "app-release.apk.sha256.txt" to "https://release/universal.sha256",
            "app-release-arm64-v8a.apk" to "https://release/arm64.apk",
            "app-release-arm64-v8a.apk.sha256.txt" to "https://release/arm64.sha256"
        )

        val abiSelection = selectReleaseApkAsset(
            preferredAbis = listOf("x86", "arm64-v8a"),
            assetsByName = assets,
            apkSha256ByAbi = mapOf("arm64-v8a" to arm64Hash),
            universalSha256 = universalHash
        )
        assertEquals("app-release-arm64-v8a.apk", abiSelection?.apkName)
        assertEquals(arm64Hash, abiSelection?.sha256)

        val universalSelection = selectReleaseApkAsset(
            preferredAbis = listOf("x86"),
            assetsByName = assets,
            apkSha256ByAbi = emptyMap(),
            universalSha256 = universalHash
        )
        assertEquals("app-release.apk", universalSelection?.apkName)
        assertEquals(universalHash, universalSelection?.sha256)
    }
}
