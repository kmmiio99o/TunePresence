package dev.zaveqo.tunepresence.ui.screens.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.ui.components.GroupedActionRow
import dev.zaveqo.tunepresence.ui.components.GroupedRowGroup

@Composable
internal fun AboutLibrariesSection(onShowNotices: () -> Unit) {
    val uriHandler = LocalUriHandler.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AboutSectionHeading(stringResource(R.string.about_section_libraries))
        Text(
            text = stringResource(R.string.about_libraries_summary),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        AboutLibraryList()
        GroupedRowGroup(
            listOf(
                {
                    GroupedActionRow(
                        title = stringResource(R.string.about_apache_license),
                        onClick = {
                            uriHandler.openUri("https://www.apache.org/licenses/LICENSE-2.0")
                        }
                    )
                },
                {
                    GroupedActionRow(
                        title = stringResource(R.string.about_discord_sdk_docs),
                        onClick = {
                            uriHandler.openUri(
                                "https://docs.discord.com/developers/discord-social-sdk/core-concepts/mobile"
                            )
                        }
                    )
                },
                {
                    GroupedActionRow(
                        title = stringResource(R.string.about_third_party_notices),
                        onClick = onShowNotices
                    )
                }
            )
        )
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
