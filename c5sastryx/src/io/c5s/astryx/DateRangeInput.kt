package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.internal.rememberSyncedTextFieldState
import io.c5s.astryx.tokens.DateRangeInputTokens
import io.c5s.astryx.tokens.FieldTokens
import kotlin.math.abs

/** Defaults for [DateRangeInput]. */
public object DateRangeInputDefaults {
    /** Placeholder shown while the start field is empty. */
    public const val startPlaceholder: String = DateRangeInputTokens.StartPlaceholder

    /** Placeholder shown while the end field is empty. */
    public const val endPlaceholder: String = DateRangeInputTokens.EndPlaceholder

    /** Default popover calendar months (2, matching Astryx DateRangeInput). */
    public val numberOfMonths: Int = DateRangeInputTokens.DefaultNumberOfMonths

    /** Default display format for selected dates. */
    public val format: DateInputFormat = DateInputFormat.DateLong

    /** Trailing icon size (16dp). */
    public val iconSize: Dp = DateRangeInputTokens.IconSize

    /** Padding inside the calendar popover surface; the calendar pads itself. */
    public val popoverPadding: Dp = DateRangeInputTokens.PopoverPadding

    /** Resolved field colors in the current theme. */
    @Composable
    public fun colors(): FieldColors = FieldDefaults.colors()
}

/**
 * Date-range field with two start/end inputs and a trailing calendar button that opens a
 * dual-month [RangeCalendar] popover.
 *
 * Typing is accepted as `DD/MM/YYYY` with slashes inserted automatically; when both endpoints are
 * valid complete dates in range order and satisfy the bounds, constraints and span limits,
 * [onValueChange] receives the ordered [DateRange]. Picking a range in the popover calls it and
 * closes the popover. Unfocused values render through [format].
 *
 * Uses the shared field status treatment: [FieldControlWithStatus], [FieldStatusIcon],
 * [FieldColors.controlBorderColor] and [statusVariant], like [DateInput].
 *
 * @param label field label; required.
 * @param value selected [DateRange], or `null` when unset.
 * @param onValueChange called with the new range, or `null` when cleared.
 * @param modifier modifier applied to the field column.
 * @param startPlaceholder placeholder shown while the start field is empty.
 * @param endPlaceholder placeholder shown while the end field is empty.
 * @param description optional supporting text above the control.
 * @param status optional warning/error/success status line.
 * @param size control height: small (28dp), medium (32dp), large (36dp).
 * @param enabled whether the fields and calendar button accept input.
 * @param isRequired shows a `Required` hint beside the label.
 * @param isOptional shows an `Optional` hint beside the label.
 * @param isLabelHidden hides the visible label while keeping it as the accessible name.
 * @param hasClear shows a clear button while a range is set.
 * @param numberOfMonths calendar months shown in the popover: 1 or 2 (default 2).
 * @param weekStartsOn first day of the week (0 = Sunday .. 6 = Saturday).
 * @param min earliest selectable ISO date.
 * @param max latest selectable ISO date.
 * @param dateConstraints custom constraints; a day is disabled when any function returns false.
 * @param minRangeSpan minimum days a range must span, counting both endpoints.
 * @param maxRangeSpan maximum days a range may span, counting both endpoints.
 * @param format how selected dates render when not editing.
 * @param colors resolved field colors; defaults to [DateRangeInputDefaults.colors].
 * @param statusVariant placement of the status message relative to the control.
 */
