package dev.zaveqo.tunepresence.data

import org.junit.Assert.assertEquals
import org.junit.Test

class AppSettingsStoreTest {
    @Test
    fun legacyBrandDefaultMigratesToCurrentAppName() {
        assertEquals(
            "TunePresence",
            AppSettingsStore.resolveActivityName("DPresence", "TunePresence")
        )
    }

    @Test
    fun customActivityNameIsPreserved() {
        assertEquals(
            "My custom activity",
            AppSettingsStore.resolveActivityName("My custom activity", "TunePresence")
        )
    }

    @Test
    fun missingOrBlankActivityNameUsesCurrentAppName() {
        assertEquals(
            "TunePresence",
            AppSettingsStore.resolveActivityName(null, "TunePresence")
        )
        assertEquals(
            "TunePresence",
            AppSettingsStore.resolveActivityName("   ", "TunePresence")
        )
    }
}
