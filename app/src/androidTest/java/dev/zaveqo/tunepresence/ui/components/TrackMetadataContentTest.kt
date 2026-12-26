package dev.zaveqo.tunepresence.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TrackMetadataContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun titleHeightGrowsWhenItWraps() {
        val shortTitle = "Short title"
        val longTitle = "A much longer song title that naturally wraps onto multiple lines"
        val title = mutableStateOf(shortTitle)

        composeRule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.width(400.dp)) {
                    val currentTitle = title.value
                    TrackMetadataContent(
                        metadata = TrackMetadata(
                            identity = ArtworkIdentity(
                                sourcePackageName = "test.player",
                                title = currentTitle,
                                artist = "",
                                album = ""
                            ),
                            title = currentTitle
                        ),
                        reducedMotion = true
                    )
                }
            }
        }

        composeRule.waitForIdle()
        val shortHeight = composeRule.onNodeWithText(shortTitle)
            .fetchSemanticsNode().boundsInRoot.height

        composeRule.runOnIdle { title.value = longTitle }
        composeRule.waitForIdle()
        val longHeight = composeRule.onNodeWithText(longTitle)
            .fetchSemanticsNode().boundsInRoot.height

        assertTrue(
            "Wrapped track titles should take more vertical space than one-line titles",
            longHeight > shortHeight
        )
    }
}
