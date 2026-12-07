package dev.zaveqo.tunepresence.integration.discord

import android.app.Activity
import android.content.Context
import android.util.Log
import dev.zaveqo.tunepresence.BuildConfig
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.data.ActivityNameMode
import dev.zaveqo.tunepresence.data.AppSettingsStore
import dev.zaveqo.tunepresence.data.CurrentMedia
import dev.zaveqo.tunepresence.data.MediaPresenceStore
import dev.zaveqo.tunepresence.data.ItunesArtworkResolver
import dev.zaveqo.tunepresence.data.shouldPublishPresence
import java.io.IOException
import java.security.GeneralSecurityException
import java.util.Locale
import java.util.concurrent.Executors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class PresenceTitle {
    AUTH_REQUIRED,
    AUTHORIZING,
    SDK_READY,
    SHARING_MUSIC,
    SHARING_PAUSED,
    DISCORD_UNAVAILABLE,
    SDK_UNAVAILABLE
}

enum class PresenceDetail {
    WAITING,
    UPDATING,
    ACTIVE,
    SIGN_IN,
    SDK_INITIALIZATION,
    SDK_LIBRARY,
    ERROR
}

data class DiscordPresenceStatus(
    val title: PresenceTitle = PresenceTitle.SDK_UNAVAILABLE,
    val detail: PresenceDetail = PresenceDetail.SIGN_IN,
    val errorMessage: String? = null,
    val sdkReady: Boolean = false,
    val connected: Boolean = false,
    val publishing: Boolean = false,
    val error: Boolean = false,
    val authorized: Boolean = false,
    val authorizing: Boolean = false
)

private data class PresenceSubmission(
    val activityName: String,
    val title: String,
    val state: String,
    val artworkUrl: String?,
    val startedAtEpochSeconds: Long,
    val endsAtEpochSeconds: Long
)

object DiscordPresencePublisher {
    private const val TAG = "DiscordPresencePublisher"
    private val mutableStatus = MutableStateFlow(DiscordPresenceStatus())
    val status = mutableStatus.asStateFlow()
    @Volatile
    private var initialized = false
    private lateinit var applicationContext: Context
    private val artworkLookupExecutor = Executors.newSingleThreadExecutor()
    private val pendingArtworkLookups = mutableSetOf<String>()
    private var lastPresenceSubmission: PresenceSubmission? = null
    private var clearAlreadySubmitted = false

    @Synchronized
    fun initialize(context: Context, activity: Activity? = null) {
        applicationContext = context.applicationContext
        AppSettingsStore.initialize(applicationContext)
        try {
            activity?.let(DiscordSdkBridge::attachActivity)
            if (initialized) return

            DiscordSdkBridge.setDiscordClientPackage(
                AppSettingsStore.settings.value.discordClientPackage
            )
            val savedTokens = try {
                DiscordAuthTokenStore.load(applicationContext)
            } catch (error: GeneralSecurityException) {
                Log.e(TAG, "Could not decrypt saved Discord authorization", error)
                null
            } catch (error: IOException) {
                Log.e(TAG, "Could not read saved Discord authorization", error)
                null
            } catch (error: IllegalStateException) {
                Log.e(TAG, "Saved Discord authorization is invalid", error)
                null
            } catch (error: IllegalArgumentException) {
                Log.e(TAG, "Saved Discord authorization is invalid", error)
                null
            }
            Log.i(TAG, if (savedTokens == null) {
                "No saved Discord authorization"
            } else {
                "Saved Discord authorization loaded"
            })
            initialized = DiscordSdkBridge.initialize(
                BuildConfig.DISCORD_APPLICATION_ID,
                savedTokens
            )
            mutableStatus.value = if (initialized) {
                DiscordPresenceStatus(
                    title = if (savedTokens == null) {
                        PresenceTitle.AUTH_REQUIRED
                    } else {
                        PresenceTitle.SDK_READY
                    },
                    detail = if (savedTokens == null) {
                        PresenceDetail.SIGN_IN
                    } else {
                        PresenceDetail.WAITING
                    },
                    sdkReady = true,
                    authorized = savedTokens != null
                )
            } else {
                DiscordPresenceStatus(
                    title = PresenceTitle.SDK_UNAVAILABLE,
                    detail = PresenceDetail.SDK_INITIALIZATION
                )
            }
        } catch (error: IllegalStateException) {
            Log.e(TAG, "Could not select the configured Discord client package", error)
            mutableStatus.value = DiscordPresenceStatus(
                title = PresenceTitle.SDK_UNAVAILABLE,
                detail = PresenceDetail.SDK_INITIALIZATION,
                errorMessage = error.message,
                error = true
            )
        } catch (error: UnsatisfiedLinkError) {
            Log.e(TAG, "Discord SDK native library could not be loaded", error)
            mutableStatus.value = DiscordPresenceStatus(
                title = PresenceTitle.SDK_UNAVAILABLE,
                detail = PresenceDetail.SDK_LIBRARY
            )
        }
    }

