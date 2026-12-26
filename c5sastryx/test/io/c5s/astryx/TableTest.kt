package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.math.abs

@OptIn(ExperimentalTestApi::class)
class TableTest {

    private fun assertColorNear(expected: Color, actual: Color, tolerance: Float = 0.06f) {
        val message = "expected $expected but was $actual"
        assertEquals(expected = 1f, actual = actual.alpha, absoluteTolerance = tolerance, message = message)
        if (expected.alpha > 0.01f) {
            assertEquals(expected = expected.red, actual = actual.red, absoluteTolerance = tolerance, message = message)
            assertEquals(expected = expected.green, actual = actual.green, absoluteTolerance = tolerance, message = message)
            assertEquals(expected = expected.blue, actual = actual.blue, absoluteTolerance = tolerance, message = message)
        }
    }

    private fun closeTo(actual: Color, expected: Color, tolerance: Float = 0.05f): Boolean {
        return abs(actual.red - expected.red) < tolerance &&
            abs(actual.green - expected.green) < tolerance &&
            abs(actual.blue - expected.blue) < tolerance
    }

    @Test
    fun tableRendersInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Table {
                            TableHeader {
                                TableRow {
                                    TableHeaderCell("Name")
                                    TableHeaderCell("Role")
                                }
                            }
                            TableBody(count = 2) { index ->
                                TableRow {
                                    TableCell("User $index")
                                    TableCell("Engineer $index")
                                }
                            }
                            TableFooter(count = 1) {
                                TableRow {
                                    TableCell("Total")
                                    TableCell("2")
                                }
                            }
                        }
                    }
                }
                onNodeWithText("Name").assertExists()
                onNodeWithText("Engineer 1").assertExists()
                onNodeWithText("Total").assertExists()
            }
        }
    }

    @Test
    fun headerSupportsAfterSlotAndCustomCellContent() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Table {
                        TableHeader {
                            TableRow {
                                TableHeaderCell(text = "Score", after = { Text("sort") })
                            }
                        }
                        TableBody(count = 1) { index ->
                            TableRow {
                                TableCell(modifier = Modifier.testTag("custom-cell")) {
                                    Text("Custom $index")
                                }
                            }
                        }
                    }
                }
            }
            onNodeWithText("Score").assertExists()
            onNodeWithText("sort").assertExists()
            onNodeWithText("Custom 0").assertExists()
            onNodeWithTag("custom-cell").assertExists()
        }
    }

    @Test
    fun clickableRowInvokesOnClickAndDisabledDoesNot() {
        var clicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    Table {
                        TableBody(count = 2) { index ->
                            if (index == 0) {
                                TableRow(onClick = { clicks++ }) {
                                    TableCell("enabled row")
                                }
                            } else {
                                TableRow(enabled = false, onClick = { clicks++ }) {
                                    TableCell("disabled row")
                                }
                            }
                        }
                    }
                }
            }
            onNodeWithText("enabled row").performClick()
            onNodeWithText("disabled row").assertIsNotEnabled()
            onNodeWithText("disabled row").performClick()
            waitForIdle()
        }
        assertEquals(1, clicks)
    }

    @Test
    fun selectedRowExposesSelectedSemantics() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Table {
                        TableBody(count = 1) {
                            TableRow(
                                selected = true,
                                modifier = Modifier.testTag("selected-row"),
                            ) {
                                TableCell("selected cell")
                            }
                        }
                    }
                }
            }
            onNodeWithTag("selected-row").assertIsSelected()
        }
    }

    @Test
    fun headerAndBodyRowsDrawBottomDividers() {
        val scheme = lightColorScheme()
        val divider = scheme.border.compositeOver(Color.White)
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme, sizes = Sizes(borderWidth = 4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(240.dp, 180.dp)
                            .background(Color.White)
                            .testTag("rows-box"),
                    ) {
                        Table(dividers = TableDividers.Rows) {
                            TableHeader {
                                TableRow {
                                    TableHeaderCell("Name")
                                    TableHeaderCell("Role")
                                }
                            }
                            TableBody(count = 2) { index ->
                                TableRow {
                                    TableCell("n$index")
                                    TableCell("r$index")
                                }
                            }
                        }
                    }
                }
            }
            val pixels = onNodeWithTag("rows-box").captureToImage().toPixelMap()
            val x = pixels.width - 6
            var dividerRows = 0
            var inRun = false
            for (y in 0 until pixels.height) {
                val near = closeTo(pixels[x, y], divider)
                if (near && !inRun) {
                    dividerRows++
                    inRun = true
                } else if (!near) {
                    inRun = false
                }
            }
            assertTrue(dividerRows >= 2, "expected header + first body row dividers, found $dividerRows")
            assertTrue(closeTo(pixels[x, pixels.height - 2], Color.White), "last body row should have no bottom divider")
        }
    }

    @Test
    fun columnDividersDrawOnlyBetweenCells() {
        val scheme = lightColorScheme()
        val divider = scheme.border.compositeOver(Color.White)
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme, sizes = Sizes(borderWidth = 4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(240.dp, 120.dp)
                            .background(Color.White)
                            .testTag("grid-box"),
                    ) {
                        Table(dividers = TableDividers.Columns) {
                            TableHeader {
                                TableRow {
                                    TableHeaderCell("A")
                                    TableHeaderCell("B")
                                }
                            }
                            TableBody(count = 1) {
                                TableRow {
                                    TableCell("1")
                                    TableCell("2")
                                }
                            }
                        }
                    }
                }
            }
            val pixels = onNodeWithTag("grid-box").captureToImage().toPixelMap()
            val middleX = pixels.width / 2
            val headerY = (pixels.height / 4).coerceIn(4, pixels.height - 1)
            var foundCenter = false
            for (x in (middleX - 8).coerceAtLeast(0)..(middleX + 2).coerceAtMost(pixels.width - 1)) {
                if (closeTo(pixels[x, headerY], divider)) {
                    foundCenter = true
                    break
                }
            }
            assertTrue(foundCenter, "expected a column divider near the center boundary")
            assertTrue(
                closeTo(pixels[pixels.width - 2, headerY], Color.White),
                "expected no divider on the right outer edge",
            )
        }
    }

    @Test
    fun stripedEvenRowsUseMutedBackground() {
        val scheme = lightColorScheme()
        val stripe = scheme.backgroundMuted.compositeOver(Color.White)
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    Box(
                        modifier = Modifier
                            .size(240.dp, 180.dp)
                            .background(Color.White)
                            .testTag("striped-box"),
                    ) {
                        Table(isStriped = true) {
                            TableHeader {
                                TableRow {
                                    TableHeaderCell("Name")
                                    TableHeaderCell("Role")
                                }
                            }
                            TableBody(count = 2) { index ->
                                TableRow(modifier = Modifier.testTag("striped-row-$index")) {
                                    TableCell("n$index")
                                    TableCell("r$index")
                                }
                            }
                        }
                    }
                }
            }
            val first = onNodeWithTag("striped-row-0").captureToImage().toPixelMap()
            assertColorNear(Color.White, first[2, first.height / 2])
            val second = onNodeWithTag("striped-row-1").captureToImage().toPixelMap()
            assertColorNear(stripe, second[2, second.height / 2])
        }
    }
}
