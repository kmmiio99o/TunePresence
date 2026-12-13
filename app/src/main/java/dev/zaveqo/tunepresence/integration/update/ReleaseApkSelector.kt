package dev.zaveqo.tunepresence.integration.update

internal data class ReleaseApkAsset(
    val apkName: String,
    val apkUrl: String,
    val checksumName: String,
    val checksumUrl: String,
    val sha256: String
)

internal fun selectReleaseApkAsset(
    preferredAbis: List<String>,
    assetsByName: Map<String, String>,
    apkSha256ByAbi: Map<String, String>,
    universalSha256: String
): ReleaseApkAsset? {
    preferredAbis.forEach { abi ->
        val apkName = UpdateConfig.apkNameForAbi(abi) ?: return@forEach
        val checksumName = UpdateConfig.checksumNameForApk(apkName)
        val sha256 = apkSha256ByAbi[abi]
            ?.lowercase()
            ?.takeIf(::isValidSha256)
            ?: return@forEach
        val apkUrl = assetsByName[apkName] ?: return@forEach
        val checksumUrl = assetsByName[checksumName] ?: return@forEach
        return ReleaseApkAsset(apkName, apkUrl, checksumName, checksumUrl, sha256)
    }

    val universalHash = universalSha256.lowercase().takeIf(::isValidSha256) ?: return null
    val universalApkUrl = assetsByName[UpdateConfig.RELEASE_APK_NAME] ?: return null
    val universalChecksumName = UpdateConfig.RELEASE_CHECKSUM_NAME
    val universalChecksumUrl = assetsByName[universalChecksumName] ?: return null
    return ReleaseApkAsset(
        apkName = UpdateConfig.RELEASE_APK_NAME,
        apkUrl = universalApkUrl,
        checksumName = universalChecksumName,
        checksumUrl = universalChecksumUrl,
        sha256 = universalHash
    )
}