@Composable
public fun DateRangeInput(
    label: String,
    value: DateRange?,
    onValueChange: (DateRange?) -> Unit,
    modifier: Modifier = Modifier,
    startPlaceholder: String = DateRangeInputDefaults.startPlaceholder,
    endPlaceholder: String = DateRangeInputDefaults.endPlaceholder,
    description: String? = null,
    status: FieldStatus? = null,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    isRequired: Boolean = false,
    isOptional: Boolean = false,
    isLabelHidden: Boolean = false,
    hasClear: Boolean = true,
    numberOfMonths: Int = DateRangeInputDefaults.numberOfMonths,
    weekStartsOn: Int = 0,
    min: String? = null,
    max: String? = null,
    dateConstraints: List<(CalendarDate) -> Boolean> = emptyList(),
    minRangeSpan: Int = 1,
    maxRangeSpan: Int? = null,
    format: DateInputFormat = DateRangeInputDefaults.format,
    colors: FieldColors = DateRangeInputDefaults.colors(),
    statusVariant: FieldStatusVariant = FieldStatusVariant.Attached,
) {
    val scheme = C5Theme.colorScheme
    val sizes = C5Theme.sizes
    val shape = FieldTokens.ContainerShape.value
    val focusManager = LocalFocusManager.current
    val startInteraction = remember { MutableInteractionSource() }
    val endInteraction = remember { MutableInteractionSource() }
    val startFocused by startInteraction.collectIsFocusedAsState()
    val endFocused by endInteraction.collectIsFocusedAsState()
    var expanded by remember { mutableStateOf(false) }

    val minDate = remember(min) { min?.let { CalendarDate.parse(it) } }
    val maxDate = remember(max) { max?.let { CalendarDate.parse(it) } }
    val isEmpty = value == null

    var startText by remember(format) { mutableStateOf(dateRangeDisplayText(value?.start, format)) }
    var endText by remember(format) { mutableStateOf(dateRangeDisplayText(value?.end, format)) }
    var startDraft by remember { mutableStateOf(value?.start) }
    var endDraft by remember { mutableStateOf(value?.end) }

    LaunchedEffect(value) {
        startDraft = value?.start
        endDraft = value?.end
        if (!startFocused) startText = dateRangeDisplayText(value?.start, format)
        if (!endFocused) endText = dateRangeDisplayText(value?.end, format)
    }
    LaunchedEffect(startFocused) {
        val draft = startDraft ?: value?.start
        startText = when {
            startFocused && draft != null -> dateRangeRawText(draft)
            !startFocused && draft != null -> dateRangeDisplayText(draft, format)
            else -> startText
        }
    }
    LaunchedEffect(endFocused) {
        val draft = endDraft ?: value?.end
        endText = when {
            endFocused && draft != null -> dateRangeRawText(draft)
            !endFocused && draft != null -> dateRangeDisplayText(draft, format)
            else -> endText
        }
    }

    fun emitIfComplete(
        newStartText: String,
        newEndText: String,
        newStart: CalendarDate?,
        newEnd: CalendarDate?,
    ) {
        if (newStartText.isEmpty() || newEndText.isEmpty()) {
            if (value != null) onValueChange(null)
            return
        }
        if (newStart == null || newEnd == null) return
        if (!dateRangeValid(newStart, newEnd, minDate, maxDate, dateConstraints, minRangeSpan, maxRangeSpan)) {
            return
        }
        val next = DateRange(newStart, newEnd)
        if (next != value) onValueChange(next)
    }

    val startSync = rememberSyncedTextFieldState(
        value = startText,
        onValueChange = { input ->
            startText = input
            startDraft = if (input.isEmpty()) null else dateRangeParseTyped(input)
            emitIfComplete(input, endText, startDraft, endDraft)
        },
        inputTransformation = RangeDateInputTransformation,
    )
    val endSync = rememberSyncedTextFieldState(
        value = endText,
        onValueChange = { input ->
            endText = input
            endDraft = if (input.isEmpty()) null else dateRangeParseTyped(input)
            emitIfComplete(startText, input, startDraft, endDraft)
        },
        inputTransformation = RangeDateInputTransformation,
    )

    val focused = startFocused || endFocused || expanded
    val borderColor = colors.controlBorderColor(enabled, status, focused)
    val textColor = if (enabled) colors.textColor else colors.disabledTextColor
    val textStyle = FieldTokens.InputStyle.value.copy(color = textColor)
    val horizontalPadding = if (size == ButtonSize.Sm) {
        FieldTokens.PaddingHorizontalSm
    } else {
        FieldTokens.PaddingHorizontal
    }
    val iconColor = if (enabled) colors.groupTextColor else colors.disabledTextColor
    val iconShape = FieldTokens.ContainerShape.value
    val iconIndication = remember(
        scheme.overlayHover,
        scheme.overlayPressed,
        scheme.accent,
        sizes.focusWidth,
        sizes.focusOffset,
        iconShape,
    ) {
        C5OverlayIndication(
            hoverColor = scheme.overlayHover,
            pressedColor = scheme.overlayPressed,
            focusColor = scheme.accent,
            focusWidth = sizes.focusWidth,
            focusOffset = sizes.focusOffset,
            shape = iconShape,
        )
    }

    Column(
        modifier = modifier.widthIn(
            min = DateRangeInputTokens.MinWidth,
            max = DateRangeInputTokens.MaxWidth,
        ),
        verticalArrangement = Arrangement.spacedBy(DateRangeInputTokens.FieldGap),
    ) {
        if (!isLabelHidden) {
            FieldLabel(
                text = label,
                isRequired = isRequired,
                isOptional = isOptional,
                isDisabled = !enabled,
                colors = colors,
            )
        }
        if (description != null) {
            Text(
                text = description,
                style = FieldTokens.SupportingStyle.value,
                color = colors.descriptionColor,
            )
        }
        FieldControlWithStatus(
            status = status,
            variant = statusVariant,
            colors = colors,
            isDisabled = !enabled,
        ) {
            Popover(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth(),
                trigger = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(size.controlHeight())
                            .background(
                                if (enabled) colors.containerColor else colors.disabledContainerColor,
                                shape,
                            )
                            .border(FieldTokens.BorderWidth, borderColor, shape)
                            .padding(horizontal = horizontalPadding),
                        horizontalArrangement = Arrangement.spacedBy(DateRangeInputTokens.TriggerGap),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RangeDateField(
                            modifier = Modifier.weight(1f),
                            state = startSync.state,
                            inputTransformation = startSync.inputTransformation,
                            placeholder = startPlaceholder,
                            contentDescription = DateRangeInputTokens.StartFieldLabel,
                            focused = startFocused,
                            enabled = enabled,
                            interactionSource = startInteraction,
                            textStyle = textStyle,
                            placeholderColor = colors.placeholderColor,
                            cursorColor = scheme.accent,
                            fieldHeight = size.controlHeight(),
                        )
                        Text(
                            text = DateRangeInputTokens.Separator,
                            style = FieldTokens.InputStyle.value,
                            color = if (enabled) colors.placeholderColor else colors.disabledTextColor,
                            maxLines = 1,
                        )
                        RangeDateField(
                            modifier = Modifier.weight(1f),
                            state = endSync.state,
                            inputTransformation = endSync.inputTransformation,
                            placeholder = endPlaceholder,
                            contentDescription = DateRangeInputTokens.EndFieldLabel,
                            focused = endFocused,
                            enabled = enabled,
                            interactionSource = endInteraction,
                            textStyle = textStyle,
                            placeholderColor = colors.placeholderColor,
                            cursorColor = scheme.accent,
                            fieldHeight = size.controlHeight(),
                        )
                        if (hasClear && !isEmpty && enabled) {
                            RangeInputIconButton(
                                icon = C5Icons.Close,
                                label = DateRangeInputTokens.ClearLabel,
                                tint = iconColor,
                                indication = iconIndication,
                                onClick = {
                                    startText = ""
                                    endText = ""
                                    startDraft = null
                                    endDraft = null
                                    onValueChange(null)
                                    expanded = false
                                    focusManager.clearFocus()
                                },
                            )
                        }
                        FieldStatusIcon(status, statusVariant, colors, enabled)
                        RangeInputIconButton(
                            icon = C5Icons.Calendar,
                            label = DateRangeInputTokens.OpenCalendarLabel,
                            tint = iconColor,
                            enabled = enabled,
                            indication = iconIndication,
                            onClick = {
                                focusManager.clearFocus()
                                expanded = !expanded
                            },
                        )
                    }
                },
                placement = PopupPlacement.Below,
                alignment = PopupAlignment.Start,
                padding = DateRangeInputDefaults.popoverPadding,
                label = label,
            ) {
                RangeCalendar(
                    value = value,
                    onChange = { picked ->
                        onValueChange(picked)
                        startDraft = picked.start
                        endDraft = picked.end
                        startText = dateRangeDisplayText(picked.start, format)
                        endText = dateRangeDisplayText(picked.end, format)
                        expanded = false
                        focusManager.clearFocus()
                    },
                    numberOfMonths = numberOfMonths,
                    weekStartsOn = weekStartsOn,
                    minDate = minDate,
                    maxDate = maxDate,
                    dateConstraints = dateConstraints,
                    minRangeSpan = minRangeSpan,
                    maxRangeSpan = maxRangeSpan,
                )
            }
        }
    }
}

