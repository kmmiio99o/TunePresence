package dev.zaveqo.tunepresence.integration.github

internal data class GitHubCommit(
    val sha: String,
    val message: String,
    val authorName: String,
    val authorLogin: String?,
    val avatarUrl: String?,
    val authoredAt: String,
    val htmlUrl: String
) {
    val shortSha: String
        get() = sha.take(7)

    val subject: String
        get() = message.lineSequence().firstOrNull().orEmpty()

    val description: String
        get() = message.lineSequence().drop(1).joinToString("\n").trim()

    val displayAuthor: String
        get() = when {
            authorName.isBlank() -> authorLogin?.let { "@$it" }.orEmpty()
            authorLogin.isNullOrBlank() -> authorName
            authorName.equals(authorLogin, ignoreCase = true) -> "@$authorLogin"
            else -> "$authorName · @$authorLogin"
        }
}

internal data class GitHubCommitFile(
    val path: String,
    val status: String,
    val additions: Int,
    val deletions: Int,
    val patch: String?,
    val patchTruncated: Boolean
)

internal data class GitHubCommitDetails(
    val commit: GitHubCommit,
    val files: List<GitHubCommitFile>,
    val omittedFileCount: Int,
    val additions: Int,
    val deletions: Int
)

internal data class GitHubCommitPage(
    val commits: List<GitHubCommit>,
    val hasMore: Boolean
)

internal enum class GitHubHistoryFailure {
    NETWORK,
    RATE_LIMITED,
    NOT_FOUND,
    SERVER,
    INVALID_RESPONSE
}

internal class GitHubHistoryException(
    val failure: GitHubHistoryFailure,
    cause: Throwable? = null
) : Exception(cause)
