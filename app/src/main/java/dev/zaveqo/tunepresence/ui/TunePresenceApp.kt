package dev.zaveqo.tunepresence.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.PredictiveBackHandler
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.data.AppSettingsStore
import dev.zaveqo.tunepresence.data.MediaPresenceStore
import dev.zaveqo.tunepresence.data.MediaTransportStore
import dev.zaveqo.tunepresence.integration.discord.DiscordPresencePublisher
import dev.zaveqo.tunepresence.integration.update.AppUpdateNotifications
import dev.zaveqo.tunepresence.integration.update.UpdateNotificationAction
import dev.zaveqo.tunepresence.service.NotificationAccess
import dev.zaveqo.tunepresence.service.GlobalPresenceTileService
import dev.zaveqo.tunepresence.ui.screens.about.AboutScreen
import dev.zaveqo.tunepresence.ui.screens.excludedapps.ExcludedAppsScreen
import dev.zaveqo.tunepresence.ui.screens.home.HomeScreen
import dev.zaveqo.tunepresence.ui.screens.onboarding.OnboardingScreen
import dev.zaveqo.tunepresence.ui.screens.settings.AccessSettingsScreen
import dev.zaveqo.tunepresence.ui.screens.settings.AppearanceSettingsScreen
import dev.zaveqo.tunepresence.ui.screens.settings.DiscordSettingsScreen
import dev.zaveqo.tunepresence.ui.screens.settings.PresenceSettingsScreen
import dev.zaveqo.tunepresence.ui.screens.settings.SettingsScreen
import dev.zaveqo.tunepresence.ui.screens.settings.SettingsSubpage
import dev.zaveqo.tunepresence.ui.screens.update.UpdatesScreen
import dev.zaveqo.tunepresence.ui.screens.update.rememberUpdateAvailability
import dev.zaveqo.tunepresence.ui.components.LaunchRevealOverlay
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
@OptIn(ExperimentalSharedTransitionApi::class)
fun TunePresenceApp(
    updateNotificationAction: UpdateNotificationAction? = null,
    showLaunchReveal: Boolean = false,
    onLaunchRevealFinished: () -> Unit = {},
    onUpdateNotificationActionHandled: (UpdateNotificationAction) -> Unit = {}
) {
    val context = LocalContext.current
    val media by MediaPresenceStore.media.collectAsState()
    val mediaControls by MediaTransportStore.actions.collectAsState()
    val settings by AppSettingsStore.settings.collectAsState()
    val discordStatus by DiscordPresencePublisher.status.collectAsState()
    var notificationAccess by remember { mutableStateOf(NotificationAccess.isEnabled(context)) }
    var updateNotificationsEnabled by remember {
        mutableStateOf(AppUpdateNotifications.canPostNotifications(context))
    }
    val updateNotificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        updateNotificationsEnabled = AppUpdateNotifications.canPostNotifications(context)
    }
    var batteryOptimizationDisabled by remember {
        mutableStateOf(isBatteryOptimizationDisabled(context))
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showingAbout by remember { mutableStateOf(false) }
    var showingUpdates by remember { mutableStateOf(false) }
    var settingsSubpage by remember { mutableStateOf<SettingsSubpage?>(null) }
    val updateAvailability = rememberUpdateAvailability(settings.onboardingComplete)
    var activeUpdateNotificationAction by remember {
        mutableStateOf<UpdateNotificationAction?>(null)
    }
    val aboutBackProgress = remember { Animatable(0f) }
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
    val reducedMotion = rememberSystemReducedMotionEnabled()
    LaunchedEffect(updateNotificationAction, settings.onboardingComplete) {
        if (updateNotificationAction != null && settings.onboardingComplete) {
            activeUpdateNotificationAction = updateNotificationAction
            selectedTab = 1
            showingAbout = false
            settingsSubpage = null
            aboutBackProgress.snapTo(if (reducedMotion) 0f else 1f)
            showingUpdates = true
            if (!reducedMotion) {
                aboutBackProgress.animateTo(
                    0f,
                    tween(250, easing = LinearOutSlowInEasing)
                )
            }
        }
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    val isHuaweiDevice = remember {
        Build.MANUFACTURER.lowercase(Locale.ROOT) in setOf("huawei", "honor")
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationAccess = NotificationAccess.isEnabled(context)
                updateNotificationsEnabled = AppUpdateNotifications.canPostNotifications(context)
                batteryOptimizationDisabled = isBatteryOptimizationDisabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(media, settings) {
        DiscordPresencePublisher.publish(media)
    }
    LaunchedEffect(settings.presenceEnabled) {
        GlobalPresenceTileService.requestRefresh(context)
    }
    PredictiveBackHandler(
        enabled = selectedTab == 1 &&
            (showingAbout || showingUpdates || settingsSubpage != null)
    ) { progress ->
        try {
            progress.collect { backEvent ->
                aboutBackProgress.snapTo(backEvent.progress)
            }
            if (reducedMotion) {
                aboutBackProgress.snapTo(1f)
            } else {
                aboutBackProgress.animateTo(1f, tween(180, easing = FastOutLinearInEasing))
            }
            showingAbout = false
            showingUpdates = false
            settingsSubpage = null
        } catch (cancelled: CancellationException) {
            withContext(NonCancellable) {
                if (reducedMotion) {
                    aboutBackProgress.snapTo(0f)
                } else {
                    aboutBackProgress.animateTo(
                        0f,
                        spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
            }
            throw cancelled
        }
    }

    fun openAbout() {
        coroutineScope.launch {
            aboutBackProgress.snapTo(if (reducedMotion) 0f else 1f)
            showingUpdates = false
            settingsSubpage = null
            showingAbout = true
            if (!reducedMotion) {
                aboutBackProgress.animateTo(
                    0f,
                    tween(250, easing = LinearOutSlowInEasing)
                )
            }
        }
    }

    fun openUpdates() {
        coroutineScope.launch {
            aboutBackProgress.snapTo(if (reducedMotion) 0f else 1f)
            showingAbout = false
            settingsSubpage = null
            showingUpdates = true
            if (!reducedMotion) {
                aboutBackProgress.animateTo(
                    0f,
                    tween(250, easing = LinearOutSlowInEasing)
                )
            }
        }
    }

    fun closeSettingsSubpage() {
        coroutineScope.launch {
            if (reducedMotion) {
                aboutBackProgress.snapTo(1f)
            } else {
                aboutBackProgress.animateTo(1f, tween(180, easing = FastOutLinearInEasing))
            }
            showingAbout = false
            showingUpdates = false
            settingsSubpage = null
        }
    }

    fun openSettingsSubpage(subpage: SettingsSubpage) {
        coroutineScope.launch {
            aboutBackProgress.snapTo(if (reducedMotion) 0f else 1f)
            showingAbout = false
            showingUpdates = false
            settingsSubpage = subpage
            if (!reducedMotion) {
                aboutBackProgress.animateTo(
                    0f,
                    tween(250, easing = LinearOutSlowInEasing)
                )
            }
        }
    }

    fun openHuaweiLaunchSettings() {
        val packageName = if (Build.MANUFACTURER.equals("honor", ignoreCase = true)) {
            "com.hihonor.systemmanager"
        } else {
            "com.huawei.systemmanager"
        }
        val intent = Intent().setComponent(
            ComponentName(
                packageName,
                "$packageName.startupmgr.ui.StartupNormalAppListActivity"
            )
        )
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            openAppSettings(context)
        }
    }

    fun openBatterySettings() {
        val requestIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        } else {
            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        }
        try {
            context.startActivity(requestIntent)
        } catch (_: ActivityNotFoundException) {
            try {
                context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            } catch (_: ActivityNotFoundException) {
                openAppSettings(context)
            }
        }
    }

    fun manageUpdateNotifications() {
        val runtimePermissionMissing =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
        if (runtimePermissionMissing) {
            updateNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            openNotificationSettings(context)
        }
    }

    LaunchedEffect(showLaunchReveal, reducedMotion) {
        if (showLaunchReveal && reducedMotion) onLaunchRevealFinished()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        SharedTransitionLayout {
            AnimatedContent(
                targetState = settings.onboardingComplete,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(tween(100)) togetherWith fadeOut(tween(100))
                    } else {
                        (fadeIn(tween(260, easing = LinearOutSlowInEasing)) +
                            scaleIn(
                                initialScale = 0.96f,
                                animationSpec = tween(300, easing = LinearOutSlowInEasing)
                            )) togetherWith
                            (fadeOut(tween(180, easing = FastOutLinearInEasing)) +
                                scaleOut(
                                    targetScale = 0.98f,
                                    animationSpec = tween(180, easing = FastOutLinearInEasing)
                                ))
                    }
                },
                modifier = Modifier.fillMaxSize(),
                label = "onboarding-home-transition"
            ) { onboardingComplete ->
                val brandMarkModifier = if (reducedMotion) {
                    Modifier
                } else {
                    Modifier.sharedElement(
                        sharedContentState = rememberSharedContentState("tune-presence-mark"),
                        animatedVisibilityScope = this@AnimatedContent
                    )
                }

                if (!onboardingComplete) {
                    OnboardingScreen(
                        notificationAccessEnabled = notificationAccess,
                        discordAuthorized = discordStatus.authorized,
                        discordAuthorizing = discordStatus.authorizing,
                        discordErrorMessage = discordStatus.errorMessage,
                        updateNotificationsEnabled = updateNotificationsEnabled,
                        batteryOptimizationDisabled = batteryOptimizationDisabled,
                        isHuaweiDevice = isHuaweiDevice,
                        onOpenNotificationAccess = {
                            context.startActivity(
                                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                            )
                        },
                        onManageUpdateNotifications = ::manageUpdateNotifications,
                        onAuthorizeDiscord = DiscordPresencePublisher::authorize,
                        onOpenHuaweiSettings = ::openHuaweiLaunchSettings,
                        onOpenBatterySettings = ::openBatterySettings,
                        onComplete = AppSettingsStore::completeOnboarding,
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .windowInsetsPadding(WindowInsets.navigationBars),
                        brandMarkModifier = brandMarkModifier
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                if (reducedMotion) {
                                    fadeIn(tween(100)) togetherWith fadeOut(tween(100))
                                } else {
                                    val direction = if (targetState > initialState) 1 else -1
                                    (fadeIn(tween(250, easing = LinearOutSlowInEasing)) +
                                        slideInHorizontally(
                                            animationSpec = tween(
                                                250,
                                                easing = LinearOutSlowInEasing
                                            ),
                                            initialOffsetX = { it / 16 * direction }
                                        )) togetherWith
                                        (fadeOut(tween(200, easing = FastOutLinearInEasing)) +
                                            slideOutHorizontally(
                                                animationSpec = tween(
                                                    200,
                                                    easing = FastOutLinearInEasing
                                                ),
                                                targetOffsetX = { -it / 16 * direction }
                                            ))
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                            label = "main-page-transition"
                        ) { tab ->
                            when (tab) {
                                0 -> HomeScreen(
                                    media = media,
                                    mediaControls = mediaControls,
                                    notificationAccessEnabled = notificationAccess,
                                    onOpenNotificationAccess = {
                                        context.startActivity(
                                            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                        )
                                    },
                                    batteryOptimizationDisabled = batteryOptimizationDisabled,
                                    onManageBatteryOptimization = ::openBatterySettings,
                                    modifier = Modifier.fillMaxSize()
                                )
                                1 -> {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        SettingsScreen(
                                            settings = settings,
                                            discordStatus = discordStatus,
                                            notificationAccessEnabled = notificationAccess,
                                            updateVersionName = updateAvailability.release?.versionName,
                                            onOpenSubpage = ::openSettingsSubpage,
                                            onOpenAbout = ::openAbout,
                                            onOpenUpdates = ::openUpdates,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        val settingsSubpageModifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer {
                                                translationX =
                                                    size.width * aboutBackProgress.value
                                            }
                                        when (settingsSubpage) {
                                            SettingsSubpage.PRESENCE -> PresenceSettingsScreen(
                                                settings = settings,
                                                onBack = ::closeSettingsSubpage,
                                                onPresenceEnabledChange =
                                                    DiscordPresencePublisher::setPresenceEnabled,
                                                onPausedActivityChange =
                                                    AppSettingsStore::setShowPausedActivity,
                                                onShowArtistLineChange =
                                                    AppSettingsStore::setShowArtistLine,
                                                onActivityNameModeChange =
                                                    AppSettingsStore::setActivityNameMode,
                                                onActivityNameSave =
                                                    AppSettingsStore::setActivityName,
                                                modifier = settingsSubpageModifier
                                            )
                                            SettingsSubpage.DISCORD -> DiscordSettingsScreen(
                                                settings = settings,
                                                discordStatus = discordStatus,
                                                onBack = ::closeSettingsSubpage,
                                                onDiscordClientChange =
                                                    DiscordPresencePublisher::setDiscordClientPackage,
                                                onAuthorizeDiscord =
                                                    DiscordPresencePublisher::authorize,
                                                modifier = settingsSubpageModifier
                                            )
                                            SettingsSubpage.APPEARANCE -> AppearanceSettingsScreen(
                                                settings = settings,
                                                onBack = ::closeSettingsSubpage,
                                                onThemeModeChange =
                                                    AppSettingsStore::setThemeMode,
                                                onDynamicColorChange =
                                                    AppSettingsStore::setDynamicColor,
                                                modifier = settingsSubpageModifier
                                            )
                                            SettingsSubpage.ACCESS -> AccessSettingsScreen(
                                                onBack = ::closeSettingsSubpage,
                                                notificationAccessEnabled = notificationAccess,
                                                updateNotificationsEnabled = updateNotificationsEnabled,
                                                batteryOptimizationDisabled =
                                                    batteryOptimizationDisabled,
                                                isHuaweiDevice = isHuaweiDevice,
                                                onManageNotificationAccess = {
                                                    context.startActivity(
                                                        Intent(
                                                            Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
                                                        )
                                                    )
                                                },
                                                onManageUpdateNotifications =
                                                    ::manageUpdateNotifications,
                                                onOpenHuaweiSettings = ::openHuaweiLaunchSettings,
                                                onOpenBatterySettings = ::openBatterySettings,
                                                modifier = settingsSubpageModifier
                                            )
                                            null -> Unit
                                        }
                                        if (showingAbout) {
                                            AboutScreen(
                                                onBack = ::closeSettingsSubpage,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .graphicsLayer {
                                                        translationX =
                                                            size.width * aboutBackProgress.value
                                                    }
                                            )
                                        }
                                        if (showingUpdates) {
                                            UpdatesScreen(
                                                onBack = ::closeSettingsSubpage,
                                                onUpdateAvailabilityChanged =
                                                    updateAvailability.onChecked,
                                                notificationAction = activeUpdateNotificationAction,
                                                onNotificationActionHandled = { handled ->
                                                    if (activeUpdateNotificationAction == handled) {
                                                        activeUpdateNotificationAction = null
                                                        onUpdateNotificationActionHandled(handled)
                                                    }
                                                },
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .graphicsLayer {
                                                        translationX =
                                                            size.width * aboutBackProgress.value
                                                    }
                                            )
                                        }
                                    }
                                }
                                else -> ExcludedAppsScreen(
                                    excludedPackages = settings.excludedPackages,
                                    onPackageExcludedChange = AppSettingsStore::setPackageExcluded,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        AppBottomBar(
                            visible = !showingAbout && !showingUpdates && settingsSubpage == null,
                            selectedTab = selectedTab,
                            updateAvailable = updateAvailability.release != null,
                            reducedMotion = reducedMotion,
                            modifier = Modifier.align(Alignment.BottomCenter),
                            onSelectTab = { tab ->
                                selectedTab = tab
                                showingAbout = false
                                showingUpdates = false
                                settingsSubpage = null
                            }
                        )
                    }
                }
            }
            if (showLaunchReveal && !reducedMotion) {
                LaunchRevealOverlay(
                    onFinished = onLaunchRevealFinished,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

private fun openAppSettings(context: android.content.Context) {
    context.startActivity(
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        )
    )
}

private fun openNotificationSettings(context: android.content.Context) {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    } else {
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        )
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        openAppSettings(context)
    }
}

private fun isBatteryOptimizationDisabled(context: android.content.Context): Boolean =
    context.getSystemService(PowerManager::class.java)
        .isIgnoringBatteryOptimizations(context.packageName)
