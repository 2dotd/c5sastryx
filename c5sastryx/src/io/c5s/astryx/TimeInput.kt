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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.internal.rememberSyncedTextFieldState
import io.c5s.astryx.tokens.FieldTokens
import io.c5s.astryx.tokens.TimeInputTokens

/** Display hour convention of a [TimeInput]. The stored value is always ISO 24-hour. */
public enum class TimeInputHourFormat {
    /** 24-hour clock, e.g. `14:30`. */
    Hour24,

    /** 12-hour clock with AM/PM, e.g. `02:30 PM`. */
    Hour12,
}

/** Defaults for [TimeInput]. */
public object TimeInputDefaults {
    /** Placeholder without seconds. */
    public const val placeholder: String = TimeInputTokens.Placeholder

    /** Placeholder when [TimeInput] shows seconds. */
    public const val placeholderWithSeconds: String = TimeInputTokens.PlaceholderSeconds

    /** Default minute step for arrow-key adjustment. */
    public const val increment: Int = TimeInputTokens.DefaultIncrement

    /** Default hour convention (24-hour). */
    public val hourFormat: TimeInputHourFormat = TimeInputHourFormat.Hour24

    /** Trailing icon size (16dp). */
    public val iconSize: Dp = TimeInputTokens.IconSize

    /** Resolved field colors in the current theme. */
    @Composable
    public fun colors(): FieldColors = FieldDefaults.colors()
}

/**
 * Time field with a typed input, a trailing clock icon, and arrow-key stepping.
 *
 * [value] is an ISO time: `HH:MM`, or `HH:MM:SS` when [hasSeconds] is true; empty when unset.
 * Typing digits auto-inserts colons (`1430` -> `14:30`); a valid complete entry within [min] /
 * [max] calls [onValueChange] with the ISO time. Up/Down arrow keys step the time by [increment]
 * minutes (wrapping over midnight unless bounded). When unfocused the value renders according to
 * [hourFormat].
 *
 * @param label field label; required.
 * @param value ISO `HH:MM` (or `HH:MM:SS`) time, or empty.
 * @param onValueChange called with the new ISO time, or empty string when cleared.
 * @param modifier modifier applied to the field column.
 * @param placeholder placeholder shown while empty.
 * @param description optional supporting text above the control.
 * @param status optional warning/error/success status line.
 * @param size control height: small (28dp), medium (32dp), large (36dp).
 * @param enabled whether the field accepts input.
 * @param isRequired shows a `Required` hint beside the label.
 * @param isOptional shows an `Optional` hint beside the label.
 * @param isLabelHidden hides the visible label while keeping it as the accessible name.
 * @param hasClear shows a clear button while a value is set.
 * @param hasSeconds includes seconds in the value, display and typed entry.
 * @param min earliest allowed ISO time.
 * @param max latest allowed ISO time.
 * @param hourFormat display hour convention.
 * @param increment minute step for Up/Down arrow keys.
 * @param isLoading replaces the clock glyph with a spinner.
 * @param colors resolved field colors; defaults to [TimeInputDefaults.colors].
 */
