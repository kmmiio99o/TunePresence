package dev.zaveqo.tunepresence.ui.screens.update

import android.text.format.DateUtils
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.integration.github.GitHubCommit

@Composable
internal fun CommitHistoryRow(
    commit: GitHubCommit,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GitHubCommitAvatar(avatarUrl = commit.avatarUrl)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = commit.subject.ifBlank {
                    stringResource(R.string.update_history_untitled_commit, commit.shortSha)
                },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = commit.authorDisplayOrFallback(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = commit.authoredAt.toRelativeCommitTime(context),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = commit.shortSha,
            style = MaterialTheme.typography.labelMedium,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
internal fun GitHubCommit.authorDisplayOrFallback(): String =
    displayAuthor.ifBlank { stringResource(R.string.update_history_unknown_author) }

internal fun String.toRelativeCommitTime(context: android.content.Context): String {
    val time = parseCommitTime() ?: return context.getString(R.string.update_history_date_unavailable)
    return DateUtils.getRelativeTimeSpanString(context, time, false).toString()
}

internal fun String.parseCommitTime(): Long? {
    val fraction = Regex("\\.(\\d+)(?=(Z|[+-]\\d{2}:?\\d{2})$)")
        .find(this)
        ?.groupValues
        ?.get(1)
    val fractionalMillis = fraction?.padEnd(3, '0')?.take(3)?.toLongOrNull() ?: 0L
    val withoutFraction = replace(Regex("\\.\\d+(?=(Z|[+-]\\d{2}:?\\d{2})$)"), "")
    val normalized = when {
        withoutFraction.endsWith("Z") -> withoutFraction.dropLast(1) + "+0000"
        else -> Regex("([+-]\\d{2}):(\\d{2})$").replace(withoutFraction) {
            "${it.groupValues[1]}${it.groupValues[2]}"
        }
    }
    val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US).apply {
        isLenient = false
    }
    val position = ParsePosition(0)
    val parsed = parser.parse(normalized, position) ?: return null
    return (parsed.time + fractionalMillis).takeIf { position.index == normalized.length }
}
