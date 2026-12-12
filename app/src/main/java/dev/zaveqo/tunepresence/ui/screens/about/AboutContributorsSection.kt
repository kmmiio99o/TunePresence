package dev.zaveqo.tunepresence.ui.screens.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R

internal data class AboutContributor(val name: String)

internal val ABOUT_CONTRIBUTORS = emptyList<AboutContributor>()

@Composable
internal fun AboutContributorsSection(contributors: List<AboutContributor>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AboutSectionHeading(stringResource(R.string.about_section_contributors))
        contributors.forEach { contributor ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = MaterialTheme.shapes.large
            ) {
                Text(
                    text = contributor.name,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
