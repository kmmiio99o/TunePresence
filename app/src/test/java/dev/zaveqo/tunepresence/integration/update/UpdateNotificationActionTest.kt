package dev.zaveqo.tunepresence.integration.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateNotificationActionTest {
    private val release = AppUpdateRelease(
        versionCode = 12000001L,
        versionName = "0.1.3",
        apkSha256 = "a".repeat(64),
        apkUrl = "https://github.com/kmmiio99o/TunePresence/releases/download/v0.1.3/app-release.apk",
        releaseUrl = "https://github.com/kmmiio99o/TunePresence/releases/tag/v0.1.3"
    )

    @Test
    fun versionedNotificationActionOnlyAppliesToItsRelease() {
        assertTrue(
            UpdateNotificationAction(UpdateNotificationActionType.DOWNLOAD, 12000001L)
                .matches(release)
        )
        assertFalse(
            UpdateNotificationAction(UpdateNotificationActionType.INSTALL, 12000000L)
                .matches(release)
        )
    }

    @Test
    fun openActionWithoutVersionCanOpenCurrentRelease() {
        assertTrue(
            UpdateNotificationAction(UpdateNotificationActionType.OPEN, null)
                .matches(release)
        )
    }
}
