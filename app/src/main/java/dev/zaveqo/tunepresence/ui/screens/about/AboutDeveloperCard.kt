package dev.zaveqo.tunepresence.ui.screens.about

import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.ui.components.GroupedRowSurface
import dev.zaveqo.tunepresence.ui.rememberSystemReducedMotionEnabled
import java.io.IOException
import org.json.JSONException

private const val TAG = "TunePresenceAbout"

private sealed interface AvatarState {
    data object Loading : AvatarState
    data class Loaded(val image: ImageBitmap) : AvatarState
    data object Failed : AvatarState
}

@Volatile
private var cachedGithubAvatar: ImageBitmap? = null

@Composable
internal fun AboutDeveloperCard(
    onSponsor: () -> Unit,
    onGitHub: () -> Unit
) {
    val reducedMotion = rememberSystemReducedMotionEnabled()
    val avatarState by produceState<AvatarState>(initialValue = AvatarState.Loading) {
        val cached = cachedGithubAvatar
        value = if (cached != null) {
            AvatarState.Loaded(cached)
        } else {
            try {
                val image = fetchGithubAvatar()
                cachedGithubAvatar = image
                AvatarState.Loaded(image)
            } catch (error: IOException) {
                Log.w(TAG, "Could not fetch the GitHub developer avatar", error)
                AvatarState.Failed
            } catch (error: JSONException) {
                Log.w(TAG, "GitHub returned invalid profile data for the developer avatar", error)
                AvatarState.Failed
            }
        }
    }

    GroupedRowSurface(color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (val state = avatarState) {
                AvatarState.Loading -> AvatarFallback()
                is AvatarState.Loaded -> Image(
                    bitmap = state.image,
                    contentDescription = stringResource(R.string.about_avatar_description),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                AvatarState.Failed -> AvatarFallback()
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "kmmiio99o",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                if (avatarState == AvatarState.Failed) {
                    Text(
                        text = stringResource(R.string.about_avatar_unavailable),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        maxLines = 1
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MorphingAboutIconButton(
                    description = stringResource(R.string.about_sponsor_action_description),
                    idleIcon = Icons.Outlined.FavoriteBorder,
                    pressedIcon = Icons.Rounded.Favorite,
                    reducedMotion = reducedMotion,
                    onClick = onSponsor
                )
                MorphingAboutIconButton(
                    description = stringResource(R.string.about_github_action_description),
                    idleIcon = Icons.Outlined.Code,
                    pressedIcon = Icons.AutoMirrored.Outlined.OpenInNew,
                    reducedMotion = reducedMotion,
                    onClick = onGitHub
                )
            }
        }
    }
}

@Composable
private fun MorphingAboutIconButton(
    description: String,
    idleIcon: ImageVector,
    pressedIcon: ImageVector,
    reducedMotion: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    FilledTonalIconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp),
        shapes = IconButtonDefaults.shapes(),
        interactionSource = interactionSource
    ) {
        AnimatedContent(
            targetState = pressed,
            transitionSpec = {
                if (reducedMotion) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    (
                        fadeIn(tween(130, easing = FastOutSlowInEasing)) +
                            scaleIn(
                                initialScale = 0.65f,
                                animationSpec = tween(180, easing = FastOutSlowInEasing)
                            )
                        ) togetherWith
                        (
                            fadeOut(tween(90)) +
                                scaleOut(targetScale = 0.65f, animationSpec = tween(90))
                        )
                }
            },
            label = "about-action-icon"
        ) { isPressed ->
            Icon(
                imageVector = if (isPressed) pressedIcon else idleIcon,
                contentDescription = description
            )
        }
    }
}

@Composable
private fun AvatarFallback() {
    Surface(
        modifier = Modifier.size(48.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

