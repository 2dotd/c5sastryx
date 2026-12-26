package io.c5s.astryx

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class OutlineTest {

    @Test
    fun outlineRendersItemsAndSelectsActiveOnClick() {
        var navigatedTo: String? = null
        var changes = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    Outline(
                        items = listOf(
                            OutlineItem("overview", "Overview", level = 2),
                            OutlineItem("install", "Installation", level = 2),
                            OutlineItem("tokens", "Tokens", level = 3),
                        ),
                        onActiveIdChange = { changes++ },
                        onNavigateStart = { navigatedTo = it },
                    )
                }
            }
            onNodeWithContentDescription("Table of contents").assertExists()
            onNodeWithText("Overview").assertIsSelected()
            onNodeWithText("Tokens").performClick()
            onNodeWithText("Tokens").assertIsSelected()
            onNodeWithText("Overview").assertIsNotSelected()
        }
        assertEquals("tokens", navigatedTo)
        assertTrue(changes > 0)
    }

    @Test
    fun controlledOutlineHonoursActiveId() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Outline(
                        items = listOf(
                            OutlineItem("one", "One"),
                            OutlineItem("two", "Two"),
                        ),
                        activeId = "two",
                        label = "On this page",
                        density = OutlineDensity.Compact,
                    )
                }
            }
            onNodeWithContentDescription("On this page").assertExists()
            onNodeWithText("Two").assertIsSelected()
            onNodeWithText("One").assertIsNotSelected()
        }
    }
}
