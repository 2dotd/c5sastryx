package io.c5s.astryx

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class InputsControlsTest {

    @Test
    fun stepperIncrementsDecrementsAndClamps() = runComposeUiTest {
        var captured = 0
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var value by remember { mutableStateOf(2) }
                Stepper(
                    label = "Quantity",
                    value = value,
                    onValueChange = {
                        value = it
                        captured = it
                    },
                    min = 1,
                    max = 3,
                )
            }
        }
        onNodeWithText("Quantity").assertExists()
        onNodeWithText("2").assertExists()
        onNodeWithContentDescription("Increase Quantity").performClick()
        assertEquals(3, captured)
        onNodeWithText("3").assertExists()
        onNodeWithContentDescription("Increase Quantity").assertIsNotEnabled()
        onNodeWithContentDescription("Decrease Quantity").performClick()
        onNodeWithText("2").assertExists()
        onNodeWithContentDescription("Decrease Quantity").performClick()
        assertEquals(1, captured)
        onNodeWithContentDescription("Decrease Quantity").assertIsNotEnabled()
    }

    @Test
    fun stepperDisabledBlocksButtons() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = darkColorScheme()) {
                Stepper(
                    label = "Quantity",
                    value = 5,
                    onValueChange = {},
                    enabled = false,
                    description = "How many",
                    status = FieldStatus("Out of stock", FieldStatusType.Error),
                )
            }
        }
        onNodeWithText("How many").assertExists()
        onNodeWithText("Out of stock").assertExists()
        onNodeWithContentDescription("Increase Quantity").assertIsNotEnabled()
        onNodeWithContentDescription("Decrease Quantity").assertIsNotEnabled()
    }

    @Test
    fun fileInputBrowsesListsAndRemovesFiles() = runComposeUiTest {
        var browsed = 0
        var removed: String? = null
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                FileInput(
                    label = "Attachments",
                    onBrowse = { browsed++ },
                    accept = ".png, .pdf",
                    multiple = true,
                    description = "Up to 5 files",
                    status = FieldStatus("Ready to upload", FieldStatusType.Success),
                    files = listOf("design.png", "spec.pdf"),
                    onRemoveFile = { removed = it },
                )
            }
        }
        onNodeWithText("Attachments").assertExists()
        onNodeWithText("Up to 5 files").assertExists()
        onNodeWithText("Accepted: .png, .pdf").assertExists()
        onNodeWithText("Click to upload").performClick()
        assertEquals(1, browsed)
        onNodeWithText("design.png").assertExists()
        onNodeWithText("spec.pdf").assertExists()
        onNodeWithContentDescription("Remove design.png").performClick()
        assertEquals("design.png", removed)
    }

    @Test
    fun fileInputDisabledBlocksBrowse() = runComposeUiTest {
        var browsed = 0
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                FileInput(
                    label = "Attachments",
                    onBrowse = { browsed++ },
                    enabled = false,
                    isOptional = true,
                )
            }
        }
        onNodeWithText("Optional").assertExists()
        onNodeWithText("Click to upload").performClick()
        assertEquals(0, browsed)
    }

    @Test
    fun listInputAddsEditsAndRemovesValues() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var values by remember { mutableStateOf(listOf("alpha")) }
                ListInput(
                    label = "Tags",
                    values = values,
                    onValuesChange = { values = it },
                    placeholder = "Tag name",
                    minItems = 1,
                )
            }
        }
        onNodeWithContentDescription("Tags item 1").assertExists()
        onNodeWithContentDescription("Remove Tags item 1").assertDoesNotExist()
        onNodeWithText("Add item").performClick()
        onNodeWithContentDescription("Tags item 2").assertExists()
        onNodeWithContentDescription("Remove Tags item 1").performClick()
        onNodeWithContentDescription("Remove Tags item 1").assertDoesNotExist()
    }

    @Test
    fun selectableCardGroupSingleSelection() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var plan by remember { mutableStateOf<String?>("free") }
                SelectableCardGroup(
                    label = "Plan",
                    value = plan,
                    onValueChange = { plan = it },
                    isClearable = true,
                ) {
                    item("free") { Text("Free") }
                    item("pro") { Text("Pro") }
                    item("team", enabled = false) { Text("Team") }
                }
            }
        }
        onNodeWithText("Free").assertIsSelected()
        onNodeWithText("Pro").performClick()
        onNodeWithText("Pro").assertIsSelected()
        onNodeWithText("Free").assertIsNotSelected()
        onNodeWithText("Pro").performClick()
        onNodeWithText("Pro").assertIsNotSelected()
        onNodeWithText("Team").assertIsNotEnabled()
    }

    @Test
    fun selectableCardGroupMultiSelection() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var selected by remember { mutableStateOf(setOf("a")) }
                SelectableCardGroup(
                    label = "Add-ons",
                    value = selected,
                    onValueChange = { selected = it },
                    orientation = ButtonOrientation.Vertical,
                ) {
                    item("a") { Text("Backup") }
                    item("b") { Text("Analytics") }
                }
            }
        }
        onNodeWithText("Backup").assertIsSelected()
        onNodeWithText("Analytics").assertIsNotSelected()
        onNodeWithText("Analytics").performClick()
        onNodeWithText("Analytics").assertIsSelected()
        onNodeWithText("Backup").performClick()
        onNodeWithText("Backup").assertIsNotSelected()
    }
}
