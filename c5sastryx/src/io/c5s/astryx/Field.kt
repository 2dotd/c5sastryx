package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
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

/**
 * Field status: a semantic tone plus an optional message. A blank [message] shows only the
 * colored border and on-field icon (Astryx `status` with no `message`).
 */
@Immutable
public data class FieldStatus(
    val message: String,
    val type: FieldStatusType = FieldStatusType.Error,
)

/**
 * Where a field control places its status message (Astryx `statusVariant`).
 * - [Attached] (default): a tinted box tucked directly under a bordered control.
 * - [Detached]: a separate tinted box 4dp below the field, with its own icon (use for
 *   checkboxes, switches, sliders and other controls without a fixed-height border).
 * - [Tooltip]: no message box; the on-field status icon reveals the message in a tooltip.
 */
public enum class FieldStatusVariant {
    Attached,
    Detached,
    Tooltip,
}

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
    val errorBorderColor: Color = Color.Unspecified,
    val warningBorderColor: Color = Color.Unspecified,
    val successBorderColor: Color = Color.Unspecified,
    val errorIconColor: Color = Color.Unspecified,
    val warningIconColor: Color = Color.Unspecified,
    val successIconColor: Color = Color.Unspecified,
    val errorMutedColor: Color = Color.Unspecified,
    val warningMutedColor: Color = Color.Unspecified,
    val successMutedColor: Color = Color.Unspecified,
    val onErrorMutedColor: Color = Color.Unspecified,
    val onWarningMutedColor: Color = Color.Unspecified,
    val onSuccessMutedColor: Color = Color.Unspecified,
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
        errorBorderColor: Color = FieldTokens.ErrorBorderColor.value,
        warningBorderColor: Color = FieldTokens.WarningBorderColor.value,
        successBorderColor: Color = FieldTokens.SuccessBorderColor.value,
        errorIconColor: Color = FieldTokens.ErrorIconColor.value,
        warningIconColor: Color = FieldTokens.WarningIconColor.value,
        successIconColor: Color = FieldTokens.SuccessIconColor.value,
        errorMutedColor: Color = FieldTokens.ErrorMutedColor.value,
        warningMutedColor: Color = FieldTokens.WarningMutedColor.value,
        successMutedColor: Color = FieldTokens.SuccessMutedColor.value,
        onErrorMutedColor: Color = FieldTokens.OnErrorMutedColor.value,
        onWarningMutedColor: Color = FieldTokens.OnWarningMutedColor.value,
        onSuccessMutedColor: Color = FieldTokens.OnSuccessMutedColor.value,
    ): FieldColors = FieldColors(
        errorBorderColor = errorBorderColor,
        warningBorderColor = warningBorderColor,
        successBorderColor = successBorderColor,
        errorIconColor = errorIconColor,
        warningIconColor = warningIconColor,
        successIconColor = successIconColor,
        errorMutedColor = errorMutedColor,
        warningMutedColor = warningMutedColor,
        successMutedColor = successMutedColor,
        onErrorMutedColor = onErrorMutedColor,
        onWarningMutedColor = onWarningMutedColor,
        onSuccessMutedColor = onSuccessMutedColor,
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

private fun Color.orElse(fallback: Color): Color = if (isSpecified) this else fallback

/** Control border for a status (`--color-border-<type>`); it wins over focus, as in Astryx. */
internal fun FieldColors.statusBorderColor(type: FieldStatusType): Color = when (type) {
    FieldStatusType.Error -> errorBorderColor.orElse(containerBorderColorError)
    FieldStatusType.Warning -> warningBorderColor.orElse(warningColor)
    FieldStatusType.Success -> successBorderColor.orElse(successColor)
}

internal fun FieldColors.statusIconColor(type: FieldStatusType): Color = when (type) {
    FieldStatusType.Error -> errorIconColor.orElse(errorColor)
    FieldStatusType.Warning -> warningIconColor.orElse(warningColor)
    FieldStatusType.Success -> successIconColor.orElse(successColor)
}

internal fun FieldColors.statusContainerColor(type: FieldStatusType): Color = when (type) {
    FieldStatusType.Error -> errorMutedColor
    FieldStatusType.Warning -> warningMutedColor
    FieldStatusType.Success -> successMutedColor
}

internal fun FieldColors.statusContentColor(type: FieldStatusType): Color = when (type) {
    FieldStatusType.Error -> onErrorMutedColor.orElse(errorColor)
    FieldStatusType.Warning -> onWarningMutedColor.orElse(warningColor)
    FieldStatusType.Success -> onSuccessMutedColor.orElse(successColor)
}

/**
 * Border for a bordered field control: disabled, then status, then focus, then rest.
 * Shared by every input so the status treatment stays identical.
 */
internal fun FieldColors.controlBorderColor(
    enabled: Boolean,
    status: FieldStatus?,
    focused: Boolean,
): Color = when {
    !enabled -> disabledBorderColor
    status != null -> statusBorderColor(status.type)
    focused -> containerBorderColorFocused
    else -> containerBorderColor
}

private val FieldStatus.hasMessage: Boolean get() = message.isNotBlank()

/**
 * The on-field status icon (Astryx `useInputStatusIcon`): rendered at the end of a bordered
 * control for [FieldStatusVariant.Attached] and [FieldStatusVariant.Tooltip]; the tooltip
 * variant turns it into a focusable trigger that reveals the message. Nothing for detached.
 */
@Composable
internal fun FieldStatusIcon(
    status: FieldStatus?,
    variant: FieldStatusVariant,
    colors: FieldColors,
    enabled: Boolean = true,
) {
    if (status == null || variant == FieldStatusVariant.Detached) return
    var pinned by remember(status.message) { mutableStateOf(false) }
    val tint = if (enabled) colors.statusIconColor(status.type) else colors.disabledTextColor
    val description = when (status.type) {
        FieldStatusType.Error -> "Error"
        FieldStatusType.Warning -> "Warning"
        FieldStatusType.Success -> "Success"
    }
    if (variant == FieldStatusVariant.Tooltip && status.hasMessage) {
        Tooltip(
            text = status.message,
            expanded = if (pinned) true else null,
        ) {
            Icon(
                imageVector = colors.statusIcon(status.type),
                contentDescription = "$description: ${status.message}",
                size = FieldTokens.StatusIconSize,
                tint = tint,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Button,
                    onClick = { pinned = !pinned },
                ),
            )
        }
    } else {
        Icon(
            imageVector = colors.statusIcon(status.type),
            contentDescription = description,
            size = FieldTokens.StatusIconSize,
            tint = tint,
        )
    }
}

