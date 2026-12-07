package dev.zaveqo.tunepresence.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.content.Intent
import android.content.pm.PackageManager
import android.service.media.MediaBrowserService
import java.util.Locale

data class InstalledMediaApp(
    val packageName: String,
    val label: String,
    val icon: Bitmap?
)

object InstalledMediaApps {
    private val serviceActions = listOf(
        MediaBrowserService.SERVICE_INTERFACE,
        "androidx.media3.session.MediaSessionService",
        "androidx.media3.session.MediaLibraryService"
    )

    fun query(packageManager: PackageManager, ownPackageName: String): List<InstalledMediaApp> {
        return serviceActions
            .flatMap { action ->
                packageManager.queryIntentServices(Intent(action), 0)
            }
            .asSequence()
            .mapNotNull { it.serviceInfo?.applicationInfo }
            .filter { it.enabled && it.packageName != ownPackageName }
            .distinctBy { it.packageName }
            .mapNotNull { applicationInfo ->
                try {
                    val icon = applicationInfo.loadIcon(packageManager)
                    val iconBitmap = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
                    Canvas(iconBitmap).also { canvas ->
                        icon.setBounds(0, 0, canvas.width, canvas.height)
                        icon.draw(canvas)
                    }
                    InstalledMediaApp(
                        packageName = applicationInfo.packageName,
                        label = applicationInfo.loadLabel(packageManager)
                            .toString()
                            .ifBlank { applicationInfo.packageName },
                        icon = iconBitmap
                    )
                } catch (_: PackageManager.NameNotFoundException) {
                    null
                }
            }
            .sortedBy { it.label.lowercase(Locale.ROOT) }
            .toList()
    }
}
