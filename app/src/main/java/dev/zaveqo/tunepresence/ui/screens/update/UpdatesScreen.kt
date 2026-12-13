package dev.zaveqo.tunepresence.ui.screens.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import dev.zaveqo.tunepresence.integration.update.AppUpdateRelease
import dev.zaveqo.tunepresence.integration.update.UpdateNotificationAction
import dev.zaveqo.tunepresence.ui.components.CollapsingTitleAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatesScreen(
    onBack: () -> Unit,
    onUpdateAvailabilityChanged: (AppUpdateRelease?) -> Unit,
    notificationAction: UpdateNotificationAction?,
    onNotificationActionHandled: (UpdateNotificationAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            CollapsingTitleAppBar(
                title = stringResource(R.string.about_update_title),
                scrollBehavior = scrollBehavior,
                navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                navigationContentDescription = stringResource(R.string.about_back),
                navigationIconInCircle = true,
                onNavigationClick = onBack,
                compact = true
            )
        }
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            contentAlignment = androidx.compose.ui.Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    top = dimensionResource(R.dimen.screen_content_top_spacing),
                    end = 20.dp,
                    bottom = 112.dp
                ),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    AppUpdateSection(
                        onUpdateAvailabilityChanged,
                        notificationAction,
                        onNotificationActionHandled
                    )
                }
                item {
                    CommitHistorySection()
                }
            }
        }
    }
}
