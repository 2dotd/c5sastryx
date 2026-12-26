package io.c5s.astryx

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalTestApi::class)
class DateInputTest {

    @Test
    fun dateInputDefaultsUseAstryxTokens() {
        assertEquals("DD/MM/YYYY", DateInputDefaults.placeholder)
        assertEquals(DateInputFormat.DateLong, DateInputDefaults.format)
        assertEquals(16.dp, DateInputDefaults.iconSize)
        assertEquals(0.dp, DateInputDefaults.popoverPadding)
    }

    @Test
    fun dateInputDefaultColorsComeFromFieldTokens() {
        val scheme = lightColorScheme()
        var colors: FieldColors? = null
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    colors = DateInputDefaults.colors()
                    Text("date-colors")
                }
            }
            waitForIdle()
            onNodeWithText("date-colors").assertExists()
        }
        assertEquals(scheme.backgroundSurface, colors?.containerColor)
        assertEquals(scheme.borderControl, colors?.containerBorderColor)
        assertEquals(scheme.accent, colors?.containerBorderColorFocused)
        assertEquals(scheme.borderError, colors?.containerBorderColorError)
        assertEquals(scheme.textPrimary, colors?.textColor)
        assertEquals(scheme.textSecondary, colors?.placeholderColor)
    }

    @Test
    fun dateInputFormatsSelectedDatePerFormat() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    DateInput(label = "Long", value = "2026-12-15", onValueChange = {})
                    DateInput(label = "Short", value = "2026-12-15", onValueChange = {}, format = DateInputFormat.Date)
                    DateInput(
                        label = "Weekday",
                        value = "2026-12-15",
                        onValueChange = {},
                        format = DateInputFormat.DateWeekday,
                    )
                }
            }
            waitForIdle()
            onNodeWithText("December 15, 2026").assertExists()
            onNodeWithText("15/12/2026").assertExists()
            onNodeWithText("Tuesday, December 15, 2026").assertExists()
        }
    }

    @Test
    fun dateInputOpensCalendarAndSelectsDay() = runComposeUiTest {
        var value by mutableStateOf("2026-12-15")
        setContent {
            C5Theme {
                DateInput(label = "Birthday", value = value, onValueChange = { value = it })
            }
        }
        waitForIdle()
        onNodeWithText("December 2026").assertDoesNotExist()
        onNodeWithContentDescription("Open calendar").performClick()
        waitForIdle()
        onNodeWithText("December 2026").assertExists()
        onNodeWithText("20").performClick()
        waitForIdle()
        assertEquals("2026-12-20", value)
        onNodeWithText("December 2026").assertDoesNotExist()
        onNodeWithText("December 20, 2026").assertExists()
    }

    @Test
    fun dateInputAcceptsTypedDateWithAutoSlashes() = runComposeUiTest {
        var value by mutableStateOf("")
        setContent {
            C5Theme {
                DateInput(label = "Birthday", value = value, onValueChange = { value = it })
            }
        }
        waitForIdle()
        onNode(hasSetTextAction()).performTextInput("20122026")
        waitForIdle()
        assertEquals("2026-12-20", value)
    }

    @Test
    fun dateInputTypingUpdatesValueAndEditableDisplay() = runComposeUiTest {
        val value = mutableStateOf("")
        setContent {
            C5Theme {
                DateInput(label = "Birthday", value = value.value, onValueChange = { value.value = it })
            }
        }
        waitForIdle()
        val field = onNode(hasSetTextAction())
        field.performTextInput("20122026")
        waitForIdle()
        assertEquals("2026-12-20", value.value)
        field.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("20/12/2026"),
            ),
        )
    }

    @Test
    fun dateInputExternalValueChangeUpdatesDisplay() = runComposeUiTest {
        val value = mutableStateOf("2026-12-20")
        setContent {
            C5Theme {
                DateInput(label = "Birthday", value = value.value, onValueChange = { value.value = it })
            }
        }
        waitForIdle()
        val field = onNode(hasSetTextAction())
        field.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("December 20, 2026"),
            ),
        )
        runOnIdle { value.value = "2026-12-25" }
        waitForIdle()
        field.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("December 25, 2026"),
            ),
        )
    }

    @Test
    fun dateInputCalendarRespectsMinAndMax() = runComposeUiTest {
        var value by mutableStateOf("2026-12-15")
        var changes = 0
        setContent {
            C5Theme {
                DateInput(
                    label = "Appointment",
                    value = value,
                    onValueChange = {
                        value = it
                        changes++
                    },
                    min = "2026-12-14",
                    max = "2026-12-18",
                )
            }
        }
        waitForIdle()
        onNodeWithContentDescription("Open calendar").performClick()
        waitForIdle()
        onNodeWithText("13").performClick()
        waitForIdle()
        assertEquals(0, changes)
        onNodeWithText("16").performClick()
        waitForIdle()
        assertEquals("2026-12-16", value)
        assertEquals(1, changes)
    }

    @Test
    fun dateInputClearButtonClearsValue() = runComposeUiTest {
        var value by mutableStateOf("2026-12-15")
        setContent {
            C5Theme {
                DateInput(
                    label = "Birthday",
                    value = value,
                    onValueChange = { value = it },
                    hasClear = true,
                )
            }
        }
        waitForIdle()
        onNodeWithContentDescription("Clear date").performClick()
        waitForIdle()
        assertEquals("", value)
        onNodeWithText("DD/MM/YYYY").assertExists()
        onNodeWithContentDescription("Clear date").assertDoesNotExist()
    }

    @Test
    fun dateInputDisabledAndStatusAndLabelHidden() {
        var value: String? = null
        runComposeUiTest {
            setContent {
                C5Theme {
                    DateInput(
                        label = "Disabled date",
                        value = "2026-12-15",
                        onValueChange = { value = it },
                        enabled = false,
                        isLabelHidden = true,
                        description = "Pick a date",
                        status = FieldStatus("Date is required", FieldStatusType.Error),
                        hasClear = true,
                    )
                }
            }
            waitForIdle()
            runCatching { onNodeWithContentDescription("Open calendar").performClick() }
            waitForIdle()
        }
        runComposeUiTest {
            setContent {
                C5Theme {
                    DateInput(
                        label = "Hidden label",
                        value = "2026-12-15",
                        onValueChange = { value = it },
                        isLabelHidden = true,
                        description = "Pick a date",
                        status = FieldStatus("Date is required", FieldStatusType.Error),
                    )
                }
            }
            waitForIdle()
            onNodeWithContentDescription("Hidden label").assertExists()
            onNodeWithText("Pick a date").assertExists()
            onNodeWithText("Date is required").assertExists()
        }
        assertNull(value)
    }

    @Test
    fun dateInputRendersInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        DateInput(label = "Birthday", value = "2026-12-15", onValueChange = {})
                    }
                }
                waitForIdle()
                onNodeWithText("December 15, 2026").assertExists()
            }
        }
    }
}
