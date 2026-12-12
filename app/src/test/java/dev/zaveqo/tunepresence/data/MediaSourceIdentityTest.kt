package dev.zaveqo.tunepresence.data

import org.junit.Assert.assertEquals
import org.junit.Test

class MediaSourceIdentityTest {
    @Test
    fun pixelPlayerOssUsesStableDisplayName() {
        assertEquals(
            "PixelPlayerOSS",
            MediaSourceIdentity.displayLabel(
                packageName = "com.lostf1sh.pixelplayeross",
                applicationLabel = "Pixel Player"
            )
        )
    }

    @Test
    fun otherMediaAppsKeepTheirInstalledLabel() {
        assertEquals(
            "Other Player",
            MediaSourceIdentity.displayLabel(
                packageName = "com.example.player",
                applicationLabel = "Other Player"
            )
        )
    }
}
