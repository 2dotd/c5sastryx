package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.internal.rememberSyncedTextFieldState
import io.c5s.astryx.tokens.DateTimeInputTokens
import io.c5s.astryx.tokens.FieldTokens
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/** Defaults for [DateTimeInput]. */
public object DateTimeInputDefaults {
    /** Default placeholder shown in the date segment while empty. */
    public const val placeholder: String = DateTimeInputTokens.Placeholder

    /** Default placeholder shown in the time segment while empty. */
    public const val timePlaceholder: String = DateTimeInputTokens.TimePlaceholder

    /** Default minute step for arrow-key adjustment of the time segment. */
    public const val increment: Int = DateTimeInputTokens.DefaultIncrement

    /** Default hour convention for the time segment (24-hour). */
    public val hourFormat: TimeInputHourFormat = TimeInputHourFormat.Hour24

    /** Leading icon size in each segment (16dp). */
    public val iconSize: Dp = DateTimeInputTokens.IconSize

    /** Padding inside the calendar popover surface; the calendar pads itself. */
    public val popoverPadding: Dp = DateTimeInputTokens.PopoverPadding

    /** Resolved field colors in the current theme. */
    @Composable
    public fun colors(): FieldColors = FieldDefaults.colors()
}

/**
 * Combined date and time field: a typed date segment with a calendar popover beside a typed time
 * segment with arrow-key stepping, under one label and status.
 *
 * [value] is an ISO 8601 datetime: `YYYY-MM-DDTHH:MM`, or `YYYY-MM-DDTHH:MM:SS` when [hasSeconds]
 * is true; empty when unset. Typing in the date segment accepts `DD/MM/YYYY` with slashes inserted
 * automatically; when not editing the date renders as `December 15, 2026`. Picking a day in the
 * calendar combines it with the current time (clamping to a bound on the same day). Typing in the
 * time segment accepts digits with colons inserted automatically and renders per [hourFormat];
 * Up/Down arrows step by [increment] minutes. Clearing the date segment or the clear button clears
 * the whole value, while emptying the time segment keeps the datetime.
 *
 * The two segments sit side by side when at least 400dp is available and stack into full-width
 * rows below that width, mirroring Astryx.
 *
 * @param label field label; required.
 * @param value ISO datetime, or empty string when unset.
 * @param onValueChange called with the new ISO datetime, or empty string when cleared.
 * @param modifier modifier applied to the field column.
 * @param placeholder placeholder shown in the date segment while empty.
 * @param timePlaceholder placeholder shown in the time segment while empty.
 * @param description optional supporting text above the control.
 * @param status optional warning/error/success status line.
 * @param size control height: small (28dp), medium (32dp), large (36dp).
 * @param enabled whether both segments and the calendar accept input.
 * @param isRequired shows a `Required` hint beside the label.
 * @param isOptional shows an `Optional` hint beside the label.
 * @param isLabelHidden hides the visible label while keeping it as the accessible name.
 * @param hasClear shows a clear button while a datetime value is set.
 * @param hasSeconds includes seconds in the value, display and typed entry.
 * @param isLoading disables interaction and shows a spinner in the date segment.
 * @param min earliest selectable ISO datetime; constrains both date and time.
 * @param max latest selectable ISO datetime; constrains both date and time.
 * @param hourFormat display hour convention for the time segment.
 * @param increment minute step for Up/Down arrow keys in the time segment.
 * @param numberOfMonths calendar months shown at once: 1 or 2.
 * @param weekStartsOn first day of the week (0 = Sunday .. 6 = Saturday).
 * @param timeLabel accessible label for the time segment; defaults to `"{label} time"`.
 * @param colors resolved field colors; defaults to [DateTimeInputDefaults.colors].
 * @param statusVariant how a status message attaches to the segment row.
 */
