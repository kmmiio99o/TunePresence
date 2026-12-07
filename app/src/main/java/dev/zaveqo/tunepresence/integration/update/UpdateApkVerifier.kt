package dev.zaveqo.tunepresence.integration.update

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import java.io.ByteArrayInputStream
import java.io.File

internal object UpdateApkVerifier {
    @Suppress("DEPRECATION")
    fun validate(context: Context, apk: File, expectedVersionCode: Long) {
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            PackageManager.GET_SIGNATURES
        }
        val packageInfo = context.packageManager.getPackageArchiveInfo(apk.absolutePath, flags)
            ?: throw AppUpdateException(UpdateFailure.INCOMPATIBLE_PACKAGE)
        val archiveVersionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode.toLong()
        }
        if (
            packageInfo.packageName != context.packageName ||
            archiveVersionCode != expectedVersionCode
        ) {
            throw AppUpdateException(UpdateFailure.INCOMPATIBLE_PACKAGE)
        }
        val installed = context.packageManager.getPackageInfo(context.packageName, flags)
        if (signingCertificates(packageInfo) != signingCertificates(installed)) {
            throw AppUpdateException(UpdateFailure.SIGNATURE_MISMATCH)
        }
    }

    @Suppress("DEPRECATION")
    private fun signingCertificates(packageInfo: PackageInfo): Set<String> {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.signingInfo?.apkContentsSigners?.toList().orEmpty()
        } else {
            packageInfo.signatures?.toList().orEmpty()
        }
        return signatures.map { signature ->
            sha256Hex(ByteArrayInputStream(signature.toByteArray()))
        }.toSet()
    }
}
