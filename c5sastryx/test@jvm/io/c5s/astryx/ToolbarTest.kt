package io.c5s.astryx

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.c5s.astryx.icons.C5Icons
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ToolbarTest {

    @Test
    fun horizontalToolbarRendersThreeSlotsWithLabel() {
        var actions = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    Toolbar(
                        label = "Editor toolbar",
                        size = ToolbarSize.Lg,
                        startContent = { Button(label = "Save", onClick = { actions++ }) },
                        centerContent = { Text("Center title", TextType.Label) },
                        endContent = {
                            IconButton(label = "Search", icon = C5Icons.Search, onClick = { actions++ })
                        },
                    )
                }
            }
            onNodeWithContentDescription("Editor toolbar").assertExists()
            onNodeWithText("Center title").assertExists()
            onNodeWithText("Save").performClick()
            onNodeWithContentDescription("Search").performClick()
        }
        assertEquals(2, actions)
    }

    @Test
    fun verticalToolbarStacksSlots() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Toolbar(
                        orientation = ToolbarOrientation.Vertical,
                        size = ToolbarSize.Sm,
                        startContent = { Text("Start lane", TextType.Supporting) },
                        centerContent = { Text("Center lane", TextType.Supporting) },
                        endContent = { Text("End lane", TextType.Supporting) },
                    )
                }
            }
            onNodeWithText("Start lane").assertExists()
            onNodeWithText("Center lane").assertExists()
            onNodeWithText("End lane").assertExists()
        }
    }

    @Test
    fun toolbarWorksWithOnlyCenterContent() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Toolbar(
                        centerContent = { Text("Only center", TextType.Label) },
                    )
                }
            }
            onNodeWithText("Only center").assertExists()
        }
    }
}
