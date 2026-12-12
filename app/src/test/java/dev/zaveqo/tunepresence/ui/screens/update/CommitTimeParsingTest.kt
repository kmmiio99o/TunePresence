package dev.zaveqo.tunepresence.ui.screens.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CommitTimeParsingTest {
    @Test
    fun parsesUtcAndOffsetTimestampsWithOptionalFractionalSeconds() {
        assertEquals(0L, "1970-01-01T00:00:00Z".parseCommitTime())
        assertEquals(1_123L, "1970-01-01T01:00:01.123+01:00".parseCommitTime())
    }

    @Test
    fun rejectsInvalidTimestamps() {
        assertNull("not-a-date".parseCommitTime())
        assertNull("2025-13-40T25:61:00Z".parseCommitTime())
    }
}
