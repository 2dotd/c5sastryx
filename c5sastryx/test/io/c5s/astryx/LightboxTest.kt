package io.c5s.astryx

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class LightboxTest {

    @Test
    fun lightboxDefaultsUseAstryxTokens() {
        assertEquals(12.dp, LightboxDefaults.inset)
        assertEquals(36.dp, LightboxDefaults.controlSize)
        assertEquals(600.dp, LightboxDefaults.captionMaxWidth)
    }

    @Test
    fun lightboxDefaultColorsComeFromLightboxTokens() {
        val scheme = lightColorScheme()
        var colors: LightboxColors? = null
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    colors = LightboxDefaults.colors()
                    Text("lightbox-colors")
                }
            }
            waitForIdle()
            onNodeWithText("lightbox-colors").assertExists()
        }
        assertEquals(scheme.overlay, colors?.scrimColor)
        assertEquals(scheme.onLight.copy(alpha = 0.75f), colors?.controlBackingColor)
        assertEquals(scheme.onDark, colors?.controlContentColor)
        assertEquals(scheme.onLight.copy(alpha = 0.75f), colors?.counterBackingColor)
        assertEquals(scheme.onDark, colors?.counterContentColor)
        assertEquals(scheme.onLight.copy(alpha = 0.9f), colors?.captionBackingColor)
        assertEquals(scheme.onDark, colors?.captionContentColor)
    }

    @Test
    fun lightboxShowsMediaCounterCaptionAndControls() = runComposeUiTest {
        setContent {
            C5Theme {
                Lightbox(
                    onDismissRequest = {},
                    pageCount = 3,
                    defaultIndex = 1,
                    caption = "Sunset over the bay",
                    media = { page -> Text("Media $page") },
                )
            }
        }
        waitForIdle()
        onNodeWithText("Media 1").assertExists()
        onNodeWithText("2 / 3").assertExists()
        onNodeWithText("Sunset over the bay").assertExists()
        onNodeWithContentDescription("Close").assertExists()
        onNodeWithContentDescription("Previous").assertExists()
        onNodeWithContentDescription("Next").assertExists()
    }

    @Test
    fun lightboxNavigatesPagesAndDismisses() = runComposeUiTest {
        var dismissed = false
        var lastIndex = -1
        setContent {
            C5Theme {
                Lightbox(
                    onDismissRequest = { dismissed = true },
                    pageCount = 3,
                    onIndexChange = { lastIndex = it },
                    media = { page -> Text("Media $page") },
                )
            }
        }
        waitForIdle()
        onNodeWithText("Media 0").assertExists()
        onNodeWithText("1 / 3").assertExists()
        onNodeWithContentDescription("Previous").performClick()
        waitForIdle()
        onNodeWithText("1 / 3").assertExists()
        assertEquals(-1, lastIndex)
        onNodeWithContentDescription("Next").performClick()
        waitForIdle()
        onNodeWithText("Media 1").assertExists()
        onNodeWithText("2 / 3").assertExists()
        assertEquals(1, lastIndex)
        onNodeWithContentDescription("Next").performClick()
        waitForIdle()
        onNodeWithText("3 / 3").assertExists()
        onNodeWithContentDescription("Next").performClick()
        waitForIdle()
        onNodeWithText("3 / 3").assertExists()
        assertEquals(2, lastIndex)
        onNodeWithContentDescription("Close").performClick()
        waitForIdle()
        assertEquals(true, dismissed)
    }

    @Test
    fun lightboxHidesSinglePageNavigationControls() = runComposeUiTest {
        setContent {
            C5Theme {
                Lightbox(
                    onDismissRequest = {},
                    pageCount = 1,
                    media = { Text("Solo media") },
                )
            }
        }
        waitForIdle()
        onNodeWithText("Solo media").assertExists()
        onNodeWithContentDescription("Previous").assertDoesNotExist()
        onNodeWithContentDescription("Next").assertDoesNotExist()
        onNodeWithText("1 / 1").assertDoesNotExist()
    }

    @Test
    fun lightboxHidesWhenNotVisible() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setContent {
            C5Theme {
                Lightbox(
                    onDismissRequest = {},
                    visible = visible,
                    media = { Text("Hidden media") },
                )
            }
        }
        onNodeWithText("Hidden media").assertDoesNotExist()
        visible = true
        waitForIdle()
        onNodeWithText("Hidden media").assertExists()
    }

    @Test
    fun lightboxRendersInLightAndDarkWithZoom() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Lightbox(
                            onDismissRequest = {},
                            pageCount = 2,
                            caption = "Caption",
                            hasZoom = true,
                            media = { Text("Lightbox media") },
                        )
                    }
                }
                waitForIdle()
                onNodeWithText("Lightbox media").assertExists()
                onNodeWithText("Caption").assertExists()
            }
        }
    }
}
