package dev.zaveqo.tunepresence.data

import android.content.Intent
import android.content.pm.PackageManager
import java.util.Locale

data class InstalledDiscordClient(
    val packageName: String,
    val label: String
)

object InstalledDiscordClients {
    const val SERVICE_ACTION = "com.discord.socialsdk.rpc.IDiscordRpcService"

    fun query(packageManager: PackageManager, ownPackageName: String): List<InstalledDiscordClient> {
        return packageManager.queryIntentServices(Intent(SERVICE_ACTION), 0)
            .asSequence()
            .mapNotNull { it.serviceInfo }
            .filter { it.exported && it.enabled && it.packageName != ownPackageName }
            .distinctBy { it.packageName }
            .map { service ->
                val appInfo = service.applicationInfo
                InstalledDiscordClient(
                    packageName = service.packageName,
                    label = appInfo.loadLabel(packageManager)
                        .toString()
                        .ifBlank { service.packageName }
                )
            }
            .sortedBy { it.label.lowercase(Locale.ROOT) }
            .toList()
    }
}
