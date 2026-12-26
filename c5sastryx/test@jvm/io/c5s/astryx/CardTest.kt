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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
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

@OptIn(ExperimentalTestApi::class)
class CardTest {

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
    fun cardRendersEveryVariantInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Column {
                            for (variant in CardVariant.values()) {
                                Card(variant = variant) {
                                    Text("card-$variant")
                                }
                            }
                            for (level in ElevationLevel.values()) {
                                Card(elevation = level) {
                                    Text("card-$level")
                                }
                            }
                        }
                    }
                }
                onNodeWithText("card-Default").assertExists()
                onNodeWithText("card-Yellow").assertExists()
                onNodeWithText("card-High").assertExists()
            }
        }
    }

    @Test
    fun defaultVariantDrawsBackgroundAndBorder() {
        val scheme = lightColorScheme()
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme, sizes = Sizes(borderWidth = 4.dp)) {
                    Card(modifier = Modifier.size(120.dp).testTag("card")) {
                        Text("content")
                    }
                }
            }
            val pixels = onNodeWithTag("card").captureToImage().toPixelMap()
            assertColorNear(scheme.backgroundCard, pixels[pixels.width / 2, pixels.height - 12])
            assertColorNear(
                scheme.border.compositeOver(scheme.backgroundCard),
                pixels[pixels.width / 2, 1],
            )
        }
    }

    @Test
    fun transparentVariantShowsThroughAndMutedUsesMutedBackground() {
        val scheme = lightColorScheme()
        val backdrop = Color(0xFF00FF00)
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    Column {
                        Box(modifier = Modifier.size(120.dp).background(backdrop)) {
                            Card(
                                variant = CardVariant.Transparent,
                                modifier = Modifier.fillMaxSize().testTag("transparent"),
                            ) {}
                        }
                        Box(modifier = Modifier.size(120.dp).background(Color.White)) {
                            Card(
                                variant = CardVariant.Muted,
                                modifier = Modifier.fillMaxSize().testTag("muted"),
                            ) {}
                        }
                    }
                }
            }
            val transparent = onNodeWithTag("transparent").captureToImage().toPixelMap()
            assertColorNear(backdrop, transparent[transparent.width / 2, transparent.height / 2])
            val muted = onNodeWithTag("muted").captureToImage().toPixelMap()
            assertColorNear(
                scheme.backgroundMuted.compositeOver(Color.White),
                muted[muted.width / 2, muted.height / 2],
            )
        }
    }

    @Test
    fun clickableCardInvokesOnClickAndExposesLabel() {
        var clicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    ClickableCard(
                        onClick = { clicks++ },
                        modifier = Modifier.testTag("clickable"),
                        label = "Open details",
                    ) {
                        Text("details")
                    }
                }
            }
            onNodeWithContentDescription("Open details").performClick()
            waitForIdle()
            assertEquals(1, clicks)
        }
    }

    @Test
    fun disabledClickableCardDoesNotInvokeOnClick() {
        var clicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    ClickableCard(
                        onClick = { clicks++ },
                        modifier = Modifier.testTag("disabled"),
                        enabled = false,
                    ) {
                        Text("disabled card")
                    }
                }
            }
            onNodeWithTag("disabled").assertIsNotEnabled()
            onNodeWithTag("disabled").performClick()
            waitForIdle()
            assertEquals(0, clicks)
        }
    }

    @Test
    fun selectableCardTogglesAndExposesCheckboxSemantics() {
        var clicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    Column {
                        SelectableCard(
                            selected = true,
                            onClick = { clicks++ },
                            modifier = Modifier.testTag("selected"),
                            label = "Plan A",
                        ) {
                            Text("Plan A")
                        }
                        SelectableCard(
                            selected = false,
                            onClick = {},
                            modifier = Modifier.testTag("unselected"),
                        ) {
                            Text("Plan B")
                        }
                    }
                }
            }
            onNodeWithTag("selected")
                .assertIsSelected()
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
            onNodeWithContentDescription("Plan A").assertExists()
            onNodeWithTag("unselected").assertIsNotSelected()
            onNodeWithTag("selected").performClick()
            waitForIdle()
            assertEquals(1, clicks)
        }
    }

    @Test
    fun disabledSelectableCardDoesNotInvokeOnClick() {
        var clicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    SelectableCard(
                        selected = false,
                        onClick = { clicks++ },
                        modifier = Modifier.testTag("disabled"),
                        enabled = false,
                    ) {
                        Text("disabled selectable")
                    }
                }
            }
            onNodeWithTag("disabled").assertIsNotEnabled()
            onNodeWithTag("disabled").performClick()
            waitForIdle()
            assertEquals(0, clicks)
        }
    }

    @Test
    fun selectedCardDrawsAccentInsetRing() {
        val scheme = lightColorScheme()
        val backdrop = Color(0xFF00FF00)
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    Box(modifier = Modifier.size(160.dp, 80.dp).background(backdrop)) {
                        SelectableCard(
                            selected = true,
                            onClick = {},
                            variant = CardVariant.Transparent,
                            modifier = Modifier.fillMaxSize().testTag("ring"),
                        ) {}
                    }
                }
            }
            val pixels = onNodeWithTag("ring").captureToImage().toPixelMap()
            assertColorNear(scheme.accent, pixels[0, pixels.height / 2])
            assertColorNear(scheme.accent, pixels[pixels.width - 1, pixels.height / 2])
            assertColorNear(backdrop, pixels[pixels.width / 2, pixels.height / 2])
        }
    }

    @Test
    fun selectableCardWithIndicatorRendersIndicatorAndContent() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    SelectableCard(
                        selected = true,
                        onClick = {},
                        indicator = { Text("ind") },
                    ) {
                        Text("label text")
                    }
                }
            }
            onNodeWithText("ind", useUnmergedTree = true).assertExists()
            onNodeWithText("label text", useUnmergedTree = true).assertExists()
        }
    }

    @Test
    fun cardVariantsKeepFullSixteenDpInsetForBorderAndContent() {
        runComposeUiTest {
            setContent {
                C5Theme(sizes = Sizes(borderWidth = 4.dp)) {
                    Column {
                        Card(modifier = Modifier.testTag("defaultCard")) {
                            Box(Modifier.size(40.dp, 24.dp))
                        }
                        Card(
                            variant = CardVariant.Transparent,
                            modifier = Modifier.testTag("transparentCard"),
                        ) {
                            Box(Modifier.size(40.dp, 24.dp))
                        }
                    }
                }
            }
            for (tag in listOf("defaultCard", "transparentCard")) {
                val size = onNodeWithTag(tag).fetchSemanticsNode().size
                assertEquals(72, size.width, "$tag width")
                assertEquals(56, size.height, "$tag height")
            }
        }
    }

    @Test
    fun interactiveCardsKeepFullSixteenDpInset() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Column {
                        ClickableCard(
                            onClick = {},
                            modifier = Modifier.testTag("clickableCard"),
                        ) {
                            Box(Modifier.size(40.dp, 24.dp))
                        }
                        SelectableCard(
                            selected = false,
                            onClick = {},
                            modifier = Modifier.testTag("selectableCard"),
                        ) {
                            Box(Modifier.size(40.dp, 24.dp))
                        }
                    }
                }
            }
            for (tag in listOf("clickableCard", "selectableCard")) {
                val size = onNodeWithTag(tag).fetchSemanticsNode().size
                assertEquals(72, size.width, "$tag width")
                assertEquals(56, size.height, "$tag height")
            }
        }
    }
}
