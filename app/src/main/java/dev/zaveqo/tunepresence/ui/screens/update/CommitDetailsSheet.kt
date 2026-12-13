package dev.zaveqo.tunepresence.ui.screens.update

import android.text.format.DateUtils
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.integration.github.GitHubCommit
import dev.zaveqo.tunepresence.integration.github.GitHubCommitDetails
import dev.zaveqo.tunepresence.integration.github.GitHubCommitRepository
import dev.zaveqo.tunepresence.integration.github.GitHubHistoryException
import dev.zaveqo.tunepresence.integration.github.GitHubHistoryFailure
import dev.zaveqo.tunepresence.ui.components.rememberPressMorphButtonShape
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
internal fun CommitDetailsSheet(
    commit: GitHubCommit,
    repository: GitHubCommitRepository,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    var retryRequest by remember(commit.sha) { mutableIntStateOf(0) }
    var state by remember(commit.sha) {
        mutableStateOf(CommitDetailsUiState(isLoading = true))
    }
    val buttonInteractionSource = remember { MutableInteractionSource() }

    LaunchedEffect(commit.sha, retryRequest) {
        state = state.copy(isLoading = true, failure = null)
        try {
            state = CommitDetailsUiState(
                details = withContext(Dispatchers.IO) {
                    repository.getCommitDetails(commit.sha)
                }
            )
        } catch (exception: GitHubHistoryException) {
            state = CommitDetailsUiState(failure = exception.failure)
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val loadingDescription = stringResource(R.string.update_history_details_loading)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f),
            contentPadding = PaddingValues(
                start = 20.dp,
                top = 8.dp,
                end = 20.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "commit-author") {
                CommitSheetAuthor(
                    commit = commit,
                    date = commit.authoredAt.toAbsoluteCommitTime(context)
                )
            }
            item(key = "commit-subject") {
                Text(
                    text = commit.subject.ifBlank {
                        stringResource(R.string.update_history_untitled_commit, commit.shortSha)
                    },
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            if (commit.description.isNotBlank()) {
                item(key = "commit-description") {
                    Text(
                        text = commit.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item(key = "commit-sha") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = commit.sha,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when {
                state.isLoading -> item(key = "details-loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .semantics {
                                contentDescription = loadingDescription
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        LoadingIndicator()
                    }
                }
                state.failure != null -> item(key = "details-error") {
                    CommitDetailsError(
                        failure = state.failure!!,
                        onRetry = { retryRequest++ }
                    )
                }
                state.details != null -> {
                    val details = state.details!!
                    item(key = "change-summary") {
                        CommitChangeSummary(
                            fileCount = details.files.size + details.omittedFileCount,
                            additions = details.additions,
                            deletions = details.deletions
                        )
                    }
                    if (details.files.isEmpty()) {
                        item(key = "no-files") {
                            Text(
                                text = stringResource(R.string.update_history_no_files),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    itemsIndexed(
                        items = details.files,
                        key = { index, file -> "${file.path}-$index" }
                    ) { _, file ->
                        CommitDiffFileCard(file)
                    }
                    if (details.omittedFileCount > 0) {
                        item(key = "omitted-files") {
                            Text(
                                text = stringResource(
                                    R.string.update_history_files_omitted,
                                    details.omittedFileCount
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    item(key = "open-github") {
                        TextButton(
                            onClick = { uriHandler.openUri(commit.htmlUrl) },
                            shape = rememberPressMorphButtonShape(buttonInteractionSource),
                            interactionSource = buttonInteractionSource
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(stringResource(R.string.update_history_open_github))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommitSheetAuthor(
    commit: GitHubCommit,
    date: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GitHubCommitAvatar(avatarUrl = commit.avatarUrl, size = 48.dp)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = commit.authorDisplayOrFallback(),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = date,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CommitDetailsError(
    failure: GitHubHistoryFailure,
    onRetry: () -> Unit
) {
    val buttonInteractionSource = remember { MutableInteractionSource() }
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(stringResource(failure.messageResource()))
            TextButton(
                onClick = onRetry,
                shape = rememberPressMorphButtonShape(buttonInteractionSource),
                interactionSource = buttonInteractionSource
            ) {
                Text(stringResource(R.string.update_history_retry))
            }
        }
    }
}

private fun String.toAbsoluteCommitTime(context: android.content.Context): String {
    val time = parseCommitTime()
        ?: return context.getString(R.string.update_history_date_unavailable)
    return DateUtils.formatDateTime(
        context,
        time,
        DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_SHOW_YEAR
    )
}

private data class CommitDetailsUiState(
    val details: GitHubCommitDetails? = null,
    val isLoading: Boolean = false,
    val failure: GitHubHistoryFailure? = null
)
