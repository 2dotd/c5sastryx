package io.c5s.astryx

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class CodeDiffTest {

    @Test
    fun unifiedDiffFromVersionsShowsHeaderStatusHunkAndLines() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    CodeDiff(
                        source = CodeDiffSource.Versions(
                            before = "val a = 1\nval b = 2",
                            after = "val a = 1\nval b = 3\nval c = 4",
                            path = "src/App.kt",
                        ),
                    )
                }
            }
            onNodeWithText("src/App.kt").assertExists()
            onNodeWithText("+2").assertExists()
            onNodeWithText("−1").assertExists()
            onNodeWithText("@@ -1,2 +1,3 @@").assertExists()
            onNodeWithText("val a = 1").assertExists()
            onNodeWithText("val b = 2").assertExists()
            onNodeWithText("val b = 3").assertExists()
            onNodeWithText("val c = 4").assertExists()
            onNodeWithText("src/App.kt").performClick()
            waitForIdle()
            onNodeWithText("val a = 1").assertDoesNotExist()
            onNodeWithText("src/App.kt").performClick()
            waitForIdle()
            onNodeWithText("val a = 1").assertExists()
        }
    }

    @Test
    fun patchDiffShowsRenameLineNumbersBarsAndAnnotation() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    CodeDiff(
                        source = CodeDiffSource.Patch(
                            patch = "--- a/src/old.kt\n" +
                                "+++ b/src/new.kt\n" +
                                "@@ -1,2 +1,2 @@\n" +
                                " val keep = 1\n" +
                                "-old name\n" +
                                "+new name",
                        ),
                        changeIndicator = CodeDiffChangeIndicator.Bars,
                        hasChangeBackground = false,
                        renderLineAnnotation = { ref ->
                            if (ref.side == CodeDiffSide.New && ref.lineNumber == 2) {
                                Text("Review note")
                            }
                        },
                    )
                }
            }
            onNodeWithText("src/old.kt → src/new.kt").assertExists()
            onNodeWithText("Renamed").assertExists()
            onNodeWithText("+1").assertExists()
            onNodeWithText("−1").assertExists()
            onNodeWithText("@@ -1,2 +1,2 @@").assertExists()
            onNodeWithText("val keep = 1").assertExists()
            onNodeWithText("old name").assertExists()
            onNodeWithText("new name").assertExists()
            onNodeWithText("Review note").assertExists()
        }
    }

    @Test
    fun deletedFileAndUnchangedVersionsRenderMessages() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    CodeDiff(
                        source = CodeDiffSource.Versions(
                            before = "only line",
                            after = null,
                            path = "gone.txt",
                            oldPath = "gone.txt",
                        ),
                    )
                }
            }
            onNodeWithText("gone.txt").assertExists()
            onNodeWithText("Deleted").assertExists()
            onNodeWithText("−1").assertExists()
            onNodeWithText("only line").assertExists()
        }
        runComposeUiTest {
            setContent {
                C5Theme {
                    CodeDiff(
                        source = CodeDiffSource.Versions(
                            before = "same content",
                            after = "same content",
                            path = "same.txt",
                        ),
                    )
                }
            }
            onNodeWithText("same.txt").assertExists()
            onNodeWithText("No changes").assertExists()
        }
    }
}
