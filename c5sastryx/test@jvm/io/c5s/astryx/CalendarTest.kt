package io.c5s.astryx

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class CalendarTest {

    @Test
    fun calendarDefaultsUseAstryxTokens() {
        assertEquals(32.dp, CalendarDefaults.cellSize)
        assertEquals(28.dp, CalendarDefaults.daySize)
        assertEquals(32.dp, CalendarDefaults.navButtonSize)
    }

    @Test
    fun calendarDateParsesValidatesAndCompares() {
        assertEquals(CalendarDate(2026, 12, 26), CalendarDate.parse("2026-12-26"))
        assertEquals(CalendarDate(2024, 2, 29), CalendarDate.parse("2024-02-29"))
        assertNull(CalendarDate.parse("2026-02-29"))
        assertNull(CalendarDate.parse("2026-02-30"))
        assertNull(CalendarDate.parse("2026-13-01"))
        assertNull(CalendarDate.parse("not-a-date"))
        assertTrue(CalendarDate(2026, 12, 26) < CalendarDate(2027, 1, 1))
        assertTrue(CalendarDate(2026, 12, 26) < CalendarDate(2026, 12, 27))
    }

    @Test
    fun calendarDefaultColorsComeFromCalendarTokens() {
        val scheme = lightColorScheme()
        var colors: CalendarColors? = null
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    colors = CalendarDefaults.colors()
                    Text("calendar-colors")
                }
            }
            waitForIdle()
            onNodeWithText("calendar-colors").assertExists()
        }
        assertEquals(scheme.textPrimary, colors?.textColor)
        assertEquals(scheme.textSecondary, colors?.outsideTextColor)
        assertEquals(scheme.accent, colors?.selectedBackground)
        assertEquals(scheme.onAccent, colors?.selectedContentColor)
        assertEquals(scheme.borderEmphasized, colors?.todayRingColor)
        assertEquals(scheme.accentMuted, colors?.rangeBackgroundColor)
        assertEquals(scheme.textSecondary, colors?.dayNameColor)
        assertEquals(scheme.textSecondary, colors?.weekNumberColor)
        assertEquals(scheme.overlayHover, colors?.rangePreviewBackgroundColor)
        assertEquals(scheme.textPrimary, colors?.todayInRangeRingColor)
    }

    @Test
    fun calendarRendersMonthAndSelectsDay() = runComposeUiTest {
        var picked: CalendarDate? = null
        setContent {
            C5Theme {
                Calendar(
                    defaultValue = CalendarDate(2026, 12, 15),
                    onChange = { picked = it },
                )
            }
        }
        waitForIdle()
        onNodeWithText("December 2026").assertExists()
        onNodeWithText("Su").assertExists()
        onNodeWithText("Mo").assertExists()
        onNodeWithText("20").performClick()
        waitForIdle()
        assertEquals(CalendarDate(2026, 12, 20), picked)
    }

    @Test
    fun calendarNavigatesBetweenMonths() = runComposeUiTest {
        setContent {
            C5Theme {
                Calendar(defaultValue = CalendarDate(2026, 12, 15))
            }
        }
        waitForIdle()
        onNodeWithContentDescription("Next month").performClick()
        waitForIdle()
        onNodeWithText("January 2027").assertExists()
        onNodeWithContentDescription("Previous month").performClick()
        waitForIdle()
        onNodeWithText("December 2026").assertExists()
    }

    @Test
    fun calendarRespectsMinAndMaxDates() = runComposeUiTest {
        var picked: CalendarDate? = null
        setContent {
            C5Theme {
                Calendar(
                    defaultValue = CalendarDate(2026, 12, 15),
                    minDate = CalendarDate(2026, 12, 14),
                    maxDate = CalendarDate(2026, 12, 18),
                    onChange = { picked = it },
                )
            }
        }
        waitForIdle()
        onNodeWithText("13").performClick()
        waitForIdle()
        assertNull(picked)
        onNodeWithText("16").performClick()
        waitForIdle()
        assertEquals(CalendarDate(2026, 12, 16), picked)
    }

    @Test
    fun calendarShowsTwoMonthsAndIsoWeekNumbers() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Calendar(
                        defaultValue = CalendarDate(2026, 12, 15),
                        numberOfMonths = 2,
                    )
                }
            }
            waitForIdle()
            onNodeWithText("December 2026 – January 2027").assertExists()
        }
        runComposeUiTest {
            setContent {
                C5Theme {
                    Calendar(
                        defaultValue = CalendarDate(2026, 12, 15),
                        hasWeekNumbers = true,
                    )
                }
            }
            waitForIdle()
            onNodeWithText("53").assertExists()
        }
    }

    @Test
    fun calendarRendersWithoutOutsideDaysInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Calendar(
                            defaultValue = CalendarDate(2026, 12, 15),
                            hasOutsideDays = false,
                            weekStartsOn = 1,
                        )
                    }
                }
                waitForIdle()
                onNodeWithText("December 2026").assertExists()
                onNodeWithText("15").assertExists()
            }
        }
    }

    @Test
    fun rangeCalendarSelectsRangeInDateOrder() = runComposeUiTest {
        var range: DateRange? = null
        setContent {
            C5Theme {
                RangeCalendar(
                    value = range,
                    onChange = { range = it },
                    focusDate = CalendarDate(2026, 12, 15),
                )
            }
        }
        waitForIdle()
        onNodeWithText("25").performClick()
        waitForIdle()
        assertNull(range)
        onNodeWithText("20").performClick()
        waitForIdle()
        assertEquals(
            DateRange(CalendarDate(2026, 12, 20), CalendarDate(2026, 12, 25)),
            range,
        )
        onNodeWithTag(CalendarTestTags.rangeBand(CalendarDate(2026, 12, 20)), useUnmergedTree = true).assertExists()
        onNodeWithTag(CalendarTestTags.rangeBand(CalendarDate(2026, 12, 25)), useUnmergedTree = true).assertExists()
        onNodeWithTag(CalendarTestTags.rangeBand(CalendarDate(2026, 12, 19)), useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun rangeCalendarPreviewsHoveredSpanBeforeSecondPick() = runComposeUiTest {
        var range: DateRange? = null
        setContent {
            C5Theme {
                RangeCalendar(
                    value = range,
                    onChange = { range = it },
                    focusDate = CalendarDate(2026, 12, 15),
                )
            }
        }
        waitForIdle()
        onNodeWithText("20").performClick()
        waitForIdle()
        onNodeWithText("25").performMouseInput {
            moveTo(Offset(1f, 1f))
            moveTo(center)
        }
        waitForIdle()
        onNodeWithTag(
            CalendarTestTags.rangePreviewBand(CalendarDate(2026, 12, 21)),
            useUnmergedTree = true,
        ).assertExists()
        onNodeWithTag(
            CalendarTestTags.rangePreviewBand(CalendarDate(2026, 12, 25)),
            useUnmergedTree = true,
        ).assertExists()
        onNodeWithTag(
            CalendarTestTags.rangePreviewBand(CalendarDate(2026, 12, 19)),
            useUnmergedTree = true,
        ).assertDoesNotExist()
        onNodeWithText("25").performClick()
        waitForIdle()
        assertEquals(
            DateRange(CalendarDate(2026, 12, 20), CalendarDate(2026, 12, 25)),
            range,
        )
        onNodeWithTag(
            CalendarTestTags.rangePreviewBand(CalendarDate(2026, 12, 22)),
            useUnmergedTree = true,
        ).assertDoesNotExist()
        onNodeWithTag(
            CalendarTestTags.rangeBand(CalendarDate(2026, 12, 22)),
            useUnmergedTree = true,
        ).assertExists()
    }

    @Test
    fun rangeCalendarSingleDayAndMinRangeSpanCancel() {
        runComposeUiTest {
            var range: DateRange? = null
            setContent {
                C5Theme {
                    RangeCalendar(
                        value = range,
                        onChange = { range = it },
                        focusDate = CalendarDate(2026, 12, 15),
                    )
                }
            }
            waitForIdle()
            onNodeWithText("20").performClick()
            waitForIdle()
            assertNull(range)
            onNodeWithText("20").performClick()
            waitForIdle()
            assertEquals(DateRange(CalendarDate(2026, 12, 20), CalendarDate(2026, 12, 20)), range)
        }
        runComposeUiTest {
            var range: DateRange? = null
            setContent {
                C5Theme {
                    RangeCalendar(
                        value = range,
                        onChange = { range = it },
                        focusDate = CalendarDate(2026, 12, 15),
                        minRangeSpan = 3,
                    )
                }
            }
            waitForIdle()
            onNodeWithText("20").performClick()
            waitForIdle()
            onNodeWithText("21").performClick()
            waitForIdle()
            assertNull(range)
            onNodeWithText("20").performClick()
            waitForIdle()
            assertNull(range)
            onNodeWithText("22").performClick()
            waitForIdle()
            assertNull(range)
            onNodeWithText("24").performClick()
            waitForIdle()
            assertEquals(DateRange(CalendarDate(2026, 12, 22), CalendarDate(2026, 12, 24)), range)
        }
    }

    @Test
    fun rangeCalendarMaxRangeSpanDisablesDistantDays() = runComposeUiTest {
        var range: DateRange? = null
        setContent {
            C5Theme {
                RangeCalendar(
                    value = range,
                    onChange = { range = it },
                    focusDate = CalendarDate(2026, 12, 15),
                    maxRangeSpan = 4,
                )
            }
        }
        waitForIdle()
        onNodeWithText("10").performClick()
        waitForIdle()
        onNodeWithText("14").performClick()
        waitForIdle()
        assertNull(range)
        onNodeWithText("13").performClick()
        waitForIdle()
        assertEquals(DateRange(CalendarDate(2026, 12, 10), CalendarDate(2026, 12, 13)), range)
    }

    @Test
    fun rangeCalendarRespectsDateConstraints() = runComposeUiTest {
        var range: DateRange? = null
        setContent {
            C5Theme {
                RangeCalendar(
                    value = range,
                    onChange = { range = it },
                    focusDate = CalendarDate(2026, 12, 15),
                    dateConstraints = listOf { it.day != 20 },
                )
            }
        }
        waitForIdle()
        onNodeWithText("20").performClick()
        waitForIdle()
        assertNull(range)
        onNodeWithText("21").performClick()
        waitForIdle()
        assertNull(range)
        onNodeWithText("22").performClick()
        waitForIdle()
        assertEquals(DateRange(CalendarDate(2026, 12, 21), CalendarDate(2026, 12, 22)), range)
    }

    @Test
    fun rangeCalendarOutsideDaysNeverSelectOrComplete() = runComposeUiTest {
        var range: DateRange? = null
        setContent {
            C5Theme {
                RangeCalendar(
                    value = range,
                    onChange = { range = it },
                    focusDate = CalendarDate(2026, 12, 15),
                )
            }
        }
        waitForIdle()
        // December 2026 starts on Tuesday, so November 30 is the first outside day.
        onAllNodesWithText("30")[0].performClick()
        waitForIdle()
        assertNull(range)
        onAllNodesWithText("30")[1].performClick()
        waitForIdle()
        assertNull(range)
        onAllNodesWithText("30")[0].performClick()
        waitForIdle()
        assertNull(range)
        onNodeWithText("20").performClick()
        waitForIdle()
        assertEquals(DateRange(CalendarDate(2026, 12, 20), CalendarDate(2026, 12, 30)), range)
    }

    @Test
    fun rangeCalendarControlledFocusMonthReportsNavigationAndStaysPut() = runComposeUiTest {
        val calls = mutableListOf<CalendarDate>()
        setContent {
            C5Theme {
                RangeCalendar(
                    focusDate = CalendarDate(2026, 12, 15),
                    onFocusDateChange = { calls.add(it) },
                )
            }
        }
        waitForIdle()
        onNodeWithText("December 2026").assertExists()
        onNodeWithContentDescription("Next month").performClick()
        waitForIdle()
        onNodeWithText("December 2026").assertExists()
        assertEquals(listOf(CalendarDate(2027, 1, 1)), calls)
        onNodeWithContentDescription("Previous month").performClick()
        waitForIdle()
        assertEquals(listOf(CalendarDate(2027, 1, 1), CalendarDate(2026, 11, 1)), calls)
    }

    @Test
    fun rangeCalendarOpensAtValueMonthKeptWithinMax() = runComposeUiTest {
        setContent {
            C5Theme {
                RangeCalendar(
                    value = DateRange(CalendarDate(2027, 2, 10), CalendarDate(2027, 2, 12)),
                    numberOfMonths = 2,
                    maxDate = CalendarDate(2027, 2, 28),
                )
            }
        }
        waitForIdle()
        onNodeWithText("January 2027 – February 2027").assertExists()
    }

    @Test
    fun calendarNavigationDisabledAtMinAndMaxBounds() = runComposeUiTest {
        setContent {
            C5Theme {
                RangeCalendar(
                    focusDate = CalendarDate(2026, 12, 15),
                    minDate = CalendarDate(2026, 12, 1),
                    maxDate = CalendarDate(2026, 12, 31),
                )
            }
        }
        waitForIdle()
        onNodeWithContentDescription("Previous month").assertIsNotEnabled()
        onNodeWithContentDescription("Next month").assertIsNotEnabled()
    }

    @Test
    fun calendarVariableRowCountShrinksFourRowMonths() = runComposeUiTest {
        setContent {
            C5Theme {
                Column {
                    Calendar(
                        modifier = Modifier.testTag("fixedCalendar"),
                        defaultValue = CalendarDate(2026, 2, 1),
                        hasOutsideDays = false,
                    )
                    Calendar(
                        modifier = Modifier.testTag("variableCalendar"),
                        defaultValue = CalendarDate(2026, 2, 1),
                        hasOutsideDays = false,
                        hasVariableRowCount = true,
                    )
                }
            }
        }
        waitForIdle()
        val fixed = onNodeWithTag("fixedCalendar").getUnclippedBoundsInRoot()
        val variable = onNodeWithTag("variableCalendar").getUnclippedBoundsInRoot()
        assertEquals(292f, (fixed.bottom - fixed.top).value, 0.5f)
        assertEquals(228f, (variable.bottom - variable.top).value, 0.5f)
    }

    @Test
    fun singleCalendarSupportsConstraintsAndControlledFocus() = runComposeUiTest {
        var picked: CalendarDate? = null
        val focusCalls = mutableListOf<CalendarDate>()
        setContent {
            C5Theme {
                Calendar(
                    value = CalendarDate(2026, 12, 15),
                    onChange = { picked = it },
                    dateConstraints = listOf { it.day != 20 },
                    focusDate = CalendarDate(2026, 12, 15),
                    onFocusDateChange = { focusCalls.add(it) },
                )
            }
        }
        waitForIdle()
        onNodeWithText("20").performClick()
        waitForIdle()
        assertNull(picked)
        onNodeWithText("21").performClick()
        waitForIdle()
        assertEquals(CalendarDate(2026, 12, 21), picked)
        onNodeWithContentDescription("Next month").performClick()
        waitForIdle()
        onNodeWithText("December 2026").assertExists()
        assertEquals(listOf(CalendarDate(2027, 1, 1)), focusCalls)
    }
}
