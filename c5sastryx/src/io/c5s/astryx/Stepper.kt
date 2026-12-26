package io.c5s.astryx

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.StepperTokens

/** Colors of a [Stepper]. */
@Immutable
public data class StepperColors(
    val valueColor: Color,
    val disabledValueColor: Color,
    val labelColor: Color,
    val disabledLabelColor: Color,
    val descriptionColor: Color,
    val hintColor: Color,
    val errorColor: Color,
    val warningColor: Color,
    val successColor: Color,
)

/** Defaults for [Stepper]. */
public object StepperDefaults {
    @Composable
    public fun colors(
        valueColor: Color = StepperTokens.ValueColor.value,
        disabledValueColor: Color = StepperTokens.DisabledValueColor.value,
        labelColor: Color = StepperTokens.LabelColor.value,
        disabledLabelColor: Color = StepperTokens.DisabledLabelColor.value,
        descriptionColor: Color = StepperTokens.DescriptionColor.value,
        hintColor: Color = StepperTokens.HintColor.value,
        errorColor: Color = StepperTokens.ErrorColor.value,
        warningColor: Color = StepperTokens.WarningColor.value,
        successColor: Color = StepperTokens.SuccessColor.value,
    ): StepperColors = StepperColors(
        valueColor = valueColor,
        disabledValueColor = disabledValueColor,
        labelColor = labelColor,
        disabledLabelColor = disabledLabelColor,
        descriptionColor = descriptionColor,
        hintColor = hintColor,
        errorColor = errorColor,
        warningColor = warningColor,
        successColor = successColor,
    )
}

/**
 * Numeric stepper: minus and plus buttons flank the current value; each press moves the value
 * by [step] and clamps it to [min]..[max]. At a bound the corresponding button disables.
 */
@Composable
public fun Stepper(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int? = null,
    max: Int? = null,
    step: Int = 1,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    description: String? = null,
    status: FieldStatus? = null,
    isRequired: Boolean = false,
    isOptional: Boolean = false,
    isLabelHidden: Boolean = false,
    colors: StepperColors = StepperDefaults.colors(),
) {
    val canDecrease = enabled && (min == null || value - step >= min)
    val canIncrease = enabled && (max == null || value + step <= max)
    val valueColor = if (enabled) colors.valueColor else colors.disabledValueColor
    val labelColor = if (enabled) colors.labelColor else colors.disabledLabelColor

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(StepperTokens.FieldGap),
    ) {
        if (!isLabelHidden) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(StepperTokens.LabelGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    style = StepperTokens.LabelStyle.value,
                    color = labelColor,
                )
                if (isRequired) {
                    Text(
                        text = "Required",
                        style = StepperTokens.HintStyle.value,
                        color = colors.hintColor,
                    )
                } else if (isOptional) {
                    Text(
                        text = "Optional",
                        style = StepperTokens.HintStyle.value,
                        color = colors.hintColor,
                    )
                }
            }
        }
        if (description != null) {
            Text(
                text = description,
                style = StepperTokens.SupportingStyle.value,
                color = colors.descriptionColor,
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(StepperTokens.Gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                label = "Decrease $label",
                icon = C5Icons.Minus,
                onClick = { onValueChange((value - step).coerceAtLeast(min ?: Int.MIN_VALUE)) },
                variant = ButtonVariant.Secondary,
                size = size,
                enabled = canDecrease,
            )
            Box(
                modifier = Modifier.widthIn(min = StepperTokens.ValueMinWidth),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = value.toString(),
                    modifier = Modifier.padding(horizontal = StepperTokens.ValuePaddingHorizontal),
                    style = StepperTokens.ValueStyle.value,
                    color = valueColor,
                )
            }
            IconButton(
                label = "Increase $label",
                icon = C5Icons.Plus,
                onClick = { onValueChange((value + step).coerceAtMost(max ?: Int.MAX_VALUE)) },
                variant = ButtonVariant.Secondary,
                size = size,
                enabled = canIncrease,
            )
        }
        if (status != null) {
            val statusColor = when (status.type) {
                FieldStatusType.Error -> colors.errorColor
                FieldStatusType.Warning -> colors.warningColor
                FieldStatusType.Success -> colors.successColor
            }
            val statusIcon = when (status.type) {
                FieldStatusType.Error -> C5Icons.Error
                FieldStatusType.Warning -> C5Icons.Warning
                FieldStatusType.Success -> C5Icons.Success
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(StepperTokens.StatusGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    size = StepperTokens.IconSize,
                    tint = if (enabled) statusColor else colors.disabledLabelColor,
                )
                Text(
                    text = status.message,
                    style = StepperTokens.SupportingStyle.value,
                    color = if (enabled) statusColor else colors.disabledLabelColor,
                )
            }
        }
    }
}
