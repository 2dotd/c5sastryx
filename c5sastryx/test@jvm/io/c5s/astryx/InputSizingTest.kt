package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class InputSizingTest {

    @Test
    fun textAreaRowsThreeIsEightyFourDpTall() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                Box(modifier = Modifier.size(width = 240.dp, height = 1200.dp)) {
                    TextArea(
                        label = "Notes",
                        value = "",
                        onValueChange = {},
                        isLabelHidden = true,
                        modifier = Modifier.testTag("text-area"),
                    )
                }
            }
        }
        val bounds = onNodeWithTag("text-area").getBoundsInRoot()
        assertEquals(240f, (bounds.right - bounds.left).value, 0.5f)
        assertEquals(84f, (bounds.bottom - bounds.top).value, 0.5f)
    }

    @Test
    fun textAreaGrowsWithContent() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                Box(modifier = Modifier.size(width = 240.dp, height = 1200.dp)) {
                    TextArea(
                        label = "Notes",
                        value = "Line one\nLine two\nLine three\nLine four\nLine five",
                        onValueChange = {},
                        isLabelHidden = true,
                        modifier = Modifier.testTag("text-area"),
                    )
                }
            }
        }
        val bounds = onNodeWithTag("text-area").getBoundsInRoot()
        assertTrue((bounds.bottom - bounds.top).value > 84f)
    }

    @Test
    fun checkboxInputMdHugsContent() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                Box(modifier = Modifier.size(width = 400.dp, height = 120.dp)) {
                    var checked by remember { mutableStateOf(false) }
                    CheckboxInput(
                        label = "Accept terms",
                        checked = checked,
                        onCheckedChange = { checked = it },
                        modifier = Modifier.testTag("checkbox"),
                    )
                }
            }
        }
        val bounds = onNodeWithTag("checkbox").getBoundsInRoot()
        val width = (bounds.right - bounds.left).value
        assertEquals(24f, (bounds.bottom - bounds.top).value, 0.5f)
        assertTrue(width < 400f, "CheckboxInput spans the whole row: $width")
        assertTrue(width < 220f, "CheckboxInput too wide: $width")
    }

    @Test
    fun radioListItemHugsContent() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                Box(modifier = Modifier.size(width = 400.dp, height = 120.dp)) {
                    RadioListItem(
                        label = "Starter",
                        selected = true,
                        onClick = {},
                        modifier = Modifier.testTag("radio-item"),
                    )
                }
            }
        }
        val bounds = onNodeWithTag("radio-item").getBoundsInRoot()
        val width = (bounds.right - bounds.left).value
        assertEquals(32f, (bounds.bottom - bounds.top).value, 0.5f)
        assertTrue(width < 400f, "RadioListItem spans the whole row: $width")
    }

    @Test
    fun switchRowHugsContent() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                Box(modifier = Modifier.size(width = 400.dp, height = 120.dp)) {
                    Switch(
                        label = "Notifications",
                        checked = true,
                        onCheckedChange = {},
                        modifier = Modifier.testTag("switch"),
                    )
                }
            }
        }
        val bounds = onNodeWithTag("switch").getBoundsInRoot()
        val width = (bounds.right - bounds.left).value
        assertEquals(24f, (bounds.bottom - bounds.top).value, 0.5f)
        assertTrue(width < 400f, "Switch row spans the whole row: $width")
    }
}