@Composable
public fun DateTimeInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = DateTimeInputDefaults.placeholder,
    timePlaceholder: String = DateTimeInputDefaults.timePlaceholder,
    description: String? = null,
    status: FieldStatus? = null,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    isRequired: Boolean = false,
    isOptional: Boolean = false,
    isLabelHidden: Boolean = false,
    hasClear: Boolean = false,
    hasSeconds: Boolean = false,
    isLoading: Boolean = false,
    min: String? = null,
    max: String? = null,
    hourFormat: TimeInputHourFormat = DateTimeInputDefaults.hourFormat,
    increment: Int = DateTimeInputDefaults.increment,
    numberOfMonths: Int = 1,
    weekStartsOn: Int = 0,
    timeLabel: String? = null,
    colors: FieldColors = DateTimeInputDefaults.colors(),
    statusVariant: FieldStatusVariant = FieldStatusVariant.Attached,
) {
    val effectiveEnabled = enabled && !isLoading
    val effectiveIncrement = if (increment > 0) increment else DateTimeInputDefaults.increment
    val scheme = C5Theme.colorScheme
    val sizes = C5Theme.sizes
    val shape = FieldTokens.ContainerShape.value
    val focusManager = LocalFocusManager.current
    val dateInteraction = remember { MutableInteractionSource() }
    val timeInteraction = remember { MutableInteractionSource() }
    val dateFocused by dateInteraction.collectIsFocusedAsState()
    val timeFocused by timeInteraction.collectIsFocusedAsState()
    var expanded by remember { mutableStateOf(false) }

    val valueParts = remember(value) { parseDateTimeValue(value) }
    val selectedDate = valueParts.date
    val selectedTime = valueParts.time
    val minParts = remember(min) { min?.let(::parseDateTimeValue) }
    val maxParts = remember(max) { max?.let(::parseDateTimeValue) }
    val minDate = minParts?.date
    val maxDate = maxParts?.date
    val timeMin = if (selectedDate != null && minParts != null && minParts.date == selectedDate) {
        minParts.time
    } else {
        null
    }
    val timeMax = if (selectedDate != null && maxParts != null && maxParts.date == selectedDate) {
        maxParts.time
    } else {
        null
    }
    val hasStoredValue = selectedDate != null || selectedTime != null

    var dateText by remember { mutableStateOf(displayDateText(value)) }
    var timeText by remember(hourFormat, hasSeconds) {
        mutableStateOf(displayTimeText(value, hourFormat, hasSeconds))
    }
    var pendingTime by remember { mutableStateOf<DateTimeInputTime?>(null) }

    LaunchedEffect(effectiveEnabled) {
        if (!effectiveEnabled) expanded = false
    }
    LaunchedEffect(value) {
        if (value.isNotEmpty()) pendingTime = null
    }
    LaunchedEffect(dateFocused) {
        dateText = if (dateFocused) rawDateText(value) else displayDateText(value)
    }
    LaunchedEffect(value, dateFocused) {
        if (!dateFocused) dateText = displayDateText(value)
    }
    LaunchedEffect(timeFocused, hourFormat, hasSeconds) {
        timeText = if (timeFocused) {
            rawTimeFor(value, pendingTime, hasSeconds)
        } else {
            displayTimeFor(value, pendingTime, hourFormat, hasSeconds)
        }
    }
    LaunchedEffect(value, timeFocused, hourFormat, hasSeconds) {
        if (!timeFocused) timeText = displayTimeFor(value, pendingTime, hourFormat, hasSeconds)
    }

    val commitDate: (CalendarDate) -> Unit = { picked ->
        val baseTime = normalizeTime(selectedTime ?: pendingTime ?: defaultDateTimeTime(hasSeconds), hasSeconds)
        var effectiveTime = baseTime
        val minTimeOnDate = minParts?.time
        val maxTimeOnDate = maxParts?.time
        if (minDate != null && picked == minDate && minTimeOnDate != null) {
            val minTime = normalizeTime(minTimeOnDate, hasSeconds)
            if (timeSeconds(effectiveTime) < timeSeconds(minTime)) effectiveTime = minTime
        }
        if (maxDate != null && picked == maxDate && maxTimeOnDate != null) {
            val maxTime = normalizeTime(maxTimeOnDate, hasSeconds)
            if (timeSeconds(effectiveTime) > timeSeconds(maxTime)) effectiveTime = maxTime
        }
        val combined = isoDateTime(picked, effectiveTime, hasSeconds)
        if (combined != value) onValueChange(combined)
        pendingTime = null
    }

    val syncDate = rememberSyncedTextFieldState(
        value = dateText,
        onValueChange = { input ->
            dateText = input
            if (input.isEmpty()) {
                pendingTime = null
                if (value.isNotEmpty()) onValueChange("")
            } else {
                val parsed = parseTypedDate(input)
                if (parsed != null && withinDateBounds(parsed, minDate, maxDate)) {
                    commitDate(parsed)
                }
            }
        },
        inputTransformation = DateTimeInputDateTransformation,
    )
    val dateState = syncDate.state

    val syncTime = rememberSyncedTextFieldState(
        value = timeText,
        onValueChange = { input ->
            timeText = input
            if (input.isEmpty()) {
                pendingTime = null
            } else {
                val parsed = parseDateTimeTime(input)
                if (parsed != null && input.length == expectedTimeLength(hasSeconds)) {
                    val normalized = normalizeTime(parsed, hasSeconds)
                    if (selectedDate == null) {
                        pendingTime = normalized
                    } else if (withinTimeBounds(normalized, timeMin, timeMax)) {
                        pendingTime = normalized
                        val combined = isoDateTime(selectedDate, normalized, hasSeconds)
                        if (combined != value) onValueChange(combined)
                    } else {
                        pendingTime = null
                    }
                } else {
                    pendingTime = null
                }
            }
        },
        inputTransformation = if (hasSeconds) {
            DateTimeInputTimeSecondsTransformation
        } else {
            DateTimeInputTimeTransformation
        },
    )
    val timeState = syncTime.state

    val stepTime: (Int) -> Unit = { deltaMinutes ->
        val date = selectedDate
        if (effectiveEnabled && date != null) {
            val base = normalizeTime(
                parseDateTimeTime(timeText) ?: selectedTime ?: pendingTime ?: defaultDateTimeTime(hasSeconds),
                hasSeconds,
            )
            val next = normalizeTime(fromSeconds(timeSeconds(base) + deltaMinutes * 60), hasSeconds)
            if (withinTimeBounds(next, timeMin, timeMax)) {
                pendingTime = next
                val combined = isoDateTime(date, next, hasSeconds)
                if (combined != value) onValueChange(combined)
                timeText = isoTime(next, hasSeconds)
            }
        }
    }

    val clear: () -> Unit = {
        dateText = ""
        timeText = ""
        pendingTime = null
        expanded = false
        onValueChange("")
    }

    val dateBorderColor = colors.controlBorderColor(
        enabled = effectiveEnabled,
        status = status,
        focused = dateFocused || expanded,
    )
    val timeBorderColor = colors.controlBorderColor(
        enabled = effectiveEnabled,
        status = status,
        focused = timeFocused,
    )
    val textColor = if (effectiveEnabled) colors.textColor else colors.disabledTextColor
    val textStyle = FieldTokens.InputStyle.value.copy(color = textColor)
    val horizontalPadding = if (size == ButtonSize.Sm) {
        FieldTokens.PaddingHorizontalSm
    } else {
        FieldTokens.PaddingHorizontal
    }
    val iconColor = if (effectiveEnabled) {
        DateTimeInputTokens.IconColor.value
    } else {
        DateTimeInputTokens.DisabledIconColor.value
    }
    val iconShape = FieldTokens.ContainerShape.value
    val iconIndication = remember(scheme.overlayHover, scheme.overlayPressed, scheme.accent, sizes, iconShape) {
        C5OverlayIndication(
            hoverColor = scheme.overlayHover,
            pressedColor = scheme.overlayPressed,
            focusColor = scheme.accent,
            focusWidth = sizes.focusWidth,
            focusOffset = sizes.focusOffset,
            shape = iconShape,
        )
    }
    val resolvedTimeLabel = timeLabel ?: "$label time"

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FieldTokens.FieldGap),
    ) {
        if (!isLabelHidden) {
            FieldLabel(
                text = label,
                isRequired = isRequired,
                isOptional = isOptional,
                isDisabled = !effectiveEnabled,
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
            isDisabled = !effectiveEnabled,
        ) {
            DateTimeInputSegmentLayout(
                dateContent = {
                    Popover(
                        expanded = expanded && effectiveEnabled,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.fillMaxWidth(),
                        trigger = {
                            BasicTextField(
                                state = dateState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(size.controlHeight())
                                    .background(
                                        if (effectiveEnabled) {
                                            colors.containerColor
                                        } else {
                                            colors.disabledContainerColor
                                        },
                                        shape,
                                    )
                                    .border(FieldTokens.BorderWidth, dateBorderColor, shape)
                                    .semantics { contentDescription = label },
                                enabled = effectiveEnabled,
                                inputTransformation = syncDate.inputTransformation,
                                textStyle = textStyle,
                                lineLimits = TextFieldLineLimits.SingleLine,
                                interactionSource = dateInteraction,
                                cursorBrush = SolidColor(scheme.accent),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                decorator = TextFieldDecorator { innerTextField ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = horizontalPadding),
                                        horizontalArrangement = Arrangement.spacedBy(FieldTokens.Gap),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        DateTimeInputIconButton(
                                            icon = C5Icons.Calendar,
                                            label = "Open calendar",
                                            tint = iconColor,
                                            indication = iconIndication,
                                            enabled = effectiveEnabled,
                                            onClick = {
                                                focusManager.clearFocus()
                                                expanded = !expanded
                                            },
                                        )
                                        Box(
                                            modifier = Modifier.weight(1f),
                                            contentAlignment = Alignment.CenterStart,
                                        ) {
                                            if (dateState.text.isEmpty()) {
                                                Text(
                                                    text = placeholder,
                                                    style = FieldTokens.InputStyle.value,
                                                    color = colors.placeholderColor,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            innerTextField()
                                        }
                                        if (hasClear && hasStoredValue && effectiveEnabled) {
                                            DateTimeInputIconButton(
                                                icon = C5Icons.Close,
                                                label = "Clear date",
                                                tint = iconColor,
                                                indication = iconIndication,
                                                onClick = clear,
                                            )
                                        }
                                        if (isLoading) {
                                            Spinner(size = SpinnerSize.Sm, label = "Loading")
                                        }
                                        FieldStatusIcon(status, statusVariant, colors, effectiveEnabled)
                                    }
                                },
                            )
                        },
                        placement = PopupPlacement.Below,
                        alignment = PopupAlignment.Start,
                        padding = DateTimeInputDefaults.popoverPadding,
                        label = label,
                    ) {
                        Calendar(
                            value = selectedDate,
                            onChange = { picked ->
                                commitDate(picked)
                                expanded = false
                                focusManager.clearFocus()
                            },
                            numberOfMonths = numberOfMonths,
                            weekStartsOn = weekStartsOn,
                            minDate = minDate,
                            maxDate = maxDate,
                        )
                    }
                },
                timeContent = {
                    BasicTextField(
                        state = timeState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(size.controlHeight())
                            .background(
                                if (effectiveEnabled) {
                                    colors.containerColor
                                } else {
                                    colors.disabledContainerColor
                                },
                                shape,
                            )
                            .border(FieldTokens.BorderWidth, timeBorderColor, shape)
                            .onPreviewKeyEvent { event ->
                                if (!effectiveEnabled || event.type != KeyEventType.KeyDown) {
                                    return@onPreviewKeyEvent false
                                }
                                when (event.key) {
                                    Key.DirectionUp -> {
                                        stepTime(effectiveIncrement)
                                        true
                                    }

                                    Key.DirectionDown -> {
                                        stepTime(-effectiveIncrement)
                                        true
                                    }

                                    else -> false
                                }
                            }
                            .semantics { contentDescription = resolvedTimeLabel },
                        enabled = effectiveEnabled,
                        inputTransformation = syncTime.inputTransformation,
                        textStyle = textStyle,
                        lineLimits = TextFieldLineLimits.SingleLine,
                        interactionSource = timeInteraction,
                        cursorBrush = SolidColor(scheme.accent),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        decorator = TextFieldDecorator { innerTextField ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = horizontalPadding),
                                horizontalArrangement = Arrangement.spacedBy(FieldTokens.Gap),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = C5Icons.Clock,
                                    contentDescription = null,
                                    size = DateTimeInputDefaults.iconSize,
                                    tint = iconColor,
                                )
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    if (timeState.text.isEmpty()) {
                                        Text(
                                            text = if (timeFocused) {
                                                timeInputHint(hourFormat)
                                            } else {
                                                timePlaceholder
                                            },
                                            style = FieldTokens.InputStyle.value,
                                            color = colors.placeholderColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        },
                    )
                },
            )
        }
    }
}

