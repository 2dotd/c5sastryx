package io.c5s.astryx

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SelectorTest {

    private val fruits = listOf(
        SelectorOption("apple", "Apple"),
        SelectorOption("banana", "Banana"),
        SelectorOption("cherry", "Cherry"),
    )

    private fun checkboxOption(label: String) =
        hasText(label) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox)

    @Test
    fun selectorOpensSelectsAndCloses() = runComposeUiTest {
        var captured: String? = null
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var value by remember { mutableStateOf<String?>(null) }
                Selector(
                    label = "Fruit",
                    options = fruits,
                    value = value,
                    onValueChange = {
                        value = it
                        captured = it
                    },
                    placeholder = "Pick a fruit",
                )
            }
        }
        onNodeWithText("Fruit").assertExists()
        onNodeWithContentDescription("Fruit").assertExists()
        onNodeWithText("Pick a fruit").assertExists()
        onNodeWithText("Banana").assertDoesNotExist()

        onNodeWithContentDescription("Fruit").performClick()
        onNodeWithText("Banana").assertExists()
        onNodeWithText("Banana").performClick()
        assertEquals("banana", captured)
        onNodeWithText("Banana").assertExists()
        onNodeWithText("Apple").assertDoesNotExist()
    }

    @Test
    fun selectorDisabledDoesNotOpen() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = darkColorScheme()) {
                Selector(
                    label = "Fruit",
                    options = fruits,
                    value = null,
                    onValueChange = {},
                    enabled = false,
                    placeholder = "Pick a fruit",
                )
            }
        }
        onNodeWithContentDescription("Fruit").performClick()
        onNodeWithText("Banana").assertDoesNotExist()
    }

    @Test
    fun multiSelectorTogglesOptionsAndStaysOpen() = runComposeUiTest {
        var selected = setOf<String>()
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var value by remember { mutableStateOf(setOf<String>()) }
                MultiSelector(
                    label = "Tags",
                    options = fruits,
                    value = value,
                    onValueChange = {
                        value = it
                        selected = it
                    },
                    searchable = false,
                )
            }
        }
        onNodeWithContentDescription("Tags").performClick()
        onNode(checkboxOption("Apple")).performClick()
        onNode(checkboxOption("Banana")).performClick()
        assertEquals(setOf("apple", "banana"), selected)
        onNode(checkboxOption("Apple")).assertIsOn()
        onNode(checkboxOption("Apple")).performClick()
        assertEquals(setOf("banana"), selected)
        onNodeWithText("Cherry").assertExists()
    }

    @Test
    fun complexSelectorGroupsAndFiltersOptions() = runComposeUiTest {
        var selected = setOf<String>()
        val options = listOf(
            SelectorOption("apple", "Apple", group = "Fruits"),
            SelectorOption("banana", "Banana", group = "Fruits"),
            SelectorOption("carrot", "Carrot", group = "Vegetables"),
        )
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var value by remember { mutableStateOf(setOf<String>()) }
                ComplexSelector(
                    label = "Food",
                    options = options,
                    value = value,
                    onValueChange = {
                        value = it
                        selected = it
                    },
                )
            }
        }
        onNodeWithContentDescription("Food").performClick()
        onNodeWithText("Fruits").assertExists()
        onNodeWithText("Vegetables").assertExists()

        onNodeWithContentDescription("Search options").performTextInput("car")
        onNodeWithText("Carrot").assertExists()
        onNodeWithText("Apple").assertDoesNotExist()
        onNode(checkboxOption("Carrot")).performClick()
        assertEquals(setOf("carrot"), selected)
    }

    @Test
    fun transferListSelectorMovesOptionsBetweenPanels() = runComposeUiTest {
        var selected = setOf("apple")
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var value by remember { mutableStateOf(setOf("apple")) }
                TransferListSelector(
                    label = "Fruit",
                    options = fruits,
                    value = value,
                    onValueChange = {
                        value = it
                        selected = it
                    },
                )
            }
        }
        onNodeWithText("Fruit").assertExists()
        onNodeWithText("Available").assertExists()
        onNodeWithText("Selected").assertExists()
        onNode(checkboxOption("Banana")).performClick()
        assertEquals(setOf("apple", "banana"), selected)
        onNode(checkboxOption("Apple")).performClick()
        assertEquals(setOf("banana"), selected)
    }
}
