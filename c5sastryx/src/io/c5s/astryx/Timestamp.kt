package io.c5s.astryx

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.c5s.astryx.tokens.TimestampTokens
import kotlinx.coroutines.delay
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/** Format choices for [Timestamp], mirroring Astryx `Timestamp` `format`. */
public enum class TimestampFormat {
    Relative,
    RelativeShort,
    Auto,
    Date,
    DateLong,
    DateWeekday,
    DateTime,
    Time,
    SystemDate,
    SystemDateTime,
    SystemTime,
    UnixSeconds,
}

/** Defaults for [Timestamp]. */
public object TimestampDefaults {
    @Composable
    public fun color() = C5Theme.colorScheme.fromToken(TimestampTokens.Color)

    public val defaultAutoThresholdSeconds: Long = TimestampTokens.DefaultAutoThresholdSeconds
}

/**
 * Displays an instant as relative or absolute text. [value] is epoch milliseconds (values below
 * 10^12 are treated as epoch seconds). Relative formats compare against the current clock; [auto]
 * falls back to `date_time` after [autoThresholdSeconds]. [isLive] refreshes relative text every
 * 30 seconds.
 */
@Composable
public fun Timestamp(
    value: Long,
    modifier: Modifier = Modifier,
    format: TimestampFormat = TimestampFormat.Auto,
    type: TextType = TextType.Supporting,
    color: TextColor = TextColor.Secondary,
    autoThresholdSeconds: Long = TimestampDefaults.defaultAutoThresholdSeconds,
    isLive: Boolean = false,
) {
    val millis = remember(value) { if (value < 1_000_000_000_000L) value * 1000L else value }
    var now by remember { mutableLongStateOf(currentTimeMillis()) }
    if (isLive) {
        LaunchedEffect(millis) {
            while (true) {
                delay(TimestampTokens.LiveIntervalMillis)
                now = currentTimeMillis()
            }
        }
    }
    val text = remember(millis, now, format, autoThresholdSeconds) {
        formatTimestamp(millis, format, now, autoThresholdSeconds)
    }
    Text(
        text = text,
        modifier = modifier,
        type = type,
        color = color,
    )
}

@OptIn(ExperimentalTime::class)
private fun currentTimeMillis(): Long = Clock.System.now().toEpochMilliseconds()

private fun formatTimestamp(
    millis: Long,
    format: TimestampFormat,
    nowMillis: Long,
    autoThresholdSeconds: Long,
): String = when (format) {
    TimestampFormat.Relative -> relative(millis, nowMillis, short = false)
    TimestampFormat.RelativeShort -> relative(millis, nowMillis, short = true)
    TimestampFormat.Auto -> {
        val diffSeconds = kotlin.math.abs(nowMillis - millis) / 1000L
        if (diffSeconds <= autoThresholdSeconds) {
            relative(millis, nowMillis, short = false)
        } else {
            absolute(millis, TimestampFormat.DateTime)
        }
    }
    TimestampFormat.UnixSeconds -> (millis / 1000L).toString()
    else -> absolute(millis, format)
}

private fun relative(targetMillis: Long, nowMillis: Long, short: Boolean): String {
    val diffSeconds = (nowMillis - targetMillis) / 1000L
    val future = diffSeconds < 0
    val abs = kotlin.math.abs(diffSeconds)
    if (abs < 60L) return "just now"
    val (value, unit) = when {
        abs < 3600L -> (abs / 60L) to "minute"
        abs < 86400L -> (abs / 3600L) to "hour"
        abs < 86400L * 30L -> (abs / 86400L) to "day"
        abs < 86400L * 365L -> (abs / (86400L * 30L)) to "month"
        else -> (abs / (86400L * 365L)) to "year"
    }
    val plural = if (value == 1L) "" else "s"
    if (short) {
        val suffix = when (unit) {
            "minute" -> "m"
            "hour" -> "h"
            "day" -> "d"
            "month" -> "mo"
            else -> "y"
        }
        return if (future) "in $value$suffix" else "$value$suffix ago"
    }
    return if (future) "in $value $unit$plural" else "$value $unit$plural ago"
}

private val MONTHS = arrayOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)
private val WEEKDAYS = arrayOf(
    "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday",
)

private fun absolute(millis: Long, format: TimestampFormat): String {
    val epochDay = floorDiv(millis, 86_400_000L)
    val dayMillis = floorMod(millis, 86_400_000L)
    val (year, month, day) = civilFromDays(epochDay)
    val hours24 = (dayMillis / 3_600_000L).toInt()
    val minutes = ((dayMillis / 60_000L) % 60L).toInt()
    val hours12 = when {
        hours24 == 0 -> 12
        hours24 > 12 -> hours24 - 12
        else -> hours24
    }
    val amPm = if (hours24 < 12) "AM" else "PM"
    val minutePadded = minutes.toString().padStart(2, '0')
    val monthName = MONTHS[month - 1]
    val weekday = WEEKDAYS[floorMod(epochDay + 3L, 7L).toInt()]
    return when (format) {
        TimestampFormat.Date -> "$monthName $day, $year"
        TimestampFormat.DateLong -> "$monthName $day, $year"
        TimestampFormat.DateWeekday -> "$weekday, $monthName $day, $year"
        TimestampFormat.DateTime -> "$monthName $day, $year, $hours12:$minutePadded $amPm"
        TimestampFormat.Time -> "$hours12:$minutePadded $amPm"
        TimestampFormat.SystemDate -> "$year-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
        TimestampFormat.SystemDateTime ->
            "$year-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')} " +
                "${hours24.toString().padStart(2, '0')}:$minutePadded"
        TimestampFormat.SystemTime -> "${hours24.toString().padStart(2, '0')}:$minutePadded"
        else -> "$monthName $day, $year"
    }
}

private fun civilFromDays(days: Long): Triple<Int, Int, Int> {
    val z = days + 719468L
    val era = (if (z >= 0) z else z - 146096L) / 146097L
    val doe = z - era * 146097L
    val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
    val y = yoe + era * 400L
    val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
    val mp = (5L * doy + 2L) / 153L
    val d = doy - (153L * mp + 2L) / 5L + 1L
    val m = mp + (if (mp < 10L) 3L else -9L)
    val year = y + if (m <= 2L) 1L else 0L
    return Triple(year.toInt(), m.toInt(), d.toInt())
}

private fun floorDiv(a: Long, b: Long): Long {
    val q = a / b
    return if ((a % b != 0L) && ((a < 0) != (b < 0))) q - 1L else q
}

private fun floorMod(a: Long, b: Long): Long {
    val r = a % b
    return if (r != 0L && ((r < 0) != (b < 0))) r + b else r
}
