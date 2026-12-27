package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.CalendarTokens
import io.c5s.astryx.tokens.ShapeKeyTokens
import kotlin.math.abs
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

/** An inclusive date range in the proleptic Gregorian calendar. */
@Immutable
public data class DateRange(
    val start: CalendarDate,
    val end: CalendarDate,
)

/** Resolved colors for [Calendar] and [RangeCalendar]. */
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
    val rangePreviewBackgroundColor: Color = Color.Unspecified,
    val todayInRangeRingColor: Color = Color.Unspecified,
)

/** Defaults for [Calendar] and [RangeCalendar]. */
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
            rangePreviewBackgroundColor = scheme.fromToken(CalendarTokens.DayRangePreviewBackground),
            todayInRangeRingColor = scheme.fromToken(CalendarTokens.DayTodayInRangeRingColor),
        )
    }

    /** Default day-cell size (32dp) and selectable day circle (28dp). */
    public val cellSize = CalendarTokens.CellSize
    public val daySize: Dp = CalendarTokens.DaySize

    /** Month navigation button size (32dp, Astryx default medium ghost icon button). */
    public val navButtonSize: Dp = CalendarTokens.NavButtonSize
}

/**
 * A single-selection month calendar with month navigation, optional outside days, week numbers
 * and a variable row count.
 *
 * Dates are [CalendarDate] values. Selection is uncontrolled unless [value] is supplied; both
 * controlled and uncontrolled modes report picks through [onChange]. Days outside [minDate] /
 * [maxDate] or rejected by [dateConstraints] are dimmed at 30% and ignore input. Selected days
 * fill the accent circle with on-accent text; today draws a 1dp emphasized inset ring;
 * adjacent-month days use secondary text.
 *
 * Only the proleptic Gregorian calendar is implemented. Astryx's `calendar` prop (Persian,
 * Hebrew, Buddhist, etc.) is intentionally skipped. Use [RangeCalendar] for range selection.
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
 * @param dateConstraints custom constraints; a day is disabled when any function returns false.
 * @param focusDate controlled visible month (any date in that month).
 * @param onFocusDateChange called with the first day of the month when navigation moves it.
 * @param hasVariableRowCount gives each month only the rows it needs instead of a fixed 6-row grid.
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
    dateConstraints: List<(CalendarDate) -> Boolean> = emptyList(),
    focusDate: CalendarDate? = null,
    onFocusDateChange: ((CalendarDate) -> Unit)? = null,
    hasVariableRowCount: Boolean = false,
) {
    val months = numberOfMonths.coerceIn(1, 2)
    val weekStart = normalizeWeekStart(weekStartsOn)
    var internalSelected by remember { mutableStateOf(defaultValue) }
    val selected = value ?: internalSelected
    val today = remember { CalendarDate.today() }
    var internalFocus by remember {
        mutableStateOf(initialFocusMonth(focusDate, selected, minDate, maxDate, months, today))
    }
    val visible = visibleMonth(focusDate, internalFocus)
    val constraints = CalendarConstraints(
        minDate = minDate,
        maxDate = maxDate,
        dateConstraints = dateConstraints,
        rangeAnchor = null,
        minRangeSpan = null,
        maxRangeSpan = null,
    )
    val canPrevious = canNavigatePrevious(minDate, visible)
    val canNext = canNavigateNext(maxDate, visible, months)

    Column(
        modifier = modifier
            .padding(CalendarTokens.ContainerPadding)
            .widthIn(min = CalendarTokens.MinWidth)
            .width(IntrinsicSize.Max),
    ) {
        CalendarHeader(
            visible = visible,
            months = months,
            canNavigatePrevious = canPrevious,
            canNavigateNext = canNext,
            colors = colors,
            onNavigate = { delta ->
                if (!canNavigate(delta, canPrevious, canNext)) return@CalendarHeader
                val target = addMonths(visible.year, visible.month, delta)
                if (focusDate == null) internalFocus = target
                onFocusDateChange?.invoke(CalendarDate(target.year, target.month, 1))
            },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(CalendarTokens.MonthsGap)) {
            for (offset in 0 until months) {
                val month = addMonths(visible.year, visible.month, offset)
                MonthGrid(
                    year = month.year,
                    month = month.month,
                    mode = CalendarMode.Single,
                    selected = selected,
                    rangeStart = null,
                    rangeEnd = null,
                    previewStart = null,
                    previewEnd = null,
                    today = today,
                    hasOutsideDays = hasOutsideDays,
                    hasWeekNumbers = hasWeekNumbers,
                    hasVariableRowCount = hasVariableRowCount,
                    weekStartsOn = weekStart,
                    constraints = constraints,
                    colors = colors,
                    onSelect = { picked ->
                        if (value == null) internalSelected = picked
                        onChange?.invoke(picked)
                    },
                    onHover = null,
                )
            }
        }
    }
}

/**
 * A range-selection month calendar corresponding to Astryx `Calendar` in range mode.
 *
 * The first pick marks a range start; a second pick completes the range in date order and calls
 * [onChange] once. While a start is marked, hovering another day previews the span with the
 * overlay-hover band. Clicking the start again commits a one-day range when [minRangeSpan] allows
 * it, or cancels the in-progress start otherwise. [minRangeSpan] / [maxRangeSpan] count both
 * endpoints. Outside days never receive selection, range or preview state and are disabled.
 *
 * Only the proleptic Gregorian calendar is implemented; Astryx's non-Gregorian `calendar` systems
 * are intentionally not implemented.
 */
