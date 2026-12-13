package dev.zaveqo.tunepresence.integration.update

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import dev.zaveqo.tunepresence.MainActivity
import dev.zaveqo.tunepresence.R

enum class UpdateNotificationActionType {
    OPEN,
    DOWNLOAD,
    INSTALL
}

data class UpdateNotificationAction(
    val type: UpdateNotificationActionType,
    val versionCode: Long?,
    val release: AppUpdateRelease? = null,
    val requestId: Long = System.nanoTime()
) {
    fun matches(release: AppUpdateRelease): Boolean =
        versionCode == null || versionCode == release.versionCode
}

object AppUpdateNotifications {
    private const val CHANNEL_ID = "app_updates"
    private const val NOTIFICATION_ID = 1201
    private const val PREFS_NAME = "app_update_notifications"
    private const val KEY_NOTIFIED_VERSION = "notified_version"
    private const val KEY_PERMISSION_REQUESTED = "notification_permission_requested"
    private const val KEY_RELEASE_VERSION = "release_version"
    private const val KEY_RELEASE_NAME = "release_name"
    private const val KEY_RELEASE_SHA256 = "release_sha256"
    private const val KEY_RELEASE_APK_URL = "release_apk_url"
    private const val KEY_RELEASE_URL = "release_url"
    private const val ACTION_OPEN = "dev.zaveqo.tunepresence.action.OPEN_UPDATES"
    private const val ACTION_DOWNLOAD = "dev.zaveqo.tunepresence.action.DOWNLOAD_UPDATE"
    private const val ACTION_INSTALL = "dev.zaveqo.tunepresence.action.INSTALL_UPDATE"
    private const val EXTRA_VERSION_CODE = "update_version_code"
    private var lastProgressVersionCode = -1L
    private var lastProgressPercent = -1
    private var lastProgressAt = 0L

    fun canPostNotifications(context: Context): Boolean {
        val permissionGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        val channelEnabled = Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            context.getSystemService(NotificationManager::class.java)
                .getNotificationChannel(CHANNEL_ID)
                ?.importance != NotificationManager.IMPORTANCE_NONE
        return permissionGranted &&
            channelEnabled &&
            NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun shouldRequestNotificationPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED &&
            !preferences(context).getBoolean(KEY_PERMISSION_REQUESTED, false)

    fun markNotificationPermissionRequested(context: Context) {
        preferences(context).edit {
            putBoolean(KEY_PERMISSION_REQUESTED, true)
        }
    }

    fun showUpdateAvailable(context: Context, release: AppUpdateRelease) {
        if (!canPostNotifications(context)) return
        val preferences = preferences(context)
        storeRelease(context, release)
        if (preferences.getLong(KEY_NOTIFIED_VERSION, -1L) == release.versionCode) return
        ensureChannel(context)
        val posted = notify(
            context,
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_qs_presence)
                .setContentTitle(context.getString(R.string.update_notification_title))
                .setContentText(
                    context.getString(
                        R.string.update_notification_available,
                        release.versionName
                    )
                )
                .setContentIntent(pendingIntent(context, UpdateNotificationActionType.OPEN, release))
                .addAction(
                    0,
                    context.getString(R.string.update_notification_download),
                    pendingIntent(context, UpdateNotificationActionType.DOWNLOAD, release)
                )
                .setAutoCancel(true)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()
        )
        if (posted) {
            preferences.edit {
                putLong(KEY_NOTIFIED_VERSION, release.versionCode)
            }
        }
    }

