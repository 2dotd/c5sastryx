package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.CalendarTokens
import io.c5s.astryx.tokens.ShapeKeyTokens
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/** A calendar day in the proleptic Gregorian calendar. */
@Immutable
public data class CalendarDate(
    val year: Int,
    val month: Int,
    val day: Int,
) : Comparable<CalendarDate> {
    override fun compareTo(other: CalendarDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    public companion object {
        /** Today's date in UTC (the kit has no platform time-zone API in common code). */
        @OptIn(ExperimentalTime::class)
        public fun today(): CalendarDate {
            val now: Instant = Clock.System.now()
            val epochDay = floorDiv(now.toEpochMilliseconds(), MILLIS_PER_DAY)
            return fromEpochDay(epochDay)
        }

        /** Parses an ISO `YYYY-MM-DD` string, returning `null` when malformed or out of range. */
        public fun parse(iso: String): CalendarDate? {
            val parts = iso.split('-')
            if (parts.size != 3) return null
            val year = parts[0].toIntOrNull() ?: return null
            val month = parts[1].toIntOrNull() ?: return null
            val day = parts[2].toIntOrNull() ?: return null
            if (month !in 1..12) return null
            if (day !in 1..daysInMonth(year, month)) return null
            return CalendarDate(year, month, day)
        }
    }
}

/** Resolved colors for [Calendar]. */
@Immutable
public data class CalendarColors(
    val textColor: Color,
    val outsideTextColor: Color,
    val selectedBackground: Color,
    val selectedContentColor: Color,
    val todayRingColor: Color,
    val rangeBackgroundColor: Color,
    val dayNameColor: Color,
    val weekNumberColor: Color,
)

/** Defaults for [Calendar]. */
public object CalendarDefaults {
    /** Resolved calendar colors in the current theme. */
    @Composable
    public fun colors(): CalendarColors {
        val scheme = C5Theme.colorScheme
        return CalendarColors(
            textColor = scheme.fromToken(CalendarTokens.DayTextColor),
            outsideTextColor = scheme.fromToken(CalendarTokens.DayOutsideTextColor),
            selectedBackground = scheme.fromToken(CalendarTokens.DaySelectedBackground),
            selectedContentColor = scheme.fromToken(CalendarTokens.DaySelectedTextColor),
            todayRingColor = scheme.fromToken(CalendarTokens.DayTodayRingColor),
            rangeBackgroundColor = scheme.fromToken(CalendarTokens.DayRangeBackground),
            dayNameColor = scheme.fromToken(CalendarTokens.DayNameColor),
            weekNumberColor = scheme.fromToken(CalendarTokens.WeekNumberColor),
        )
    }

    /** Default day-cell size (32dp) and selectable day circle (28dp). */
    public val cellSize = CalendarTokens.CellSize
    public val daySize: Dp = CalendarTokens.DaySize

    /** Month navigation button size (32dp, Astryx default medium ghost icon button). */
    public val navButtonSize: Dp = CalendarTokens.NavButtonSize
}

/**
 * A single-selection month calendar with month navigation, 6-week grids, optional outside days
 * and ISO week numbers.
 *
 * Dates are [CalendarDate] values. Selection is uncontrolled unless [value] is supplied; both
 * controlled and uncontrolled modes report picks through [onChange]. Days outside [minDate] /
 * [maxDate] are dimmed at 30% and ignore input. Selected days fill the accent circle with
 * on-accent text; today draws a 1dp emphasized inset ring; adjacent-month days use secondary text.
 *
 * @param modifier modifier applied to the calendar root.
 * @param value controlled selected date; when non-null overrides the internal selection.
 * @param defaultValue initial selection for uncontrolled usage.
 * @param onChange called when the user picks a day.
 * @param numberOfMonths 1 or 2 month grids side by side.
 * @param hasOutsideDays shows adjacent-month days (dimmed) instead of blank cells.
 * @param hasWeekNumbers shows an ISO 8601 week-number column before each row.
 * @param weekStartsOn first column of the week: 0 = Sunday … 6 = Saturday.
 * @param minDate earliest selectable date.
 * @param maxDate latest selectable date.
 * @param colors resolved colors; defaults to [CalendarDefaults.colors].
 */
@Composable
public fun Calendar(
    modifier: Modifier = Modifier,
    value: CalendarDate? = null,
    defaultValue: CalendarDate? = null,
    onChange: ((CalendarDate) -> Unit)? = null,
    numberOfMonths: Int = 1,
    hasOutsideDays: Boolean = true,
    hasWeekNumbers: Boolean = false,
    weekStartsOn: Int = 0,
    minDate: CalendarDate? = null,
    maxDate: CalendarDate? = null,
    colors: CalendarColors = CalendarDefaults.colors(),
) {
    val months = numberOfMonths.coerceIn(1, 2)
    val weekStart = ((weekStartsOn % 7) + 7) % 7
    var internalSelected by remember { mutableStateOf(defaultValue) }
    val selected = value ?: internalSelected
    val today = remember { CalendarDate.today() }
    val initialFocus = selected ?: minDate?.let { min -> if (today < min) min else today }?.let { d ->
        if (maxDate != null && d > maxDate) maxDate else d
    } ?: today
    var visibleYear by remember { mutableIntStateOf(initialFocus.year) }
    var visibleMonth by remember { mutableIntStateOf(initialFocus.month) }
    Column(
        modifier = modifier
            .padding(CalendarTokens.ContainerPadding)
            .widthIn(min = CalendarTokens.MinWidth)
            .width(IntrinsicSize.Max),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = CalendarTokens.HeaderMarginBottom),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CalendarTokens.HeaderGap),
        ) {
            IconButton(
                label = "Previous month",
                icon = C5Icons.ChevronLeft,
                onClick = {
                    val target = addMonths(visibleYear, visibleMonth, -1)
                    visibleYear = target.year
                    visibleMonth = target.month
                },
                variant = ButtonVariant.Ghost,
                size = ButtonSize.Md,
            )
            Text(
                text = monthRangeLabel(visibleYear, visibleMonth, months),
                modifier = Modifier.weight(1f),
                style = CalendarTokens.MonthLabelStyle.value,
                color = colors.textColor,
                textAlign = TextAlign.Center,
            )
            IconButton(
                label = "Next month",
                icon = C5Icons.ChevronRight,
                onClick = {
                    val target = addMonths(visibleYear, visibleMonth, 1)
                    visibleYear = target.year
                    visibleMonth = target.month
                },
                variant = ButtonVariant.Ghost,
                size = ButtonSize.Md,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(CalendarTokens.MonthsGap)) {
            for (offset in 0 until months) {
                val month = addMonths(visibleYear, visibleMonth, offset)
                MonthGrid(
                    year = month.year,
                    month = month.month,
                    selected = selected,
                    today = today,
                    hasOutsideDays = hasOutsideDays,
                    hasWeekNumbers = hasWeekNumbers,
                    weekStartsOn = weekStart,
                    minDate = minDate,
                    maxDate = maxDate,
                    colors = colors,
                    onSelect = { picked ->
                        if (value == null) internalSelected = picked
                        onChange?.invoke(picked)
                    },
                )
            }
        }
    }
}

