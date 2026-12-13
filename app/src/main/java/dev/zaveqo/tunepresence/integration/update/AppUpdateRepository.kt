package dev.zaveqo.tunepresence.integration.update

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.nio.charset.StandardCharsets
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class AppUpdateRepository(context: Context) {
    private val appContext = context.applicationContext

    fun checkForUpdate(): UpdateCheckResult {
        try {
            val releases = JSONArray(
                UpdateHttpClient.readHttps(
                    UpdateConfig.API_RELEASES_URL,
                    UpdateConfig.MAX_API_RESPONSE_BYTES
                ).toString(StandardCharsets.UTF_8)
            )
            val release = (0 until releases.length())
                .map(releases::getJSONObject)
                .firstOrNull { !it.optBoolean("draft") && !it.optBoolean("prerelease") }
                ?: return UpdateCheckResult.UpToDate

            val assetsByName = releaseAssetsByName(release.getJSONArray("assets"))
            val updateUrl = assetsByName[UpdateConfig.UPDATE_METADATA_NAME]
                ?: throw AppUpdateException(UpdateFailure.INVALID_RELEASE)
            val releaseUrl = release.getString("html_url")
            if (
                !UpdateHttpClient.isTunePresenceAssetUrl(updateUrl) ||
                !UpdateHttpClient.isTunePresencePageUrl(releaseUrl)
            ) {
                throw AppUpdateException(UpdateFailure.INVALID_RELEASE)
            }

            val metadata = JSONObject(
                UpdateHttpClient.readHttps(updateUrl, UpdateConfig.MAX_METADATA_BYTES)
                    .toString(StandardCharsets.UTF_8)
            )
            val versionCode = metadata.getLong("versionCode")
            val versionName = metadata.getString("versionName")
            val universalSha256 = metadata.getString("apkSha256").lowercase()
            if (!isValidSha256(universalSha256)) {
                throw AppUpdateException(UpdateFailure.INVALID_RELEASE)
            }
            val abiHashesJson = metadata.optJSONObject("apkSha256ByAbi")
            val abiHashes = UpdateConfig.RELEASE_ABIS.associateWith { abi ->
                abiHashesJson?.optString(abi).orEmpty()
            }
            val selectedApk = selectReleaseApkAsset(
                preferredAbis = Build.SUPPORTED_ABIS.toList(),
                assetsByName = assetsByName,
                apkSha256ByAbi = abiHashes,
                universalSha256 = universalSha256
            ) ?: throw AppUpdateException(UpdateFailure.INVALID_RELEASE)
            val apkSha256 = selectedApk.sha256
            if (
                !UpdateHttpClient.isTunePresenceAssetUrl(selectedApk.apkUrl) ||
                !UpdateHttpClient.isTunePresenceAssetUrl(selectedApk.checksumUrl)
            ) {
                throw AppUpdateException(UpdateFailure.INVALID_RELEASE)
            }
            val checksumSha256 = parseApkSha256File(
                contents = UpdateHttpClient.readHttps(
                    selectedApk.checksumUrl,
                    UpdateConfig.MAX_CHECKSUM_BYTES
                ).toString(StandardCharsets.US_ASCII),
                expectedApkName = selectedApk.apkName
            ) ?: throw AppUpdateException(UpdateFailure.INVALID_RELEASE)
            if (
                versionCode <= 0 ||
                versionName.isBlank() ||
                !isValidSha256(apkSha256) ||
                !matchesSha256(apkSha256, checksumSha256)
            ) {
                throw AppUpdateException(UpdateFailure.INVALID_RELEASE)
            }
            if (matchesSha256(installedApkSha256(), apkSha256)) {
                return UpdateCheckResult.UpToDate
            }

            return UpdateCheckResult.Available(
                AppUpdateRelease(
                    versionCode,
                    versionName,
                    apkSha256,
                    selectedApk.apkUrl,
                    releaseUrl
                )
            )
        } catch (exception: AppUpdateException) {
            throw exception
        } catch (exception: IOException) {
            throw AppUpdateException(UpdateFailure.NETWORK, exception)
        } catch (exception: JSONException) {
            throw AppUpdateException(UpdateFailure.INVALID_RELEASE, exception)
        } catch (exception: IllegalArgumentException) {
            throw AppUpdateException(UpdateFailure.INVALID_RELEASE, exception)
        }
    }

    fun downloadAndVerify(
        release: AppUpdateRelease,
        onProgress: (bytesDownloaded: Long, totalBytes: Long?) -> Unit = { _, _ -> }
    ): File {
        if (
            release.versionCode <= 0 ||
            !isValidSha256(release.apkSha256) ||
            !UpdateHttpClient.isTunePresenceAssetUrl(release.apkUrl)
        ) {
            throw AppUpdateException(UpdateFailure.INVALID_RELEASE)
        }
        val directory = File(appContext.cacheDir, UpdateConfig.UPDATE_CACHE_DIRECTORY)
        if (!directory.exists() && !directory.mkdirs()) {
            throw AppUpdateException(UpdateFailure.NETWORK)
        }
        val destination = File(directory, "update-${release.versionCode}.apk")
        val temporary = File(directory, "${destination.name}.part")
        temporary.delete()

        var connection: javax.net.ssl.HttpsURLConnection? = null
        try {
            connection = UpdateHttpClient.openHttpsConnection(release.apkUrl)
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw AppUpdateException(UpdateFailure.NETWORK)
            }
            if (connection.contentLengthLong > UpdateConfig.MAX_APK_BYTES) {
                throw AppUpdateException(UpdateFailure.INVALID_RELEASE)
            }
            connection.inputStream.use { input ->
                temporary.outputStream().use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var bytesDownloaded = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        bytesDownloaded += read
                        if (bytesDownloaded > UpdateConfig.MAX_APK_BYTES) {
                            throw AppUpdateException(UpdateFailure.INVALID_RELEASE)
                        }
                        output.write(buffer, 0, read)
                        onProgress(
                            bytesDownloaded,
                            connection.contentLengthLong.takeIf { it > 0L }
                        )
                    }
                }
            }

            val actualHash = temporary.inputStream().use(::sha256Hex)
            if (!matchesSha256(actualHash, release.apkSha256)) {
                throw AppUpdateException(UpdateFailure.CHECKSUM_MISMATCH)
            }
            UpdateApkVerifier.validate(appContext, temporary, release.versionCode)
            if (destination.exists() && !destination.delete()) {
                throw AppUpdateException(UpdateFailure.NETWORK)
            }
            if (!temporary.renameTo(destination)) {
                throw AppUpdateException(UpdateFailure.NETWORK)
            }
            return destination
        } catch (exception: AppUpdateException) {
            throw exception
        } catch (exception: IOException) {
            throw AppUpdateException(UpdateFailure.NETWORK, exception)
        } finally {
            connection?.disconnect()
            temporary.delete()
        }
    }

    fun verifiedCachedUpdate(release: AppUpdateRelease): File? {
        if (
            release.versionCode <= 0 ||
            !isValidSha256(release.apkSha256) ||
            !UpdateHttpClient.isTunePresenceAssetUrl(release.apkUrl)
        ) {
            throw AppUpdateException(UpdateFailure.INVALID_RELEASE)
        }

        try {
            val cached = File(
                File(appContext.cacheDir, UpdateConfig.UPDATE_CACHE_DIRECTORY),
                "update-${release.versionCode}.apk"
            )
            if (!cached.isFile) return null
            if (cached.length() > UpdateConfig.MAX_APK_BYTES) {
                cached.delete()
                throw AppUpdateException(UpdateFailure.INVALID_RELEASE)
            }
            val actualHash = cached.inputStream().use(::sha256Hex)
            if (!matchesSha256(actualHash, release.apkSha256)) {
                cached.delete()
                throw AppUpdateException(UpdateFailure.CHECKSUM_MISMATCH)
            }
            UpdateApkVerifier.validate(appContext, cached, release.versionCode)
            return cached
        } catch (exception: AppUpdateException) {
            throw exception
        } catch (exception: IOException) {
            throw AppUpdateException(UpdateFailure.NETWORK, exception)
        }
    }

    fun isInstalledOrNewer(release: AppUpdateRelease): Boolean {
        if (release.versionCode <= 0) {
            throw AppUpdateException(UpdateFailure.INVALID_RELEASE)
        }
        val installed = try {
            appContext.packageManager.getPackageInfo(appContext.packageName, 0)
        } catch (exception: PackageManager.NameNotFoundException) {
            throw AppUpdateException(UpdateFailure.INSTALLED_APK_UNAVAILABLE, exception)
        }
        @Suppress("DEPRECATION")
        val installedVersionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            installed.longVersionCode
        } else {
            installed.versionCode.toLong()
        }
        return installedVersionCode >= release.versionCode
    }

    private fun installedApkSha256(): String {
        return try {
            File(appContext.applicationInfo.sourceDir).inputStream().use(::sha256Hex)
        } catch (exception: IOException) {
            throw AppUpdateException(UpdateFailure.INSTALLED_APK_UNAVAILABLE, exception)
        }
    }

    private fun releaseAssetsByName(assets: JSONArray): Map<String, String> {
        val result = mutableMapOf<String, String>()
        for (index in 0 until assets.length()) {
            val asset = assets.getJSONObject(index)
            val name = asset.getString("name")
            val url = asset.getString("browser_download_url")
            if (result.put(name, url) != null) {
                throw AppUpdateException(UpdateFailure.INVALID_RELEASE)
            }
        }
        return result
    }
}
