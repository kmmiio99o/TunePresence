package dev.zaveqo.tunepresence.integration.github

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.URI
import java.net.URISyntaxException
import java.nio.charset.StandardCharsets
import javax.net.ssl.HttpsURLConnection
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

internal class GitHubCommitRepository {
    fun getCommits(page: Int): GitHubCommitPage {
        require(page > 0) { "Commit history page must be positive." }
        return try {
            val response = JSONArray(
                readJson(
                    "$REPOSITORY_API_URL/commits?sha=main&per_page=$PAGE_SIZE&page=$page"
                ).toString(StandardCharsets.UTF_8)
            )
            val commits = (0 until response.length()).map { index ->
                parseCommit(response.getJSONObject(index))
            }
            GitHubCommitPage(commits, commits.size == PAGE_SIZE)
        } catch (exception: JSONException) {
            throw GitHubHistoryException(GitHubHistoryFailure.INVALID_RESPONSE, exception)
        }
    }

    fun getCommitDetails(sha: String): GitHubCommitDetails {
        if (!isValidCommitSha(sha)) {
            throw GitHubHistoryException(GitHubHistoryFailure.INVALID_RESPONSE)
        }
        return try {
            val response = JSONObject(
                readJson("$REPOSITORY_API_URL/commits/$sha")
                    .toString(StandardCharsets.UTF_8)
            )
            val commit = parseCommit(response)
            if (commit.sha != sha) {
                throw GitHubHistoryException(GitHubHistoryFailure.INVALID_RESPONSE)
            }

            val filesJson = response.optJSONArray("files") ?: JSONArray()
            val filesToShow = minOf(filesJson.length(), MAX_FILES)
            val files = (0 until filesToShow).map { index ->
                val file = filesJson.getJSONObject(index)
                val rawPatch = file.optString("patch").takeUnless(String::isBlank)
                val patchLines = rawPatch?.lineSequence()?.take(MAX_PATCH_LINES + 1)?.toList()
                val truncated = rawPatch != null &&
                    (rawPatch.length > MAX_PATCH_CHARS || (patchLines?.size ?: 0) > MAX_PATCH_LINES)
                val patch = if (truncated) {
                    patchLines?.take(MAX_PATCH_LINES)?.joinToString("\n")?.take(MAX_PATCH_CHARS)
                } else {
                    rawPatch
                }
                val path = file.optString("filename").cleanOrNull()
                    ?: throw GitHubHistoryException(GitHubHistoryFailure.INVALID_RESPONSE)
                GitHubCommitFile(
                    path = path,
                    status = file.optString("status").cleanOrNull() ?: "modified",
                    additions = file.optInt("additions"),
                    deletions = file.optInt("deletions"),
                    patch = patch,
                    patchTruncated = truncated
                )
            }
            val stats = response.optJSONObject("stats")
            GitHubCommitDetails(
                commit = commit,
                files = files,
                omittedFileCount = filesJson.length() - files.size,
                additions = stats?.optInt("additions") ?: files.sumOf { it.additions },
                deletions = stats?.optInt("deletions") ?: files.sumOf { it.deletions }
            )
        } catch (exception: JSONException) {
            throw GitHubHistoryException(GitHubHistoryFailure.INVALID_RESPONSE, exception)
        }
    }