    @Synchronized
    fun showDownloadProgress(
        context: Context,
        release: AppUpdateRelease,
        bytesDownloaded: Long,
        totalBytes: Long?
    ) {
        if (!canPostNotifications(context)) return
        storeRelease(context, release)
        val now = SystemClock.elapsedRealtime()
        val percent = totalBytes?.takeIf { it > 0L }
            ?.let { ((bytesDownloaded * 100) / it).toInt().coerceIn(0, 100) }
        val sameDownload = lastProgressVersionCode == release.versionCode
        if (
            sameDownload &&
            now - lastProgressAt < 500L &&
            (percent == null || percent <= lastProgressPercent)
        ) {
            return
        }
        lastProgressVersionCode = release.versionCode
        lastProgressPercent = percent ?: -1
        lastProgressAt = now
        ensureChannel(context)
        val determinate = percent != null
        notify(
            context,
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_qs_presence)
                .setContentTitle(
                    context.getString(
                        R.string.update_notification_downloading_title,
                        release.versionName
                    )
                )
                .setContentText(context.getString(R.string.update_notification_downloading))
                .setProgress(
                    if (determinate) 100 else 0,
                    percent ?: 0,
                    !determinate
                )
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setCategory(NotificationCompat.CATEGORY_PROGRESS)
                .build()
        )
    }

    fun showDownloadComplete(context: Context, release: AppUpdateRelease) {
        if (!canPostNotifications(context)) return
        storeRelease(context, release)
        ensureChannel(context)
        notify(
            context,
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_qs_presence)
                .setContentTitle(context.getString(R.string.update_notification_downloaded_title))
                .setContentText(
                    context.getString(
                        R.string.update_notification_downloaded,
                        release.versionName
                    )
                )
                .setContentIntent(
                    pendingIntent(context, UpdateNotificationActionType.OPEN, release)
                )
                .addAction(
                    0,
                    context.getString(R.string.update_notification_install),
                    pendingIntent(context, UpdateNotificationActionType.INSTALL, release)
                )
                .setAutoCancel(true)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()
        )
    }

    fun showDownloadFailed(
        context: Context,
        release: AppUpdateRelease,
        failure: UpdateFailure
    ) {
        if (!canPostNotifications(context)) return
        storeRelease(context, release)
        ensureChannel(context)
        val message = when (failure) {
            UpdateFailure.CHECKSUM_MISMATCH -> R.string.about_update_checksum_error
            UpdateFailure.INCOMPATIBLE_PACKAGE -> R.string.about_update_incompatible
            UpdateFailure.SIGNATURE_MISMATCH -> R.string.about_update_signature_error
            UpdateFailure.INSTALLED_APK_UNAVAILABLE -> R.string.about_update_installed_apk_error
            UpdateFailure.INSTALLER_UNAVAILABLE -> R.string.about_update_installer_error
            UpdateFailure.INVALID_RELEASE,
            UpdateFailure.NETWORK -> R.string.about_update_error
        }
        notify(
            context,
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_qs_presence)
                .setContentTitle(context.getString(R.string.update_notification_error_title))
                .setContentText(context.getString(message))
                .setContentIntent(
                    pendingIntent(context, UpdateNotificationActionType.OPEN, release)
                )
                .addAction(
                    0,
                    context.getString(R.string.update_notification_retry),
                    pendingIntent(context, UpdateNotificationActionType.DOWNLOAD, release)
                )
                .setAutoCancel(true)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()
        )
    }

    fun parseAction(context: Context, intent: Intent?): UpdateNotificationAction? {
        val type = when (intent?.action) {
            ACTION_OPEN -> UpdateNotificationActionType.OPEN
            ACTION_DOWNLOAD -> UpdateNotificationActionType.DOWNLOAD
            ACTION_INSTALL -> UpdateNotificationActionType.INSTALL
            else -> return null
        }
        val versionCode = if (intent.hasExtra(EXTRA_VERSION_CODE)) {
            intent.getLongExtra(EXTRA_VERSION_CODE, -1L).takeIf { it > 0L }
                ?: return null
        } else {
            null
        }
        if (type != UpdateNotificationActionType.OPEN && versionCode == null) return null
        val release = versionCode?.let { getStoredRelease(context, it) }
        return UpdateNotificationAction(type, versionCode, release)
    }

    private fun pendingIntent(
        context: Context,
        type: UpdateNotificationActionType,
        release: AppUpdateRelease?
    ): PendingIntent {
        val action = when (type) {
            UpdateNotificationActionType.OPEN -> ACTION_OPEN
            UpdateNotificationActionType.DOWNLOAD -> ACTION_DOWNLOAD
            UpdateNotificationActionType.INSTALL -> ACTION_INSTALL
        }
        val intent = Intent(context, MainActivity::class.java).apply {
            this.action = action
            if (release != null) putExtra(EXTRA_VERSION_CODE, release.versionCode)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val requestCode = ((release?.versionCode ?: 0L) * 31 + type.ordinal).toInt()
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.update_notification_channel),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.update_notification_channel_description)
            }
        )
    }

    private fun notify(context: Context, notification: android.app.Notification): Boolean {
        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            return true
        } catch (_: SecurityException) {
            return false
        }
    }

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun storeRelease(context: Context, release: AppUpdateRelease) {
        preferences(context).edit {
            putLong(KEY_RELEASE_VERSION, release.versionCode)
            putString(KEY_RELEASE_NAME, release.versionName)
            putString(KEY_RELEASE_SHA256, release.apkSha256)
            putString(KEY_RELEASE_APK_URL, release.apkUrl)
            putString(KEY_RELEASE_URL, release.releaseUrl)
        }
    }

    private fun getStoredRelease(context: Context, versionCode: Long): AppUpdateRelease? {
        val preferences = preferences(context)
        if (preferences.getLong(KEY_RELEASE_VERSION, -1L) != versionCode) return null
        val versionName = preferences.getString(KEY_RELEASE_NAME, null) ?: return null
        val apkSha256 = preferences.getString(KEY_RELEASE_SHA256, null) ?: return null
        val apkUrl = preferences.getString(KEY_RELEASE_APK_URL, null) ?: return null
        val releaseUrl = preferences.getString(KEY_RELEASE_URL, null) ?: return null
        return AppUpdateRelease(versionCode, versionName, apkSha256, apkUrl, releaseUrl)
    }
}
