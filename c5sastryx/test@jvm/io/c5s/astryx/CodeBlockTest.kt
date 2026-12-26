package io.c5s.astryx

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class CodeBlockTest {

    @Test
    fun codeBlockRendersHeaderLinesCopyAndCollapses() {
        var copied = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    CodeBlock(
                        code = "val a = 1\nval b = 2\nval c = 3",
                        title = "snippet.kt",
                        language = "kotlin",
                        hasLineNumbers = true,
                        isCollapsible = true,
                        collapsibleThreshold = 2,
                        onCopy = { copied++ },
                    )
                }
            }
            onNodeWithText("snippet.kt — kotlin").assertExists()
            onNodeWithText("1").assertExists()
            onNodeWithText("val a = 1").assertExists()
            onNodeWithContentDescription("Copy").performClick()
            waitForIdle()
            assertTrue(copied >= 1)
            onNodeWithText("snippet.kt — kotlin").performClick()
            waitForIdle()
            onNodeWithText("val a = 1").assertDoesNotExist()
            onNodeWithText("snippet.kt — kotlin").performClick()
            waitForIdle()
            onNodeWithText("val a = 1").assertExists()
        }
    }

    @Test
    fun codeBlockDiffRendersMarkersAndHunkHeader() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    CodeBlock(
                        code = "@@ -1,2 +1,2 @@\n-val old = 1\n+val new = 2\n val same = 3",
                        title = "patch.diff",
                        language = "kotlin",
                        isDiff = true,
                        hasLineNumbers = true,
                        startLineNumber = 5,
                        hasCopyButton = false,
                    )
                }
            }
            onNodeWithText("patch.diff — kotlin diff").assertExists()
            onNodeWithText("@@ -1,2 +1,2 @@").assertExists()
            onNodeWithText("val old = 1").assertExists()
            onNodeWithText("val new = 2").assertExists()
            onNodeWithText("val same = 3").assertExists()
            onNodeWithText("5").assertExists()
            onNodeWithContentDescription("Copy").assertDoesNotExist()
        }
    }

    @Test
    fun codeBlockWithoutHeaderShowsCopyAndSkipsCollapseBelowThreshold() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    CodeBlock(
                        code = "echo hello\necho world",
                        hasLanguageLabel = false,
                        isCollapsible = true,
                        collapsibleThreshold = 10,
                        size = CodeBlockSize.Sm,
                        container = CodeBlockContainer.Section,
                    )
                }
            }
            onNodeWithContentDescription("Copy").assertExists()
            onNodeWithText("echo hello").assertExists()
            onNodeWithText("echo hello").performClick()
            waitForIdle()
            onNodeWithText("echo hello").assertExists()
        }
    }
}
