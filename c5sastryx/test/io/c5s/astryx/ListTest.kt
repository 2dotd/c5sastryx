package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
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
class ListTest {

    private fun assertColorNear(expected: Color, actual: Color, tolerance: Float = 0.06f) {
        val message = "expected $expected but was $actual"
        assertEquals(expected = 1f, actual = actual.alpha, absoluteTolerance = tolerance, message = message)
        if (expected.alpha > 0.01f) {
            assertEquals(expected = expected.red, actual = actual.red, absoluteTolerance = tolerance, message = message)
            assertEquals(expected = expected.green, actual = actual.green, absoluteTolerance = tolerance, message = message)
            assertEquals(expected = expected.blue, actual = actual.blue, absoluteTolerance = tolerance, message = message)
        }
    }

    @Test
    fun listRendersItemsInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Column {
                            List(count = 3, header = { Text("Header") }) { index ->
                                ListItem(label = "row $index", description = "desc $index")
                            }
                            for (style in ListMarkerStyle.values()) {
                                List(
                                    count = 2,
                                    listStyle = style,
                                    density = ItemDensity.Compact,
                                ) { index ->
                                    ListItem(label = "styled $style $index")
                                }
                            }
                        }
                    }
                }
                onNodeWithText("Header").assertExists()
                onNodeWithText("row 0").assertExists()
                onNodeWithText("desc 2").assertExists()
                onNodeWithText("styled None 1").assertExists()
            }
        }
    }

    @Test
    fun numberedListShowsNumbersStartingAtStart() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    List(count = 2, listStyle = ListMarkerStyle.Decimal, start = 3) { index ->
                        ListItem(label = "num $index")
                    }
                }
            }
            onNodeWithText("3.").assertExists()
            onNodeWithText("4.").assertExists()
        }
    }

    @Test
    fun listDividersDrawBetweenRows() {
        val scheme = lightColorScheme()
        val dividerColor = scheme.border.compositeOver(Color.White)
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    Box(
                        modifier = Modifier
                            .size(200.dp, 120.dp)
                            .background(Color.White)
                            .testTag("list"),
                    ) {
                        List(
                            count = 2,
                            hasDividers = true,
                            modifier = Modifier.fillMaxSize(),
                        ) { index ->
                            ListItem(label = "d$index")
                        }
                    }
                }
            }
            val pixels = onNodeWithTag("list").captureToImage().toPixelMap()
            val x = pixels.width - 4
            var found = false
            for (y in 0 until pixels.height) {
                val p = pixels[x, y]
                val close = abs(p.red - dividerColor.red) < 0.04f &&
                    abs(p.green - dividerColor.green) < 0.04f &&
                    abs(p.blue - dividerColor.blue) < 0.04f
                if (close) {
                    found = true
                    break
                }
            }
            assertTrue(found, "expected a divider pixel of $dividerColor")
        }
    }

    @Test
    fun listItemInvokesOnClickAndDisabledDoesNot() {
        var clicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    List(count = 2) { index ->
                        if (index == 0) {
                            ListItem(label = "enabled row", onClick = { clicks++ })
                        } else {
                            ListItem(label = "disabled row", enabled = false, onClick = { clicks++ })
                        }
                    }
                }
            }
            onNodeWithText("enabled row").performClick()
            onNodeWithText("disabled row").performClick()
            waitForIdle()
        }
        assertEquals(1, clicks)
    }

    @Test
    fun selectedListItemExposesSelectedSemantics() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    List(count = 1, hasDividers = true) {
                        ListItem(label = "current", selected = true, modifier = Modifier.testTag("current"))
                    }
                }
            }
            onNodeWithTag("current").assertIsSelected()
        }
    }

    @Test
    fun listItemSupportsSlotsAndDescription() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    List(count = 1) {
                        ListItem(
                            label = "label",
                            description = "description",
                            startContent = { Text("start") },
                            endContent = { Text("end") },
                        )
                    }
                }
            }
            onNodeWithText("label").assertExists()
            onNodeWithText("description").assertExists()
            onNodeWithText("start").assertExists()
            onNodeWithText("end").assertExists()
        }
    }
}
