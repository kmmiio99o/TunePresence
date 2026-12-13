package dev.zaveqo.tunepresence.ui

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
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
import dev.zaveqo.tunepresence.integration.update.UpdateNotificationAction
import dev.zaveqo.tunepresence.service.NotificationAccess
import dev.zaveqo.tunepresence.service.GlobalPresenceTileService
import dev.zaveqo.tunepresence.ui.screens.about.AboutScreen
import dev.zaveqo.tunepresence.ui.screens.excludedapps.ExcludedAppsScreen
import dev.zaveqo.tunepresence.ui.screens.home.HomeScreen
import dev.zaveqo.tunepresence.ui.screens.onboarding.OnboardingScreen
import dev.zaveqo.tunepresence.ui.screens.settings.SettingsScreen
import dev.zaveqo.tunepresence.ui.screens.update.UpdatesScreen
import dev.zaveqo.tunepresence.ui.screens.update.rememberUpdateAvailability
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun TunePresenceApp(
    updateNotificationAction: UpdateNotificationAction? = null,
    onUpdateNotificationActionHandled: (UpdateNotificationAction) -> Unit = {}
) {
    val context = LocalContext.current
    val media by MediaPresenceStore.media.collectAsState()
    val mediaControls by MediaTransportStore.actions.collectAsState()
    val settings by AppSettingsStore.settings.collectAsState()
    val discordStatus by DiscordPresencePublisher.status.collectAsState()
    var notificationAccess by remember { mutableStateOf(NotificationAccess.isEnabled(context)) }
    var batteryOptimizationDisabled by remember {
        mutableStateOf(isBatteryOptimizationDisabled(context))
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showingAbout by remember { mutableStateOf(false) }
    var showingUpdates by remember { mutableStateOf(false) }
    val updateAvailability = rememberUpdateAvailability(settings.onboardingComplete)
    var activeUpdateNotificationAction by remember {
        mutableStateOf<UpdateNotificationAction?>(null)
    }
    val aboutBackProgress = remember { Animatable(0f) }
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
    val reducedMotion = rememberSystemReducedMotionEnabled()
    var launchRevealComplete by remember(reducedMotion) {
        mutableStateOf(reducedMotion)
    }
    LaunchedEffect(reducedMotion) {
        launchRevealComplete = true
    }
    LaunchedEffect(updateNotificationAction, settings.onboardingComplete) {
        if (updateNotificationAction != null && settings.onboardingComplete) {
            activeUpdateNotificationAction = updateNotificationAction
            selectedTab = 1
            showingAbout = false
            showingUpdates = true
        }
    }
    val launchAlpha by animateFloatAsState(
        targetValue = if (launchRevealComplete) 1f else 0.84f,
        animationSpec = tween(420, easing = LinearOutSlowInEasing),
        label = "launch-reveal-alpha"
    )
    val launchScale by animateFloatAsState(
        targetValue = if (launchRevealComplete) 1f else 0.98f,
        animationSpec = tween(420, easing = LinearOutSlowInEasing),
        label = "launch-reveal-scale"
    )
    val launchOffset by animateFloatAsState(
        targetValue = if (launchRevealComplete) 0f else 8f,
        animationSpec = tween(420, easing = LinearOutSlowInEasing),
        label = "launch-reveal-offset"
    )
    val lifecycleOwner = LocalLifecycleOwner.current
    val isHuaweiDevice = remember {
        Build.MANUFACTURER.lowercase(Locale.ROOT) in setOf("huawei", "honor")
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationAccess = NotificationAccess.isEnabled(context)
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
        enabled = selectedTab == 1 && (showingAbout || showingUpdates)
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
            aboutBackProgress.snapTo(0f)
            showingUpdates = false
            showingAbout = true
        }
    }

    fun openUpdates() {
        coroutineScope.launch {
            aboutBackProgress.snapTo(0f)
            showingAbout = false
            showingUpdates = true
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

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = launchAlpha
                scaleX = launchScale
                scaleY = launchScale
                translationY = launchOffset * density
            },
        color = MaterialTheme.colorScheme.surface
    ) {
        if (!settings.onboardingComplete) {
            OnboardingScreen(
                notificationAccessEnabled = notificationAccess,
                discordAuthorized = discordStatus.authorized,
                discordAuthorizing = discordStatus.authorizing,
                discordErrorMessage = discordStatus.errorMessage,
                batteryOptimizationDisabled = batteryOptimizationDisabled,
                isHuaweiDevice = isHuaweiDevice,
                onOpenNotificationAccess = {
                    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                },
                onAuthorizeDiscord = DiscordPresencePublisher::authorize,
                onOpenHuaweiSettings = ::openHuaweiLaunchSettings,
                onOpenBatterySettings = ::openBatterySettings,
                onComplete = AppSettingsStore::completeOnboarding,
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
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
                                    animationSpec = tween(250, easing = LinearOutSlowInEasing),
                                    initialOffsetX = { it / 16 * direction }
                                )) togetherWith
                                (fadeOut(tween(200, easing = FastOutLinearInEasing)) +
                                    slideOutHorizontally(
                                        animationSpec = tween(200, easing = FastOutLinearInEasing),
                                        targetOffsetX = { -it / 16 * direction }
                                    ))
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    label = "main-page-transition"
                ) { tab ->
                    when (tab) {
                        0 -> {
                            HomeScreen(
                                media = media,
                                mediaControls = mediaControls,
                                batteryOptimizationDisabled = batteryOptimizationDisabled,
                                onManageBatteryOptimization = ::openBatterySettings,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        1 -> {
                            Box(modifier = Modifier.fillMaxSize()) {
                                SettingsScreen(
                                    settings = settings,
                                    discordStatus = discordStatus,
                                    notificationAccessEnabled = notificationAccess,
                                    batteryOptimizationDisabled = batteryOptimizationDisabled,
                                    isHuaweiDevice = isHuaweiDevice,
                                    onActivityNameSave = AppSettingsStore::setActivityName,
                                    onActivityNameModeChange = AppSettingsStore::setActivityNameMode,
                                    onDiscordClientChange = DiscordPresencePublisher::setDiscordClientPackage,
                                    onAuthorizeDiscord = DiscordPresencePublisher::authorize,
                                    onPausedActivityChange = AppSettingsStore::setShowPausedActivity,
                                    onPresenceEnabledChange = DiscordPresencePublisher::setPresenceEnabled,
                                    onOpenAbout = ::openAbout,
                                    onOpenUpdates = ::openUpdates,
                                    updateVersionName = updateAvailability.release?.versionName,
                                    onManageNotificationAccess = {
                                        context.startActivity(
                                            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                        )
                                    },
                                    onOpenHuaweiSettings = ::openHuaweiLaunchSettings,
                                    onOpenBatterySettings = ::openBatterySettings,
                                    modifier = Modifier.fillMaxSize()
                                )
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
                                        onUpdateAvailabilityChanged = updateAvailability.onChecked,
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
                    visible = !showingAbout && !showingUpdates,
                    selectedTab = selectedTab,
                    updateAvailable = updateAvailability.release != null,
                    reducedMotion = reducedMotion,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    onSelectTab = { tab ->
                        selectedTab = tab
                        showingAbout = false
                        showingUpdates = false
                    }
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

private fun isBatteryOptimizationDisabled(context: android.content.Context): Boolean =
    context.getSystemService(PowerManager::class.java)
        .isIgnoringBatteryOptimizations(context.packageName)
