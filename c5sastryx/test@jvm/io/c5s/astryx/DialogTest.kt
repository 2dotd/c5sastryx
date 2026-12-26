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
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DialogTest {

    @Test
    fun dialogDefaultsUseAstryxTokens() {
        assertEquals(400.dp, DialogDefaults.width)
        assertEquals(16.dp, DialogDefaults.padding)
        assertEquals(0.75f, DialogDefaults.maxHeightFraction)
        assertEquals(ElevationLevel.High, DialogDefaults.elevation)
    }

    @Test
    fun dialogDefaultColorsComeFromDialogTokens() {
        val scheme = lightColorScheme()
        var colors: DialogColors? = null
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    colors = DialogDefaults.colors()
                    Text("dialog-colors")
                }
            }
            waitForIdle()
            onNodeWithText("dialog-colors").assertExists()
        }
        assertEquals(scheme.backgroundSurface, colors?.containerColor)
        assertEquals(scheme.textPrimary, colors?.contentColor)
        assertEquals(scheme.overlay, colors?.scrimColor)
    }

    @Test
    fun dialogShowsAndHidesContent() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setContent {
            C5Theme {
                Dialog(onDismissRequest = {}, visible = visible) {
                    Text("Dialog body")
                }
            }
        }
        onNodeWithText("Dialog body").assertDoesNotExist()
        visible = true
        waitForIdle()
        onNodeWithText("Dialog body").assertExists()
    }

    @Test
    fun dialogRendersFullscreenVariantInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Dialog(
                            onDismissRequest = {},
                            variant = DialogVariant.Fullscreen,
                            purpose = DialogPurpose.Required,
                        ) {
                            Text("Fullscreen body")
                        }
                    }
                }
                waitForIdle()
                onNodeWithText("Fullscreen body").assertExists()
            }
        }
    }

    @Test
    fun dialogHeaderInvokesClose() = runComposeUiTest {
        var closed = false
        setContent {
            C5Theme {
                DialogHeader(
                    title = "Confirm changes",
                    subtitle = "This cannot be undone",
                    onClose = { closed = true },
                )
            }
        }
        onNodeWithText("Confirm changes").assertExists()
        onNodeWithText("This cannot be undone").assertExists()
        onNodeWithContentDescription("Close").performClick()
        assertTrue(closed)
    }
}
