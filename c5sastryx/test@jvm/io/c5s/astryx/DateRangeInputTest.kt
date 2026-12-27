package io.c5s.astryx

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalTestApi::class)
class DateRangeInputTest {

    @Test
    fun dateRangeInputDefaultsUseAstryxTokens() {
        assertEquals("Start date", DateRangeInputDefaults.startPlaceholder)
        assertEquals("End date", DateRangeInputDefaults.endPlaceholder)
        assertEquals(2, DateRangeInputDefaults.numberOfMonths)
        assertEquals(DateInputFormat.DateLong, DateRangeInputDefaults.format)
        assertEquals(16.dp, DateRangeInputDefaults.iconSize)
        assertEquals(0.dp, DateRangeInputDefaults.popoverPadding)
    }

    @Test
    fun dateRangeInputDefaultColorsComeFromFieldTokens() {
        val scheme = lightColorScheme()
        var colors: FieldColors? = null
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    colors = DateRangeInputDefaults.colors()
                    Text("range-colors")
                }
            }
            waitForIdle()
            onNodeWithText("range-colors").assertExists()
        }
        assertEquals(scheme.backgroundSurface, colors?.containerColor)
        assertEquals(scheme.borderControl, colors?.containerBorderColor)
        assertEquals(scheme.accent, colors?.containerBorderColorFocused)
        assertEquals(scheme.borderError, colors?.containerBorderColorError)
        assertEquals(scheme.textPrimary, colors?.textColor)
        assertEquals(scheme.textSecondary, colors?.placeholderColor)
    }

    @Test
    fun dateRangeInputFormatsSelectedRangePerFormat() = runComposeUiTest {
        val range = DateRange(CalendarDate(2026, 12, 15), CalendarDate(2026, 12, 20))
        setContent {
            C5Theme {
                DateRangeInput(label = "Trip", value = range, onValueChange = {})
                DateRangeInput(
                    label = "Short",
                    value = range,
                    onValueChange = {},
                    format = DateInputFormat.Date,
                )
                DateRangeInput(
                    label = "Weekday",
                    value = range,
                    onValueChange = {},
                    format = DateInputFormat.DateWeekday,
                )
            }
        }
        waitForIdle()
        onNodeWithText("December 15, 2026").assertExists()
        onNodeWithText("December 20, 2026").assertExists()
        onNodeWithText("15/12/2026").assertExists()
        onNodeWithText("20/12/2026").assertExists()
        onNodeWithText("Tuesday, December 15, 2026").assertExists()
        onNodeWithText("Sunday, December 20, 2026").assertExists()
    }

    @Test
    fun dateRangeInputShowsStartAndEndPlaceholdersWhenEmpty() = runComposeUiTest {
        setContent {
            C5Theme {
                DateRangeInput(label = "Trip", value = null, onValueChange = {})
            }
        }
        waitForIdle()
        onNodeWithText("Start date").assertExists()
        onNodeWithText("End date").assertExists()
        onNodeWithText("Trip").assertExists()
    }

    @Test
    fun dateRangeInputOpensTwoMonthCalendarAndPicksRange() = runComposeUiTest {
        var value by mutableStateOf<DateRange?>(
            DateRange(CalendarDate(2026, 12, 10), CalendarDate(2026, 12, 12)),
        )
        setContent {
            C5Theme {
                DateRangeInput(label = "Trip", value = value, onValueChange = { value = it })
            }
        }
        waitForIdle()
        onNodeWithText("December 2026 – January 2027").assertDoesNotExist()
        onNodeWithContentDescription("Open calendar").performClick()
        waitForIdle()
        onNodeWithText("December 2026 – January 2027").assertExists()
        onAllNodesWithText("20")[0].performClick()
        waitForIdle()
        assertEquals(
            DateRange(CalendarDate(2026, 12, 10), CalendarDate(2026, 12, 12)),
            value,
        )
        onAllNodesWithText("25")[0].performClick()
        waitForIdle()
        assertEquals(
            DateRange(CalendarDate(2026, 12, 20), CalendarDate(2026, 12, 25)),
            value,
        )
        onNodeWithText("December 2026 – January 2027").assertDoesNotExist()
        onNodeWithText("December 20, 2026").assertExists()
        onNodeWithText("December 25, 2026").assertExists()
    }

    @Test
    fun dateRangeInputAcceptsTypedRangeWithAutoSlashes() = runComposeUiTest {
        var value by mutableStateOf<DateRange?>(null)
        setContent {
            C5Theme {
                DateRangeInput(label = "Trip", value = value, onValueChange = { value = it })
            }
        }
        waitForIdle()
        val start = onNodeWithContentDescription("Start date")
        val end = onNodeWithContentDescription("End date")
        start.performTextInput("15122026")
        waitForIdle()
        assertNull(value)
        start.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("15/12/2026"),
            ),
        )
        end.performTextInput("20122026")
        waitForIdle()
        assertEquals(
            DateRange(CalendarDate(2026, 12, 15), CalendarDate(2026, 12, 20)),
            value,
        )
        start.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("December 15, 2026"),
            ),
        )
        end.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("20/12/2026"),
            ),
        )
    }

    @Test
    fun dateRangeInputTypedRangeValidatesBoundsConstraintsAndSpans() = runComposeUiTest {
        var value by mutableStateOf<DateRange?>(null)
        setContent {
            C5Theme {
                DateRangeInput(
                    label = "Trip",
                    value = value,
                    onValueChange = { value = it },
                    min = "2026-12-10",
                    max = "2026-12-20",
                    dateConstraints = listOf { it.day != 15 },
                    minRangeSpan = 3,
                    maxRangeSpan = 5,
                )
            }
        }
        waitForIdle()
        val start = onNodeWithContentDescription("Start date")
        val end = onNodeWithContentDescription("End date")
        // 15 is disabled by dateConstraints.
        start.performTextInput("15122026")
        end.performTextInput("18122026")
        waitForIdle()
        assertNull(value)
        // Valid range: 14..18 spans 5 days inclusive.
        start.performTextReplacement("14122026")
        end.performTextReplacement("18122026")
        waitForIdle()
        assertEquals(
            DateRange(CalendarDate(2026, 12, 14), CalendarDate(2026, 12, 18)),
            value,
        )
    }

    @Test
    fun dateRangeInputCalendarEnforcesConstraintsAndRangeSpan() = runComposeUiTest {
        var value by mutableStateOf<DateRange?>(null)
        setContent {
            C5Theme {
                DateRangeInput(
                    label = "Trip",
                    value = value,
                    onValueChange = { value = it },
                    min = "2026-12-10",
                    max = "2026-12-20",
                    dateConstraints = listOf { it.day != 15 },
                    minRangeSpan = 3,
                    maxRangeSpan = 5,
                )
            }
        }
        waitForIdle()
        onNodeWithContentDescription("Open calendar").performClick()
        waitForIdle()
        onAllNodesWithText("12")[0].performClick()
        waitForIdle()
        assertNull(value)
        onAllNodesWithText("13")[0].performClick()
        waitForIdle()
        assertNull(value)
        onAllNodesWithText("14")[0].performClick()
        waitForIdle()
        assertEquals(
            DateRange(CalendarDate(2026, 12, 12), CalendarDate(2026, 12, 14)),
            value,
        )
    }

    @Test
    fun dateRangeInputClearButtonClearsRange() = runComposeUiTest {
        var value by mutableStateOf<DateRange?>(
            DateRange(CalendarDate(2026, 12, 15), CalendarDate(2026, 12, 20)),
        )
        setContent {
            C5Theme {
                DateRangeInput(
                    label = "Trip",
                    value = value,
                    onValueChange = { value = it },
                    hasClear = true,
                )
            }
        }
        waitForIdle()
        onNodeWithContentDescription("Clear date range").performClick()
        waitForIdle()
        assertNull(value)
        onNodeWithText("Start date").assertExists()
        onNodeWithText("End date").assertExists()
        onNodeWithText("December 15, 2026").assertDoesNotExist()
        onNodeWithContentDescription("Clear date range").assertDoesNotExist()
    }

    @Test
    fun dateRangeInputExternalValueChangeUpdatesDisplay() = runComposeUiTest {
        val value = mutableStateOf<DateRange?>(
            DateRange(CalendarDate(2026, 12, 15), CalendarDate(2026, 12, 20)),
        )
        setContent {
            C5Theme {
                DateRangeInput(label = "Trip", value = value.value, onValueChange = { value.value = it })
            }
        }
        waitForIdle()
        onNodeWithText("December 15, 2026").assertExists()
        onNodeWithText("December 20, 2026").assertExists()
        runOnIdle {
            value.value = DateRange(CalendarDate(2026, 12, 22), CalendarDate(2026, 12, 25))
        }
        waitForIdle()
        onNodeWithText("December 15, 2026").assertDoesNotExist()
        onNodeWithText("December 22, 2026").assertExists()
        onNodeWithText("December 25, 2026").assertExists()
    }

    @Test
    fun dateRangeInputDisabledDoesNotOpenOrEdit() = runComposeUiTest {
        var value by mutableStateOf<DateRange?>(
            DateRange(CalendarDate(2026, 12, 15), CalendarDate(2026, 12, 20)),
        )
        setContent {
            C5Theme {
                DateRangeInput(
                    label = "Trip",
                    value = value,
                    onValueChange = { value = it },
                    enabled = false,
                )
            }
        }
        waitForIdle()
        onNodeWithContentDescription("Open calendar").assertIsNotEnabled()
        onNodeWithContentDescription("Start date").assertIsNotEnabled()
        onNodeWithContentDescription("End date").assertIsNotEnabled()
        onNodeWithContentDescription("Clear date range").assertDoesNotExist()
        onNodeWithContentDescription("Open calendar").performClick()
        waitForIdle()
        onNodeWithText("December 2026 – January 2027").assertDoesNotExist()
    }

    @Test
    fun dateRangeInputStatusUsesFieldStatusVariants() = runComposeUiTest {
        val status = mutableStateOf<FieldStatus?>(
            FieldStatus("End must be after start", FieldStatusType.Error),
        )
        val variant = mutableStateOf(FieldStatusVariant.Attached)
        setContent {
            C5Theme {
                DateRangeInput(
                    label = "Trip",
                    value = null,
                    onValueChange = {},
                    isLabelHidden = true,
                    status = status.value,
                    statusVariant = variant.value,
                    modifier = Modifier.testTag("range"),
                )
            }
        }
        waitForIdle()
        val attached = onNodeWithTag("range").getBoundsInRoot()
        assertEquals(68f, (attached.bottom - attached.top).value, 0.5f)
        onNodeWithText("End must be after start").assertIsDisplayed()
        onNodeWithContentDescription("Error").assertIsDisplayed()

        runOnIdle { variant.value = FieldStatusVariant.Detached }
        waitForIdle()
        val detached = onNodeWithTag("range").getBoundsInRoot()
        assertEquals(72f, (detached.bottom - detached.top).value, 0.5f)
        onNodeWithText("End must be after start").assertIsDisplayed()
        onNodeWithContentDescription("Error").assertDoesNotExist()

        runOnIdle {
            variant.value = FieldStatusVariant.Tooltip
            status.value = FieldStatus("End must be after start", FieldStatusType.Error)
        }
        waitForIdle()
        val tooltip = onNodeWithTag("range").getBoundsInRoot()
        assertEquals(32f, (tooltip.bottom - tooltip.top).value, 0.5f)
        onNodeWithText("End must be after start").assertDoesNotExist()
        onNodeWithContentDescription("Error: End must be after start").performClick()
        waitForIdle()
        onNodeWithText("End must be after start").assertIsDisplayed()
    }
}