/**
 * Places a bordered [control] and its status message per [variant]: attached tucks the tinted
 * box [FieldTokens.StatusOverlap] under the control (drawn behind it); detached puts a separate
 * box [FieldTokens.StatusDetachedGap] below; tooltip (or a blank message) adds nothing below.
 */
@Composable
internal fun FieldControlWithStatus(
    status: FieldStatus?,
    variant: FieldStatusVariant,
    colors: FieldColors,
    isDisabled: Boolean = false,
    modifier: Modifier = Modifier,
    control: @Composable () -> Unit,
) {
    if (status == null || !status.hasMessage || variant == FieldStatusVariant.Tooltip) {
        Box(modifier) { control() }
        return
    }
    if (variant == FieldStatusVariant.Detached) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(FieldTokens.StatusDetachedGap)) {
            control()
            FieldStatusMessage(status, isDisabled = isDisabled, colors = colors)
        }
        return
    }
    val overlap = FieldTokens.StatusOverlap
    Layout(
        modifier = modifier,
        content = {
            Box { control() }
            FieldStatusMessage(
                status = status,
                isDisabled = isDisabled,
                colors = colors,
                variant = FieldStatusVariant.Attached,
            )
        },
    ) { measurables, constraints ->
        val overlapPx = overlap.roundToPx()
        val controlPlaceable = measurables[0].measure(constraints)
        val boxPlaceable = measurables[1].measure(
            Constraints.fixedWidth(controlPlaceable.width),
        )
        val height = controlPlaceable.height + boxPlaceable.height - overlapPx
        layout(controlPlaceable.width, height) {
            // Placement order is draw order: the box goes first so the control paints over the
            // overlapping strip, leaving only the tinted corners and message visible.
            boxPlaceable.place(0, controlPlaceable.height - overlapPx)
            controlPlaceable.place(0, 0)
        }
    }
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
    variant: FieldStatusVariant = FieldStatusVariant.Detached,
) {
    val contentColor = if (isDisabled) colors.disabledLabelColor else colors.statusContentColor(status.type)
    val baseShape = FieldTokens.StatusShape.value
    val style = FieldTokens.StatusStyle.value
    if (variant == FieldStatusVariant.Attached) {
        // Only the bottom corners round: the top strip sits under the control.
        val shape = (baseShape as? CornerBasedShape)
            ?.copy(topStart = ZeroCornerSize, topEnd = ZeroCornerSize)
            ?: baseShape
        Text(
            text = status.message,
            style = style,
            color = contentColor,
            modifier = modifier
                .fillMaxWidth()
                .semantics { contentDescription = status.message }
                .background(colors.statusContainerColor(status.type), shape)
                .padding(
                    start = FieldTokens.StatusPaddingInline,
                    end = FieldTokens.StatusPaddingInline,
                    top = FieldTokens.StatusOverlap + FieldTokens.StatusPaddingBlock,
                    bottom = FieldTokens.StatusPaddingBlock,
                ),
        )
        return
    }
    // Detached (also Tooltip given directly, which Astryx draws as a plain box).
    Row(
        modifier = modifier
            .semantics { contentDescription = status.message }
            .background(colors.statusContainerColor(status.type), baseShape)
            .padding(horizontal = FieldTokens.StatusPaddingInline, vertical = FieldTokens.StatusPaddingBlock),
        horizontalArrangement = Arrangement.spacedBy(FieldTokens.StatusGap),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier.height(with(LocalDensity.current) { style.lineHeight.toDp() }),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = colors.statusIcon(status.type),
                contentDescription = null,
                size = FieldTokens.StatusMessageIconSize,
                tint = contentColor,
            )
        }
        Text(
            text = status.message,
            style = style,
            color = contentColor,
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
    statusVariant: FieldStatusVariant = FieldStatusVariant.Attached,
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
        FieldControlWithStatus(
            status = status,
            variant = statusVariant,
            colors = colors,
            isDisabled = isDisabled,
            control = content,
        )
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
    val borderColor = colors.controlBorderColor(enabled = enabled, status = status, focused = false)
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
