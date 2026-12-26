package io.c5s.astryx

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class TimeInputTest {

    @Test
    fun timeInputDefaultsUseAstryxTokens() {
        assertEquals("HH:MM", TimeInputDefaults.placeholder)
        assertEquals("HH:MM:SS", TimeInputDefaults.placeholderWithSeconds)
        assertEquals(1, TimeInputDefaults.increment)
        assertEquals(TimeInputHourFormat.Hour24, TimeInputDefaults.hourFormat)
        assertEquals(16.dp, TimeInputDefaults.iconSize)
    }

    @Test
    fun timeInputDefaultColorsComeFromFieldTokens() {
        val scheme = lightColorScheme()
        var colors: FieldColors? = null
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    colors = TimeInputDefaults.colors()
                    Text("time-colors")
                }
            }
            waitForIdle()
            onNodeWithText("time-colors").assertExists()
        }
        assertEquals(scheme.backgroundSurface, colors?.containerColor)
        assertEquals(scheme.borderControl, colors?.containerBorderColor)
        assertEquals(scheme.accent, colors?.containerBorderColorFocused)
        assertEquals(scheme.borderError, colors?.containerBorderColorError)
        assertEquals(scheme.textPrimary, colors?.textColor)
    }

    @Test
    fun timeInputFormatsHoursPerHourFormatAndSeconds() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    TimeInput(label = "24h", value = "14:30", onValueChange = {})
                    TimeInput(label = "12h", value = "14:30", onValueChange = {}, hourFormat = TimeInputHourFormat.Hour12)
                    TimeInput(
                        label = "Midnight",
                        value = "00:05",
                        onValueChange = {},
                        hourFormat = TimeInputHourFormat.Hour12,
                    )
                    TimeInput(
                        label = "Seconds",
                        value = "14:30:05",
                        onValueChange = {},
                        hasSeconds = true,
                        hourFormat = TimeInputHourFormat.Hour12,
                    )
                    TimeInput(label = "Empty", value = "", onValueChange = {})
                    TimeInput(label = "Empty seconds", value = "", onValueChange = {}, hasSeconds = true)
                }
            }
            waitForIdle()
            onNodeWithText("14:30").assertExists()
            onNodeWithText("02:30 PM").assertExists()
            onNodeWithText("12:05 AM").assertExists()
            onNodeWithText("02:30:05 PM").assertExists()
            onNodeWithText("HH:MM").assertExists()
            onNodeWithText("HH:MM:SS").assertExists()
        }
    }

    @Test
    fun timeInputAcceptsTypedTimeWithAutoColon() = runComposeUiTest {
        var value by mutableStateOf("")
        var secondsValue by mutableStateOf("")
        setContent {
            C5Theme {
                TimeInput(label = "Start", value = value, onValueChange = { value = it })
                TimeInput(
                    label = "Precise",
                    value = secondsValue,
                    onValueChange = { secondsValue = it },
                    hasSeconds = true,
                )
            }
        }
        waitForIdle()
        val fields = onAllNodes(hasSetTextAction())
        fields[0].performTextInput("1430")
        waitForIdle()
        assertEquals("14:30", value)
        fields[1].performTextInput("143015")
        waitForIdle()
        assertEquals("14:30:15", secondsValue)
    }

    @Test
    fun timeInputTypingUpdatesValueAndEditableDisplay() = runComposeUiTest {
        val value = mutableStateOf("")
        setContent {
            C5Theme {
                TimeInput(label = "Start", value = value.value, onValueChange = { value.value = it })
            }
        }
        waitForIdle()
        val field = onNode(hasSetTextAction())
        field.performTextInput("1430")
        waitForIdle()
        assertEquals("14:30", value.value)
        field.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("14:30"),
            ),
        )
    }

    @Test
    fun timeInputExternalValueChangeUpdatesDisplay() = runComposeUiTest {
        val value = mutableStateOf("14:30")
        setContent {
            C5Theme {
                TimeInput(label = "Start", value = value.value, onValueChange = { value.value = it })
            }
        }
        waitForIdle()
        val field = onNode(hasSetTextAction())
        field.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("14:30"),
            ),
        )
        runOnIdle { value.value = "09:05" }
        waitForIdle()
        field.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("09:05"),
            ),
        )
    }

    @Test
    fun timeInputRejectsOutOfRangeAndMinMaxViolations() = runComposeUiTest {
        var value by mutableStateOf("10:00")
        setContent {
            C5Theme {
                TimeInput(
                    label = "Window",
                    value = value,
                    onValueChange = { value = it },
                    min = "09:00",
                    max = "11:00",
                )
            }
        }
        waitForIdle()
        onNode(hasSetTextAction()).performTextInput("2560")
        waitForIdle()
        assertEquals("10:00", value)
        onNode(hasSetTextAction()).performTextInput("1200")
        waitForIdle()
        assertEquals("10:00", value)
    }

    @Test
    fun timeInputClearButtonClearsValue() = runComposeUiTest {
        var value by mutableStateOf("14:30")
        setContent {
            C5Theme {
                TimeInput(
                    label = "Start",
                    value = value,
                    onValueChange = { value = it },
                    hasClear = true,
                )
            }
        }
        waitForIdle()
        onNodeWithContentDescription("Clear time").performClick()
        waitForIdle()
        assertEquals("", value)
        onNodeWithContentDescription("Clear time").assertDoesNotExist()
        onNodeWithText("HH:MM").assertExists()
    }

    @Test
    fun timeInputArrowKeysStepByIncrement() = runComposeUiTest {
        var value by mutableStateOf("14:30")
        setContent {
            C5Theme {
                TimeInput(
                    label = "Start",
                    value = value,
                    onValueChange = { value = it },
                    increment = 15,
                )
            }
        }
        waitForIdle()
        onNode(hasSetTextAction()).performClick()
        waitForIdle()
        onNode(hasSetTextAction()).performKeyInput { pressKey(Key.DirectionUp) }
        waitForIdle()
        assertEquals("14:45", value)
        onNode(hasSetTextAction()).performKeyInput { pressKey(Key.DirectionDown) }
        onNode(hasSetTextAction()).performKeyInput { pressKey(Key.DirectionDown) }
        waitForIdle()
        assertEquals("14:15", value)
    }

    @Test
    fun timeInputDescriptionStatusAndDisabledInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        TimeInput(
                            label = "Start time",
                            value = "09:30",
                            onValueChange = {},
                            description = "Office hours only",
                            status = FieldStatus("Outside hours", FieldStatusType.Warning),
                        )
                    }
                }
                waitForIdle()
                onNodeWithText("Start time").assertExists()
                onNodeWithText("Office hours only").assertExists()
                onNodeWithText("Outside hours").assertExists()
                onNodeWithText("09:30").assertExists()
            }
        }
    }
}
