package io.c5s.astryx

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import io.c5s.astryx.icons.C5Icons
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FieldTest {

    @Test
    fun textInputAcceptsInputAndShowsPlaceholder() = runComposeUiTest {
        var captured = ""
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var value by remember { mutableStateOf("") }
                TextInput(
                    label = "Email",
                    value = value,
                    onValueChange = {
                        value = it
                        captured = it
                    },
                    placeholder = "you@example.com",
                    modifier = Modifier.testTag("email"),
                )
            }
        }
        onNodeWithText("Email").assertExists()
        onNodeWithText("you@example.com").assertExists()
        onNode(hasSetTextAction()).performTextInput("ada@c5s.dev")
        assertEquals("ada@c5s.dev", captured)
        onNodeWithText("you@example.com").assertDoesNotExist()
    }

    @Test
    fun textInputDisabledAndHiddenLabel() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = darkColorScheme()) {
                TextInput(
                    label = "Secret",
                    value = "abc",
                    onValueChange = {},
                    enabled = false,
                    isLabelHidden = true,
                    modifier = Modifier.testTag("secret"),
                )
            }
        }
        onNodeWithText("Secret").assertDoesNotExist()
        onNodeWithContentDescription("Secret").assertExists()
        onNodeWithContentDescription("Secret").assert(
            SemanticsMatcher.keyNotDefined(SemanticsActions.SetText),
        )
    }

    @Test
    fun textInputStatusErrorAndDescription() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                TextInput(
                    label = "Email",
                    value = "",
                    onValueChange = {},
                    description = "We never share it",
                    status = FieldStatus("Enter a valid address", FieldStatusType.Error),
                    isRequired = true,
                    leadingIcon = C5Icons.Search,
                )
                TextInput(
                    label = "Username",
                    value = "ada",
                    onValueChange = {},
                    status = FieldStatus("Available", FieldStatusType.Success),
                    isOptional = true,
                )
            }
        }
        onNodeWithText("We never share it").assertExists()
        onNodeWithText("Enter a valid address").assertExists()
        onNodeWithText("Required").assertExists()
        onNodeWithText("Optional").assertExists()
        onNodeWithText("Available").assertExists()
    }

    @Test
    fun fieldAndInputGroupComposeTogether() = runComposeUiTest {
        var captured = ""
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                Field(
                    label = "Price",
                    description = "In USD",
                    status = FieldStatus("Must be positive", FieldStatusType.Warning),
                    isRequired = true,
                ) {
                    var value by remember { mutableStateOf("") }
                    InputGroup {
                        InputGroupText("$")
                        TextInput(
                            label = "Amount",
                            value = value,
                            onValueChange = {
                                value = it
                                captured = it
                            },
                            isLabelHidden = true,
                            modifier = Modifier.weight(1f).testTag("amount"),
                        )
                        InputGroupText(".00")
                    }
                }
            }
        }
        onNodeWithText("Price").assertExists()
        onNodeWithText("In USD").assertExists()
        onNodeWithText("Must be positive").assertExists()
        onNodeWithText("$").assertExists()
        onNodeWithText(".00").assertExists()
        onNode(hasSetTextAction()).performTextInput("42")
        assertEquals("42", captured)
    }

    @Test
    fun inputGroupAppliesToTextInputSizing() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                FormLayout {
                    InputGroup(size = ButtonSize.Lg, enabled = false) {
                        InputGroupText("https://", enabled = false)
                        TextInput(
                            label = "URL",
                            value = "",
                            onValueChange = {},
                            isLabelHidden = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
        onNodeWithText("https://").assertExists()
        onNodeWithContentDescription("URL").assert(
            SemanticsMatcher.keyNotDefined(SemanticsActions.SetText),
        )
    }

    @Test
    fun textAreaAcceptsMultiLineInput() = runComposeUiTest {
        var captured = ""
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var value by remember { mutableStateOf("") }
                TextArea(
                    label = "Notes",
                    value = value,
                    onValueChange = {
                        value = it
                        captured = it
                    },
                    placeholder = "Write something",
                    modifier = Modifier.testTag("notes"),
                )
            }
        }
        onNodeWithText("Notes").assertExists()
        onNodeWithText("Write something").assertExists()
        onNode(hasSetTextAction()).performTextInput("Hello")
        assertEquals("Hello", captured)
    }

    @Test
    fun numberInputStepperAdjustsAndRespectsBounds() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var value by remember { mutableStateOf("1") }
                NumberInput(
                    label = "Seats",
                    value = value,
                    onValueChange = { value = it },
                    min = 1f,
                    max = 3f,
                    step = 1f,
                )
            }
        }
        onNodeWithText("Seats").assertExists()
        onNodeWithContentDescription("Decrease").assertIsNotEnabled()
        onNodeWithContentDescription("Increase").performClick()
        onNodeWithContentDescription("Increase").performClick()
        onNode(hasSetTextAction()).assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("3"),
            ),
        )
        onNodeWithContentDescription("Increase").assertIsNotEnabled()
        onNodeWithContentDescription("Decrease").performClick()
        onNode(hasSetTextAction()).assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("2"),
            ),
        )
    }
}
