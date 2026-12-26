package io.c5s.astryx

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class HoverCardTest {

    @Test
    fun hoverCardDefaultsUseAstryxTokens() {
        assertEquals(12.dp, HoverCardDefaults.padding)
        assertEquals(4.dp, HoverCardDefaults.gap)
        assertEquals(320.dp, HoverCardDefaults.maxWidth)
        assertEquals(300, HoverCardDefaults.delayMillis)
        assertEquals(200, HoverCardDefaults.hideDelayMillis)
        assertEquals(ElevationLevel.Med, HoverCardDefaults.elevation)
    }

    @Test
    fun hoverCardDefaultColorsComeFromSurfaceTokens() {
        val scheme = lightColorScheme()
        var colors: HoverCardColors? = null
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    colors = HoverCardDefaults.colors()
                    Text("hovercard-colors")
                }
            }
            waitForIdle()
            onNodeWithText("hovercard-colors").assertExists()
        }
        assertEquals(scheme.backgroundSurface, colors?.containerColor)
        assertEquals(scheme.textPrimary, colors?.contentColor)
    }

    @Test
    fun hoverCardShowsContentWhenExpanded() = runComposeUiTest {
        var expanded by mutableStateOf(false)
        setContent {
            C5Theme {
                HoverCard(
                    expanded = expanded,
                    trigger = { Text("Ada Lovelace") },
                ) {
                    Text("Mathematician")
                }
            }
        }
        onNodeWithText("Ada Lovelace").assertExists()
        onNodeWithText("Mathematician").assertDoesNotExist()
        expanded = true
        waitForIdle()
        onNodeWithText("Mathematician").assertExists()
    }

    @Test
    fun hoverCardStaysHiddenUntilTriggered() = runComposeUiTest {
        setContent {
            C5Theme {
                HoverCard(trigger = { Text("Trigger") }) {
                    Text("Preview")
                }
            }
        }
        onNodeWithText("Trigger").assertExists()
        onNodeWithText("Preview").assertDoesNotExist()
    }
}
