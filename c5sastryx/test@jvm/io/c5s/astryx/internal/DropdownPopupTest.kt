package io.c5s.astryx.internal

import androidx.compose.foundation.clickable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.c5s.astryx.C5Theme
import io.c5s.astryx.Text
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class DropdownPopupTest {

    @Test
    fun popupShowsContentOnlyWhenExpanded() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    DropdownPopup(
                        expanded = false,
                        onDismissRequest = {},
                        anchor = { Text("anchor") },
                    ) {
                        Text("popup body")
                    }
                }
            }
            onNodeWithText("anchor").assertExists()
            onNodeWithText("popup body").assertDoesNotExist()
        }
    }

    @Test
    fun expandedPopupShowsContentAndReceivesClicks() {
        var clicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    DropdownPopup(
                        expanded = true,
                        onDismissRequest = {},
                        matchAnchorWidth = true,
                        anchor = { Text("anchor") },
                    ) {
                        Text(
                            text = "Option A",
                            modifier = Modifier.clickable { clicks++ },
                        )
                    }
                }
            }
            onNodeWithText("Option A").assertExists().performClick()
            waitForIdle()
        }
        assertEquals(1, clicks)
    }
}
