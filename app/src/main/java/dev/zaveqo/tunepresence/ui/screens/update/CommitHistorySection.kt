package dev.zaveqo.tunepresence.ui.screens.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.ui.components.rememberPressMorphButtonShape
import dev.zaveqo.tunepresence.integration.github.GitHubCommit
import dev.zaveqo.tunepresence.integration.github.GitHubCommitRepository
import dev.zaveqo.tunepresence.integration.github.GitHubHistoryException
import dev.zaveqo.tunepresence.integration.github.GitHubHistoryFailure
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal fun CommitHistorySection() {
    val repository = remember { GitHubCommitRepository() }
    val coroutineScope = rememberCoroutineScope()
    val loadingDescription = stringResource(R.string.update_history_loading)
    var state by remember { mutableStateOf(CommitHistoryUiState()) }
    var refreshRequest by remember { mutableIntStateOf(0) }
    var selectedCommit by remember { mutableStateOf<GitHubCommit?>(null) }
    val buttonInteractionSource = remember { MutableInteractionSource() }

    LaunchedEffect(refreshRequest) {
        val isRefreshing = state.commits.isNotEmpty()
        state = state.copy(
            isLoadingInitial = !isRefreshing,
            isRefreshing = isRefreshing,
            refreshFailure = false,
            error = null
        )
        try {
            val page = withContext(Dispatchers.IO) { repository.getCommits(1) }
            state = state.copy(
                commits = page.commits,
                nextPage = 2,
                hasMore = page.hasMore,
                isLoadingInitial = false,
                isRefreshing = false,
                refreshFailure = false,
                error = null
            )
        } catch (exception: GitHubHistoryException) {
            state = state.copy(
                isLoadingInitial = false,
                isRefreshing = false,
                refreshFailure = true,
                error = exception.failure
            )
        }
    }

    val loadMore: () -> Unit = {
        if (state.hasMore && !state.isLoadingMore && !state.isRefreshing) {
            coroutineScope.launch {
                val pageNumber = state.nextPage
                state = state.copy(isLoadingMore = true, refreshFailure = false, error = null)
                try {
                    val page = withContext(Dispatchers.IO) {
                        repository.getCommits(pageNumber)
                    }
                    state = state.copy(
                        commits = (state.commits + page.commits).distinctBy(GitHubCommit::sha),
                        nextPage = pageNumber + 1,
                        hasMore = page.hasMore,
                        isLoadingMore = false,
                        error = null
                    )
                } catch (exception: GitHubHistoryException) {
                    state = state.copy(
                        isLoadingMore = false,
                        refreshFailure = false,
                        error = exception.failure
                    )
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.update_history_title),
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = stringResource(R.string.update_history_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (state.isRefreshing) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .padding(12.dp)
                        .size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                IconButton(
                    onClick = { refreshRequest++ },
                    enabled = !state.isLoadingInitial && !state.isLoadingMore,
                    shapes = IconButtonDefaults.shapes()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.update_history_refresh)
                    )
                }
            }
        }

        when {
            state.isLoadingInitial -> HistoryMessageCard {
                LoadingIndicator(
                    modifier = Modifier
                        .size(40.dp)
                        .semantics {
                            contentDescription = loadingDescription
                        }
                )
                Text(
                    text = stringResource(R.string.update_history_loading),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            state.commits.isEmpty() && state.error != null -> HistoryErrorCard(
                failure = state.error!!,
                onRetry = { refreshRequest++ }
            )
            state.commits.isEmpty() -> HistoryMessageCard {
                Text(
                    text = stringResource(R.string.update_history_empty),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            else -> {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    Column {
                        state.commits.forEachIndexed { index, commit ->
                            CommitHistoryRow(
                                commit = commit,
                                onClick = { selectedCommit = commit }
                            )
                            if (index < state.commits.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 76.dp, end = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                )
                            }
                        }
                    }
                }

                if (state.error != null) {
                    HistoryErrorCard(
                        failure = state.error!!,
                        onRetry = if (state.refreshFailure) {
                            {
                                refreshRequest++
                                Unit
                            }
                        } else {
                            loadMore
                        }
                    )
                } else if (state.hasMore) {
                    Button(
                        onClick = loadMore,
                        enabled = !state.isLoadingMore && !state.isRefreshing,
                        modifier = Modifier.fillMaxWidth(),
                        shape = rememberPressMorphButtonShape(buttonInteractionSource),
                        interactionSource = buttonInteractionSource
                    ) {
                        if (state.isLoadingMore) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Text(stringResource(R.string.update_history_loading_more))
                        } else {
                            Text(stringResource(R.string.update_history_load_more))
                        }
                    }
                }
            }
        }
    }

    selectedCommit?.let { commit ->
        CommitDetailsSheet(
            commit = commit,
            repository = repository,
            onDismiss = { selectedCommit = null }
        )
    }
}

@Composable
private fun HistoryMessageCard(content: @Composable () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = { content() }
        )
    }
}

@Composable
private fun HistoryErrorCard(
    failure: GitHubHistoryFailure,
    onRetry: () -> Unit
) {
    val buttonInteractionSource = remember { MutableInteractionSource() }
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(failure.messageResource()),
                style = MaterialTheme.typography.bodyMedium
            )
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

internal fun GitHubHistoryFailure.messageResource(): Int = when (this) {
    GitHubHistoryFailure.NETWORK -> R.string.update_history_network_error
    GitHubHistoryFailure.RATE_LIMITED -> R.string.update_history_rate_limited
    GitHubHistoryFailure.NOT_FOUND -> R.string.update_history_unavailable
    GitHubHistoryFailure.SERVER -> R.string.update_history_server_error
    GitHubHistoryFailure.INVALID_RESPONSE -> R.string.update_history_invalid_response
}

private data class CommitHistoryUiState(
    val commits: List<GitHubCommit> = emptyList(),
    val nextPage: Int = 1,
    val hasMore: Boolean = true,
    val isLoadingInitial: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val refreshFailure: Boolean = false,
    val error: GitHubHistoryFailure? = null
)