@Composable
private fun DateTimeInputSegmentLayout(
    dateContent: @Composable () -> Unit,
    timeContent: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth >= DateTimeInputTokens.SegmentMinInlineWidth) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DateTimeInputTokens.SegmentGap),
                verticalAlignment = Alignment.Top,
            ) {
                Box(modifier = Modifier.weight(1f)) { dateContent() }
                Box(modifier = Modifier.weight(1f)) { timeContent() }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DateTimeInputTokens.SegmentGap),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) { dateContent() }
                Box(modifier = Modifier.fillMaxWidth()) { timeContent() }
            }
        }
    }
}

@Composable
private fun DateTimeInputIconButton(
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
            .size(DateTimeInputTokens.IconButtonSize)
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
            size = DateTimeInputDefaults.iconSize,
            tint = tint,
        )
    }
}

private data class DateTimeInputTime(val hour: Int, val minute: Int, val second: Int)

private data class DateTimeInputParts(
    val date: CalendarDate?,
    val time: DateTimeInputTime?,
)

private fun parseDateTimeValue(value: String): DateTimeInputParts {
    if (value.isBlank()) return DateTimeInputParts(null, null)
    val separator = value.indexOf('T')
    val datePart = if (separator == -1) value else value.substring(0, separator)
    val date = CalendarDate.parse(datePart) ?: return DateTimeInputParts(null, null)
    val time = if (separator == -1) {
        null
    } else {
        parseDateTimeTime(value.substring(separator + 1))
    }
    return DateTimeInputParts(date, time)
}

