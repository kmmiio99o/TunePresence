package dev.zaveqo.tunepresence.ui.screens.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.ui.components.IconBubble
import dev.zaveqo.tunepresence.ui.rememberSystemReducedMotionEnabled
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    notificationAccessEnabled: Boolean,
    updateNotificationsEnabled: Boolean,
    discordAuthorized: Boolean,
    discordAuthorizing: Boolean,
    discordErrorMessage: String?,
    batteryOptimizationDisabled: Boolean,
    isHuaweiDevice: Boolean,
    onOpenNotificationAccess: () -> Unit,
    onManageUpdateNotifications: () -> Unit,
    onAuthorizeDiscord: () -> Unit,
    onOpenHuaweiSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    brandMarkModifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { 5 })
    val scope = rememberCoroutineScope()
    val reducedMotion = rememberSystemReducedMotionEnabled()
    val progress = animateFloatAsState(
        targetValue = (pagerState.currentPage + 1) / 5f,
        animationSpec = if (reducedMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "onboarding-progress"
    )
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    fun navigateToPage(page: Int) {
        scope.launch {
            if (reducedMotion) {
                pagerState.scrollToPage(page)
            } else {
                pagerState.animateScrollToPage(
                    page,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }
    }

    AnimatedVisibility(
        visible = entered || reducedMotion,
        modifier = modifier.fillMaxSize(),
        enter = if (reducedMotion) {
            EnterTransition.None
        } else {
            fadeIn(tween(200, easing = LinearOutSlowInEasing)) +
                slideInVertically(
                    animationSpec = tween(250, easing = LinearOutSlowInEasing),
                    initialOffsetY = { it / 14 }
                )
        }
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconBubble(
                        icon = Icons.Rounded.GraphicEq,
                        selected = true,
                        modifier = brandMarkModifier,
                        shape = RoundedCornerShape(12.dp)
                    )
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
                            text = stringResource(
                                R.string.onboarding_progress,
                                pagerState.currentPage + 1
                            ),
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
                        reducedMotion = reducedMotion,
                        notificationAccessEnabled = notificationAccessEnabled,
                        updateNotificationsEnabled = updateNotificationsEnabled,
                        discordAuthorized = discordAuthorized,
                        discordAuthorizing = discordAuthorizing,
                        discordErrorMessage = discordErrorMessage,
                        batteryOptimizationDisabled = batteryOptimizationDisabled,
                        isHuaweiDevice = isHuaweiDevice,
                        onOpenNotificationAccess = onOpenNotificationAccess,
                        onManageUpdateNotifications = onManageUpdateNotifications,
                        onAuthorizeDiscord = onAuthorizeDiscord,
                        onOpenHuaweiSettings = onOpenHuaweiSettings,
                        onOpenBatterySettings = onOpenBatterySettings
                    )
                }

                OnboardingNavigation(
                    currentPage = pagerState.currentPage,
                    notificationAccessEnabled = notificationAccessEnabled,
                    discordAuthorized = discordAuthorized,
                    reducedMotion = reducedMotion,
                    onBack = { navigateToPage(pagerState.currentPage - 1) },
                    onNext = { navigateToPage(pagerState.currentPage + 1) },
                    onComplete = onComplete
                )
            }
        }
    }
}
