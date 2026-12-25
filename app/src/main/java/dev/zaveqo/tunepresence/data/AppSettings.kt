package dev.zaveqo.tunepresence.data

import android.content.Context
import android.content.SharedPreferences
import dev.zaveqo.tunepresence.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ActivityNameMode {
    CUSTOM,
    SOURCE_APP,
    ARTIST,
    TRACK
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

data class AppSettings(
    val activityName: String = "TunePresence",
    val activityNameMode: ActivityNameMode = ActivityNameMode.SOURCE_APP,
    val discordClientPackage: String = "com.discord",
    val showPausedActivity: Boolean = true,
    val showArtistLine: Boolean = true,
    val presenceEnabled: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val onboardingComplete: Boolean = false,
    val excludedPackages: Set<String> = emptySet()
)

object AppSettingsStore {
    private const val PREFERENCES = "tunepresence_settings"
    private const val LEGACY_DEFAULT_ACTIVITY_NAME = "DPresence"
    private const val KEY_ACTIVITY_NAME = "activity_name"
    private const val KEY_ACTIVITY_NAME_MODE = "activity_name_mode"
    private const val KEY_DISCORD_CLIENT_PACKAGE = "discord_client_package"
    private const val KEY_SHOW_PAUSED = "show_paused_activity"
    private const val KEY_SHOW_ARTIST_LINE = "show_artist_line"
    private const val KEY_PRESENCE_ENABLED = "presence_enabled"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_DYNAMIC_COLOR = "dynamic_color"
    private const val KEY_ONBOARDING_COMPLETE = "onboarding_complete"
    private const val KEY_EXCLUDED_PACKAGES = "excluded_packages"

    private val mutableSettings = MutableStateFlow(AppSettings())
    val settings = mutableSettings.asStateFlow()
    private var preferences: SharedPreferences? = null

    @Synchronized
    fun initialize(context: Context) {
        if (preferences != null) return
        val store = context.applicationContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        preferences = store
        mutableSettings.value = AppSettings(
            activityName = resolveActivityName(
                savedName = store.getString(KEY_ACTIVITY_NAME, null),
                appName = context.getString(R.string.app_name)
            ),
            activityNameMode = ActivityNameMode.entries.firstOrNull {
                it.name == store.getString(KEY_ACTIVITY_NAME_MODE, null)
            } ?: ActivityNameMode.SOURCE_APP,
            discordClientPackage = store.getString(KEY_DISCORD_CLIENT_PACKAGE, "com.discord")
                ?.takeIf(String::isNotBlank)
                ?: "com.discord",
            showPausedActivity = store.getBoolean(KEY_SHOW_PAUSED, true),
            showArtistLine = store.getBoolean(KEY_SHOW_ARTIST_LINE, true),
            presenceEnabled = store.getBoolean(KEY_PRESENCE_ENABLED, true),
            themeMode = ThemeMode.entries.firstOrNull {
                it.name == store.getString(KEY_THEME_MODE, null)
            } ?: ThemeMode.SYSTEM,
            dynamicColor = store.getBoolean(KEY_DYNAMIC_COLOR, true),
            onboardingComplete = store.getBoolean(KEY_ONBOARDING_COMPLETE, false),
            excludedPackages = store.getStringSet(KEY_EXCLUDED_PACKAGES, emptySet()).orEmpty().toSet()
        )
    }

    @Synchronized
    fun setActivityName(name: String) {
        val normalized = name.trim().take(128).ifBlank { mutableSettings.value.activityName }
        update { it.copy(activityName = normalized) }
    }

    internal fun resolveActivityName(savedName: String?, appName: String): String =
        if (savedName.isNullOrBlank() || savedName == LEGACY_DEFAULT_ACTIVITY_NAME) {
            appName
        } else {
            savedName
        }

    @Synchronized
    fun setActivityNameMode(mode: ActivityNameMode) {
        update { it.copy(activityNameMode = mode) }
    }

    @Synchronized
    fun setDiscordClientPackage(packageName: String) {
        update { it.copy(discordClientPackage = packageName) }
    }

    @Synchronized
    fun setShowPausedActivity(enabled: Boolean) {
        update { it.copy(showPausedActivity = enabled) }
    }

    @Synchronized
    fun setShowArtistLine(enabled: Boolean) {
        update { it.copy(showArtistLine = enabled) }
    }

    @Synchronized
    fun setPresenceEnabled(enabled: Boolean) {
        update { it.copy(presenceEnabled = enabled) }
    }

    @Synchronized
    fun setThemeMode(mode: ThemeMode) {
        update { it.copy(themeMode = mode) }
    }

    @Synchronized
    fun setDynamicColor(enabled: Boolean) {
        update { it.copy(dynamicColor = enabled) }
    }

    @Synchronized
    fun setPackageExcluded(packageName: String, excluded: Boolean) {
        update { current ->
            val packages = current.excludedPackages.toMutableSet().apply {
                if (excluded) add(packageName) else remove(packageName)
            }
            current.copy(excludedPackages = packages)
        }
    }

    @Synchronized
    fun completeOnboarding() {
        update { it.copy(onboardingComplete = true) }
    }

    private fun update(transform: (AppSettings) -> AppSettings) {
        val store = preferences ?: return
        val next = transform(mutableSettings.value)
        if (next == mutableSettings.value) return
        mutableSettings.value = next
        store.edit()
            .putString(KEY_ACTIVITY_NAME, next.activityName)
            .putString(KEY_ACTIVITY_NAME_MODE, next.activityNameMode.name)
            .putString(KEY_DISCORD_CLIENT_PACKAGE, next.discordClientPackage)
            .putBoolean(KEY_SHOW_PAUSED, next.showPausedActivity)
            .putBoolean(KEY_SHOW_ARTIST_LINE, next.showArtistLine)
            .putBoolean(KEY_PRESENCE_ENABLED, next.presenceEnabled)
            .putString(KEY_THEME_MODE, next.themeMode.name)
            .putBoolean(KEY_DYNAMIC_COLOR, next.dynamicColor)
            .putBoolean(KEY_ONBOARDING_COMPLETE, next.onboardingComplete)
            .putStringSet(KEY_EXCLUDED_PACKAGES, next.excludedPackages.toSet())
            .apply()
    }
}

fun shouldPublishPresence(media: CurrentMedia, settings: AppSettings): Boolean =
    settings.presenceEnabled &&
        media.hasTrack &&
        media.sourcePackageName !in settings.excludedPackages &&
        (media.isPlaying || (media.isPaused && settings.showPausedActivity))
