package dev.zaveqo.tunepresence.ui.screens.about

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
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
internal fun AboutDeveloperCard(onClick: () -> Unit) {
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

    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (val state = avatarState) {
                AvatarState.Loading -> AvatarFallback()
                is AvatarState.Loaded -> Image(
                    bitmap = state.image,
                    contentDescription = stringResource(R.string.about_avatar_description),
                    modifier = Modifier
                        .size(56.dp)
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
                    color = MaterialTheme.colorScheme.primary
                )
                if (avatarState == AvatarState.Failed) {
                    Text(
                        text = stringResource(R.string.about_avatar_unavailable),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun AvatarFallback() {
    Surface(
        modifier = Modifier.size(56.dp),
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