    @Synchronized
    fun setDiscordClientPackage(packageName: String) {
        DiscordSdkBridge.setDiscordClientPackage(packageName)
        AppSettingsStore.setDiscordClientPackage(packageName)
        if (initialized) {
            lastPresenceSubmission = null
            clearAlreadySubmitted = false
            val media = MediaPresenceStore.media.value
            if (
                status.value.authorized &&
                shouldPublishPresence(media, AppSettingsStore.settings.value)
            ) {
                DiscordSdkBridge.reconnect()
                publish(media)
            } else {
                clearPresence(force = true)
            }
        }
    }

    fun authorize() {
        if (!initialized || status.value.authorizing) return
        DiscordSdkBridge.authorize()
    }

    @Synchronized
    fun setPresenceEnabled(enabled: Boolean) {
        AppSettingsStore.setPresenceEnabled(enabled)
        if (enabled) {
            publish(MediaPresenceStore.media.value)
        } else {
            clearPresence(force = true)
        }
    }

    @Synchronized
    fun publish(media: CurrentMedia) {
        if (!initialized) return
        val settings = AppSettingsStore.settings.value
        if (!shouldPublishPresence(media, settings)) {
            clearPresence(force = true)
            return
        }
        if (!status.value.authorized) return

        val activityName = when (settings.activityNameMode) {
            ActivityNameMode.CUSTOM -> settings.activityName
            ActivityNameMode.SOURCE_APP -> media.sourceApp
            ActivityNameMode.ARTIST -> media.artist
            ActivityNameMode.TRACK -> media.title
        }.ifBlank { settings.activityName }
        val isPlaying = media.isPlaying
        val stateText = when {
            !media.isPaused -> media.artist.takeIf(String::isNotBlank)
            media.artist.isBlank() ->
                applicationContext.getString(R.string.presence_state_paused)
            else ->
                applicationContext.getString(R.string.presence_state_paused_artist, media.artist)
        }
        val title = media.title
            .ifBlank { applicationContext.getString(R.string.untitled_track) }
            .take(128)
        val state = stateText.orEmpty().take(128)
        val startedAt = if (media.isPaused) 0L else media.startedAtEpochSeconds ?: 0L
        val endsAt = if (media.isPaused) 0L else media.endsAtEpochSeconds ?: 0L
        val submission = PresenceSubmission(
            activityName = activityName.take(64),
            title = title,
            state = state,
            artworkUrl = media.artworkUrl,
            startedAtEpochSeconds = startedAt,
            endsAtEpochSeconds = endsAt
        )
        if (submission == lastPresenceSubmission) return

        DiscordSdkBridge.connect()
        DiscordSdkBridge.setPresence(
            activityName = submission.activityName,
            title = submission.title,
            state = submission.state,
            artworkUrl = media.artworkUrl.orEmpty(),
            startedAtEpochSeconds = startedAt,
            endsAtEpochSeconds = endsAt
        )
        lastPresenceSubmission = submission
        clearAlreadySubmitted = false
        if (media.artworkUrl == null) {
            requestArtworkLookup(media)
        }
        mutableStatus.value = DiscordPresenceStatus(
            title = if (isPlaying) PresenceTitle.SHARING_MUSIC else PresenceTitle.SHARING_PAUSED,
            detail = PresenceDetail.UPDATING,
            sdkReady = true,
            connected = false,
            publishing = true,
            authorized = true
        )
    }

    private fun requestArtworkLookup(media: CurrentMedia) {
        if (media.artist.isBlank()) return
        val album = media.album.ifBlank { media.title }
        if (album.isBlank()) return
        val key = "${media.artist.trim().lowercase(Locale.ROOT)}|${album.trim().lowercase(Locale.ROOT)}|${media.title.trim().lowercase(Locale.ROOT)}"
        synchronized(pendingArtworkLookups) {
            if (!pendingArtworkLookups.add(key)) return
        }

        artworkLookupExecutor.execute {
            try {
                val artworkUrl = ItunesArtworkResolver.resolve(media.artist, album, media.title)
                    ?: return@execute
                val current = MediaPresenceStore.media.value
                if (
                    current.hasTrack &&
                    current.title == media.title &&
                    current.artist == media.artist &&
                    current.album == media.album &&
                    current.sourcePackageName == media.sourcePackageName &&
                    current.artworkUrl == null
                ) {
                    publish(current.copy(artworkUrl = artworkUrl))
                }
            } finally {
                synchronized(pendingArtworkLookups) {
                    pendingArtworkLookups.remove(key)
                }
            }
        }
    }

