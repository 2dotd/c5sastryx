package io.c5s.astryx

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class TextFieldStateSyncTest {

    @Test
    fun textInputTypingUpdatesOnValueChangeAndDisplay() = runComposeUiTest {
        val value = mutableStateOf("")
        var changes = 0
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                TextInput(
                    label = "Name",
                    value = value.value,
                    onValueChange = {
                        value.value = it
                        changes++
                    },
                )
            }
        }
        onNode(hasSetTextAction()).performTextInput("hello")
        waitForIdle()
        assertEquals("hello", value.value)
        assertEquals(1, changes)
        onNode(hasSetTextAction()).assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("hello"),
            ),
        )
    }

    @Test
    fun textInputExternalValueChangeUpdatesDisplay() = runComposeUiTest {
        val value = mutableStateOf("initial")
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                TextInput(
                    label = "Name",
                    value = value.value,
                    onValueChange = { value.value = it },
                )
            }
        }
        onNode(hasSetTextAction()).assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("initial"),
            ),
        )
        runOnIdle { value.value = "updated" }
        waitForIdle()
        onNode(hasSetTextAction()).assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("updated"),
            ),
        )
    }

    @Test
    fun textInputTypingInMiddleKeepsCursorPosition() = runComposeUiTest {
        val value = mutableStateOf("abcd")
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                TextInput(
                    label = "Name",
                    value = value.value,
                    onValueChange = { value.value = it },
                )
            }
        }
        val field = onNode(hasSetTextAction())
        field.performClick()
        field.performTextInputSelection(TextRange(2))
        field.performTextInput("X")
        waitForIdle()
        assertEquals("abXcd", value.value)
        field.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("abXcd"),
            ),
        )
        field.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.TextSelectionRange,
                TextRange(3),
            ),
        )
    }

    @Test
    fun textInputOnSubmitStillFires() = runComposeUiTest {
        val value: MutableState<String> = mutableStateOf("")
        var submissions = 0
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                TextInput(
                    label = "Search",
                    value = value.value,
                    onValueChange = { value.value = it },
                    onSubmit = { submissions++ },
                )
            }
        }
        onNode(hasSetTextAction()).performTextInput("query")
        waitForIdle()
        onNode(hasSetTextAction()).performImeAction()
        waitForIdle()
        assertEquals("query", value.value)
        assertEquals(1, submissions)
    }

    @Test
    fun numberInputBlocksInvalidCharacters() = runComposeUiTest {
        val value = mutableStateOf("12")
        var changes = 0
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                NumberInput(
                    label = "Quantity",
                    value = value.value,
                    onValueChange = {
                        value.value = it
                        changes++
                    },
                )
            }
        }
        val field = onNode(hasSetTextAction())
        field.performTextInput("ab")
        assertEquals("12", value.value)
        assertEquals(0, changes)
        field.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("12"),
            ),
        )
        onNodeWithText("Quantity").assertExists()
    }
}
