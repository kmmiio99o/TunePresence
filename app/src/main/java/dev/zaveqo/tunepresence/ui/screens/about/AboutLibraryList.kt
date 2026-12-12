package dev.zaveqo.tunepresence.ui.screens.about

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

internal data class LibraryLicense(
    val name: String,
    val version: String,
    val license: String
)

private val runtimeLibraries = listOf(
    LibraryLicense("Discord Social SDK", "1.11", "Discord SDK terms"),
    LibraryLicense("Kotlin Standard Library", "2.5.0", "Apache-2.0"),
    LibraryLicense("AndroidX Core KTX", "1.19.1", "Apache-2.0"),
    LibraryLicense("AndroidX Activity Compose", "1.13.0", "Apache-2.0"),
    LibraryLicense("AndroidX Browser", "1.10.0", "Apache-2.0"),
    LibraryLicense("AndroidX Lifecycle Runtime KTX", "2.11.1", "Apache-2.0"),
    LibraryLicense("Jetpack Compose UI + Animation", "1.13.1", "Apache-2.0"),
    LibraryLicense("Compose Tooling Preview", "1.13.1", "Apache-2.0"),
    LibraryLicense("Material 3 for Compose", "1.5.0", "Apache-2.0"),
    LibraryLicense("Material Icons Extended", "1.7.8", "Apache-2.0")
)

@Composable
internal fun AboutLibraryList() {
    Column {
        runtimeLibraries.forEachIndexed { index, library ->
            if (index > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                )
            }
            LibraryRow(library)
        }
    }
}

@Composable
private fun LibraryRow(library: LibraryLicense) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = library.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = "${library.version} · ${library.license}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