@Composable
public fun RangeCalendar(
    modifier: Modifier = Modifier,
    value: DateRange? = null,
    defaultValue: DateRange? = null,
    onChange: ((DateRange) -> Unit)? = null,
    numberOfMonths: Int = 1,
    hasOutsideDays: Boolean = true,
    hasWeekNumbers: Boolean = false,
    weekStartsOn: Int = 0,
    minDate: CalendarDate? = null,
    maxDate: CalendarDate? = null,
    colors: CalendarColors = CalendarDefaults.colors(),
    dateConstraints: List<(CalendarDate) -> Boolean> = emptyList(),
    minRangeSpan: Int = 1,
    maxRangeSpan: Int? = null,
    focusDate: CalendarDate? = null,
    onFocusDateChange: ((CalendarDate) -> Unit)? = null,
    hasVariableRowCount: Boolean = false,
) {
    val months = numberOfMonths.coerceIn(1, 2)
    val weekStart = normalizeWeekStart(weekStartsOn)
    var internalRange by remember { mutableStateOf(defaultValue) }
    val range = value ?: internalRange
    var rangeAnchor by remember { mutableStateOf<CalendarDate?>(null) }
    var hoveredDate by remember { mutableStateOf<CalendarDate?>(null) }
    val today = remember { CalendarDate.today() }
    var internalFocus by remember {
        mutableStateOf(
            initialFocusMonth(
                focusDate = focusDate,
                valueDate = range?.orderedStart(),
                minDate = minDate,
                maxDate = maxDate,
                months = months,
                today = today,
            ),
        )
    }
    val visible = visibleMonth(focusDate, internalFocus)
    val constraints = CalendarConstraints(
        minDate = minDate,
        maxDate = maxDate,
        dateConstraints = dateConstraints,
        rangeAnchor = rangeAnchor,
        minRangeSpan = minRangeSpan,
        maxRangeSpan = maxRangeSpan,
    )
    val canPrevious = canNavigatePrevious(minDate, visible)
    val canNext = canNavigateNext(maxDate, visible, months)

    val committedStart = range?.orderedStart()
    val committedEnd = range?.orderedEnd()
    val anchor = rangeAnchor
    val highlightedStart: CalendarDate?
    val highlightedEnd: CalendarDate?
    if (anchor != null) {
        highlightedStart = anchor
        highlightedEnd = anchor
    } else {
        highlightedStart = committedStart
        highlightedEnd = committedEnd
    }
    val previewStart: CalendarDate?
    val previewEnd: CalendarDate?
    if (anchor != null && hoveredDate != null && hoveredDate != anchor) {
        val hovered = hoveredDate!!
        if (hovered < anchor) {
            previewStart = hovered
            previewEnd = anchor
        } else {
            previewStart = anchor
            previewEnd = hovered
        }
    } else {
        previewStart = null
        previewEnd = null
    }

    val escapeModifier = if (anchor != null) {
        Modifier.onPreviewKeyEvent { event ->
            if (event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                rangeAnchor = null
                hoveredDate = null
                true
            } else {
                false
            }
        }
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .then(escapeModifier)
            .padding(CalendarTokens.ContainerPadding)
            .widthIn(min = CalendarTokens.MinWidth)
            .width(IntrinsicSize.Max),
    ) {
        CalendarHeader(
            visible = visible,
            months = months,
            canNavigatePrevious = canPrevious,
            canNavigateNext = canNext,
            colors = colors,
            onNavigate = { delta ->
                if (!canNavigate(delta, canPrevious, canNext)) return@CalendarHeader
                val target = addMonths(visible.year, visible.month, delta)
                if (focusDate == null) internalFocus = target
                onFocusDateChange?.invoke(CalendarDate(target.year, target.month, 1))
            },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(CalendarTokens.MonthsGap)) {
            for (offset in 0 until months) {
                val month = addMonths(visible.year, visible.month, offset)
                MonthGrid(
                    year = month.year,
                    month = month.month,
                    mode = CalendarMode.Range,
                    selected = null,
                    rangeStart = highlightedStart,
                    rangeEnd = highlightedEnd,
                    previewStart = previewStart,
                    previewEnd = previewEnd,
                    today = today,
                    hasOutsideDays = hasOutsideDays,
                    hasWeekNumbers = hasWeekNumbers,
                    hasVariableRowCount = hasVariableRowCount,
                    weekStartsOn = weekStart,
                    constraints = constraints,
                    colors = colors,
                    onSelect = { picked ->
                        val anchor = rangeAnchor
                        if (anchor == null) {
                            rangeAnchor = picked
                        } else if (picked == anchor && minRangeSpan > 1) {
                            rangeAnchor = null
                        } else {
                            val completed = if (picked < anchor) {
                                DateRange(start = picked, end = anchor)
                            } else {
                                DateRange(start = anchor, end = picked)
                            }
                            if (value == null) internalRange = completed
                            rangeAnchor = null
                            hoveredDate = null
                            onChange?.invoke(completed)
                        }
                    },
                    onHover = { date, isHovered ->
                        if (isHovered) {
                            hoveredDate = date
                        } else if (hoveredDate == date) {
                            hoveredDate = null
                        }
                    },
                )
            }
        }
    }
}

