package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.FieldTokens

/** Semantic tone of a field status message (`error | warning | success`). */
public enum class FieldStatusType {
    Error,
    Warning,
    Success,
}

/** Status line shown under a field: a message plus its semantic tone. */
@Immutable
public data class FieldStatus(
    val message: String,
    val type: FieldStatusType = FieldStatusType.Error,
)

/** Colors shared by the Field family and text inputs. */
@Immutable
public data class FieldColors(
    val containerColor: Color,
    val containerBorderColor: Color,
    val containerBorderColorFocused: Color,
    val containerBorderColorError: Color,
    val disabledContainerColor: Color,
    val disabledBorderColor: Color,
    val textColor: Color,
    val placeholderColor: Color,
    val disabledTextColor: Color,
    val labelColor: Color,
    val disabledLabelColor: Color,
    val descriptionColor: Color,
    val hintColor: Color,
    val errorColor: Color,
    val warningColor: Color,
    val successColor: Color,
    val groupTextColor: Color,
    val groupDisabledTextColor: Color,
)

/** Defaults for [Field], [InputGroup], [TextInput], [TextArea] and [NumberInput]. */
public object FieldDefaults {
    @Composable
    public fun colors(
        containerColor: Color = FieldTokens.ContainerColor.value,
        containerBorderColor: Color = FieldTokens.ContainerBorderColor.value,
        containerBorderColorFocused: Color = FieldTokens.ContainerBorderColorFocused.value,
        containerBorderColorError: Color = FieldTokens.ContainerBorderColorError.value,
        disabledContainerColor: Color = FieldTokens.DisabledContainerColor.value,
        disabledBorderColor: Color = FieldTokens.DisabledBorderColor.value,
        textColor: Color = FieldTokens.TextColor.value,
        placeholderColor: Color = FieldTokens.PlaceholderColor.value,
        disabledTextColor: Color = FieldTokens.DisabledTextColor.value,
        labelColor: Color = FieldTokens.LabelColor.value,
        disabledLabelColor: Color = FieldTokens.DisabledLabelColor.value,
        descriptionColor: Color = FieldTokens.DescriptionColor.value,
        hintColor: Color = FieldTokens.HintColor.value,
        errorColor: Color = FieldTokens.ErrorColor.value,
        warningColor: Color = FieldTokens.WarningColor.value,
        successColor: Color = FieldTokens.SuccessColor.value,
        groupTextColor: Color = FieldTokens.GroupTextColor.value,
        groupDisabledTextColor: Color = FieldTokens.GroupDisabledTextColor.value,
    ): FieldColors = FieldColors(
        containerColor = containerColor,
        containerBorderColor = containerBorderColor,
        containerBorderColorFocused = containerBorderColorFocused,
        containerBorderColorError = containerBorderColorError,
        disabledContainerColor = disabledContainerColor,
        disabledBorderColor = disabledBorderColor,
        textColor = textColor,
        placeholderColor = placeholderColor,
        disabledTextColor = disabledTextColor,
        labelColor = labelColor,
        disabledLabelColor = disabledLabelColor,
        descriptionColor = descriptionColor,
        hintColor = hintColor,
        errorColor = errorColor,
        warningColor = warningColor,
        successColor = successColor,
        groupTextColor = groupTextColor,
        groupDisabledTextColor = groupDisabledTextColor,
    )
}

internal val LocalInInputGroup: ProvidableCompositionLocal<Boolean> =
    staticCompositionLocalOf { false }

internal val LocalInputGroupSize: ProvidableCompositionLocal<ButtonSize?> =
    staticCompositionLocalOf { null }

internal val LocalInputGroupEnabled: ProvidableCompositionLocal<Boolean> =
    staticCompositionLocalOf { true }

internal fun ButtonSize.controlHeight(): Dp = when (this) {
    ButtonSize.Sm -> FieldTokens.HeightSm
    ButtonSize.Md -> FieldTokens.HeightMd
    ButtonSize.Lg -> FieldTokens.HeightLg
}

@Composable
internal fun FieldColors.statusColor(type: FieldStatusType): Color = when (type) {
    FieldStatusType.Error -> errorColor
    FieldStatusType.Warning -> warningColor
    FieldStatusType.Success -> successColor
}

