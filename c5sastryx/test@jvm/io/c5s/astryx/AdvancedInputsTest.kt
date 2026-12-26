package io.c5s.astryx

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class AdvancedInputsTest {

    @Test
    fun typeaheadFiltersAndSelectsOption() = runComposeUiTest {
        var value = ""
        var selectedItem: TypeaheadItem? = null
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var text by remember { mutableStateOf("") }
                Typeahead(
                    label = "City",
                    value = text,
                    onValueChange = {
                        text = it
                        value = it
                    },
                    options = listOf(
                        TypeaheadItem("paris", "Paris"),
                        TypeaheadItem("parma", "Parma"),
                        TypeaheadItem("rome", "Rome"),
                    ),
                    onOptionSelected = { selectedItem = it },
                    isLabelHidden = true,
                )
            }
        }
        onNodeWithContentDescription("City").performTextInput("ro")
        onNodeWithText("Rome").assertExists()
        onNodeWithText("Paris").assertDoesNotExist()
        onNodeWithText("Rome").performClick()
        assertEquals("Rome", value)
        assertEquals(TypeaheadItem("rome", "Rome"), selectedItem)
    }

    @Test
    fun tokenizerAddsTokensViaEnterAndSuggestionsAndRemoves() = runComposeUiTest {
        var latest = emptyList<String>()
        setContent {
            C5Theme(colorScheme = darkColorScheme()) {
                var tokens by remember { mutableStateOf(listOf("seed")) }
                Tokenizer(
                    label = "Topics",
                    tokens = tokens,
                    onTokensChange = {
                        tokens = it
                        latest = it
                    },
                    suggestions = listOf("kotlin", "compose"),
                )
            }
        }
        onNodeWithText("Topics").assertExists()
        onNode(hasSetTextAction()).performTextInput("android")
        onNode(hasSetTextAction()).performImeAction()
        assertEquals(listOf("seed", "android"), latest)
        onNodeWithText("kotlin").performClick()
        assertEquals(listOf("seed", "android", "kotlin"), latest)
        onNodeWithContentDescription("Remove kotlin").assertExists()
        onNodeWithContentDescription("Remove android").performClick()
        assertEquals(listOf("seed", "kotlin"), latest)
    }

    @Test
    fun powerSearchClearsAndSubmits() = runComposeUiTest {
        var value = ""
        var submissions = 0
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var text by remember { mutableStateOf("") }
                PowerSearch(
                    label = "Search",
                    value = text,
                    onValueChange = {
                        text = it
                        value = it
                    },
                    onSubmit = { submissions++ },
                )
            }
        }
        onNodeWithText("Search").assertExists()
        onNodeWithContentDescription("Clear search").assertDoesNotExist()
        onNode(hasSetTextAction()).performTextInput("design")
        assertEquals("design", value)
        onNodeWithContentDescription("Clear search").performClick()
        assertEquals("", value)
        onNodeWithContentDescription("Clear search").assertDoesNotExist()
        onNode(hasSetTextAction()).performTextInput("tokens")
        onNode(hasSetTextAction()).performImeAction()
        assertEquals(1, submissions)
    }
}
