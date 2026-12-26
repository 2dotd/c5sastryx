package io.c5s.astryx

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Phase-1 gate for the flat foundation layer: Text, ProvideTextStyle, Surface and indication. */
@OptIn(ExperimentalTestApi::class)
class FoundationTest {

    // ── Text ─────────────────────────────────────────────────────────────────

    @Test
    fun textDefaultsToLocalTextStyleAndLocalContentColor() = runComposeUiTest {
        var resolved: TextStyle? = null
        val contentColor = Color(0xFF123456)
        setContent {
            CompositionLocalProvider(
                LocalTextStyle provides TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold),
                LocalContentColor provides contentColor,
            ) {
                Text("hello", onTextLayout = { resolved = it.layoutInput.style })
            }
        }
        waitForIdle()
        val style = assertNotNull(resolved)
        assertEquals(22.sp, style.fontSize)
        assertEquals(FontWeight.SemiBold, style.fontWeight)
        assertEquals(contentColor, style.color)
    }

    @Test
    fun provideTextStyleMergesWithEnclosingStyle() = runComposeUiTest {
        var resolved: TextStyle? = null
        setContent {
            ProvideTextStyle(TextStyle(fontSize = 20.sp)) {
                ProvideTextStyle(TextStyle(letterSpacing = 2.sp, fontWeight = FontWeight.Bold)) {
                    Text("merged", onTextLayout = { resolved = it.layoutInput.style })
                }
            }
        }
        waitForIdle()
        val style = assertNotNull(resolved)
        assertEquals(20.sp, style.fontSize)
        assertEquals(2.sp, style.letterSpacing)
        assertEquals(FontWeight.Bold, style.fontWeight)
    }

    @Test
    fun textAlignIsNullableAndKeepsProvidedAlignment() = runComposeUiTest {
        var inherited: TextStyle? = null
        var overridden: TextStyle? = null
        setContent {
            ProvideTextStyle(TextStyle(textAlign = TextAlign.Center)) {
                Column {
                    Text("inherited", onTextLayout = { inherited = it.layoutInput.style })
                    Text(
                        "overridden",
                        textAlign = TextAlign.End,
                        onTextLayout = { overridden = it.layoutInput.style },
                    )
                }
            }
        }
        waitForIdle()
        assertEquals(TextAlign.Center, assertNotNull(inherited).textAlign)
        assertEquals(TextAlign.End, assertNotNull(overridden).textAlign)
    }

    // ── Surface ──────────────────────────────────────────────────────────────

    @Test
    fun surfaceProvidesContentColor() = runComposeUiTest {
        var observed: Color? = null
        val contentColor = Color(0xFFAA0000)
        setContent {
            Surface(contentColor = contentColor) {
                observed = LocalContentColor.current
            }
        }
        waitForIdle()
        assertEquals(contentColor, observed)
    }

    @Test
    fun surfaceAppliesColorShapeAndBorder() = runComposeUiTest {
        val container = Color(0xFF102030)
        val borderColor = Color(0xFF00FF00)
        setContent {
            Surface(
                modifier = Modifier.size(100.dp).testTag("surface"),
                shape = RoundedCornerShape(16.dp),
                color = container,
                contentColor = Color.White,
                border = BorderStroke(8.dp, borderColor),
            ) {}
        }
        val pixels = onNodeWithTag("surface").captureToImage().toPixelMap()
        assertEquals(container, pixels[pixels.width / 2, pixels.height / 2])
        assertEquals(borderColor, pixels[pixels.width / 2, pixels.height * 2 / 100])
        assertEquals(Color.Transparent, pixels[0, 0])
    }

    @Test
    fun clickableSurfaceInvokesOnClick() = runComposeUiTest {
        var clicks = 0
        setContent {
            Surface(
                onClick = { clicks++ },
                modifier = Modifier.testTag("clickable"),
                color = Color.White,
            ) {
                Text("click me")
            }
        }
        onNodeWithTag("clickable").performClick()
        waitForIdle()
        assertEquals(1, clicks)
    }

    @Test
    fun disabledSurfaceDoesNotInvokeOnClick() = runComposeUiTest {
        var clicks = 0
        setContent {
            Surface(
                onClick = { clicks++ },
                modifier = Modifier.testTag("disabled"),
                enabled = false,
                color = Color.White,
            ) {
                Text("disabled")
            }
        }
        onNodeWithTag("disabled").assertIsNotEnabled()
        onNodeWithTag("disabled").performClick()
        waitForIdle()
        assertEquals(0, clicks)
    }

    // ── Indication: focus ring ───────────────────────────────────────────────

    @Test
    fun focusRingIsDrawnWhenFocused() = runComposeUiTest {
        val focusColor = Color(0xFFFF0000)
        val interactionSource = MutableInteractionSource()
        val focusRequester = FocusRequester()
        val indication = C5OverlayIndication(
            hoverColor = Color(0x11000000),
            pressedColor = Color(0x22000000),
            focusColor = focusColor,
            focusWidth = 4.dp,
            focusOffset = 2.dp,
            shape = RectangleShape,
        )
        val interactions = mutableListOf<Any>()
        setContent {
            LaunchedEffect(interactionSource) {
                interactionSource.interactions.collect { interactions.add(it) }
            }
            Box(
                Modifier
                    .size(100.dp)
                    .testTag("focusable")
                    .background(Color.White)
                    .indication(interactionSource, indication)
                    .focusRequester(focusRequester)
                    .focusable(interactionSource = interactionSource),
            )
        }
        waitForIdle()

        val before = onNodeWithTag("focusable").captureToImage().toPixelMap()
        assertEquals(Color.White, before[before.width / 2, before.height / 2])

        runOnIdle { focusRequester.requestFocus() }
        waitForIdle()

        onNodeWithTag("focusable").assertIsFocused()
        assertTrue(interactions.any { it is FocusInteraction.Focus })

        val focused = onNodeWithTag("focusable").captureToImage().toPixelMap()
        // Ring stroke spans 2dp..6dp from the edge (offset 2dp + width 4dp); sample its 4dp center.
        val ringX = (focused.width * 0.04f).toInt()
        assertEquals(focusColor, focused[ringX, focused.height / 2])
        assertEquals(Color.White, focused[focused.width / 2, focused.height / 2])
    }
}
