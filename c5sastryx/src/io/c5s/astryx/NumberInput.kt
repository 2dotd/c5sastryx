package io.c5s.astryx

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.FieldTokens
import kotlin.math.roundToInt

/**
 * Numeric text input: a [TextInput] specialised for numbers with optional minus/plus stepper
 * buttons that add or subtract [step] within [min]..[max].
 */
@Composable
public fun NumberInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    description: String? = null,
    status: FieldStatus? = null,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    isReadOnly: Boolean = false,
    isRequired: Boolean = false,
    isOptional: Boolean = false,
    isLabelHidden: Boolean = false,
    min: Float = Float.NEGATIVE_INFINITY,
    max: Float = Float.POSITIVE_INFINITY,
    step: Float = 1f,
    showStepper: Boolean = true,
    colors: FieldColors = FieldDefaults.colors(),
    statusVariant: FieldStatusVariant = FieldStatusVariant.Attached,
) {
    fun adjust(delta: Float) {
        val current = value.toFloatOrNull() ?: 0f
        val next = (current + delta).coerceIn(min, max)
        onValueChange(formatNumber(next))
    }
    TextInputCore(
        label = label,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        description = description,
        status = status,
        size = size,
        enabled = enabled,
        isReadOnly = isReadOnly,
        isRequired = isRequired,
        isOptional = isOptional,
        isLabelHidden = isLabelHidden,
        trailingContent = if (showStepper) {
            {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(FieldTokens.StatusGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NumberStepperButton(
                        icon = C5Icons.Minus,
                        description = "Decrease",
                        enabled = enabled && !isReadOnly && value.toFloatOrNull().let { it == null || it > min },
                        onClick = { adjust(-step) },
                    )
                    NumberStepperButton(
                        icon = C5Icons.Plus,
                        description = "Increase",
                        enabled = enabled && !isReadOnly && value.toFloatOrNull().let { it == null || it < max },
                        onClick = { adjust(step) },
                    )
                }
            }
        } else {
            null
        },
        colors = colors,
        statusVariant = statusVariant,
        inputTransformation = NumericInputTransformation,
    )
}

private val PartialNumberRegex = Regex("""^-?\d*(\.\d*)?$""")

private val NumericInputTransformation = InputTransformation {
    if (!PartialNumberRegex.matches(asCharSequence().toString())) {
        revertAllChanges()
    }
}

@Composable
private fun NumberStepperButton(
    icon: ImageVector,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val shape = C5Theme.shapes.inner
    val iconColor = if (enabled) C5Theme.colorScheme.textSecondary else C5Theme.colorScheme.textDisabled
    Surface(
        onClick = onClick,
        modifier = Modifier
            .size(FieldTokens.StepperButtonSize)
            .semantics { contentDescription = description },
        enabled = enabled,
        shape = shape,
        color = Color.Transparent,
        contentColor = iconColor,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                size = FieldTokens.StepperIconSize,
                tint = iconColor,
            )
        }
    }
}

private fun formatNumber(value: Float): String {
    val rounded = value.roundToInt()
    return if (value == rounded.toFloat()) rounded.toString() else value.toString()
}