    @Synchronized
    fun clear() {
        clearPresence(force = false)
    }

    @Synchronized
    private fun clearPresence(force: Boolean) {
        if (!initialized || (!force && !status.value.authorized)) return
        if (lastPresenceSubmission == null && clearAlreadySubmitted) return
        DiscordSdkBridge.clearPresence()
        lastPresenceSubmission = null
        clearAlreadySubmitted = true
        mutableStatus.value = DiscordPresenceStatus(
            title = PresenceTitle.SDK_READY,
            detail = PresenceDetail.WAITING,
            sdkReady = true,
            connected = status.value.connected,
            authorized = status.value.authorized
        )
    }

    @Synchronized
    internal fun onPresenceResult(successful: Boolean, message: String) {
        if (!AppSettingsStore.settings.value.presenceEnabled) {
            if (successful) clearPresence(force = true)
            mutableStatus.value = DiscordPresenceStatus(
                title = PresenceTitle.SDK_READY,
                detail = PresenceDetail.WAITING,
                sdkReady = true,
                connected = successful,
                authorized = status.value.authorized
            )
            return
        }
        if (!successful) {
            lastPresenceSubmission = null
            clearAlreadySubmitted = false
        }
        mutableStatus.value = if (successful) {
            DiscordPresenceStatus(
                title = if (MediaPresenceStore.media.value.isPaused) {
                    PresenceTitle.SHARING_PAUSED
                } else {
                    PresenceTitle.SHARING_MUSIC
                },
                detail = PresenceDetail.ACTIVE,
                sdkReady = true,
                connected = true,
                authorized = true
            )
        } else {
            DiscordPresenceStatus(
                title = PresenceTitle.DISCORD_UNAVAILABLE,
                detail = if (message.isBlank()) PresenceDetail.SIGN_IN else PresenceDetail.ERROR,
                errorMessage = message.takeIf(String::isNotBlank),
                sdkReady = true,
                error = true,
                authorized = status.value.authorized
            )
        }
    }

    internal fun onAuthorizationState(
        authorized: Boolean,
        authorizing: Boolean,
        message: String
    ) {
        Log.i(
            TAG,
            "Authorization state: authorized=$authorized authorizing=$authorizing" +
                if (message.isBlank()) "" else " message=$message"
        )
        mutableStatus.value = when {
            authorizing -> DiscordPresenceStatus(
                title = PresenceTitle.AUTHORIZING,
                detail = PresenceDetail.SIGN_IN,
                sdkReady = true,
                authorizing = true
            )
            authorized -> DiscordPresenceStatus(
                title = PresenceTitle.SDK_READY,
                detail = PresenceDetail.WAITING,
                sdkReady = true,
                authorized = true
            )
            message.isNotBlank() -> DiscordPresenceStatus(
                title = PresenceTitle.AUTH_REQUIRED,
                detail = PresenceDetail.ERROR,
                errorMessage = message,
                sdkReady = true,
                error = true
            )
            else -> DiscordPresenceStatus(
                title = PresenceTitle.AUTH_REQUIRED,
                detail = PresenceDetail.SIGN_IN,
                sdkReady = true
            )
        }
        if (authorized) {
            publish(MediaPresenceStore.media.value)
        }
    }

    internal fun storeAuthTokens(
        accessToken: String,
        refreshToken: String,
        expiresInSeconds: Long
    ): Boolean {
        return try {
            DiscordAuthTokenStore.save(
                applicationContext,
                accessToken,
                refreshToken,
                expiresInSeconds
            )
            true
        } catch (error: GeneralSecurityException) {
            Log.e(TAG, "Could not securely save Discord authorization", error)
            false
        } catch (error: IOException) {
            Log.e(TAG, "Could not save Discord authorization", error)
            false
        } catch (error: IllegalStateException) {
            Log.e(TAG, "Could not securely save Discord authorization", error)
            false
        } catch (error: IllegalArgumentException) {
            Log.e(TAG, "Could not securely save Discord authorization", error)
            false
        }
    }
}
