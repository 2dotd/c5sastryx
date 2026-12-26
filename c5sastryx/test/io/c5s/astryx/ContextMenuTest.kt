package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ContextMenuTest {

    @Test
    fun contextMenuRendersMenuContentWhenExpanded() = runComposeUiTest {
        setContent {
            C5Theme {
                ContextMenu(
                    expanded = true,
                    onExpandedChange = {},
                    content = { Text("Right click target") },
                    menuContent = {
                        DropdownMenuItem(label = "Copy", onClick = {})
                        DropdownMenuDivider()
                        DropdownMenuItem(label = "Delete", variant = MenuItemVariant.Destructive, onClick = {})
                    },
                )
            }
        }
        waitForIdle()
        onNodeWithText("Right click target").assertExists()
        onNodeWithText("Copy").assertExists()
        onNodeWithText("Delete").assertExists()
    }

    @Test
    fun contextMenuLongPressOpensAndRowActivationCloses() = runComposeUiTest {
        var activated = false
        setContent {
            C5Theme {
                ContextMenu(
                    content = {
                        Box(modifier = Modifier.size(120.dp)) {
                            Text("Target")
                        }
                    },
                    menuContent = {
                        DropdownMenuItem(
                            label = "Inspect",
                            onClick = { activated = true },
                        )
                    },
                )
            }
        }
        onNodeWithText("Inspect").assertDoesNotExist()
        onNodeWithText("Target").performTouchInput { longClick() }
        waitForIdle()
        onNodeWithText("Inspect").assertExists()
        onNodeWithText("Inspect").performClick()
        waitForIdle()
        assertTrue(activated)
        onNodeWithText("Inspect").assertDoesNotExist()
    }

    @Test
    fun contextMenuReportsExpandedChange() = runComposeUiTest {
        var changes = mutableListOf<Boolean>()
        setContent {
            C5Theme {
                ContextMenu(
                    expanded = null,
                    enabled = false,
                    onExpandedChange = { changes.add(it) },
                    content = { Box(modifier = Modifier.size(80.dp)) { Text("Disabled target") } },
                    menuContent = { DropdownMenuItem(label = "Never", onClick = {}) },
                )
            }
        }
        onNodeWithText("Disabled target").performTouchInput { longClick() }
        waitForIdle()
        assertTrue(changes.isEmpty())
        onNodeWithText("Never").assertDoesNotExist()
    }

    @Test
    fun controlledContextMenuCallsBackOnDismiss() = runComposeUiTest {
        var expanded by mutableStateOf(true)
        var lastExpanded: Boolean? = null
        setContent {
            C5Theme {
                ContextMenu(
                    expanded = expanded,
                    onExpandedChange = {
                        lastExpanded = it
                        expanded = it
                    },
                    content = { Text("Area") },
                    menuContent = {
                        DropdownMenuItem(label = "Act", onClick = {})
                    },
                )
            }
        }
        waitForIdle()
        onNodeWithText("Act").performClick()
        waitForIdle()
        assertFalse(expanded)
        assertEquals(false, lastExpanded)
    }
}