    private fun readJson(url: String): ByteArray {
        val connection = try {
            URI(url).toURL().openConnection() as? HttpsURLConnection
        } catch (exception: URISyntaxException) {
            throw GitHubHistoryException(GitHubHistoryFailure.INVALID_RESPONSE, exception)
        } catch (exception: IOException) {
            throw GitHubHistoryException(GitHubHistoryFailure.INVALID_RESPONSE, exception)
        } ?: throw GitHubHistoryException(GitHubHistoryFailure.INVALID_RESPONSE)

        return try {
            connection.connectTimeout = NETWORK_TIMEOUT_MS
            connection.readTimeout = NETWORK_TIMEOUT_MS
            connection.instanceFollowRedirects = false
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("User-Agent", USER_AGENT)
            connection.setRequestProperty("X-GitHub-Api-Version", GITHUB_API_VERSION)

            when (connection.responseCode) {
                200 -> Unit
                403, 429 -> throw GitHubHistoryException(GitHubHistoryFailure.RATE_LIMITED)
                404 -> throw GitHubHistoryException(GitHubHistoryFailure.NOT_FOUND)
                else -> throw GitHubHistoryException(GitHubHistoryFailure.SERVER)
            }
            if (connection.contentLengthLong > MAX_RESPONSE_BYTES) {
                throw GitHubHistoryException(GitHubHistoryFailure.INVALID_RESPONSE)
            }
            connection.inputStream.use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var total = 0
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    total += read
                    if (total > MAX_RESPONSE_BYTES) {
                        throw GitHubHistoryException(GitHubHistoryFailure.INVALID_RESPONSE)
                    }
                    output.write(buffer, 0, read)
                }
                output.toByteArray()
            }
        } catch (exception: GitHubHistoryException) {
            throw exception
        } catch (exception: IOException) {
            throw GitHubHistoryException(GitHubHistoryFailure.NETWORK, exception)
        } finally {
            connection.disconnect()
        }
    }

    private fun parseCommit(json: JSONObject): GitHubCommit {
        val sha = json.optString("sha")
        val commit = json.optJSONObject("commit")
            ?: throw GitHubHistoryException(GitHubHistoryFailure.INVALID_RESPONSE)
        val message = commit.optString("message").cleanOrNull().orEmpty()
        val commitAuthor = commit.optJSONObject("author")
        val commitCommitter = commit.optJSONObject("committer")
        val githubAuthor = json.optJSONObject("author")
        val rawAvatarUrl = githubAuthor?.optString("avatar_url").orEmpty()
        val avatarUrl = rawAvatarUrl.takeIf(::isValidAvatarUrl)
        val htmlUrl = json.optString("html_url")

        if (
            !isValidCommitSha(sha) ||
            message.isBlank() ||
            !isValidCommitPageUrl(htmlUrl, sha)
        ) {
            throw GitHubHistoryException(GitHubHistoryFailure.INVALID_RESPONSE)
        }

        val authorName = commitAuthor?.optString("name")?.cleanOrNull()
            .orEmpty()
            .ifBlank { githubAuthor?.optString("login")?.cleanOrNull().orEmpty() }
        val date = commitAuthor?.optString("date")?.cleanOrNull()
            .orEmpty()
            .ifBlank { commitCommitter?.optString("date")?.cleanOrNull().orEmpty() }

        return GitHubCommit(
            sha = sha,
            message = message,
            authorName = authorName,
            authorLogin = githubAuthor?.optString("login")?.cleanOrNull(),
            avatarUrl = avatarUrl,
            authoredAt = date,
            htmlUrl = htmlUrl
        )
    }

    private fun isValidCommitPageUrl(value: String, sha: String): Boolean = try {
        val uri = URI(value)
        uri.scheme == "https" &&
            uri.host == GITHUB_HOST &&
            uri.path == "$GITHUB_REPOSITORY_PATH/commit/$sha"
    } catch (_: URISyntaxException) {
        false
    }

    private fun isValidAvatarUrl(value: String): Boolean = try {
        val uri = URI(value)
        uri.scheme == "https" &&
            uri.host == AVATAR_HOST &&
            uri.userInfo == null
    } catch (_: URISyntaxException) {
        false
    }

    private fun String.cleanOrNull(): String? = takeIf { it.isNotBlank() && it != "null" }

    private companion object {
        const val GITHUB_API_VERSION = "2022-11-28"
        const val GITHUB_HOST = "github.com"
        const val AVATAR_HOST = "avatars.githubusercontent.com"
        const val GITHUB_REPOSITORY_PATH = "/kmmiio99o/TunePresence"
        const val REPOSITORY_API_URL = "https://api.github.com/repos/kmmiio99o/TunePresence"
        const val USER_AGENT = "TunePresence-Android"
        const val NETWORK_TIMEOUT_MS = 15_000
        const val MAX_RESPONSE_BYTES = 2 * 1024 * 1024
        const val MAX_PATCH_CHARS = 24_000
        const val MAX_PATCH_LINES = 200
        const val MAX_FILES = 50
        const val PAGE_SIZE = 20
    }
}

internal fun isValidCommitSha(value: String): Boolean =
    (value.length == 40 || value.length == 64) &&
        value.all { it in '0'..'9' || it in 'a'..'f' }
