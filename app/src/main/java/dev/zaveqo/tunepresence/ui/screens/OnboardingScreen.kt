package dev.zaveqo.tunepresence.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.ui.components.IconBubble
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    notificationAccessEnabled: Boolean,
    discordAuthorized: Boolean,
    discordAuthorizing: Boolean,
    discordErrorMessage: String?,
    batteryOptimizationDisabled: Boolean,
    isHuaweiDevice: Boolean,
    onOpenNotificationAccess: () -> Unit,
    onAuthorizeDiscord: () -> Unit,
    onOpenHuaweiSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()
    val progress = animateFloatAsState(
        targetValue = (pagerState.currentPage + 1) / 4f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "onboarding-progress"
    )
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    AnimatedVisibility(
        visible = entered,
        modifier = modifier.fillMaxSize(),
        enter = fadeIn(tween(200, easing = LinearOutSlowInEasing)) +
            slideInVertically(
                animationSpec = tween(250, easing = LinearOutSlowInEasing),
                initialOffsetY = { it / 14 }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBubble(icon = Icons.Rounded.GraphicEq, selected = true)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.onboarding_progress, pagerState.currentPage + 1),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
                userScrollEnabled = false,
                beyondViewportPageCount = 1
            ) { page ->
                OnboardingPage(
                    page = page,
                    isCurrentPage = pagerState.currentPage == page,
                    notificationAccessEnabled = notificationAccessEnabled,
                    discordAuthorized = discordAuthorized,
                    discordAuthorizing = discordAuthorizing,
                    discordErrorMessage = discordErrorMessage,
                    batteryOptimizationDisabled = batteryOptimizationDisabled,
                    isHuaweiDevice = isHuaweiDevice,
                    onOpenNotificationAccess = onOpenNotificationAccess,
                    onAuthorizeDiscord = onAuthorizeDiscord,
                    onOpenHuaweiSettings = onOpenHuaweiSettings,
                    onOpenBatterySettings = onOpenBatterySettings
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (pagerState.currentPage > 0) {
                    FilledTonalButton(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    pagerState.currentPage - 1,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        },
                        modifier = Modifier.size(60.dp),
                        shape = RoundedCornerShape(22.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.onboarding_back)
                        )
                    }
                }
                Button(
                    onClick = {
                        if (pagerState.currentPage == 3) {
                            onComplete()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    pagerState.currentPage + 1,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        }
                    },
                    enabled = when (pagerState.currentPage) {
                        1 -> notificationAccessEnabled
                        2 -> discordAuthorized
                        else -> true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Text(
                        stringResource(
                            if (pagerState.currentPage == 3) R.string.onboarding_finish
                            else R.string.onboarding_next
                        ),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.size(10.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingPage(
    page: Int,
    isCurrentPage: Boolean,
    notificationAccessEnabled: Boolean,
    discordAuthorized: Boolean,
    discordAuthorizing: Boolean,
    discordErrorMessage: String?,
    batteryOptimizationDisabled: Boolean,
    isHuaweiDevice: Boolean,
    onOpenNotificationAccess: () -> Unit,
    onAuthorizeDiscord: () -> Unit,
    onOpenHuaweiSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit
) {
    val iconScale = remember { Animatable(0.82f) }
    LaunchedEffect(page, isCurrentPage) {
        if (isCurrentPage) {
            iconScale.snapTo(0.82f)
            iconScale.animateTo(
                1f,
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = 320f
                )
            )
        }
    }
    val icon = when (page) {
        0 -> Icons.Rounded.MusicNote
        1 -> if (notificationAccessEnabled) Icons.Rounded.CheckCircle else Icons.Rounded.NotificationsActive
        2 -> if (discordAuthorized) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.Login
        else -> if (batteryOptimizationDisabled && !isHuaweiDevice) {
            Icons.Rounded.CheckCircle
        } else {
            Icons.Rounded.BatterySaver
        }
    }
    val title = when (page) {
        0 -> stringResource(R.string.onboarding_welcome_title)
        1 -> stringResource(R.string.onboarding_access_title)
        2 -> stringResource(R.string.onboarding_discord_title)
        else -> stringResource(R.string.onboarding_background_title)
    }
    val body = when (page) {
        0 -> stringResource(R.string.onboarding_welcome_body)
        1 -> stringResource(
            if (notificationAccessEnabled) R.string.onboarding_access_granted
            else R.string.onboarding_access_body
        )
        2 -> stringResource(R.string.onboarding_discord_body)
        else -> when {
            isHuaweiDevice -> stringResource(R.string.onboarding_huawei_body)
            batteryOptimizationDisabled -> stringResource(R.string.home_battery_disabled_body)
            else -> stringResource(R.string.onboarding_background_body)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 12.dp, bottom = 8.dp)
            .animateContentSize(
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = 360f
                )
            ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(116.dp)
                .scale(iconScale.value),
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp, bottomStart = 16.dp, bottomEnd = 38.dp)
        ) {
            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(58.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                lineHeight = 38.sp
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        when (page) {
            0 -> OnboardingNote(
                icon = Icons.Rounded.PrivacyTip,
                text = stringResource(R.string.privacy_note)
            )
            1 -> {
                if (!notificationAccessEnabled) {
                    OnboardingNote(
                        icon = Icons.Rounded.NotificationsActive,
                        text = stringResource(R.string.onboarding_access_needed)
                    )
                }
                if (!notificationAccessEnabled) {
                    FilledTonalButton(
                        onClick = onOpenNotificationAccess,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null)
                        Spacer(Modifier.size(10.dp))
                        Text(stringResource(R.string.onboarding_open_access))
                    }
                }
            }
            2 -> {
                OnboardingNote(
                    icon = if (discordAuthorized) Icons.Rounded.CheckCircle
                    else Icons.AutoMirrored.Rounded.Login,
                    text = when {
                        discordAuthorized ->
                            stringResource(R.string.settings_discord_authorized_summary)
                        discordAuthorizing ->
                            stringResource(R.string.settings_discord_authorizing)
                        !discordErrorMessage.isNullOrBlank() -> discordErrorMessage
                        else -> stringResource(R.string.onboarding_discord_required)
                    },
                    emphasized = discordAuthorized
                )
                if (!discordAuthorized) {
                    FilledTonalButton(
                        onClick = onAuthorizeDiscord,
                        enabled = !discordAuthorizing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        if (discordAuthorizing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null)
                        }
                        Spacer(Modifier.size(10.dp))
                        Text(
                            stringResource(
                                if (discordAuthorizing) R.string.settings_discord_authorizing
                                else R.string.settings_discord_authorize
                            )
                        )
                    }
                }
            }
            else -> {
                if (batteryOptimizationDisabled && !isHuaweiDevice) {
                    OnboardingNote(
                        icon = Icons.Rounded.CheckCircle,
                        text = stringResource(R.string.home_battery_disabled_title),
                        emphasized = true
                    )
                }
                if (isHuaweiDevice || !batteryOptimizationDisabled) {
                    FilledTonalButton(
                        onClick = if (isHuaweiDevice) onOpenHuaweiSettings else onOpenBatterySettings,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Icon(Icons.Rounded.BatterySaver, contentDescription = null)
                        Spacer(Modifier.size(10.dp))
                        Text(
                            stringResource(
                                if (isHuaweiDevice) R.string.onboarding_open_app_settings
                                else R.string.onboarding_open_battery_settings
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingNote(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    emphasized: Boolean = false
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(spring(dampingRatio = Spring.DampingRatioNoBouncy)),
        color = if (emphasized) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (emphasized) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (emphasized) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}
