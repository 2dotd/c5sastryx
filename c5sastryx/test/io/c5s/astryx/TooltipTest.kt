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
class TooltipTest {

    @Test
    fun tooltipDefaultsUseAstryxTokens() {
        assertEquals(8.dp, TooltipDefaults.paddingHorizontal)
        assertEquals(4.dp, TooltipDefaults.paddingVertical)
        assertEquals(4.dp, TooltipDefaults.gap)
        assertEquals(300.dp, TooltipDefaults.maxWidth)
        assertEquals(200, TooltipDefaults.delayMillis)
        assertEquals(0, TooltipDefaults.hideDelayMillis)
    }

    @Test
    fun tooltipDefaultColorsAreInverted() {
        val scheme = lightColorScheme()
        var colors: TooltipColors? = null
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    colors = TooltipDefaults.colors()
                    Text("tooltip-colors")
                }
            }
            waitForIdle()
            onNodeWithText("tooltip-colors").assertExists()
        }
        assertEquals(scheme.backgroundInverted, colors?.containerColor)
        assertEquals(scheme.backgroundSurface, colors?.contentColor)
    }

    @Test
    fun tooltipShowsBubbleWhenExpanded() = runComposeUiTest {
        var expanded by mutableStateOf(false)
        setContent {
            C5Theme {
                Tooltip(
                    text = "Helpful hint",
                    expanded = expanded,
                    content = { Text("Hover me") },
                )
            }
        }
        onNodeWithText("Hover me").assertExists()
        onNodeWithText("Helpful hint").assertDoesNotExist()
        expanded = true
        waitForIdle()
        onNodeWithText("Helpful hint").assertExists()
    }

    @Test
    fun tooltipStaysHiddenUntilTriggered() = runComposeUiTest {
        setContent {
            C5Theme {
                Tooltip(
                    text = "Hidden hint",
                    content = { Text("Trigger") },
                )
            }
        }
        onNodeWithText("Trigger").assertExists()
        onNodeWithText("Hidden hint").assertDoesNotExist()
    }
}
