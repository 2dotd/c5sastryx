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
class PopoverTest {

    @Test
    fun popoverDefaultsUseAstryxTokens() {
        assertEquals(12.dp, PopoverDefaults.padding)
        assertEquals(4.dp, PopoverDefaults.gap)
        assertEquals(480.dp, PopoverDefaults.maxWidth)
        assertEquals(ElevationLevel.Low, PopoverDefaults.elevation)
    }

    @Test
    fun popoverDefaultColorsComeFromPopoverTokens() {
        val scheme = lightColorScheme()
        var colors: PopoverColors? = null
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    colors = PopoverDefaults.colors()
                    Text("popover-colors")
                }
            }
            waitForIdle()
            onNodeWithText("popover-colors").assertExists()
        }
        assertEquals(scheme.backgroundPopover, colors?.containerColor)
        assertEquals(scheme.textPrimary, colors?.contentColor)
    }

    @Test
    fun popoverShowsContentOnlyWhenExpanded() = runComposeUiTest {
        var expanded by mutableStateOf(false)
        setContent {
            C5Theme {
                Popover(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    trigger = { Text("Filter") },
                ) {
                    Text("Filter form")
                }
            }
        }
        onNodeWithText("Filter").assertExists()
        onNodeWithText("Filter form").assertDoesNotExist()
        expanded = true
        waitForIdle()
        onNodeWithText("Filter form").assertExists()
    }

    @Test
    fun popoverRendersInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Popover(
                            expanded = true,
                            onDismissRequest = {},
                            width = 240.dp,
                            placement = PopupPlacement.Above,
                            alignment = PopupAlignment.End,
                            trigger = { Text("Filter-$scheme") },
                        ) {
                            Text("Popover body")
                        }
                    }
                }
                onNodeWithText("Popover body").assertExists()
            }
        }
    }
}
