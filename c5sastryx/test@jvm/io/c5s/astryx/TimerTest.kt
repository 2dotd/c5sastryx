package io.c5s.astryx

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class TimerTest {

    @Test
    fun formatsElapsedDurationInCompactUnits() {
        assertEquals("0s", formatTimerDuration(0L, TimerFormat.Elapsed))
        assertEquals("34s", formatTimerDuration(34_000L, TimerFormat.Elapsed))
        assertEquals("59s", formatTimerDuration(59_999L, TimerFormat.Elapsed))
        assertEquals("1m 00s", formatTimerDuration(60_000L, TimerFormat.Elapsed))
        assertEquals("2m 08s", formatTimerDuration(128_000L, TimerFormat.Elapsed))
        assertEquals("59m 59s", formatTimerDuration(3_599_000L, TimerFormat.Elapsed))
        assertEquals("1h 00m", formatTimerDuration(3_600_000L, TimerFormat.Elapsed))
        assertEquals("1h 02m", formatTimerDuration(3_725_000L, TimerFormat.Elapsed))
    }

    @Test
    fun formatsClockDuration() {
        assertEquals("0:00", formatTimerDuration(0L, TimerFormat.Clock))
        assertEquals("0:59", formatTimerDuration(59_000L, TimerFormat.Clock))
        assertEquals("1:05", formatTimerDuration(65_000L, TimerFormat.Clock))
        assertEquals("2:05", formatTimerDuration(125_000L, TimerFormat.Clock))
        assertEquals("1:02:05", formatTimerDuration(3_725_000L, TimerFormat.Clock))
    }

    @Test
    fun rendersElapsedFromStartTimeInLightAndDark() {
        val startedAt = System.currentTimeMillis() - 125_000L
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Timer(startTimeMillis = startedAt)
                    }
                }
                onNodeWithText("2m 05s").assertExists()
            }
        }
    }

    @Test
    fun rendersClockFormatFromStartTime() {
        val startedAt = System.currentTimeMillis() - 65_000L
        runComposeUiTest {
            setContent {
                C5Theme {
                    Timer(
                        startTimeMillis = startedAt,
                        format = TimerFormat.Clock,
                        type = TimerTextType.Body,
                        color = TimerTextColor.Primary,
                    )
                }
            }
            onNodeWithText("1:05").assertExists()
        }
    }

    @Test
    fun countsFromMountWhenNoStartTimeProvided() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Timer(format = TimerFormat.Clock)
                }
            }
            onNodeWithText("0:00").assertExists()
        }
    }
}
