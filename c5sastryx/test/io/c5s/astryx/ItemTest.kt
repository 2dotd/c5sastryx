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

@OptIn(ExperimentalTestApi::class)
class ItemTest {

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
    fun itemRendersVariantsInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Column {
                            for (density in ItemDensity.values()) {
                                for (align in ItemAlign.values()) {
                                    Item(label = "item-$density-$align", density = density, align = align)
                                }
                            }
                            Item(label = "inline", description = "desc", layout = ItemLayout.Inline)
                            Item(label = "marked", description = "with slots", marker = { Text("*") }, startContent = { Text("S") }, endContent = { Text("E") })
                        }
                    }
                }
                onNodeWithText("item-Compact-Center").assertExists()
                onNodeWithText("inline").assertExists()
                onNodeWithText("desc").assertExists()
            }
        }
    }

    @Test
    fun clickableItemInvokesOnClickAndDisabledDoesNot() {
        var clicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    Column {
                        Item(label = "click me", onClick = { clicks++ })
                        Item(label = "disabled", enabled = false, onClick = { clicks++ })
                    }
                }
            }
            onNodeWithText("click me").performClick()
            onNodeWithText("disabled").performClick()
            waitForIdle()
        }
        assertEquals(1, clicks)
    }

    @Test
    fun disabledClickableItemIsNotEnabled() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Item(label = "disabled", enabled = false, onClick = {}, modifier = Modifier.testTag("row"))
                }
            }
            onNodeWithTag("row").assertIsNotEnabled()
        }
    }

    @Test
    fun selectedItemExposesSelectedSemanticsAndAccentMutedBackground() {
        val scheme = lightColorScheme()
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    Box(modifier = Modifier.size(220.dp, 56.dp).background(Color.White)) {
                        Item(
                            label = "selected row",
                            selected = true,
                            modifier = Modifier.fillMaxSize().testTag("selected"),
                        )
                    }
                }
            }
            onNodeWithTag("selected").assertIsSelected()
            val pixels = onNodeWithTag("selected").captureToImage().toPixelMap()
            assertColorNear(
                scheme.accentMuted.compositeOver(Color.White),
                pixels[pixels.width - 5, pixels.height / 2],
            )
        }
    }

    @Test
    fun highlightedItemDrawsHoverOverlayBackground() {
        val scheme = lightColorScheme()
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    Box(modifier = Modifier.size(220.dp, 56.dp).background(Color.White)) {
                        Item(
                            label = "highlighted row",
                            highlighted = true,
                            modifier = Modifier.fillMaxSize().testTag("highlighted"),
                        )
                    }
                }
            }
            val pixels = onNodeWithTag("highlighted").captureToImage().toPixelMap()
            assertColorNear(
                scheme.overlayHover.compositeOver(Color.White),
                pixels[pixels.width - 5, pixels.height / 2],
            )
        }
    }

    @Test
    fun itemRendersMarkerStartAndEndContent() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Item(
                        label = "label",
                        description = "description",
                        marker = { Text("M") },
                        startContent = { Text("S") },
                        endContent = { Text("E") },
                    )
                }
            }
            onNodeWithText("M").assertExists()
            onNodeWithText("S").assertExists()
            onNodeWithText("E").assertExists()
            onNodeWithText("label").assertExists()
            onNodeWithText("description").assertExists()
        }
    }
}
