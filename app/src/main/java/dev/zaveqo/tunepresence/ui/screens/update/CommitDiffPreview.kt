package dev.zaveqo.tunepresence.ui.screens.update

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.integration.github.CommitDiffLine
import dev.zaveqo.tunepresence.integration.github.CommitDiffLineKind
import dev.zaveqo.tunepresence.integration.github.GitHubCommitFile
import dev.zaveqo.tunepresence.integration.github.parseCommitPatch
import androidx.compose.ui.res.stringResource

@Composable
internal fun CommitChangeSummary(
    fileCount: Int,
    additions: Int,
    deletions: Int
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.update_history_files_changed, fileCount),
            style = MaterialTheme.typography.titleMedium
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DiffCountCard(
                count = additions,
                label = stringResource(R.string.update_history_status_added),
                background = MaterialTheme.colorScheme.tertiaryContainer,
                foreground = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f)
            )
            DiffCountCard(
                count = deletions,
                label = stringResource(R.string.update_history_status_removed),
                background = MaterialTheme.colorScheme.errorContainer,
                foreground = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DiffCountCard(
    count: Int,
    label: String,
    background: androidx.compose.ui.graphics.Color,
    foreground: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = background,
        contentColor = foreground,
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
internal fun CommitDiffFileCard(file: GitHubCommitFile) {
    val lines = file.patch?.let(::parseCommitPatch).orEmpty()
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = file.path,
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = file.status.toLocalizedFileStatus(),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(
                            R.string.update_history_file_change_summary,
                            file.additions,
                            file.deletions
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (lines.isEmpty()) {
                Text(
                    text = stringResource(R.string.update_history_no_patch),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = MaterialTheme.shapes.large
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            lines.forEach { line -> CommitDiffLineRow(line) }
                        }
                    }
                }
            }
            if (file.patchTruncated) {
                Text(
                    text = stringResource(R.string.update_history_diff_truncated),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CommitDiffLineRow(line: CommitDiffLine) {
    val (background, foreground) = when (line.kind) {
        CommitDiffLineKind.ADDITION -> MaterialTheme.colorScheme.tertiaryContainer to
            MaterialTheme.colorScheme.onTertiaryContainer
        CommitDiffLineKind.DELETION -> MaterialTheme.colorScheme.errorContainer to
            MaterialTheme.colorScheme.onErrorContainer
        CommitDiffLineKind.METADATA -> MaterialTheme.colorScheme.secondaryContainer to
            MaterialTheme.colorScheme.onSecondaryContainer
        CommitDiffLineKind.CONTEXT -> MaterialTheme.colorScheme.surfaceContainerLowest to
            MaterialTheme.colorScheme.onSurfaceVariant
    }

    if (line.kind == CommitDiffLineKind.METADATA) {
        Text(
            text = line.text,
            modifier = Modifier
                .fillMaxWidth()
                .background(background)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            color = foreground,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(background),
            verticalAlignment = Alignment.Top
        ) {
            DiffLineNumber(line.oldLineNumber, foreground)
            DiffLineNumber(line.newLineNumber, foreground)
            Text(
                text = line.kind.marker,
                modifier = Modifier
                    .width(20.dp)
                    .padding(vertical = 4.dp),
                color = foreground,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = line.text,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp, top = 4.dp, bottom = 4.dp),
                color = foreground,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun DiffLineNumber(number: Int?, color: androidx.compose.ui.graphics.Color) {
    Text(
        text = number?.toString().orEmpty(),
        modifier = Modifier
            .width(32.dp)
            .padding(vertical = 4.dp),
        color = color,
        fontFamily = FontFamily.Monospace,
        fontSize = 10.sp,
        lineHeight = 16.sp,
        textAlign = TextAlign.Center
    )
}

private val CommitDiffLineKind.marker: String
    get() = when (this) {
        CommitDiffLineKind.ADDITION -> "+"
        CommitDiffLineKind.DELETION -> "−"
        CommitDiffLineKind.CONTEXT,
        CommitDiffLineKind.METADATA -> ""
    }

@Composable
private fun String.toLocalizedFileStatus(): String {
    val resource = when (lowercase()) {
        "added" -> R.string.update_history_status_added
        "removed" -> R.string.update_history_status_removed
        "modified" -> R.string.update_history_status_modified
        "renamed" -> R.string.update_history_status_renamed
        else -> R.string.update_history_status_changed
    }
    return stringResource(resource)
}
