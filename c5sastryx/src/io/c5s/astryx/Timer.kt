package io.c5s.astryx

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import io.c5s.astryx.tokens.TimerTokens
import io.c5s.astryx.tokens.TypographyKeyTokens
import kotlinx.coroutines.delay
import kotlin.time.Clock

/** Duration representation used by [Timer]. */
public enum class TimerFormat {
    /** Compact elapsed units (`34s`, `2m 08s`, `1h 02m`); drops seconds after one hour. */
    Elapsed,

    /** Stopwatch clock (`m:ss` below one hour, `h:mm:ss` from one hour). */
    Clock,
}

/** Semantic typography style for [Timer]. */
public enum class TimerTextType {
    Supporting,
    Body,
    Large,
    Label,
    Code,
    Display1,
    Display2,
    Display3,
    Inherit,
}

/** Text color role for [Timer]. */
public enum class TimerTextColor {
    Secondary,
    Primary,
    Disabled,
    Placeholder,
    Accent,
    Inherit,
}

private const val ONE_SECOND_MS = 1_000L
private const val ONE_MINUTE_MS = 60_000L
private const val ONE_HOUR_SECONDS = 3_600L

internal fun formatTimerDuration(elapsedMillis: Long, format: TimerFormat): String {
    val elapsedSeconds = (elapsedMillis.coerceAtLeast(0L)) / ONE_SECOND_MS
    return when (format) {
        TimerFormat.Clock -> {
            val hours = elapsedSeconds / ONE_HOUR_SECONDS
            val minutes = (elapsedSeconds % ONE_HOUR_SECONDS) / 60
            val seconds = elapsedSeconds % 60
            if (hours > 0) {
                "$hours:${pad2(minutes)}:${pad2(seconds)}"
            } else {
                "$minutes:${pad2(seconds)}"
            }
        }

        TimerFormat.Elapsed -> {
            if (elapsedSeconds < 60) {
                "${elapsedSeconds}s"
            } else {
                val totalMinutes = elapsedSeconds / 60
                if (totalMinutes < 60) {
                    "${totalMinutes}m ${pad2(elapsedSeconds % 60)}s"
                } else {
                    "${totalMinutes / 60}h ${pad2(totalMinutes % 60)}m"
                }
            }
        }
    }
}

private fun pad2(value: Long): String = value.toString().padStart(2, '0')

private fun millisUntilNextChange(now: Long, startTime: Long, elapsedMillis: Long, format: TimerFormat): Long {
    if (now < startTime) {
        return (startTime - now + ONE_SECOND_MS).coerceAtMost(Int.MAX_VALUE.toLong())
    }
    val precision = if (format == TimerFormat.Elapsed && elapsedMillis >= ONE_HOUR_SECONDS * ONE_SECOND_MS) {
        ONE_MINUTE_MS
    } else {
        ONE_SECOND_MS
    }
    return precision - (elapsedMillis % precision)
}

/**
 * Displays a standardized elapsed duration for active work without recomposing every frame.
 *
 * [startTimeMillis] is the Unix time in milliseconds when the operation began; omit it (or pass
 * null) to count from this Timer's first composition. [format] selects compact elapsed units or a
 * stopwatch clock. Text uses [type]'s typography, [color]'s text color role, and optional
 * [fontSize]/[fontWeight] overrides. Updates align to the next second, or to the next minute once
 * an elapsed reading passes one hour.
 */
@Composable
public fun Timer(
    modifier: Modifier = Modifier,
    startTimeMillis: Long? = null,
    format: TimerFormat = TimerFormat.Elapsed,
    type: TimerTextType = TimerTextType.Supporting,
    color: TimerTextColor = TimerTextColor.Secondary,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
) {
    val mountTime = remember { Clock.System.now().toEpochMilliseconds() }
    val resolvedStart = startTimeMillis ?: mountTime
    val elapsedMillis by produceState(
        initialValue = (Clock.System.now().toEpochMilliseconds() - resolvedStart).coerceAtLeast(0L),
        key1 = resolvedStart,
        key2 = format,
    ) {
        while (true) {
            val now = Clock.System.now().toEpochMilliseconds()
            val elapsed = (now - resolvedStart).coerceAtLeast(0L)
            value = elapsed
            val wait = millisUntilNextChange(now, resolvedStart, elapsed, format)
            delay(wait.coerceAtLeast(1L))
        }
    }
    val text = formatTimerDuration(elapsedMillis, format)
    val resolvedStyle: TextStyle = when (type) {
        TimerTextType.Supporting -> C5Theme.typography.fromToken(TimerTokens.DefaultType)
        TimerTextType.Body -> C5Theme.typography.fromToken(TypographyKeyTokens.Body)
        TimerTextType.Large -> C5Theme.typography.fromToken(TypographyKeyTokens.Large)
        TimerTextType.Label -> C5Theme.typography.fromToken(TypographyKeyTokens.Label)
        TimerTextType.Code -> C5Theme.typography.fromToken(TypographyKeyTokens.Code)
        TimerTextType.Display1 -> C5Theme.typography.fromToken(TypographyKeyTokens.Display1)
        TimerTextType.Display2 -> C5Theme.typography.fromToken(TypographyKeyTokens.Display2)
        TimerTextType.Display3 -> C5Theme.typography.fromToken(TypographyKeyTokens.Display3)
        TimerTextType.Inherit -> LocalTextStyle.current
    }
    val resolvedColor: Color = when (color) {
        TimerTextColor.Secondary -> C5Theme.colorScheme.fromToken(TimerTokens.DefaultColor)
        TimerTextColor.Primary -> C5Theme.colorScheme.fromToken(io.c5s.astryx.tokens.ColorSchemeKeyTokens.TextPrimary)
        TimerTextColor.Disabled -> C5Theme.colorScheme.fromToken(io.c5s.astryx.tokens.ColorSchemeKeyTokens.TextDisabled)
        TimerTextColor.Placeholder -> C5Theme.colorScheme.fromToken(io.c5s.astryx.tokens.ColorSchemeKeyTokens.TextDisabled)
        TimerTextColor.Accent -> C5Theme.colorScheme.fromToken(io.c5s.astryx.tokens.ColorSchemeKeyTokens.TextAccent)
        TimerTextColor.Inherit -> LocalContentColor.current
    }
    Text(
        text = text,
        modifier = modifier,
        style = resolvedStyle,
        color = resolvedColor,
        fontSize = fontSize,
        fontWeight = fontWeight,
    )
}