@Composable
internal fun FieldColors.statusIcon(type: FieldStatusType): ImageVector = when (type) {
    FieldStatusType.Error -> C5Icons.Error
    FieldStatusType.Warning -> C5Icons.Warning
    FieldStatusType.Success -> C5Icons.Success
}

/** Field label text with optional `Required` / `Optional` hint. */
@Composable
public fun FieldLabel(
    text: String,
    modifier: Modifier = Modifier,
    isRequired: Boolean = false,
    isOptional: Boolean = false,
    isDisabled: Boolean = false,
    colors: FieldColors = FieldDefaults.colors(),
) {
    val labelColor = if (isDisabled) colors.disabledLabelColor else colors.labelColor
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(FieldTokens.LabelGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = FieldTokens.LabelStyle.value,
            color = labelColor,
        )
        if (isRequired) {
            Text(
                text = "Required",
                style = FieldTokens.HintStyle.value,
                color = colors.hintColor,
            )
        } else if (isOptional) {
            Text(
                text = "Optional",
                style = FieldTokens.HintStyle.value,
                color = colors.hintColor,
            )
        }
    }
}

/** Status line with a semantic icon and message, shown under a field. */
@Composable
public fun FieldStatusMessage(
    status: FieldStatus,
    modifier: Modifier = Modifier,
    isDisabled: Boolean = false,
    colors: FieldColors = FieldDefaults.colors(),
) {
    val color = if (isDisabled) colors.disabledLabelColor else colors.statusColor(status.type)
    Row(
        modifier = modifier.semantics { contentDescription = status.message },
        horizontalArrangement = Arrangement.spacedBy(FieldTokens.StatusGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = colors.statusIcon(status.type),
            contentDescription = null,
            size = FieldTokens.IconSize,
            tint = color,
        )
        Text(
            text = status.message,
            style = FieldTokens.SupportingStyle.value,
            color = color,
        )
    }
}

/**
 * Form field wrapper: label, optional description, the control content, and an optional status
 * message. Disabled state is communicated to the labeled text and status; controls receive
 * `enabled` directly.
 */
@Composable
public fun Field(
    label: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    status: FieldStatus? = null,
    isLabelHidden: Boolean = false,
    isRequired: Boolean = false,
    isOptional: Boolean = false,
    isDisabled: Boolean = false,
    colors: FieldColors = FieldDefaults.colors(),
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FieldTokens.FieldGap),
    ) {
        if (!isLabelHidden) {
            FieldLabel(
                text = label,
                isRequired = isRequired,
                isOptional = isOptional,
                isDisabled = isDisabled,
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
        content()
        if (status != null) {
            FieldStatusMessage(status = status, isDisabled = isDisabled, colors = colors)
        }
    }
}

/**
 * Groups an input with prefix/suffix segments ([InputGroupText]) inside one shared bordered
 * control. Inputs inside the group drop their own border and fill the group height.
 */
@Composable
public fun InputGroup(
    modifier: Modifier = Modifier,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    status: FieldStatus? = null,
    colors: FieldColors = FieldDefaults.colors(),
    content: @Composable RowScope.() -> Unit,
) {
    val shape = FieldTokens.ContainerShape.value
    val borderColor = when {
        status?.type == FieldStatusType.Error -> colors.containerBorderColorError
        enabled -> colors.containerBorderColor
        else -> colors.disabledBorderColor
    }
    val bg = if (enabled) colors.containerColor else colors.disabledContainerColor
    CompositionLocalProvider(
        LocalInInputGroup provides true,
        LocalInputGroupSize provides size,
        LocalInputGroupEnabled provides enabled,
    ) {
        Row(
            modifier = modifier
                .height(size.controlHeight())
                .clip(shape)
                .background(bg)
                .border(FieldTokens.BorderWidth, borderColor, shape),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/** Static prefix/suffix text inside an [InputGroup]. */
@Composable
public fun InputGroupText(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: FieldColors = FieldDefaults.colors(),
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = FieldTokens.PaddingHorizontal),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = FieldTokens.InputStyle.value,
            color = if (enabled) colors.groupTextColor else colors.groupDisabledTextColor,
        )
    }
}

/** Vertical form stack with [FieldTokens.FormGap] spacing between fields. */
@Composable
public fun FormLayout(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(FieldTokens.FormGap),
    ) {
        content()
    }
}