private fun parseDateTimeTime(value: String): DateTimeInputTime? {
    val parts = value.split(':')
    if (parts.size != 2 && parts.size != 3) return null
    if (parts[0].length != 2 || parts[1].length != 2) return null
    if (parts.size == 3 && parts[2].length != 2) return null
    val hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null
    val second = if (parts.size == 3) parts[2].toIntOrNull() ?: return null else 0
    if (hour !in 0..23 || minute !in 0..59 || second !in 0..59) return null
    return DateTimeInputTime(hour, minute, second)
}

private fun normalizeTime(time: DateTimeInputTime, hasSeconds: Boolean): DateTimeInputTime =
    if (hasSeconds) time else time.copy(second = 0)

private fun timeSeconds(time: DateTimeInputTime): Int =
    time.hour * 3600 + time.minute * 60 + time.second

private fun fromSeconds(seconds: Int): DateTimeInputTime {
    val wrapped = ((seconds % 86400) + 86400) % 86400
    return DateTimeInputTime(wrapped / 3600, (wrapped % 3600) / 60, wrapped % 60)
}

@OptIn(ExperimentalTime::class)
private fun defaultDateTimeTime(hasSeconds: Boolean): DateTimeInputTime {
    val epochMillis = Clock.System.now().toEpochMilliseconds()
    val secondsOfDay = (((epochMillis / 1000) % 86400) + 86400) % 86400
    val time = DateTimeInputTime(
        (secondsOfDay / 3600).toInt(),
        ((secondsOfDay % 3600) / 60).toInt(),
        (secondsOfDay % 60).toInt(),
    )
    return normalizeTime(time, hasSeconds)
}

