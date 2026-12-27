package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import io.c5s.astryx.tokens.DateTimeInputTokens
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DateTimeInputTest {

    @Test
    fun dateTimeInputDefaultsUseAstryxTokens() {
        assertEquals("Select a date", DateTimeInputDefaults.placeholder)
        assertEquals("Select a time", DateTimeInputDefaults.timePlaceholder)
        assertEquals(1, DateTimeInputDefaults.increment)
        assertEquals(TimeInputHourFormat.Hour24, DateTimeInputDefaults.hourFormat)
        assertEquals(16.dp, DateTimeInputDefaults.iconSize)
        assertEquals(0.dp, DateTimeInputDefaults.popoverPadding)
        assertEquals(400.dp, DateTimeInputTokens.SegmentMinInlineWidth)
    }

    @Test
    fun dateTimeInputDefaultColorsComeFromFieldTokens() {
        val scheme = lightColorScheme()
        var colors: FieldColors? = null
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    colors = DateTimeInputDefaults.colors()
                    Text("datetime-colors")
                }
            }
            waitForIdle()
            onNodeWithText("datetime-colors").assertExists()
        }
        assertEquals(scheme.backgroundSurface, colors?.containerColor)
        assertEquals(scheme.borderControl, colors?.containerBorderColor)
        assertEquals(scheme.accent, colors?.containerBorderColorFocused)
        assertEquals(scheme.borderError, colors?.containerBorderColorError)
        assertEquals(scheme.textPrimary, colors?.textColor)
        assertEquals(scheme.textSecondary, colors?.placeholderColor)
    }

    @Test
    fun dateTimeInputFormatsDateAndTimePerHourFormatAndSeconds() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    DateTimeInput(label = "First", value = "2026-12-15T14:30", onValueChange = {})
                    DateTimeInput(
                        label = "Second",
                        value = "2026-12-16T14:30",
                        onValueChange = {},
                        hourFormat = TimeInputHourFormat.Hour12,
                    )
                    DateTimeInput(
                        label = "Third",
                        value = "2026-12-17T00:05",
                        onValueChange = {},
                        hourFormat = TimeInputHourFormat.Hour12,
                    )
                    DateTimeInput(
                        label = "Fourth",
                        value = "2026-12-18T14:30:05",
                        onValueChange = {},
                        hasSeconds = true,
                        hourFormat = TimeInputHourFormat.Hour12,
                    )
                    DateTimeInput(
                        label = "Fifth",
                        value = "2026-12-19T14:30:05",
                        onValueChange = {},
                        hasSeconds = true,
                    )
                    DateTimeInput(label = "Sixth", value = "", onValueChange = {})
                }
            }
            waitForIdle()
            onNodeWithText("December 15, 2026").assertExists()
            onNodeWithText("14:30").assertExists()
            onNodeWithText("December 16, 2026").assertExists()
            onNodeWithText("02:30 PM").assertExists()
            onNodeWithText("December 17, 2026").assertExists()
            onNodeWithText("12:05 AM").assertExists()
            onNodeWithText("December 18, 2026").assertExists()
            onNodeWithText("02:30:05 PM").assertExists()
            onNodeWithText("December 19, 2026").assertExists()
            onNodeWithText("14:30:05").assertExists()
            onNodeWithText("Select a date").assertExists()
            onNodeWithText("Select a time").assertExists()
        }
    }

    @Test
    fun dateTimeInputOpensCalendarAndCombinesPickedDateWithTime() = runComposeUiTest {
        var value by mutableStateOf("2026-12-15T09:30")
        setContent {
            C5Theme {
                DateTimeInput(label = "Meeting", value = value, onValueChange = { value = it })
            }
        }
        waitForIdle()
        onNodeWithText("December 2026").assertDoesNotExist()
        onNodeWithContentDescription("Open calendar").performClick()
        waitForIdle()
        onNodeWithText("December 2026").assertExists()
        onNodeWithText("20").performClick()
        waitForIdle()
        assertEquals("2026-12-20T09:30", value)
        onNodeWithText("December 2026").assertDoesNotExist()
        onNodeWithText("December 20, 2026").assertExists()
        onNodeWithText("09:30").assertExists()
    }

    @Test
    fun dateTimeInputCalendarPickAddsDefaultTimeWhenValueHadNoTime() = runComposeUiTest {
        var value by mutableStateOf("2026-12-15")
        setContent {
            C5Theme {
                DateTimeInput(label = "Meeting", value = value, onValueChange = { value = it })
            }
        }
        waitForIdle()
        onNodeWithContentDescription("Open calendar").performClick()
        waitForIdle()
        onNodeWithText("20").performClick()
        waitForIdle()
        assertTrue(value.startsWith("2026-12-20T"))
        assertEquals(16, value.length)
    }

    @Test
    fun dateTimeInputCalendarRespectsMinAndMax() = runComposeUiTest {
        var value by mutableStateOf("2026-12-15T10:00")
        var changes = 0
        setContent {
            C5Theme {
                DateTimeInput(
                    label = "Meeting",
                    value = value,
                    onValueChange = {
                        value = it
                        changes++
                    },
                    min = "2026-12-14T09:00",
                    max = "2026-12-18T17:00",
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
        assertEquals("2026-12-16T10:00", value)
        assertEquals(1, changes)
    }

    @Test
    fun dateTimeInputCalendarPickClampsTimeToMinOnMinDate() = runComposeUiTest {
        var value by mutableStateOf("2026-12-16T08:00")
        setContent {
            C5Theme {
                DateTimeInput(
                    label = "Meeting",
                    value = value,
                    onValueChange = { value = it },
                    min = "2026-12-15T12:00",
                )
            }
        }
        waitForIdle()
        onNodeWithContentDescription("Open calendar").performClick()
        waitForIdle()
        onNodeWithText("15").performClick()
        waitForIdle()
        assertEquals("2026-12-15T12:00", value)
    }

    @Test
    fun dateTimeInputCalendarPickClampsTimeToMaxOnMaxDate() = runComposeUiTest {
        var value by mutableStateOf("2026-12-17T19:00")
        setContent {
            C5Theme {
                DateTimeInput(
                    label = "Meeting",
                    value = value,
                    onValueChange = { value = it },
                    max = "2026-12-18T17:00",
                )
            }
        }
        waitForIdle()
        onNodeWithContentDescription("Open calendar").performClick()
        waitForIdle()
        onNodeWithText("18").performClick()
        waitForIdle()
        assertEquals("2026-12-18T17:00", value)
    }

    @Test
    fun dateTimeInputAcceptsTypedDateWithAutoSlashesAndKeepsTime() = runComposeUiTest {
        var value by mutableStateOf("2026-12-15T09:30")
        setContent {
            C5Theme {
                DateTimeInput(label = "Meeting", value = value, onValueChange = { value = it })
            }
        }
        waitForIdle()
        val dateField = onAllNodes(hasSetTextAction())[0]
        dateField.performClick()
        waitForIdle()
        dateField.performTextReplacement("20122026")
        waitForIdle()
        assertEquals("2026-12-20T09:30", value)
        dateField.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("20/12/2026"),
            ),
        )
    }

    @Test
    fun dateTimeInputTypingDateFromEmptyAddsDefaultTime() = runComposeUiTest {
        var value by mutableStateOf("")
        setContent {
            C5Theme {
                DateTimeInput(label = "Meeting", value = value, onValueChange = { value = it })
            }
        }
        waitForIdle()
        val dateField = onAllNodes(hasSetTextAction())[0]
        dateField.performTextInput("20122026")
        waitForIdle()
        assertTrue(value.matches(Regex("2026-12-20T\\d{2}:\\d{2}")))
        dateField.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("20/12/2026"),
            ),
        )
    }

    @Test
    fun dateTimeInputAcceptsTypedTimeWithAutoColonAndCombinesWithDate() = runComposeUiTest {
        var value by mutableStateOf("2026-12-15")
        setContent {
            C5Theme {
                DateTimeInput(label = "Meeting", value = value, onValueChange = { value = it })
            }
        }
        waitForIdle()
        val timeField = onAllNodes(hasSetTextAction())[1]
        timeField.performTextInput("1430")
        waitForIdle()
        assertEquals("2026-12-15T14:30", value)
        timeField.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("14:30"),
            ),
        )
    }

    @Test
    fun dateTimeInputTypedSecondsRequireSixDigits() = runComposeUiTest {
        var value by mutableStateOf("2026-12-15")
        setContent {
            C5Theme {
                DateTimeInput(
                    label = "Meeting",
                    value = value,
                    onValueChange = { value = it },
                    hasSeconds = true,
                )
            }
        }
        waitForIdle()
        val timeField = onAllNodes(hasSetTextAction())[1]
        timeField.performTextInput("143015")
        waitForIdle()
        assertEquals("2026-12-15T14:30:15", value)
    }

    @Test
    fun dateTimeInputTypedTimeWithoutDateWaitsForDate() = runComposeUiTest {
        var value by mutableStateOf("")
        setContent {
            C5Theme {
                DateTimeInput(label = "Meeting", value = value, onValueChange = { value = it })
            }
        }
        waitForIdle()
        val fields = onAllNodes(hasSetTextAction())
        fields[1].performTextInput("1430")
        waitForIdle()
        assertEquals("", value)
        fields[0].performClick()
        waitForIdle()
        onNodeWithText("14:30").assertExists()
        fields[0].performTextInput("20122026")
        waitForIdle()
        assertEquals("2026-12-20T14:30", value)
    }

    @Test
    fun dateTimeInputEmptyTimeKeepsDateTime() = runComposeUiTest {
        var value by mutableStateOf("2026-12-15T09:30")
        var changes = 0
        setContent {
            C5Theme {
                DateTimeInput(
                    label = "Meeting",
                    value = value,
                    onValueChange = {
                        value = it
                        changes++
                    },
                )
            }
        }
        waitForIdle()
        val timeField = onAllNodes(hasSetTextAction())[1]
        timeField.performClick()
        waitForIdle()
        timeField.performTextReplacement("")
        waitForIdle()
        assertEquals("2026-12-15T09:30", value)
        assertEquals(0, changes)
        onNodeWithText("e.g., 14:30").assertExists()
    }

    @Test
    fun dateTimeInputEmptyDateClearsWholeValue() = runComposeUiTest {
        var value by mutableStateOf("2026-12-15T09:30")
        setContent {
            C5Theme {
                DateTimeInput(label = "Meeting", value = value, onValueChange = { value = it })
            }
        }
        waitForIdle()
        val dateField = onAllNodes(hasSetTextAction())[0]
        dateField.performClick()
        waitForIdle()
        dateField.performTextReplacement("")
        waitForIdle()
        assertEquals("", value)
        onNodeWithText("Select a date").assertExists()
        onNodeWithText("Select a time").assertExists()
    }

    @Test
    fun dateTimeInputClearButtonClearsWholeValueAndHides() = runComposeUiTest {
        var value by mutableStateOf("2026-12-15T14:30")
        setContent {
            C5Theme {
                DateTimeInput(
                    label = "Meeting",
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
        onNodeWithText("Select a date").assertExists()
        onNodeWithText("Select a time").assertExists()
        onNodeWithContentDescription("Clear date").assertDoesNotExist()
    }

    @Test
    fun dateTimeInputExternalValueChangeUpdatesDisplays() = runComposeUiTest {
        var value by mutableStateOf("2026-12-15T14:30")
        setContent {
            C5Theme {
                DateTimeInput(label = "Meeting", value = value, onValueChange = { value = it })
            }
        }
        waitForIdle()
        val fields = onAllNodes(hasSetTextAction())
        fields[0].assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("December 15, 2026"),
            ),
        )
        fields[1].assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("14:30"),
            ),
        )
        runOnIdle { value = "2026-12-25T09:05" }
        waitForIdle()
        fields[0].assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("December 25, 2026"),
            ),
        )
        fields[1].assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("09:05"),
            ),
        )
    }

    @Test
    fun dateTimeInputHour12TypedTimeDisplaysTwelveHourWhenNotFocused() = runComposeUiTest {
        var value by mutableStateOf("2026-12-15")
        setContent {
            C5Theme {
                DateTimeInput(
                    label = "Meeting",
                    value = value,
                    onValueChange = { value = it },
                    hourFormat = TimeInputHourFormat.Hour12,
                )
            }
        }
        waitForIdle()
        val fields = onAllNodes(hasSetTextAction())
        fields[1].performTextInput("1430")
        waitForIdle()
        assertEquals("2026-12-15T14:30", value)
        fields[0].performClick()
        waitForIdle()
        onNodeWithText("02:30 PM").assertExists()
    }

    @Test
    fun dateTimeInputArrowKeysStepTimeByIncrement() = runComposeUiTest {
        var value by mutableStateOf("2026-12-15T14:30")
        setContent {
            C5Theme {
                DateTimeInput(
                    label = "Meeting",
                    value = value,
                    onValueChange = { value = it },
                    increment = 15,
                )
            }
        }
        waitForIdle()
        val timeField = onAllNodes(hasSetTextAction())[1]
        timeField.performClick()
        waitForIdle()
        timeField.performKeyInput { pressKey(Key.DirectionUp) }
        waitForIdle()
        assertEquals("2026-12-15T14:45", value)
        timeField.performKeyInput { pressKey(Key.DirectionDown) }
        timeField.performKeyInput { pressKey(Key.DirectionDown) }
        waitForIdle()
        assertEquals("2026-12-15T14:15", value)
    }

    @Test
    fun dateTimeInputArrowKeysRespectTimeBoundsOnBoundaryDate() = runComposeUiTest {
        var value by mutableStateOf("2026-12-15T10:30")
        setContent {
            C5Theme {
                DateTimeInput(
                    label = "Meeting",
                    value = value,
                    onValueChange = { value = it },
                    min = "2026-12-15T10:00",
                    max = "2026-12-15T11:00",
                    increment = 30,
                )
            }
        }
        waitForIdle()
        val timeField = onAllNodes(hasSetTextAction())[1]
        timeField.performClick()
        waitForIdle()
        timeField.performKeyInput { pressKey(Key.DirectionUp) }
        waitForIdle()
        assertEquals("2026-12-15T11:00", value)
        timeField.performKeyInput { pressKey(Key.DirectionUp) }
        waitForIdle()
        assertEquals("2026-12-15T11:00", value)
        timeField.performKeyInput { pressKey(Key.DirectionDown) }
        waitForIdle()
        assertEquals("2026-12-15T10:30", value)
        timeField.performKeyInput { pressKey(Key.DirectionDown) }
        waitForIdle()
        assertEquals("2026-12-15T10:00", value)
        timeField.performKeyInput { pressKey(Key.DirectionDown) }
        waitForIdle()
        assertEquals("2026-12-15T10:00", value)
    }

    @Test
    fun dateTimeInputTimeBoundsDoNotApplyOnOtherDates() = runComposeUiTest {
        var value by mutableStateOf("2026-12-16T08:00")
        setContent {
            C5Theme {
                DateTimeInput(
                    label = "Meeting",
                    value = value,
                    onValueChange = { value = it },
                    min = "2026-12-15T12:00",
                    max = "2026-12-18T17:00",
                )
            }
        }
        waitForIdle()
        val timeField = onAllNodes(hasSetTextAction())[1]
        timeField.performClick()
        waitForIdle()
        timeField.performKeyInput { pressKey(Key.DirectionUp) }
        waitForIdle()
        assertEquals("2026-12-16T08:01", value)
    }

    @Test
    fun dateTimeInputArrowKeysDoNothingWithoutDate() = runComposeUiTest {
        var value by mutableStateOf("")
        var changes = 0
        setContent {
            C5Theme {
                DateTimeInput(
                    label = "Meeting",
                    value = value,
                    onValueChange = {
                        value = it
                        changes++
                    },
                )
            }
        }
        waitForIdle()
        val timeField = onAllNodes(hasSetTextAction())[1]
        timeField.performClick()
        waitForIdle()
        timeField.performKeyInput { pressKey(Key.DirectionUp) }
        waitForIdle()
        assertEquals("", value)
        assertEquals(0, changes)
    }

    @Test
    fun dateTimeInputTypedTimeRejectsInvalidAndOutOfBounds() = runComposeUiTest {
        var value by mutableStateOf("2026-12-15T10:00")
        setContent {
            C5Theme {
                DateTimeInput(
                    label = "Meeting",
                    value = value,
                    onValueChange = { value = it },
                    min = "2026-12-15T09:00",
                    max = "2026-12-15T11:00",
                )
            }
        }
        waitForIdle()
        val timeField = onAllNodes(hasSetTextAction())[1]
        timeField.performClick()
        waitForIdle()
        timeField.performTextReplacement("1200")
        waitForIdle()
        assertEquals("2026-12-15T10:00", value)
        timeField.performTextReplacement("2560")
        waitForIdle()
        assertEquals("2026-12-15T10:00", value)
        timeField.performTextReplacement("1030")
        waitForIdle()
        assertEquals("2026-12-15T10:30", value)
    }

    @Test
    fun dateTimeInputLoadingShowsSpinnerAndDisablesInteraction() = runComposeUiTest {
        var value by mutableStateOf("2026-12-15T14:30")
        setContent {
            C5Theme {
                DateTimeInput(
                    label = "Meeting",
                    value = value,
                    onValueChange = { value = it },
                    hasClear = true,
                    isLoading = true,
                )
            }
        }
        waitForIdle()
        onNodeWithContentDescription("Loading").assertExists()
        onNodeWithContentDescription("Clear date").assertDoesNotExist()
        onNodeWithText("December 15, 2026").assertExists()
        runCatching { onNodeWithContentDescription("Open calendar").performClick() }
        waitForIdle()
        onNodeWithText("December 2026").assertDoesNotExist()
    }

    @Test
    fun dateTimeInputHiddenLabelDescriptionAndStatusInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        DateTimeInput(
                            label = "Hidden datetime",
                            value = "2026-12-15T14:30",
                            onValueChange = {},
                            isLabelHidden = true,
                            description = "Choose when",
                            status = FieldStatus("Invalid datetime", FieldStatusType.Error),
                        )
                    }
                }
                waitForIdle()
                onNodeWithContentDescription("Hidden datetime").assertExists()
                onNodeWithContentDescription("Hidden datetime time").assertExists()
                onNodeWithText("Choose when").assertExists()
                onNodeWithText("Invalid datetime").assertExists()
                onNodeWithText("December 15, 2026").assertExists()
                onNodeWithText("14:30").assertExists()
                onNodeWithContentDescription("Error").assertExists()
            }
        }
    }

    @Test
    fun dateTimeInputStatusVariantsPlaceIconsAndMessagesPerVariant() = runComposeUiTest {
        setContent {
            C5Theme {
                DateTimeInput(
                    label = "Attached",
                    value = "2026-12-15T10:00",
                    onValueChange = {},
                    status = FieldStatus("Attached problem", FieldStatusType.Error),
                )
                DateTimeInput(
                    label = "Detached",
                    value = "2026-12-15T11:00",
                    onValueChange = {},
                    status = FieldStatus("Detached problem", FieldStatusType.Warning),
                    statusVariant = FieldStatusVariant.Detached,
                )
                DateTimeInput(
                    label = "Tooltip",
                    value = "2026-12-15T12:00",
                    onValueChange = {},
                    status = FieldStatus("Tooltip problem", FieldStatusType.Success),
                    statusVariant = FieldStatusVariant.Tooltip,
                )
            }
        }
        waitForIdle()
        onNodeWithText("Attached problem").assertExists()
        onNodeWithContentDescription("Error").assertExists()
        onNodeWithText("Detached problem").assertExists()
        onNodeWithContentDescription("Warning").assertDoesNotExist()
        onNodeWithContentDescription("Success: Tooltip problem").assertExists()
    }

    @Test
    fun dateTimeInputLabelHintsAndCustomTimeLabel() = runComposeUiTest {
        setContent {
            C5Theme {
                DateTimeInput(
                    label = "Departure",
                    value = "2026-12-15T14:30",
                    onValueChange = {},
                    isRequired = true,
                    timeLabel = "Departure clock",
                )
                DateTimeInput(
                    label = "Arrival",
                    value = "2026-12-16T14:30",
                    onValueChange = {},
                    isOptional = true,
                )
            }
        }
        waitForIdle()
        onNodeWithText("Required").assertExists()
        onNodeWithText("Optional").assertExists()
        onNodeWithContentDescription("Departure clock").assertExists()
        onNodeWithContentDescription("Arrival time").assertExists()
    }

    @Test
    fun dateTimeInputTwoMonthsPassedToCalendar() = runComposeUiTest {
        setContent {
            C5Theme {
                DateTimeInput(
                    label = "Meeting",
                    value = "2026-12-15T10:00",
                    onValueChange = {},
                    numberOfMonths = 2,
                )
            }
        }
        waitForIdle()
        onNodeWithContentDescription("Open calendar").performClick()
        waitForIdle()
        onNodeWithText("December 2026", substring = true).assertExists()
        onNodeWithText("January 2027", substring = true).assertExists()
    }

    @Test
    fun dateTimeInputSegmentsSitInlineAtWideAndStackAtNarrowWidth() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Box(Modifier.width(500.dp)) {
                        DateTimeInput(
                            label = "Meeting",
                            value = "2026-12-15T14:30",
                            onValueChange = {},
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            waitForIdle()
            val dateBounds = onNodeWithContentDescription("Meeting").getUnclippedBoundsInRoot()
            val timeBounds = onNodeWithContentDescription("Meeting time").getUnclippedBoundsInRoot()
            assertTrue(timeBounds.left > dateBounds.right)
            assertEquals(dateBounds.top, timeBounds.top)
        }
        runComposeUiTest {
            setContent {
                C5Theme {
                    Box(Modifier.width(360.dp)) {
                        DateTimeInput(
                            label = "Meeting",
                            value = "2026-12-15T14:30",
                            onValueChange = {},
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            waitForIdle()
            val dateBounds = onNodeWithContentDescription("Meeting").getUnclippedBoundsInRoot()
            val timeBounds = onNodeWithContentDescription("Meeting time").getUnclippedBoundsInRoot()
            assertTrue(timeBounds.top >= dateBounds.bottom)
        }
    }
}
