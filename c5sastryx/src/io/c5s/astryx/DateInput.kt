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
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.internal.rememberSyncedTextFieldState
import io.c5s.astryx.tokens.DateInputTokens
import io.c5s.astryx.tokens.FieldTokens

/** How a [DateInput] renders a selected date as text. */
public enum class DateInputFormat {
    /** Numeric day-first date, e.g. `15/12/2026`. */
    Date,

    /** Month name, day and year, e.g. `December 15, 2026` (default). */
    DateLong,

    /** Weekday, month name, day and year, e.g. `Tuesday, December 15, 2026`. */
    DateWeekday,
}

/** Defaults for [DateInput]. */
public object DateInputDefaults {
    /** Default placeholder shown while the field is empty. */
    public const val placeholder: String = DateInputTokens.Placeholder

    /** Default display format for a selected date. */
    public val format: DateInputFormat = DateInputFormat.DateLong

    /** Trailing icon size (16dp). */
    public val iconSize: Dp = DateInputTokens.IconSize

    /** Padding inside the calendar popover surface; the calendar pads itself. */
    public val popoverPadding: Dp = DateInputTokens.PopoverPadding

    /** Resolved field colors in the current theme. */
    @Composable
    public fun colors(): FieldColors = FieldDefaults.colors()
}

/**
 * Date field with a typed input and a trailing calendar button that opens a [Calendar] popover.
 *
 * [value] is an ISO `YYYY-MM-DD` string, or empty when unset. Typing is accepted as
 * `DD/MM/YYYY` with slashes inserted automatically; a valid complete entry calls
 * [onValueChange] with the ISO date. Picking a day in the calendar also calls it and closes the
 * popover. When the field is not focused the value renders through [format].
 *
 * @param label field label; required.
 * @param value ISO `YYYY-MM-DD` date, or empty.
 * @param onValueChange called with the new ISO date, or empty string when cleared.
 * @param modifier modifier applied to the field column.
 * @param placeholder placeholder shown while empty.
 * @param description optional supporting text above the control.
 * @param status optional warning/error/success status line.
 * @param size control height: small (28dp), medium (32dp), large (36dp).
 * @param enabled whether the field and calendar button accept input.
 * @param isRequired shows a `Required` hint beside the label.
 * @param isOptional shows an `Optional` hint beside the label.
 * @param isLabelHidden hides the visible label while keeping it as the accessible name.
 * @param hasClear shows a clear button while a value is set.
 * @param numberOfMonths calendar months shown at once: 1 or 2.
 * @param weekStartsOn first day of the week (0 = Sunday .. 6 = Saturday).
 * @param min earliest selectable ISO date.
 * @param max latest selectable ISO date.
 * @param format how the selected date renders when not editing.
 * @param colors resolved field colors; defaults to [DateInputDefaults.colors].
 */
@Composable
public fun DateInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = DateInputDefaults.placeholder,
    description: String? = null,
    status: FieldStatus? = null,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    isRequired: Boolean = false,
    isOptional: Boolean = false,
    isLabelHidden: Boolean = false,
    hasClear: Boolean = false,
    numberOfMonths: Int = 1,
    weekStartsOn: Int = 0,
    min: String? = null,
    max: String? = null,
    format: DateInputFormat = DateInputDefaults.format,
    colors: FieldColors = DateInputDefaults.colors(),
    statusVariant: FieldStatusVariant = FieldStatusVariant.Attached,
) {
    val scheme = C5Theme.colorScheme
    val sizes = C5Theme.sizes
    val shape = FieldTokens.ContainerShape.value
    val focusManager = LocalFocusManager.current
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    var expanded by remember { mutableStateOf(false) }

    val minDate = remember(min) { min?.let { CalendarDate.parse(it) } }
    val maxDate = remember(max) { max?.let { CalendarDate.parse(it) } }
    val selectedDate = remember(value) { CalendarDate.parse(value) }
    val isEmpty = selectedDate == null
    var text by remember(format) { mutableStateOf(displayText(value, format)) }

    LaunchedEffect(focused) {
        text = if (focused) rawText(value) else displayText(value, format)
    }
    LaunchedEffect(value, focused) {
        if (!focused) text = displayText(value, format)
    }
    val sync = rememberSyncedTextFieldState(
        value = text,
        onValueChange = { input ->
            text = input
            if (input.isEmpty()) {
                onValueChange("")
            } else {
                val parsed = parseTypedDate(input)
                if (parsed != null && withinBounds(parsed, minDate, maxDate)) {
                    onValueChange(isoOf(parsed))
                }
            }
        },
        inputTransformation = DateInputTransformation,
    )
    val inputState = sync.state

    val borderColor = when {
        !enabled -> colors.disabledBorderColor
        status != null -> colors.statusBorderColor(status.type)
        focused -> colors.containerBorderColorFocused
        expanded -> colors.containerBorderColorFocused
        else -> colors.containerBorderColor
    }
    val textColor = if (enabled) colors.textColor else colors.disabledTextColor
    val textStyle = FieldTokens.InputStyle.value.copy(color = textColor)
    val horizontalPadding = if (size == ButtonSize.Sm) {
        FieldTokens.PaddingHorizontalSm
    } else {
        FieldTokens.PaddingHorizontal
    }
    val iconColor = if (enabled) DateInputTokens.IconColor.value else DateInputTokens.DisabledIconColor.value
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

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FieldTokens.FieldGap),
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
                BasicTextField(
                    state = inputState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(size.controlHeight())
                        .background(
                            if (enabled) colors.containerColor else colors.disabledContainerColor,
                            shape,
                        )
                        .border(FieldTokens.BorderWidth, borderColor, shape)
                        .semantics {
                            if (isLabelHidden) contentDescription = label
                        },
                    enabled = enabled,
                    inputTransformation = sync.inputTransformation,
                    textStyle = textStyle,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    interactionSource = interactionSource,
                    cursorBrush = SolidColor(scheme.accent),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    decorator = TextFieldDecorator { innerTextField ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = horizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(DateInputTokens.TriggerGap),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                if (inputState.text.isEmpty() && !focused) {
                                    Text(
                                        text = placeholder,
                                        style = FieldTokens.InputStyle.value,
                                        color = colors.placeholderColor,
                                        maxLines = 1,
                                    )
                                }
                                innerTextField()
                            }
                            if (hasClear && !isEmpty && enabled) {
                                DateInputIconButton(
                                    icon = C5Icons.Close,
                                    label = "Clear date",
                                    tint = iconColor,
                                    indication = iconIndication,
                                    onClick = {
                                        text = ""
                                        onValueChange("")
                                    },
                                )
                            }
                            FieldStatusIcon(status, statusVariant, colors, enabled)
                            DateInputIconButton(
                                icon = C5Icons.Calendar,
                                label = "Open calendar",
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
                )
            },
            placement = PopupPlacement.Below,
            alignment = PopupAlignment.Start,
            padding = DateInputDefaults.popoverPadding,
            label = label,
        ) {
            Calendar(
                value = selectedDate,
                onChange = { picked ->
                    onValueChange(isoOf(picked))
                    text = displayTextFor(picked, format)
                    expanded = false
                    focusManager.clearFocus()
                },
                numberOfMonths = numberOfMonths,
                weekStartsOn = weekStartsOn,
                minDate = minDate,
                maxDate = maxDate,
            )
        }
        }
    }
}

