package dev.zaveqo.tunepresence.integration.update

data class AppUpdateRelease(
    val versionCode: Long,
    val versionName: String,
    val apkSha256: String,
    val apkUrl: String,
    val releaseUrl: String
)

sealed interface UpdateCheckResult {
    data object UpToDate : UpdateCheckResult
    data class Available(val release: AppUpdateRelease) : UpdateCheckResult
}

enum class UpdateFailure {
    NETWORK,
    INVALID_RELEASE,
    CHECKSUM_MISMATCH,
    INCOMPATIBLE_PACKAGE,
    SIGNATURE_MISMATCH,
    INSTALLER_UNAVAILABLE,
    INSTALLED_APK_UNAVAILABLE
}

class AppUpdateException(
    val failure: UpdateFailure,
    cause: Throwable? = null
) : Exception(cause)
