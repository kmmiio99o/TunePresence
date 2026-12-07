package dev.zaveqo.tunepresence.integration.discord

import android.app.Activity
import com.discord.socialsdk.DiscordSocialSdkInit
import java.lang.reflect.Array as ReflectArray

object DiscordSdkBridge {
    init {
        System.loadLibrary("tunepresence")
    }

    private external fun nativeInitialize(
        applicationId: Long,
        accessToken: String,
        refreshToken: String,
        expiresAtEpochSeconds: Long
    ): Boolean
    private external fun nativeAuthorize()
    private external fun nativeConnect()
    private external fun nativeSetPresence(
        activityName: String,
        title: String,
        state: String,
        artworkUrl: String,
        startedAtEpochSeconds: Long,
        endsAtEpochSeconds: Long
    )
    private external fun nativeClearPresence()
    private external fun nativeReconnect()

    fun attachActivity(activity: Activity) {
        DiscordSocialSdkInit.setEngineActivity(activity)
    }

    fun initialize(applicationId: Long, tokens: DiscordAuthTokens?): Boolean {
        return nativeInitialize(
            applicationId,
            tokens?.accessToken.orEmpty(),
            tokens?.refreshToken.orEmpty(),
            tokens?.expiresAtEpochSeconds ?: 0L
        )
    }

    fun authorize() {
        nativeAuthorize()
    }

    fun connect() {
        nativeConnect()
    }

    fun setDiscordClientPackage(packageName: String) {
        require(packageName.isNotBlank())
        try {
            val clientClass = Class.forName("com.discord.socialsdk.DiscordRpcClient")
            val packageField = clientClass.getDeclaredField("DISCORD_PACKAGES")
            packageField.isAccessible = true
            val packages = packageField.get(null)
                ?: throw IllegalStateException("Discord SDK package list is unavailable")
            if (ReflectArray.getLength(packages) == 0) {
                throw IllegalStateException("Discord SDK package list is empty")
            }
            ReflectArray.set(packages, 0, packageName)
        } catch (error: ReflectiveOperationException) {
            throw IllegalStateException(
                "This Discord SDK build does not support selecting a client package",
                error
            )
        } catch (error: SecurityException) {
            throw IllegalStateException(
                "Access to the Discord SDK package list was denied",
                error
            )
        }
    }

    fun reconnect() {
        nativeReconnect()
    }

    fun setPresence(
        activityName: String,
        title: String,
        state: String,
        artworkUrl: String,
        startedAtEpochSeconds: Long,
        endsAtEpochSeconds: Long
    ) {
        nativeSetPresence(
            activityName,
            title,
            state,
            artworkUrl,
            startedAtEpochSeconds,
            endsAtEpochSeconds
        )
    }

    fun clearPresence() {
        nativeClearPresence()
    }

    fun onNativePresenceResult(successful: Boolean, message: String) {
        DiscordPresencePublisher.onPresenceResult(successful, message)
    }

    fun onNativeAuthorizationState(authorized: Boolean, authorizing: Boolean, message: String) {
        DiscordPresencePublisher.onAuthorizationState(authorized, authorizing, message)
    }

    fun onNativeTokensUpdated(accessToken: String, refreshToken: String, expiresInSeconds: Long): Boolean {
        return DiscordPresencePublisher.storeAuthTokens(accessToken, refreshToken, expiresInSeconds)
    }
}
