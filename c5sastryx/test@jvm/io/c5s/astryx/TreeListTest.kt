package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.math.abs

@OptIn(ExperimentalTestApi::class)
class TreeListTest {

    private fun closeTo(actual: Color, expected: Color, tolerance: Float = 0.05f): Boolean {
        return abs(actual.red - expected.red) < tolerance &&
            abs(actual.green - expected.green) < tolerance &&
            abs(actual.blue - expected.blue) < tolerance
    }

    private fun sampleItems(): List<TreeListItemData> = listOf(
        TreeListItemData(
            id = "docs",
            label = "Documents",
            children = listOf(
                TreeListItemData(id = "report", label = "Report.pdf"),
                TreeListItemData(id = "notes", label = "Notes.md"),
            ),
            expanded = true,
        ),
        TreeListItemData(id = "images", label = "Images"),
    )

    @Test
    fun rendersHeaderAndExpandedChildrenInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        TreeList(
                            items = sampleItems(),
                            header = { Text("Files") },
                        )
                    }
                }
                onNodeWithText("Files").assertExists()
                onNodeWithText("Documents").assertExists()
                onNodeWithText("Report.pdf").assertExists()
                onNodeWithText("Images").assertExists()
            }
        }
    }

    @Test
    fun collapsedItemHidesChildrenUntilExpanded() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    TreeList(
                        items = listOf(
                            TreeListItemData(
                                id = "docs",
                                label = "Documents",
                                expanded = false,
                                children = listOf(TreeListItemData(id = "report", label = "Report.pdf")),
                            ),
                        ),
                    )
                }
            }
            onNodeWithText("Report.pdf").assertDoesNotExist()
            onNodeWithContentDescription("Toggle children").performClick()
            onNodeWithText("Report.pdf").assertExists()
            onNodeWithContentDescription("Toggle children").performClick()
            onNodeWithText("Report.pdf").assertDoesNotExist()
        }
    }

    @Test
    fun rowWithOnClickInvokesCallbackWhileChevronStillToggles() {
        var clicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    TreeList(
                        items = listOf(
                            TreeListItemData(
                                id = "docs",
                                label = "Documents",
                                onClick = { clicks++ },
                                children = listOf(TreeListItemData(id = "report", label = "Report.pdf")),
                            ),
                        ),
                    )
                }
            }
            onNodeWithText("Documents").performClick()
            waitForIdle()
            assertEquals(1, clicks)
            onNodeWithText("Report.pdf").assertDoesNotExist()
            onNodeWithContentDescription("Toggle children").performClick()
            onNodeWithText("Report.pdf").assertExists()
            assertEquals(1, clicks)
        }
    }

    @Test
    fun rowWithChildrenTogglesWithoutOnClick() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    TreeList(
                        items = listOf(
                            TreeListItemData(
                                id = "docs",
                                label = "Documents",
                                children = listOf(TreeListItemData(id = "report", label = "Report.pdf")),
                            ),
                        ),
                    )
                }
            }
            onNodeWithText("Documents").performClick()
            onNodeWithText("Report.pdf").assertExists()
        }
    }

    @Test
    fun selectedRowExposesSelectedSemantics() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    TreeList(
                        items = listOf(
                            TreeListItemData(id = "readme", label = "README.md", selected = true, onClick = {}),
                        ),
                    )
                }
            }
            onNodeWithText("README.md").assertIsSelected()
        }
    }

    @Test
    fun disabledRowIgnoresClicks() {
        var clicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    TreeList(
                        items = listOf(
                            TreeListItemData(
                                id = "readme",
                                label = "README.md",
                                enabled = false,
                                onClick = { clicks++ },
                            ),
                        ),
                    )
                }
            }
            onNodeWithText("README.md").assertIsNotEnabled()
            onNodeWithText("README.md").performClick()
            waitForIdle()
        }
        assertEquals(0, clicks)
    }

    @Test
    fun lineGuidesDrawConnectorLinesAndNoGuidesHidesThem() {
        val scheme = lightColorScheme()
        val guide = scheme.borderEmphasized.compositeOver(Color.White)
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    Column {
                        Box(
                            modifier = Modifier
                                .size(240.dp, 200.dp)
                                .background(Color.White)
                                .testTag("tree-line"),
                        ) {
                            TreeList(items = sampleItems(), variant = TreeListVariant.LineGuides)
                        }
                        Box(
                            modifier = Modifier
                                .size(240.dp, 200.dp)
                                .background(Color.White)
                                .testTag("tree-none"),
                        ) {
                            TreeList(items = sampleItems(), variant = TreeListVariant.NoGuides)
                        }
                    }
                }
            }
            val linePixels = onNodeWithTag("tree-line").captureToImage().toPixelMap()
            var foundGuide = false
            for (y in 48 until 64) {
                for (x in 12..20) {
                    if (y < linePixels.height && !closeTo(linePixels[x, y], Color.White, 0.01f)) {
                        foundGuide = true
                        break
                    }
                }
                if (foundGuide) break
            }
            assertTrue(foundGuide, "expected connector guide pixels beside expanded children")

            val nonePixels = onNodeWithTag("tree-none").captureToImage().toPixelMap()
            var foundNoGuide = false
            for (y in 48 until 64) {
                for (x in 12..20) {
                    if (y < nonePixels.height && !closeTo(nonePixels[x, y], Color.White)) {
                        foundNoGuide = true
                        break
                    }
                }
                if (foundNoGuide) break
            }
            assertFalse(foundNoGuide, "expected no connector pixels with NoGuides variant")
        }
    }
}
