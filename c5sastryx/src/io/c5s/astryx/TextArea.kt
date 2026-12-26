package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.c5s.astryx.internal.rememberSyncedTextFieldState
import io.c5s.astryx.tokens.FieldTokens

/**
 * Multi-line text area with integrated label, description and status. Uses the same element
 * shape and border treatment as [TextInput] and grows to at least 84dp tall (3 rows by default).
 */
@Composable
public fun TextArea(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    description: String? = null,
    status: FieldStatus? = null,
    enabled: Boolean = true,
    isReadOnly: Boolean = false,
    isRequired: Boolean = false,
    isOptional: Boolean = false,
    isLabelHidden: Boolean = false,
    rows: Int = 3,
    colors: FieldColors = FieldDefaults.colors(),
    statusVariant: FieldStatusVariant = FieldStatusVariant.Attached,
) {
    val scheme = C5Theme.colorScheme
    val sizes = C5Theme.sizes
    val shape = FieldTokens.ContainerShape.value
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val indication = remember(scheme.overlayHover, scheme.overlayPressed, scheme.accent, sizes.focusWidth, sizes.focusOffset, shape) {
        C5OverlayIndication(
            hoverColor = scheme.overlayHover,
            pressedColor = scheme.overlayPressed,
            focusColor = scheme.accent,
            focusWidth = sizes.focusWidth,
            focusOffset = sizes.focusOffset,
            shape = shape,
        )
    }
    val borderColor = colors.controlBorderColor(enabled, status, focused)
    val textColor = if (enabled) colors.textColor else colors.disabledTextColor
    val textStyle = FieldTokens.InputStyle.value.copy(color = textColor)
    val minHeight = FieldTokens.TextAreaMinHeight
    val sync = rememberSyncedTextFieldState(value, onValueChange)
    val state = sync.state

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
            state = state,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .background(if (enabled) colors.containerColor else colors.disabledContainerColor, shape)
                .border(FieldTokens.BorderWidth, borderColor, shape)
                .semantics {
                    if (isLabelHidden) contentDescription = label
                },
            enabled = enabled,
            readOnly = isReadOnly,
            inputTransformation = sync.inputTransformation,
            textStyle = textStyle,
            lineLimits = TextFieldLineLimits.MultiLine(
                minHeightInLines = rows,
                maxHeightInLines = Int.MAX_VALUE,
            ),
            interactionSource = interactionSource,
            cursorBrush = SolidColor(scheme.accent),
            decorator = TextFieldDecorator { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = FieldTokens.TextAreaPaddingHorizontal,
                            vertical = FieldTokens.TextAreaPaddingVertical,
                        ),
                    horizontalArrangement = Arrangement.spacedBy(FieldTokens.Gap),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.TopStart,
                    ) {
                        if (state.text.isEmpty() && placeholder != null) {
                            Text(
                                text = placeholder,
                                style = FieldTokens.InputStyle.value,
                                color = colors.placeholderColor,
                            )
                        }
                        innerTextField()
                    }
                    FieldStatusIcon(status, statusVariant, colors, enabled)
                }
            },
        )
        }
    }
}