@Composable
public fun TimeInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    hasSeconds: Boolean = false,
    placeholder: String = if (hasSeconds) TimeInputDefaults.placeholderWithSeconds else TimeInputDefaults.placeholder,
    description: String? = null,
    status: FieldStatus? = null,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    isRequired: Boolean = false,
    isOptional: Boolean = false,
    isLabelHidden: Boolean = false,
    hasClear: Boolean = false,
    min: String? = null,
    max: String? = null,
    hourFormat: TimeInputHourFormat = TimeInputDefaults.hourFormat,
    increment: Int = TimeInputDefaults.increment,
    isLoading: Boolean = false,
    colors: FieldColors = TimeInputDefaults.colors(),
    statusVariant: FieldStatusVariant = FieldStatusVariant.Attached,
) {
    val scheme = C5Theme.colorScheme
    val sizes = C5Theme.sizes
    val shape = FieldTokens.ContainerShape.value
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()

    val parsedValue = remember(value) { parseTime(value) }
    val minSeconds = remember(min) { min?.let { parseTime(it)?.let(::timeSeconds) } }
    val maxSeconds = remember(max) { max?.let { parseTime(it)?.let(::timeSeconds) } }
    var text by remember(hourFormat, hasSeconds) {
        mutableStateOf(displayTime(parsedValue, hourFormat, hasSeconds))
    }

    LaunchedEffect(focused) {
        text = if (focused) rawTime(value, hasSeconds) else displayTime(parsedValue, hourFormat, hasSeconds)
    }
    LaunchedEffect(value, focused, hourFormat, hasSeconds) {
        if (!focused) text = displayTime(parsedValue, hourFormat, hasSeconds)
    }

    fun commitTyped(formatted: String) {
        val time = parseTime(formatted) ?: return
        if (formatted.length != expectedLength(hasSeconds)) return
        val seconds = timeSeconds(time)
        if (minSeconds != null && seconds < minSeconds) return
        if (maxSeconds != null && seconds > maxSeconds) return
        onValueChange(isoTime(time, hasSeconds))
    }

    fun step(deltaMinutes: Int) {
        if (!enabled) return
        val base = parsedValue?.let(::timeSeconds) ?: 0
        var next = base + deltaMinutes * 60
        if (minSeconds != null || maxSeconds != null) {
            val low = minSeconds ?: 0
            val high = maxSeconds ?: (24 * 3600 - 1)
            next = next.coerceIn(low, high)
        } else {
            next = ((next % 86400) + 86400) % 86400
        }
        val target = fromSeconds(next)
        onValueChange(isoTime(target, hasSeconds))
    }

    val sync = rememberSyncedTextFieldState(
        value = text,
        onValueChange = { input ->
            text = input
            if (input.isEmpty()) {
                onValueChange("")
            } else {
                commitTyped(input)
            }
        },
        inputTransformation = if (hasSeconds) TimeInputSecondsTransformation else TimeInputTransformation,
    )
    val inputState = sync.state

    val borderColor = when {
        !enabled -> colors.disabledBorderColor
        status != null -> colors.statusBorderColor(status.type)
        focused -> colors.containerBorderColorFocused
        else -> colors.containerBorderColor
    }
    val textColor = if (enabled) colors.textColor else colors.disabledTextColor
    val textStyle = FieldTokens.InputStyle.value.copy(color = textColor)
    val horizontalPadding = if (size == ButtonSize.Sm) {
        FieldTokens.PaddingHorizontalSm
    } else {
        FieldTokens.PaddingHorizontal
    }
    val iconColor = if (enabled) TimeInputTokens.IconColor.value else TimeInputTokens.DisabledIconColor.value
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
                .onPreviewKeyEvent { event ->
                    if (!enabled || event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (event.key) {
                        Key.DirectionUp -> {
                            step(increment)
                            text = rawTime(isoOfAdjusted(parsedValue, increment, hasSeconds, minSeconds, maxSeconds), hasSeconds)
                            true
                        }

                        Key.DirectionDown -> {
                            step(-increment)
                            text = rawTime(isoOfAdjusted(parsedValue, -increment, hasSeconds, minSeconds, maxSeconds), hasSeconds)
                            true
                        }

                        else -> false
                    }
                }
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
                    horizontalArrangement = Arrangement.spacedBy(FieldTokens.Gap),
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
                    if (hasClear && parsedValue != null && enabled) {
                        TimeInputIconButton(
                            icon = C5Icons.Close,
                            label = "Clear time",
                            tint = iconColor,
                            indication = iconIndication,
                            onClick = {
                                text = ""
                                onValueChange("")
                            },
                        )
                    }
                    FieldStatusIcon(status, statusVariant, colors, enabled)
                    if (isLoading) {
                        Spinner(size = SpinnerSize.Sm, label = "Loading")
                    } else {
                        Icon(
                            imageVector = C5Icons.Clock,
                            contentDescription = null,
                            size = TimeInputDefaults.iconSize,
                            tint = iconColor,
                        )
                    }
                }
            },
        )
        }
    }
}

