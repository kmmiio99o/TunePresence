package dev.zaveqo.tunepresence.integration.github

internal enum class CommitDiffLineKind {
    ADDITION,
    DELETION,
    METADATA,
    CONTEXT
}

internal data class CommitDiffLine(
    val text: String,
    val kind: CommitDiffLineKind,
    val oldLineNumber: Int? = null,
    val newLineNumber: Int? = null
)

internal fun parseCommitPatch(patch: String): List<CommitDiffLine> {
    val parsed = mutableListOf<CommitDiffLine>()
    var inHunk = false
    var oldLineNumber: Int? = null
    var newLineNumber: Int? = null

    patch.lineSequence().forEach { line ->
        when {
            line.startsWith("diff ") -> {
                inHunk = false
                oldLineNumber = null
                newLineNumber = null
            }
            line.startsWith("@@") -> {
                val hunk = HUNK_HEADER.find(line)
                oldLineNumber = hunk?.groupValues?.get(1)?.toIntOrNull()
                newLineNumber = hunk?.groupValues?.get(2)?.toIntOrNull()
                inHunk = hunk != null
                parsed += CommitDiffLine(line, CommitDiffLineKind.METADATA)
            }
            !inHunk && isFileMetadata(line) -> Unit
            inHunk && line.startsWith("+") -> {
                parsed += CommitDiffLine(
                    text = line.drop(1),
                    kind = CommitDiffLineKind.ADDITION,
                    newLineNumber = newLineNumber
                )
                newLineNumber = newLineNumber?.plus(1)
            }
            inHunk && line.startsWith("-") -> {
                parsed += CommitDiffLine(
                    text = line.drop(1),
                    kind = CommitDiffLineKind.DELETION,
                    oldLineNumber = oldLineNumber
                )
                oldLineNumber = oldLineNumber?.plus(1)
            }
            inHunk && (line.startsWith(" ") || line.isEmpty()) -> {
                parsed += CommitDiffLine(
                    text = line.drop(1).takeIf { line.isNotEmpty() }.orEmpty(),
                    kind = CommitDiffLineKind.CONTEXT,
                    oldLineNumber = oldLineNumber,
                    newLineNumber = newLineNumber
                )
                oldLineNumber = oldLineNumber?.plus(1)
                newLineNumber = newLineNumber?.plus(1)
            }
            inHunk && line.startsWith("\\") -> Unit
            inHunk -> parsed += CommitDiffLine(line, CommitDiffLineKind.METADATA)
        }
    }

    return parsed
}

private fun isFileMetadata(line: String): Boolean =
    line.startsWith("index ") ||
        line.startsWith("--- ") ||
        line.startsWith("+++ ") ||
        line.startsWith("old mode ") ||
        line.startsWith("new mode ") ||
        line.startsWith("new file mode ") ||
        line.startsWith("deleted file mode ") ||
        line.startsWith("rename from ") ||
        line.startsWith("rename to ") ||
        line.startsWith("similarity index ")

private val HUNK_HEADER = Regex("""^@@\s+-(\d+)(?:,\d+)?\s+\+(\d+)(?:,\d+)?\s+@@.*$""")