@Composable
private fun MonthGrid(
    year: Int,
    month: Int,
    selected: CalendarDate?,
    today: CalendarDate,
    hasOutsideDays: Boolean,
    hasWeekNumbers: Boolean,
    weekStartsOn: Int,
    minDate: CalendarDate?,
    maxDate: CalendarDate?,
    colors: CalendarColors,
    onSelect: (CalendarDate) -> Unit,
) {
    val firstDay = daysFromCivil(year, month, 1)
    val leading = floorMod(firstDay + 4L - weekStartsOn, 7L).toInt()
    val gridStart = firstDay - leading
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (hasWeekNumbers) {
                Box(
                    modifier = Modifier
                        .width(CalendarTokens.WeekNumberWidth)
                        .height(CalendarTokens.CellSize + CalendarTokens.DayNamePaddingBottom),
                )
            }
            for (column in 0 until 7) {
                val dayIndex = (weekStartsOn + column) % 7
                Box(
                    modifier = Modifier
                        .width(CalendarTokens.CellSize)
                        .height(CalendarTokens.CellSize + CalendarTokens.DayNamePaddingBottom)
                        .padding(bottom = CalendarTokens.DayNamePaddingBottom),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = WEEKDAY_NAMES[dayIndex],
                        style = CalendarTokens.DayNameStyle.value,
                        color = colors.dayNameColor,
                        maxLines = 1,
                    )
                }
            }
        }
        for (row in 0 until 6) {
            val rowStart = gridStart + row * 7L
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (hasWeekNumbers) {
                    Box(
                        modifier = Modifier
                            .width(CalendarTokens.WeekNumberWidth)
                            .height(CalendarTokens.CellSize),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = isoWeekNumber(rowStart).toString(),
                            style = CalendarTokens.WeekNumberStyle.value,
                            color = colors.weekNumberColor,
                            maxLines = 1,
                        )
                    }
                }
                for (column in 0 until 7) {
                    val date = fromEpochDay(rowStart + column)
                    val inMonth = date.month == month && date.year == year
                    if (!inMonth && !hasOutsideDays) {
                        Box(modifier = Modifier.size(CalendarTokens.CellSize))
                    } else {
                        val selectable = (minDate == null || date >= minDate) &&
                            (maxDate == null || date <= maxDate)
                        DayCell(
                            date = date,
                            inMonth = inMonth,
                            selected = selected == date,
                            today = today == date,
                            enabled = selectable,
                            colors = colors,
                            onSelect = onSelect,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: CalendarDate,
    inMonth: Boolean,
    selected: Boolean,
    today: Boolean,
    enabled: Boolean,
    colors: CalendarColors,
    onSelect: (CalendarDate) -> Unit,
) {
    val shape = ShapeKeyTokens.Full.value
    val scheme = C5Theme.colorScheme
    val sizes = C5Theme.sizes
    val indication = remember(shape, scheme.overlayHover, scheme.overlayPressed, scheme.accent, sizes.focusWidth, sizes.focusOffset) {
        C5OverlayIndication(
            hoverColor = scheme.overlayHover,
            pressedColor = scheme.overlayPressed,
            focusColor = scheme.accent,
            focusWidth = sizes.focusWidth,
            focusOffset = sizes.focusOffset,
            shape = shape,
        )
    }
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier.size(CalendarTokens.CellSize),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(CalendarTokens.DaySize)
                .alpha(if (enabled) 1f else CalendarTokens.DayDisabledAlpha)
                .clip(shape)
                .background(if (selected) colors.selectedBackground else Color.Transparent)
                .then(
                    if (today && !selected) {
                        Modifier.border(sizes.borderWidth, colors.todayRingColor, shape)
                    } else {
                        Modifier
                    },
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = indication,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = { onSelect(date) },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = date.day.toString(),
                style = CalendarTokens.DayTextStyle.value,
                color = when {
                    selected -> colors.selectedContentColor
                    !inMonth -> colors.outsideTextColor
                    else -> colors.textColor
                },
                maxLines = 1,
            )
        }
    }
}

