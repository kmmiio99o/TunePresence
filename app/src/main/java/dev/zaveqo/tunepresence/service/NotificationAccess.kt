package dev.zaveqo.tunepresence.service

import android.content.Context
import android.content.ComponentName
import android.provider.Settings

object NotificationAccess {
    fun isEnabled(context: Context): Boolean {
        val enabledListeners = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ).orEmpty()
        val listener = ComponentName(context, MusicNotificationListener::class.java)
        return enabledListeners.split(':')
            .mapNotNull(ComponentName::unflattenFromString)
            .any { it == listener }
    }
}