private fun expectedTimeLength(hasSeconds: Boolean): Int = if (hasSeconds) 8 else 5

private fun isoDate(date: CalendarDate): String {
    val month = date.month.toString().padStart(2, '0')
    val day = date.day.toString().padStart(2, '0')
    val year = date.year.toString().padStart(4, '0')
    return "$year-$month-$day"
}

private fun isoTime(time: DateTimeInputTime, hasSeconds: Boolean): String {
    val hour = time.hour.toString().padStart(2, '0')
    val minute = time.minute.toString().padStart(2, '0')
    return if (hasSeconds) {
        val second = time.second.toString().padStart(2, '0')
        "$hour:$minute:$second"
    } else {
        "$hour:$minute"
    }
}

private fun isoDateTime(date: CalendarDate, time: DateTimeInputTime, hasSeconds: Boolean): String =
    "${isoDate(date)}T${isoTime(normalizeTime(time, hasSeconds), hasSeconds)}"

private val dateTimeInputMonthNames = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)

private fun displayDateText(value: String): String {
    val date = parseDateTimeValue(value).date ?: return ""
    val monthName = dateTimeInputMonthNames.getOrElse(date.month - 1) { date.month.toString() }
    return "$monthName ${date.day}, ${date.year}"
}

private fun rawDateText(value: String): String {
    val date = parseDateTimeValue(value).date ?: return ""
    val month = date.month.toString().padStart(2, '0')
    val day = date.day.toString().padStart(2, '0')
    val year = date.year.toString().padStart(4, '0')
    return "$day/$month/$year"
}