private val WEEKDAY_NAMES = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
private val MONTH_NAMES = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)
private const val MILLIS_PER_DAY = 86_400_000L

private fun monthRangeLabel(year: Int, month: Int, months: Int): String {
    val start = "${MONTH_NAMES[month - 1]} $year"
    if (months <= 1) return start
    val end = addMonths(year, month, months - 1)
    return "$start – ${MONTH_NAMES[end.month - 1]} ${end.year}"
}

private data class YearMonth(val year: Int, val month: Int)

private fun addMonths(year: Int, month: Int, delta: Int): YearMonth {
    val monthsSinceZero = year * 12 + (month - 1) + delta
    val newYear = kotlin.math.floor(monthsSinceZero / 12.0).toInt()
    val newMonth = monthsSinceZero - newYear * 12 + 1
    return YearMonth(newYear, newMonth)
}

private fun floorDiv(a: Long, b: Long): Long {
    var q = a / b
    if ((a xor b) < 0 && q * b != a) q -= 1
    return q
}

private fun floorMod(a: Long, b: Long): Long {
    val r = a % b
    return if (r < 0) r + b else r
}

private fun daysFromCivil(year: Int, month: Int, day: Int): Long {
    val y = year - if (month <= 2) 1 else 0
    val era = (if (y >= 0) y else y - 399) / 400
    val yoe = y - era * 400
    val m = month + if (month > 2) -3 else 9
    val doy = (153 * m + 2) / 5 + day - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146097L + doe - 719468L
}

private fun fromEpochDay(epochDay: Long): CalendarDate {
    val z = epochDay + 719468L
    val era = (if (z >= 0) z else z - 146096) / 146097
    val doe = z - era * 146097
    val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
    val y = yoe + era * 400
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
    val mp = (5 * doy + 2) / 153
    val d = doy - (153 * mp + 2) / 5 + 1
    val m = mp + if (mp < 10) 3 else -9
    return CalendarDate(
        year = (y + if (m <= 2) 1 else 0).toInt(),
        month = m.toInt(),
        day = d.toInt(),
    )
}

private fun isLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || year % 400 == 0

private fun daysInMonth(year: Int, month: Int): Int = when (month) {
    1, 3, 5, 7, 8, 10, 12 -> 31
    4, 6, 9, 11 -> 30
    2 -> if (isLeapYear(year)) 29 else 28
    else -> 30
}

/** ISO 8601 week number: the week of the Thursday in the same Monday-based week. */
private fun isoWeekNumber(epochDay: Long): Int {
    val mondayBasedWeekday = floorMod(epochDay + 3L, 7L) // 0 = Monday
    val thursday = epochDay - mondayBasedWeekday + 3L
    val thursdayDate = fromEpochDay(thursday)
    val yearStart = daysFromCivil(thursdayDate.year, 1, 1)
    val ordinal = (thursday - yearStart).toInt() + 1
    return (ordinal - 1) / 7 + 1
}