@Composable
private fun RangeDateField(
    modifier: Modifier,
    state: androidx.compose.foundation.text.input.TextFieldState,
    inputTransformation: InputTransformation,
    placeholder: String,
    contentDescription: String,
    focused: Boolean,
    enabled: Boolean,
    interactionSource: MutableInteractionSource,
    textStyle: androidx.compose.ui.text.TextStyle,
    placeholderColor: Color,
    cursorColor: Color,
    fieldHeight: Dp,
) {
    BasicTextField(
        state = state,
        modifier = modifier
            .height(fieldHeight)
            .semantics { this.contentDescription = contentDescription },
        enabled = enabled,
        inputTransformation = inputTransformation,
        textStyle = textStyle,
        lineLimits = TextFieldLineLimits.SingleLine,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(cursorColor),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        decorator = TextFieldDecorator { innerTextField ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (state.text.isEmpty() && !focused) {
                    Text(
                        text = placeholder,
                        style = FieldTokens.InputStyle.value,
                        color = placeholderColor,
                        maxLines = 1,
                    )
                }
                innerTextField()
            }
        },
    )
}

@Composable
private fun RangeInputIconButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    indication: androidx.compose.foundation.IndicationNodeFactory,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(DateRangeInputTokens.IconButtonSize)
            .clip(FieldTokens.ContainerShape.value)
            .clickable(
                interactionSource = interactionSource,
                indication = indication,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            size = DateRangeInputDefaults.iconSize,
            tint = tint,
        )
    }
}

