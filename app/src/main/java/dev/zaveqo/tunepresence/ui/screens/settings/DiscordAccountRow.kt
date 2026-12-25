package dev.zaveqo.tunepresence.ui.screens.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.integration.discord.DiscordAccountProfile

@Composable
internal fun DiscordAccountRow(
    profile: DiscordAccountProfile?,
    loading: Boolean,
    loadFailed: Boolean,
    onReauthorize: () -> Unit
) {
    SettingsRowSurface {
        ListItem(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onReauthorize),
            leadingContent = {
                val avatar = profile?.avatar
                if (avatar != null) {
                    Image(
                        bitmap = avatar.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.size(48.dp).clip(CircleShape)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            supportingContent = {
                Text(
                    text = when {
                        profile != null -> "@${profile.username}"
                        loading -> stringResource(R.string.settings_discord_authorized_summary)
                        loadFailed -> stringResource(R.string.settings_discord_profile_unavailable)
                        else -> stringResource(R.string.settings_discord_authorized_summary)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingContent = {
                when {
                    loading -> CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp
                    )
                    else -> Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        ) {
            Text(
                text = profile?.displayName ?: profile?.username
                ?: stringResource(R.string.settings_discord_authorized),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
