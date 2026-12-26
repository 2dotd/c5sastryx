package io.c5s.astryx

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class MoreMenuTest {

    @Test
    fun moreMenuOpensOnTriggerClickAndClosesAfterRowActivation() = runComposeUiTest {
        var activated = false
        setContent {
            C5Theme {
                MoreMenu(
                    label = "Actions",
                    content = {
                        DropdownMenuItem(
                            label = "Duplicate",
                            onClick = { activated = true },
                        )
                    },
                )
            }
        }
        onNodeWithContentDescription("Actions").assertExists()
        onNodeWithText("Duplicate").assertDoesNotExist()
        onNodeWithContentDescription("Actions").performClick()
        waitForIdle()
        onNodeWithText("Duplicate").assertExists()
        onNodeWithText("Duplicate").performClick()
        waitForIdle()
        assertEquals(true, activated)
        onNodeWithText("Duplicate").assertDoesNotExist()
    }

    @Test
    fun disabledMoreMenuDoesNotOpen() = runComposeUiTest {
        setContent {
            C5Theme {
                MoreMenu(
                    label = "More options",
                    enabled = false,
                    content = {
                        DropdownMenuItem(label = "Hidden", onClick = {})
                    },
                )
            }
        }
        onNodeWithContentDescription("More options").performClick()
        waitForIdle()
        onNodeWithText("Hidden").assertDoesNotExist()
    }

    @Test
    fun moreMenuRendersInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        MoreMenu(
                            expanded = true,
                            onExpandedChange = {},
                            content = {
                                DropdownMenuItem(label = "Settings", onClick = {})
                            },
                        )
                    }
                }
                waitForIdle()
                onNodeWithText("Settings").assertExists()
            }
        }
    }
}