private enum class CalendarMode { Single, Range }

private data class YearMonth(val year: Int, val month: Int)

private data class CalendarConstraints(
    val minDate: CalendarDate?,
    val maxDate: CalendarDate?,
    val dateConstraints: List<(CalendarDate) -> Boolean>,
    val rangeAnchor: CalendarDate?,
    val minRangeSpan: Int?,
    val maxRangeSpan: Int?,
) {
    fun isDisabled(date: CalendarDate): Boolean {
        if (minDate != null && date < minDate) return true
        if (maxDate != null && date > maxDate) return true
        val anchor = rangeAnchor
        if (anchor != null) {
            val distance = abs(epochDayOf(date) - epochDayOf(anchor))
            if (maxRangeSpan != null && distance > maxRangeSpan - 1) return true
            if (minRangeSpan != null && distance > 0 && distance < minRangeSpan - 1) return true
        }
        for (constraint in dateConstraints) {
            if (!constraint(date)) return true
        }
        return false
    }
}

/** Test tags exposed for rendered range/preview band assertions. */
internal object CalendarTestTags {
    fun rangeBand(date: CalendarDate): String =
        "calendarRangeBand-${date.year}-${date.month}-${date.day}"

    fun rangePreviewBand(date: CalendarDate): String =
        "calendarRangePreviewBand-${date.year}-${date.month}-${date.day}"
}

