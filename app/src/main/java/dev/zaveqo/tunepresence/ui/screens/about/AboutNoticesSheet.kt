package dev.zaveqo.tunepresence.ui.screens.about

import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.zaveqo.tunepresence.R
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TAG = "TunePresenceAbout"

@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun AboutNoticesSheet(show: Boolean, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val title = stringResource(R.string.about_notices_title)
    var notices by remember { mutableStateOf<String?>(null) }
    var noticesFailed by remember { mutableStateOf(false) }

    LaunchedEffect(context, show) {
        if (show && notices == null && !noticesFailed) {
            try {
                notices = loadNotices(context)
            } catch (error: IOException) {
                Log.e(TAG, "Could not read bundled third-party license notices", error)
                noticesFailed = true
            }
        }
    }
    if (show) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                when {
                    notices != null -> Text(
                        text = notices.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace
                    )
                    noticesFailed -> Text(
                        text = stringResource(R.string.about_notices_failed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    else -> Text(
                        text = stringResource(R.string.about_notices_loading),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private suspend fun loadNotices(context: Context): String = withContext(Dispatchers.IO) {
    context.assets.open("licenses/discord-social-sdk.txt")
        .bufferedReader()
        .use { it.readText() }
}