@Composable
private fun TimeInputIconButton(
    icon: ImageVector,
    label: String,
    tint: androidx.compose.ui.graphics.Color,
    indication: androidx.compose.foundation.IndicationNodeFactory,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(TimeInputTokens.IconButtonSize)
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
            size = TimeInputDefaults.iconSize,
            tint = tint,
        )
    }
}

/** Parsed time as (hour, minute, second). */
private data class TimeParts(val hour: Int, val minute: Int, val second: Int)

private fun parseTime(value: String): TimeParts? {
    val parts = value.split(':')
    if (parts.size != 2 && parts.size != 3) return null
    if (parts[0].length != 2 || parts[1].length != 2) return null
    if (parts.size == 3 && parts[2].length != 2) return null
    val hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null
    val second = if (parts.size == 3) parts[2].toIntOrNull() ?: return null else 0
    if (hour !in 0..23 || minute !in 0..59 || second !in 0..59) return null
    return TimeParts(hour, minute, second)
}

private fun timeSeconds(time: TimeParts): Int = time.hour * 3600 + time.minute * 60 + time.second

private fun fromSeconds(seconds: Int): TimeParts {
    val wrapped = ((seconds % 86400) + 86400) % 86400
    return TimeParts(wrapped / 3600, (wrapped % 3600) / 60, wrapped % 60)
}

private fun expectedLength(hasSeconds: Boolean): Int = if (hasSeconds) 8 else 5

private fun isoTime(time: TimeParts, hasSeconds: Boolean): String {
    val hour = time.hour.toString().padStart(2, '0')
    val minute = time.minute.toString().padStart(2, '0')
    return if (hasSeconds) {
        val second = time.second.toString().padStart(2, '0')
        "$hour:$minute:$second"
    } else {
        "$hour:$minute"
    }
}

private fun rawTime(value: String, hasSeconds: Boolean): String {
    val parsed = parseTime(value) ?: return ""
    return isoTime(if (hasSeconds) parsed else TimeParts(parsed.hour, parsed.minute, 0), hasSeconds)
}

private fun displayTime(time: TimeParts?, format: TimeInputHourFormat, hasSeconds: Boolean): String {
    if (time == null) return ""
    return when (format) {
        TimeInputHourFormat.Hour24 -> isoTime(if (hasSeconds) time else time.copy(second = 0), hasSeconds)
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

private fun formatTimeDigits(digits: String, hasSeconds: Boolean): String = buildString {
    val limit = if (hasSeconds) 6 else 4
    for ((index, ch) in digits.take(limit).withIndex()) {
        if (index == 2 || index == 4) append(':')
        append(ch)
    }
}

private val TimeInputTransformation = timeInputTransformation(hasSeconds = false)
private val TimeInputSecondsTransformation = timeInputTransformation(hasSeconds = true)

private fun timeInputTransformation(hasSeconds: Boolean): InputTransformation = InputTransformation {
    val digits = asCharSequence().filter { it.isDigit() }.take(if (hasSeconds) 6 else 4).toString()
    val formatted = formatTimeDigits(digits, hasSeconds)
    if (asCharSequence().toString() != formatted) {
        replace(0, length, formatted)
    }
    selection = TextRange(formatted.length)
}

private fun isoOfAdjusted(
    parsed: TimeParts?,
    deltaMinutes: Int,
    hasSeconds: Boolean,
    minSeconds: Int?,
    maxSeconds: Int?,
): String {
    val base = parsed?.let(::timeSeconds) ?: 0
    var next = base + deltaMinutes * 60
    next = if (minSeconds != null || maxSeconds != null) {
        next.coerceIn(minSeconds ?: 0, maxSeconds ?: (24 * 3600 - 1))
    } else {
        ((next % 86400) + 86400) % 86400
    }
    val target = fromSeconds(next)
    return isoTime(if (hasSeconds) target else target.copy(second = 0), hasSeconds)
}
