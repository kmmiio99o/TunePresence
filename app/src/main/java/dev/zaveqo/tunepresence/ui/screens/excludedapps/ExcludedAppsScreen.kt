package dev.zaveqo.tunepresence.ui.screens.excludedapps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.data.InstalledMediaApp
import dev.zaveqo.tunepresence.data.InstalledMediaApps
import dev.zaveqo.tunepresence.ui.components.CollapsingTitleAppBar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExcludedAppsScreen(
    excludedPackages: Set<String>,
    onPackageExcludedChange: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var installedApps by remember { mutableStateOf<List<InstalledMediaApp>?>(null) }
    var loadFailed by remember { mutableStateOf(false) }

    LaunchedEffect(context) {
        try {
            installedApps = withContext(Dispatchers.IO) {
                InstalledMediaApps.query(context.packageManager, context.packageName)
            }
        } catch (_: SecurityException) {
            loadFailed = true
        }
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val loadingDescription = stringResource(R.string.settings_media_apps_loading)
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            CollapsingTitleAppBar(
                title = stringResource(R.string.settings_excluded_apps),
                scrollBehavior = scrollBehavior
            )
        }
    ) { contentPadding ->
        if (installedApps == null && !loadFailed) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator(
                    modifier = Modifier.semantics {
                        contentDescription = loadingDescription
                    }
                )
            }
        } else {
            val mediaApps = installedApps.orEmpty()
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    top = dimensionResource(R.dimen.screen_content_top_spacing),
                    end = 20.dp,
                    bottom = 112.dp
                ),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_excluded_apps_summary),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(R.string.settings_media_apps_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                when {
                    loadFailed -> item {
                        MediaAppsMessage(stringResource(R.string.settings_media_apps_error))
                    }
                    installedApps.isNullOrEmpty() -> item {
                        MediaAppsMessage(stringResource(R.string.settings_no_media_apps))
                    }
                    else -> itemsIndexed(
                        items = mediaApps,
                        key = { _, app -> app.packageName }
                    ) { index, app ->
                        MediaAppRow(
                            app = app,
                            excluded = app.packageName in excludedPackages,
                            onPackageExcludedChange = onPackageExcludedChange,
                            rowIndex = index,
                            rowCount = mediaApps.size
                        )
                    }
                }
            }
        }
    }
}