private fun displayTimeText(
    value: String,
    hourFormat: TimeInputHourFormat,
    hasSeconds: Boolean,
): String {
    val parsed = parseDateTimeValue(value).time ?: return ""
    val time = normalizeTime(parsed, hasSeconds)
    return when (hourFormat) {
        TimeInputHourFormat.Hour24 -> isoTime(time, hasSeconds)
        TimeInputHourFormat.Hour12 -> {
            val hour12 = if (time.hour % 12 == 0) 12 else time.hour % 12
            val hour = hour12.toString().padStart(2, '0')
            val minute = time.minute.toString().padStart(2, '0')
            val period = if (time.hour < 12) "AM" else "PM"
            if (hasSeconds) {
                val second = time.second.toString().padStart(2, '0')
                "$hour:$minute:$second $period"
            } else {
                "$hour:$minute $period"
            }
        }
    }
}

private fun displayTimeFor(
    value: String,
    pending: DateTimeInputTime?,
    hourFormat: TimeInputHourFormat,
    hasSeconds: Boolean,
): String {
    val time = parseDateTimeValue(value).time ?: pending ?: return ""
    val normalized = normalizeTime(time, hasSeconds)
    return when (hourFormat) {
        TimeInputHourFormat.Hour24 -> isoTime(normalized, hasSeconds)
        TimeInputHourFormat.Hour12 -> {
            val hour12 = if (normalized.hour % 12 == 0) 12 else normalized.hour % 12
            val hour = hour12.toString().padStart(2, '0')
            val minute = normalized.minute.toString().padStart(2, '0')
            val period = if (normalized.hour < 12) "AM" else "PM"
            if (hasSeconds) {
                val second = normalized.second.toString().padStart(2, '0')
                "$hour:$minute:$second $period"
            } else {
                "$hour:$minute $period"
            }
        }
    }
}

private fun rawTimeFor(
    value: String,
    pending: DateTimeInputTime?,
    hasSeconds: Boolean,
): String {
    val time = parseDateTimeValue(value).time ?: pending ?: return ""
    return isoTime(normalizeTime(time, hasSeconds), hasSeconds)
}

private fun timeInputHint(hourFormat: TimeInputHourFormat): String = when (hourFormat) {
    TimeInputHourFormat.Hour24 -> "e.g., 14:30"
    TimeInputHourFormat.Hour12 -> "e.g., 2:30 PM"
}

private fun withinDateBounds(
    date: CalendarDate,
    min: CalendarDate?,
    max: CalendarDate?,
): Boolean {
    if (min != null && date < min) return false
    if (max != null && date > max) return false
    return true
}

private fun withinTimeBounds(
    time: DateTimeInputTime,
    min: DateTimeInputTime?,
    max: DateTimeInputTime?,
): Boolean {
    val seconds = timeSeconds(time)
    if (min != null && seconds < timeSeconds(min)) return false
    if (max != null && seconds > timeSeconds(max)) return false
    return true
}

private fun formatDateDigits(digits: String): String = buildString {
    for ((index, ch) in digits.withIndex()) {
        if (index == 2 || index == 4) append('/')
        append(ch)
    }
}

private fun formatTimeDigits(digits: String, hasSeconds: Boolean): String = buildString {
    val limit = if (hasSeconds) 6 else 4
    for ((index, ch) in digits.take(limit).withIndex()) {
        if (index == 2 || index == 4) append(':')
        append(ch)
    }
}

private val DateTimeInputDateTransformation = InputTransformation {
    val digits = asCharSequence().filter { it.isDigit() }.take(8).toString()
    val formatted = formatDateDigits(digits)
    if (asCharSequence().toString() != formatted) {
        replace(0, length, formatted)
    }
    selection = TextRange(formatted.length)
}

private fun dateTimeInputTimeTransformation(hasSeconds: Boolean): InputTransformation =
    InputTransformation {
        val digits = asCharSequence().filter { it.isDigit() }.take(if (hasSeconds) 6 else 4).toString()
        val formatted = formatTimeDigits(digits, hasSeconds)
        if (asCharSequence().toString() != formatted) {
            replace(0, length, formatted)
        }
        selection = TextRange(formatted.length)
    }

private val DateTimeInputTimeTransformation = dateTimeInputTimeTransformation(hasSeconds = false)
private val DateTimeInputTimeSecondsTransformation = dateTimeInputTimeTransformation(hasSeconds = true)

private fun parseTypedDate(text: String): CalendarDate? {
    val parts = text.split('/')
    if (parts.size != 3) return null
    if (parts[0].length != 2 || parts[1].length != 2 || parts[2].length != 4) return null
    val day = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull() ?: return null
    val year = parts[2].toIntOrNull() ?: return null
    return CalendarDate.parse(
        "${year.toString().padStart(4, '0')}-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}",
    )
}
