package dev.zaveqo.tunepresence.ui.screens.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.ui.components.rememberPressMorphButtonShape

@Composable
internal fun AboutLibrariesSection(onShowNotices: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val apacheLicenseInteractionSource = remember { MutableInteractionSource() }
    val discordDocsInteractionSource = remember { MutableInteractionSource() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AboutSectionHeading(stringResource(R.string.about_section_libraries))
        Text(
            text = stringResource(R.string.about_libraries_summary),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = MaterialTheme.shapes.large
        ) {
            AboutLibraryList()
        }
        TextButton(
            onClick = { uriHandler.openUri("https://www.apache.org/licenses/LICENSE-2.0") },
            shape = rememberPressMorphButtonShape(apacheLicenseInteractionSource),
            interactionSource = apacheLicenseInteractionSource
        ) {
            Text(stringResource(R.string.about_apache_license))
        }
        TextButton(
            onClick = {
                uriHandler.openUri(
                    "https://docs.discord.com/developers/discord-social-sdk/core-concepts/mobile"
                )
            },
            shape = rememberPressMorphButtonShape(discordDocsInteractionSource),
            interactionSource = discordDocsInteractionSource
        ) {
            Text(stringResource(R.string.about_discord_sdk_docs))
        }
        Surface(
            onClick = onShowNotices,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = MaterialTheme.shapes.large
        ) {
            Text(
                text = stringResource(R.string.about_third_party_notices),
                modifier = Modifier.padding(18.dp),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
internal fun AboutSectionHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
    )
}