@Composable
private fun CalendarHeader(
    visible: YearMonth,
    months: Int,
    canNavigatePrevious: Boolean,
    canNavigateNext: Boolean,
    colors: CalendarColors,
    onNavigate: (Int) -> Unit,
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
            onClick = { onNavigate(-1) },
            variant = ButtonVariant.Ghost,
            size = ButtonSize.Md,
            enabled = canNavigatePrevious,
        )
        Text(
            text = monthRangeLabel(visible.year, visible.month, months),
            modifier = Modifier.weight(1f),
            style = CalendarTokens.MonthLabelStyle.value,
            color = colors.textColor,
            textAlign = TextAlign.Center,
        )
        IconButton(
            label = "Next month",
            icon = C5Icons.ChevronRight,
            onClick = { onNavigate(1) },
            variant = ButtonVariant.Ghost,
            size = ButtonSize.Md,
            enabled = canNavigateNext,
        )
    }
}

private fun canNavigate(delta: Int, canPrevious: Boolean, canNext: Boolean): Boolean =
    if (delta < 0) canPrevious else if (delta > 0) canNext else false

private fun normalizeWeekStart(weekStartsOn: Int): Int = ((weekStartsOn % 7) + 7) % 7

private fun visibleMonth(focusDate: CalendarDate?, internalFocus: YearMonth): YearMonth =
    if (focusDate != null) YearMonth(focusDate.year, focusDate.month) else internalFocus

private fun canNavigatePrevious(minDate: CalendarDate?, visible: YearMonth): Boolean =
    minDate == null || minDate < CalendarDate(visible.year, visible.month, 1)

private fun canNavigateNext(maxDate: CalendarDate?, visible: YearMonth, months: Int): Boolean {
    if (maxDate == null) return true
    val last = addMonths(visible.year, visible.month, months - 1)
    val lastDay = CalendarDate(last.year, last.month, daysInMonth(last.year, last.month))
    return maxDate > lastDay
}

/**
 * Opening month: explicit focusDate wins; then the value's month (kept so the last pane does not
 * sit past max when possible); then today clamped into min/max.
 */
private fun initialFocusMonth(
    focusDate: CalendarDate?,
    valueDate: CalendarDate?,
    minDate: CalendarDate?,
    maxDate: CalendarDate?,
    months: Int,
    today: CalendarDate,
): YearMonth {
    if (focusDate != null) return YearMonth(focusDate.year, focusDate.month)
    if (valueDate != null) {
        return keepLastPaneWithinMax(
            YearMonth(valueDate.year, valueDate.month),
            minDate,
            maxDate,
            months,
        )
    }
    if (minDate != null && today < minDate) return YearMonth(minDate.year, minDate.month)
    if (maxDate != null && today > maxDate) {
        val shifted = addMonths(maxDate.year, maxDate.month, -(months - 1))
        if (minDate != null) {
            val minMonth = YearMonth(minDate.year, minDate.month)
            if (shifted < minMonth) return minMonth
        }
        return shifted
    }
    return keepLastPaneWithinMax(YearMonth(today.year, today.month), minDate, maxDate, months)
}

private fun keepLastPaneWithinMax(
    month: YearMonth,
    minDate: CalendarDate?,
    maxDate: CalendarDate?,
    months: Int,
): YearMonth {
    val lastOffset = months - 1
    if (maxDate == null || lastOffset == 0) return month
    val maxMonth = YearMonth(maxDate.year, maxDate.month)
    val latestFirstPane = addMonths(maxMonth.year, maxMonth.month, -lastOffset)
    if (month <= latestFirstPane || month > maxMonth) return month
    if (minDate == null) return latestFirstPane
    val minMonth = YearMonth(minDate.year, minDate.month)
    if (latestFirstPane >= minMonth) return latestFirstPane
    return if (month > minMonth) minMonth else month
}

private operator fun YearMonth.compareTo(other: YearMonth): Int {
    if (year != other.year) return year.compareTo(other.year)
    return month.compareTo(other.month)
}

