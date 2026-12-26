package io.c5s.astryx

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
}