private val rangeMonthNames = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)

private val rangeWeekdayNames = listOf(
    "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday",
)

private fun dateRangeDisplayText(date: CalendarDate?, format: DateInputFormat): String {
    if (date == null) return ""
    val month = date.month.toString().padStart(2, '0')
    val day = date.day.toString().padStart(2, '0')
    val year = date.year.toString().padStart(4, '0')
    val monthName = rangeMonthNames.getOrElse(date.month - 1) { date.month.toString() }
    return when (format) {
        DateInputFormat.Date -> "$day/$month/$year"
        DateInputFormat.DateLong -> "$monthName ${date.day}, ${date.year}"
        DateInputFormat.DateWeekday -> {
            val weekday = rangeWeekdayNames[dateRangeWeekdayIndex(date)]
            "$weekday, $monthName ${date.day}, ${date.year}"
        }
    }
}

private fun dateRangeRawText(date: CalendarDate?): String {
    if (date == null) return ""
    val month = date.month.toString().padStart(2, '0')
    val day = date.day.toString().padStart(2, '0')
    val year = date.year.toString().padStart(4, '0')
    return "$day/$month/$year"
}

private fun dateRangeFormatDigits(digits: String): String = buildString {
    for ((index, ch) in digits.withIndex()) {
        if (index == 2 || index == 4) append('/')
        append(ch)
    }
}

private val RangeDateInputTransformation = InputTransformation {
    val digits = asCharSequence().filter { it.isDigit() }.take(8).toString()
    val formatted = dateRangeFormatDigits(digits)
    if (asCharSequence().toString() != formatted) {
        replace(0, length, formatted)
    }
    selection = TextRange(formatted.length)
}

private fun dateRangeParseTyped(text: String): CalendarDate? {
    val parts = text.split('/')
    if (parts.size != 3) return null
    if (parts[0].length != 2 || parts[1].length != 2 || parts[2].length != 4) return null
    val day = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull() ?: return null
    val year = parts[2].toIntOrNull() ?: return null
    return CalendarDate.parse(
        "${year.toString().padStart(4, '0')}-${month.toString().padStart(2, '0')}-" +
            day.toString().padStart(2, '0'),
    )
}

private fun dateRangeValid(
    start: CalendarDate,
    end: CalendarDate,
    min: CalendarDate?,
    max: CalendarDate?,
    dateConstraints: List<(CalendarDate) -> Boolean>,
    minRangeSpan: Int,
    maxRangeSpan: Int?,
): Boolean {
    if (start > end) return false
    if (min != null && start < min) return false
    if (max != null && end > max) return false
    if (min != null && end < min) return false
    if (max != null && start > max) return false
    for (constraint in dateConstraints) {
        if (!constraint(start) || !constraint(end)) return false
    }
    val span = abs(dateRangeDaysFromCivil(end) - dateRangeDaysFromCivil(start)) + 1
    if (span < minRangeSpan) return false
    if (maxRangeSpan != null && span > maxRangeSpan) return false
    return true
}

private fun dateRangeDaysFromCivil(date: CalendarDate): Int {
    val year = if (date.month <= 2) date.year - 1 else date.year
    val era = (if (year >= 0) year else year - 399) / 400
    val yoe = year - era * 400
    val doy = (153 * (date.month + if (date.month > 2) -3 else 9) + 2) / 5 + date.day - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146097 + doe - 719468
}

/** 0 = Sunday .. 6 = Saturday. 1970-01-01 was a Thursday. */
private fun dateRangeWeekdayIndex(date: CalendarDate): Int {
    val days = dateRangeDaysFromCivil(date)
    return ((days + 4) % 7 + 7) % 7
}
