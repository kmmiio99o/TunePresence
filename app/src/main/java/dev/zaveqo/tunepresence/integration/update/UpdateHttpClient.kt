package dev.zaveqo.tunepresence.integration.update

import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URISyntaxException
import java.net.URL
import javax.net.ssl.HttpsURLConnection

internal object UpdateConfig {
    const val API_RELEASES_URL =
        "https://api.github.com/repos/kmmiio99o/TunePresence/releases?per_page=10"
    const val UPDATE_METADATA_NAME = "update.json"
    const val RELEASE_APK_NAME = "app-release.apk"
    const val RELEASE_CHECKSUM_NAME = "app-release.apk.sha256.txt"
    private const val ABI_APK_PREFIX = "app-release-"
    val RELEASE_ABIS = listOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86")
    const val UPDATE_CACHE_DIRECTORY = "updates"
    const val MAX_API_RESPONSE_BYTES = 2 * 1024 * 1024
    const val MAX_METADATA_BYTES = 16 * 1024
    const val MAX_CHECKSUM_BYTES = 256
    const val MAX_APK_BYTES = 200L * 1024 * 1024

    fun apkNameForAbi(abi: String): String? =
        abi.takeIf(RELEASE_ABIS::contains)?.let { "$ABI_APK_PREFIX$it.apk" }

    fun checksumNameForApk(apkName: String): String = "$apkName.sha256.txt"
}

internal object UpdateHttpClient {
    private const val GITHUB_HOST = "github.com"
    private const val GITHUB_RELEASE_PATH = "/kmmiio99o/TunePresence/releases/download/"
    private const val GITHUB_RELEASES_PAGE_PATH = "/kmmiio99o/TunePresence/releases/"
    private const val GITHUB_API_VERSION = "2022-11-28"
    private const val USER_AGENT = "TunePresence-Android"
    private const val NETWORK_TIMEOUT_MS = 15_000

    fun readHttps(url: String, maxBytes: Int): ByteArray {
        val connection = openHttpsConnection(url)
        return try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw AppUpdateException(UpdateFailure.NETWORK)
            }
            if (connection.contentLengthLong > maxBytes) {
                throw AppUpdateException(UpdateFailure.INVALID_RELEASE)
            }
            connection.inputStream.use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var totalBytes = 0
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    totalBytes += read
                    if (totalBytes > maxBytes) {
                        throw AppUpdateException(UpdateFailure.INVALID_RELEASE)
                    }
                    output.write(buffer, 0, read)
                }
                output.toByteArray()
            }
        } finally {
            connection.disconnect()
        }
    }

    fun openHttpsConnection(url: String): HttpsURLConnection {
        val uri = try {
            URI(url)
        } catch (exception: URISyntaxException) {
            throw AppUpdateException(UpdateFailure.INVALID_RELEASE, exception)
        }
        if (uri.scheme != "https") {
            throw AppUpdateException(UpdateFailure.INVALID_RELEASE)
        }
        val connection = URL(url).openConnection() as? HttpsURLConnection
            ?: throw AppUpdateException(UpdateFailure.INVALID_RELEASE)
        return connection.apply {
            connectTimeout = NETWORK_TIMEOUT_MS
            readTimeout = NETWORK_TIMEOUT_MS
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", GITHUB_API_VERSION)
        }
    }

    fun isTunePresenceAssetUrl(value: String): Boolean =
        isGithubUrl(value, GITHUB_RELEASE_PATH)

    fun isTunePresencePageUrl(value: String): Boolean =
        isGithubUrl(value, GITHUB_RELEASES_PAGE_PATH)

    private fun isGithubUrl(value: String, requiredPath: String): Boolean = try {
        val uri = URI(value)
        uri.scheme == "https" &&
            uri.host == GITHUB_HOST &&
            uri.path.startsWith(requiredPath)
    } catch (_: URISyntaxException) {
        false
    }
}
