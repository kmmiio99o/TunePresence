package dev.zaveqo.tunepresence.integration.github

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CommitDiffParserTest {
    @Test
    fun parsesHunksAndAssignsOldAndNewLineNumbers() {
        val lines = parseCommitPatch(
            "diff --git a/file.txt b/file.txt\n" +
                "--- a/file.txt\n" +
                "+++ b/file.txt\n" +
                "@@ -1,2 +1,2 @@\n" +
                " unchanged\n" +
                "-before\n" +
                "+after"
        )

        assertEquals(
            listOf(CommitDiffLineKind.METADATA, CommitDiffLineKind.CONTEXT,
                CommitDiffLineKind.DELETION, CommitDiffLineKind.ADDITION),
            lines.map(CommitDiffLine::kind)
        )
        assertEquals(1, lines[1].oldLineNumber)
        assertEquals(1, lines[1].newLineNumber)
        assertEquals("unchanged", lines[1].text)
        assertEquals(2, lines[2].oldLineNumber)
        assertEquals(null, lines[2].newLineNumber)
        assertEquals("before", lines[2].text)
        assertEquals(null, lines[3].oldLineNumber)
        assertEquals(2, lines[3].newLineNumber)
        assertEquals("after", lines[3].text)
    }

    @Test
    fun resetsLineNumbersForEachHunkAndOmitsNoNewlineMarkers() {
        val lines = parseCommitPatch(
            "@@ -2 +4 @@\n-old\n+new\n\\ No newline at end of file\n" +
                "@@ -20,0 +22 @@\n+later"
        )

        assertEquals(5, lines.size)
        assertEquals(2, lines[1].oldLineNumber)
        assertEquals(4, lines[2].newLineNumber)
        assertEquals(22, lines.last().newLineNumber)
    }

    @Test
    fun acceptsGitSha1AndSha256ButRejectsMalformedShas() {
        assertTrue(isValidCommitSha("a".repeat(40)))
        assertTrue(isValidCommitSha("b".repeat(64)))
        assertFalse(isValidCommitSha("A".repeat(40)))
        assertFalse(isValidCommitSha("g".repeat(40)))
        assertFalse(isValidCommitSha("a".repeat(41)))
    }
}