@Composable
private fun MonthGrid(
    year: Int,
    month: Int,
    mode: CalendarMode,
    selected: CalendarDate?,
    rangeStart: CalendarDate?,
    rangeEnd: CalendarDate?,
    previewStart: CalendarDate?,
    previewEnd: CalendarDate?,
    today: CalendarDate,
    hasOutsideDays: Boolean,
    hasWeekNumbers: Boolean,
    hasVariableRowCount: Boolean,
    weekStartsOn: Int,
    constraints: CalendarConstraints,
    colors: CalendarColors,
    onSelect: (CalendarDate) -> Unit,
    onHover: ((CalendarDate, Boolean) -> Unit)?,
) {
    val firstDay = daysFromCivil(year, month, 1)
    val leading = floorMod(firstDay + 4L - weekStartsOn, 7L).toInt()
    val gridStart = firstDay - leading
    val rowCount = if (hasVariableRowCount) {
        ((leading + daysInMonth(year, month) + 6) / 7).coerceAtLeast(1)
    } else {
        6
    }

    fun isHighlighted(date: CalendarDate?, start: CalendarDate?, end: CalendarDate?): Boolean {
        if (date == null || start == null || end == null) return false
        if (date.year != year || date.month != month) return false
        if (constraints.isDisabled(date)) return false
        return date >= start && date <= end
    }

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
        for (row in 0 until rowCount) {
            val rowStart = gridStart + row * 7L
            val rowDates = kotlin.collections.List(7) { column -> fromEpochDay(rowStart + column) }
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
                    val date = rowDates[column]
                    val inMonth = date.month == month && date.year == year
                    if (!inMonth && !hasOutsideDays) {
                        Box(modifier = Modifier.size(CalendarTokens.CellSize))
                        continue
                    }
                    val prevDate = if (column > 0) rowDates[column - 1] else null
                    val nextDate = if (column < 6) rowDates[column + 1] else null
                    val isRange = mode == CalendarMode.Range
                    val inRange = isRange && inMonth && rangeStart != null && rangeEnd != null &&
                        date >= rangeStart && date <= rangeEnd
                    val isRangeStart = isRange && inMonth && rangeStart != null && date == rangeStart
                    val isRangeEnd = isRange && inMonth && rangeEnd != null && date == rangeEnd
                    val inPreview = isRange && inMonth && previewStart != null && previewEnd != null &&
                        date >= previewStart && date <= previewEnd
                    DayCell(
                        date = date,
                        inMonth = inMonth,
                        isSelected = mode == CalendarMode.Single && inMonth && selected == date,
                        isInRange = inRange,
                        isRangeStart = isRangeStart,
                        isRangeEnd = isRangeEnd,
                        isInPreview = inPreview,
                        isPreviewStart = isRange && inMonth && previewStart != null && date == previewStart,
                        isPreviewEnd = isRange && inMonth && previewEnd != null && date == previewEnd,
                        prevInRange = isHighlighted(prevDate, rangeStart, rangeEnd),
                        nextInRange = isHighlighted(nextDate, rangeStart, rangeEnd),
                        prevInPreview = isHighlighted(prevDate, previewStart, previewEnd),
                        nextInPreview = isHighlighted(nextDate, previewStart, previewEnd),
                        isFirstColumn = column == 0,
                        isLastColumn = column == 6,
                        isToday = inMonth && today == date,
                        enabled = inMonth && !constraints.isDisabled(date),
                        colors = colors,
                        onSelect = onSelect,
                        onHover = onHover,
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: CalendarDate,
    inMonth: Boolean,
    isSelected: Boolean,
    isInRange: Boolean,
    isRangeStart: Boolean,
    isRangeEnd: Boolean,
    isInPreview: Boolean,
    isPreviewStart: Boolean,
    isPreviewEnd: Boolean,
    prevInRange: Boolean,
    nextInRange: Boolean,
    prevInPreview: Boolean,
    nextInPreview: Boolean,
    isFirstColumn: Boolean,
    isLastColumn: Boolean,
    isToday: Boolean,
    enabled: Boolean,
    colors: CalendarColors,
    onSelect: (CalendarDate) -> Unit,
    onHover: ((CalendarDate, Boolean) -> Unit)?,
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
    val hoverInteraction = remember { MutableInteractionSource() }
    val hovered by hoverInteraction.collectIsHoveredAsState()

    LaunchedEffect(hovered, enabled, inMonth) {
        if (onHover != null) {
            if (hovered && enabled && inMonth) {
                onHover(date, true)
            } else if (!hovered) {
                onHover(date, false)
            }
        }
    }

    val selectedFill = isSelected || isRangeStart || isRangeEnd
    val showsTodayRing = isToday && !isSelected && !isInRange
    val showsTodayInRangeRing = isToday && !isSelected && isInRange
    val todayInRangeColor = if (colors.todayInRangeRingColor.isSpecified) {
        colors.todayInRangeRingColor
    } else {
        scheme.textPrimary
    }
    val previewColor = if (colors.rangePreviewBackgroundColor.isSpecified) {
        colors.rangePreviewBackgroundColor
    } else {
        scheme.overlayHover
    }
    val alpha = when {
        !inMonth -> CalendarTokens.DayOutsideAlpha
        !enabled -> CalendarTokens.DayDisabledAlpha
        else -> 1f
    }

    Box(
        modifier = Modifier.size(CalendarTokens.CellSize),
        contentAlignment = Alignment.Center,
    ) {
        if (isInRange) {
            val rangeRoundStart = isRangeStart || isFirstColumn || !prevInRange
            val rangeRoundEnd = isRangeEnd || isLastColumn || !nextInRange
            val rangeInsetStart = if (isRangeStart) CalendarTokens.RangeBandInset else 0.dp
            val rangeInsetEnd = if (isRangeEnd || (isRangeStart && rangeRoundEnd)) {
                CalendarTokens.RangeBandInset
            } else {
                0.dp
            }
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .height(CalendarTokens.DaySize)
                    .padding(start = rangeInsetStart, end = rangeInsetEnd)
                    .background(
                        color = colors.rangeBackgroundColor,
                        shape = bandShape(rangeRoundStart, rangeRoundEnd),
                    )
                    .testTag(CalendarTestTags.rangeBand(date)),
            )
        }
        if (isInPreview) {
            val previewRoundStart = isPreviewStart || isFirstColumn || !prevInPreview
            val previewRoundEnd = isPreviewEnd || isLastColumn || !nextInPreview
            val previewInsetStart = if (isPreviewStart) CalendarTokens.RangeBandInset else 0.dp
            val previewInsetEnd = if (isPreviewEnd) CalendarTokens.RangeBandInset else 0.dp
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .height(CalendarTokens.DaySize)
                    .padding(start = previewInsetStart, end = previewInsetEnd)
                    .background(
                        color = previewColor,
                        shape = bandShape(previewRoundStart, previewRoundEnd),
                    )
                    .testTag(CalendarTestTags.rangePreviewBand(date)),
            )
        }
        Box(
            modifier = Modifier
                .size(CalendarTokens.DaySize)
                .alpha(alpha)
                .clip(shape)
                .background(if (selectedFill) colors.selectedBackground else Color.Transparent)
                .then(
                    when {
                        showsTodayRing -> Modifier.border(
                            sizes.borderWidth,
                            colors.todayRingColor,
                            shape,
                        )
                        showsTodayInRangeRing -> Modifier.border(
                            sizes.borderWidth,
                            todayInRangeColor,
                            shape,
                        )
                        else -> Modifier
                    },
                )
                .semantics { this.selected = isSelected || isInRange }
                .hoverable(hoverInteraction)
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
                    selectedFill -> colors.selectedContentColor
                    !inMonth -> colors.outsideTextColor
                    else -> colors.textColor
                },
                maxLines = 1,
            )
        }
    }
}

private fun bandShape(roundStart: Boolean, roundEnd: Boolean): RoundedCornerShape {
    val radius = CalendarTokens.RangeBandCornerRadius
    val zero = 0.dp
    return RoundedCornerShape(
        topStart = if (roundStart) radius else zero,
        bottomStart = if (roundStart) radius else zero,
        topEnd = if (roundEnd) radius else zero,
        bottomEnd = if (roundEnd) radius else zero,
    )
}

private fun DateRange.orderedStart(): CalendarDate = if (start <= end) start else end

private fun DateRange.orderedEnd(): CalendarDate = if (start <= end) end else start

private fun epochDayOf(date: CalendarDate): Long =
    daysFromCivil(date.year, date.month, date.day)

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
