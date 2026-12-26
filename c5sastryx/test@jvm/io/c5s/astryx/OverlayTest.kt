package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class OverlayTest {

    @Test
    fun overlayDefaultsUseAstryxTokens() {
        assertEquals(12.dp, OverlayDefaults.padding)
        assertEquals(8.dp, OverlayDefaults.gap)
    }

    @Test
    fun overlayDefaultColorsFollowScrimMode() {
        val scheme = lightColorScheme()
        var darkColors: OverlayColors? = null
        var lightColors: OverlayColors? = null
        var noneColors: OverlayColors? = null
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    darkColors = OverlayDefaults.colors(OverlayScrimMode.Dark)
                    lightColors = OverlayDefaults.colors(OverlayScrimMode.Light)
                    noneColors = OverlayDefaults.colors(OverlayScrimMode.None)
                    Text("overlay-colors")
                }
            }
            waitForIdle()
            onNodeWithText("overlay-colors").assertExists()
        }
        assertEquals(scheme.overlay, darkColors?.scrimColor)
        assertEquals(scheme.onDark, darkColors?.contentColor)
        assertEquals(scheme.onDark, lightColors?.scrimColor?.copy(alpha = 1f))
        assertEquals(0.6f, lightColors?.scrimColor?.alpha ?: 0f, 0.001f)
        assertEquals(scheme.onLight, lightColors?.contentColor)
        assertEquals(Color.Transparent, noneColors?.scrimColor)
        assertEquals(scheme.textPrimary, noneColors?.contentColor)
    }

    @Test
    fun overlayHidesAndShowsContent() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setContent {
            C5Theme {
                Overlay(
                    visible = visible,
                    base = { Text("base-media") },
                ) {
                    Text("overlay-action")
                }
            }
        }
        onNodeWithText("base-media").assertExists()
        onNodeWithText("overlay-action").assertDoesNotExist()
        visible = true
        waitForIdle()
        onNodeWithText("overlay-action").assertExists()
    }

    @Test
    fun overlayShowOnHoverStartsHidden() = runComposeUiTest {
        setContent {
            C5Theme {
                Overlay(
                    showOn = OverlayShowOn.Hover,
                    base = { Text("base-media") },
                ) {
                    Text("hover-action")
                }
            }
        }
        onNodeWithText("base-media").assertExists()
        onNodeWithText("hover-action").assertDoesNotExist()
    }

    @Test
    fun overlayRendersAllVariantsInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Box {
                            for (scrim in OverlayScrimMode.values()) {
                                for (position in OverlayPosition.values()) {
                                    Overlay(
                                        visible = true,
                                        scrim = scrim,
                                        position = position,
                                        align = OverlayAlign.Center,
                                        base = { Text("base-$scrim-$position") },
                                    ) {
                                        Text("overlay-$scrim-$position")
                                    }
                                }
                            }
                        }
                    }
                }
                onNodeWithText("base-Dark-Fill").assertExists()
                onNodeWithText("overlay-Light-Bottom").assertExists()
                onNodeWithText("overlay-None-Top").assertExists()
            }
        }
    }
}
