package dev.zaveqo.tunepresence.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R

@Composable
internal fun OnboardingNavigation(
    currentPage: Int,
    notificationAccessEnabled: Boolean,
    discordAuthorized: Boolean,
    reducedMotion: Boolean,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onComplete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (reducedMotion) {
            if (currentPage > 0) {
                OnboardingBackButton(onClick = onBack)
            }
        } else {
            AnimatedVisibility(
                visible = currentPage > 0,
                enter = fadeIn(tween(150)) +
                    expandHorizontally(expandFrom = Alignment.Start),
                exit = fadeOut(tween(120)) +
                    shrinkHorizontally(shrinkTowards = Alignment.Start)
            ) {
                OnboardingBackButton(onClick = onBack)
            }
        }

        Button(
            onClick = if (currentPage == LAST_ONBOARDING_PAGE) onComplete else onNext,
            enabled = when (currentPage) {
                1 -> notificationAccessEnabled
                2 -> discordAuthorized
                else -> true
            },
            modifier = Modifier
                .weight(1f)
                .height(60.dp),
            shape = RoundedCornerShape(
                animateDpAsState(
                    targetValue = if (currentPage == LAST_ONBOARDING_PAGE) 32.dp else 24.dp,
                    animationSpec = if (reducedMotion) snap() else spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "onboarding-primary-button-shape"
                ).value
            )
        ) {
            val isFinalPage = currentPage == LAST_ONBOARDING_PAGE
            if (reducedMotion) {
                OnboardingPrimaryActionContent(isFinalPage)
            } else {
                AnimatedContent(
                    targetState = isFinalPage,
                    transitionSpec = {
                        (fadeIn(tween(160)) +
                            slideInVertically(tween(160)) { it / 4 }) togetherWith
                            (fadeOut(tween(120)) +
                                slideOutVertically(tween(120)) { -it / 4 })
                    },
                    label = "onboarding-primary-button-content"
                ) { finalPage ->
                    OnboardingPrimaryActionContent(finalPage)
                }
            }
        }
    }
}

@Composable
private fun OnboardingBackButton(onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        modifier = Modifier.size(60.dp),
        shape = MaterialTheme.shapes.large,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.onboarding_back)
        )
    }
}

@Composable
private fun OnboardingPrimaryActionContent(isFinalPage: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(
                if (isFinalPage) R.string.onboarding_finish
                else R.string.onboarding_next
            ),
            style = MaterialTheme.typography.titleMedium
        )
        Icon(
            imageVector = if (isFinalPage) {
                Icons.Rounded.CheckCircle
            } else {
                Icons.AutoMirrored.Rounded.ArrowForward
            },
            contentDescription = null
        )
    }
}

private const val LAST_ONBOARDING_PAGE = 3
