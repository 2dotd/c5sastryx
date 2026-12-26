package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.c5s.astryx.internal.rememberSyncedTextFieldState
import io.c5s.astryx.tokens.FieldTokens

/**
 * Single-line text input with an integrated field label, optional description and status line.
 * The control is 28/32/36dp high (sm/md/lg), inner-radius element shape, surface fill with a
 * 1dp control border that turns accent on focus and error red on an error status.
 */
@Composable
public fun TextInput(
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
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    onSubmit: (() -> Unit)? = null,
    colors: FieldColors = FieldDefaults.colors(),
    statusVariant: FieldStatusVariant = FieldStatusVariant.Attached,
) {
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
        leadingIcon = leadingIcon,
        trailingContent = trailingContent,
        onSubmit = onSubmit,
        colors = colors,
        inputTransformation = null,
        statusVariant = statusVariant,
    )
}

@Composable
internal fun TextInputCore(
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
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    onSubmit: (() -> Unit)? = null,
    colors: FieldColors = FieldDefaults.colors(),
    inputTransformation: InputTransformation? = null,
    statusVariant: FieldStatusVariant = FieldStatusVariant.Attached,
) {
    val inGroup = LocalInInputGroup.current
    val groupSize = LocalInputGroupSize.current
    val effectiveSize = groupSize ?: size
    val effectiveEnabled = enabled && LocalInputGroupEnabled.current
    val scheme = C5Theme.colorScheme
    val sizes = C5Theme.sizes
    val shape = if (inGroup) RectangleShape else FieldTokens.ContainerShape.value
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
    val borderColor = colors.controlBorderColor(effectiveEnabled, status, focused)
    val textColor = if (effectiveEnabled) colors.textColor else colors.disabledTextColor
    val textStyle = FieldTokens.InputStyle.value.copy(color = textColor)
    val horizontalPadding = if (effectiveSize == ButtonSize.Sm) {
        FieldTokens.PaddingHorizontalSm
    } else {
        FieldTokens.PaddingHorizontal
    }
    val sync = rememberSyncedTextFieldState(value, onValueChange, inputTransformation)
    val state = sync.state

    val controlModifier = Modifier
        .then(if (inGroup) Modifier.fillMaxHeight() else Modifier.fillMaxWidth())
        .height(effectiveSize.controlHeight())
        .then(
            if (inGroup) {
                Modifier
            } else {
                Modifier
                    .background(if (effectiveEnabled) colors.containerColor else colors.disabledContainerColor, shape)
                    .border(FieldTokens.BorderWidth, borderColor, shape)
            },
        )
        .semantics {
            if (isLabelHidden) contentDescription = label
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
            status = if (inGroup) null else status,
            variant = statusVariant,
            colors = colors,
            isDisabled = !effectiveEnabled,
        ) {
        BasicTextField(
            state = state,
            modifier = controlModifier,
            enabled = effectiveEnabled,
            readOnly = isReadOnly,
            inputTransformation = sync.inputTransformation,
            textStyle = textStyle,
            keyboardOptions = if (onSubmit != null) {
                KeyboardOptions(imeAction = ImeAction.Search)
            } else {
                KeyboardOptions.Default
            },
            onKeyboardAction = if (onSubmit != null) {
                KeyboardActionHandler { onSubmit() }
            } else {
                null
            },
            lineLimits = TextFieldLineLimits.SingleLine,
            interactionSource = interactionSource,
            cursorBrush = SolidColor(scheme.accent),
            decorator = TextFieldDecorator { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = horizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(FieldTokens.Gap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            size = FieldTokens.IconSize,
                            tint = if (effectiveEnabled) colors.groupTextColor else colors.disabledTextColor,
                        )
                    }
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (state.text.isEmpty() && placeholder != null) {
                            Text(
                                text = placeholder,
                                style = FieldTokens.InputStyle.value,
                                color = colors.placeholderColor,
                                maxLines = 1,
                            )
                        }
                        innerTextField()
                    }
                    if (trailingContent != null) {
                        trailingContent()
                    }
                    if (!inGroup) {
                        FieldStatusIcon(status, statusVariant, colors, effectiveEnabled)
                    }
                }
            },
        )
        }
    }
}