@Composable
private fun DateInputIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: androidx.compose.ui.graphics.Color,
    indication: androidx.compose.foundation.IndicationNodeFactory,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(DateInputTokens.IconButtonSize)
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
            size = DateInputDefaults.iconSize,
            tint = tint,
        )
    }
}

private val monthNames = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)

private val weekdayNames = listOf(
    "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday",
)

private fun isoOf(date: CalendarDate): String {
    val month = date.month.toString().padStart(2, '0')
    val day = date.day.toString().padStart(2, '0')
    val year = date.year.toString().padStart(4, '0')
    return "$year-$month-$day"
}

private fun displayTextFor(date: CalendarDate?, format: DateInputFormat): String {
    if (date == null) return ""
    val month = date.month.toString().padStart(2, '0')
    val day = date.day.toString().padStart(2, '0')
    val year = date.year.toString().padStart(4, '0')
    val monthName = monthNames.getOrElse(date.month - 1) { date.month.toString() }
    return when (format) {
        DateInputFormat.Date -> "$day/$month/$year"
        DateInputFormat.DateLong -> "$monthName ${date.day}, ${date.year}"
        DateInputFormat.DateWeekday -> {
            val weekday = weekdayNames[weekdayIndex(date)]
            "$weekday, $monthName ${date.day}, ${date.year}"
        }
    }
}

private fun displayText(value: String, format: DateInputFormat): String =
    displayTextFor(CalendarDate.parse(value), format)

private fun rawText(value: String): String {
    val date = CalendarDate.parse(value) ?: return ""
    val month = date.month.toString().padStart(2, '0')
    val day = date.day.toString().padStart(2, '0')
    val year = date.year.toString().padStart(4, '0')
    return "$day/$month/$year"
}

private fun formatDigits(digits: String): String = buildString {
    for ((index, ch) in digits.withIndex()) {
        if (index == 2 || index == 4) append('/')
        append(ch)
    }
}

private val DateInputTransformation = InputTransformation {
    val digits = asCharSequence().filter { it.isDigit() }.take(8).toString()
    val formatted = formatDigits(digits)
    if (asCharSequence().toString() != formatted) {
        replace(0, length, formatted)
    }
    selection = TextRange(formatted.length)
}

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

private fun withinBounds(date: CalendarDate, min: CalendarDate?, max: CalendarDate?): Boolean {
    if (min != null && date < min) return false
    if (max != null && date > max) return false
    return true
}

private fun daysFromCivil(year: Int, month: Int, day: Int): Int {
    val y = if (month <= 2) year - 1 else year
    val era = (if (y >= 0) y else y - 399) / 400
    val yoe = y - era * 400
    val doy = (153 * (month + if (month > 2) -3 else 9) + 2) / 5 + day - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146097 + doe - 719468
}

/** 0 = Sunday .. 6 = Saturday. 1970-01-01 was a Thursday. */
private fun weekdayIndex(date: CalendarDate): Int {
    val days = daysFromCivil(date.year, date.month, date.day)
    return ((days + 4) % 7 + 7) % 7
}
