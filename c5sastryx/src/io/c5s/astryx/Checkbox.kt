package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.CheckboxTokens

/** Binary control size shared by checkbox, radio and switch (`sm | md`). */
public enum class ChoiceSize {
    Sm,
    Md,
}

/** Item spacing density for [CheckboxList] (`compact | balanced | spacious`). */
public enum class ListDensity {
    Compact,
    Balanced,
    Spacious,
}

/** Value of a checkbox: unchecked, checked, or the mixed indeterminate state. */
public enum class CheckboxValue {
    Unchecked,
    Checked,
    Indeterminate,
}

/** Colors of a [CheckboxInput] / [CheckboxListItem]. */
@Immutable
public data class CheckboxColors(
    val checkedContainerColor: Color,
    val checkedContentColor: Color,
    val uncheckedContainerColor: Color,
    val uncheckedBorderColor: Color,
    val disabledContainerColor: Color,
    val disabledBorderColor: Color,
    val labelColor: Color,
    val disabledLabelColor: Color,
    val descriptionColor: Color,
)

/** Defaults for [CheckboxInput], [CheckboxList] and [CheckboxListItem]. */
public object CheckboxDefaults {
    @Composable
    public fun colors(
        checkedContainerColor: Color = CheckboxTokens.CheckedContainerColor.value,
        checkedContentColor: Color = CheckboxTokens.CheckedContentColor.value,
        uncheckedContainerColor: Color = CheckboxTokens.UncheckedContainerColor.value,
        uncheckedBorderColor: Color = CheckboxTokens.UncheckedBorderColor.value,
        disabledContainerColor: Color = CheckboxTokens.DisabledContainerColor.value,
        disabledBorderColor: Color = CheckboxTokens.DisabledBorderColor.value,
        labelColor: Color = CheckboxTokens.LabelColor.value,
        disabledLabelColor: Color = CheckboxTokens.DisabledLabelColor.value,
        descriptionColor: Color = CheckboxTokens.DescriptionColor.value,
    ): CheckboxColors = CheckboxColors(
        checkedContainerColor = checkedContainerColor,
        checkedContentColor = checkedContentColor,
        uncheckedContainerColor = uncheckedContainerColor,
        uncheckedBorderColor = uncheckedBorderColor,
        disabledContainerColor = disabledContainerColor,
        disabledBorderColor = disabledBorderColor,
        labelColor = labelColor,
        disabledLabelColor = disabledLabelColor,
        descriptionColor = descriptionColor,
    )
}

/**
 * Single checkbox with its label. The 20dp (sm) / 24dp (md) inner-radius box paints white with a
 * 1dp control border when unchecked and accent with a check (or minus bar when indeterminate)
 * when checked. The whole row toggles; disabled dims the box to 50%.
 */
@Composable
public fun CheckboxInput(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    size: ChoiceSize = ChoiceSize.Md,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    indeterminate: Boolean = false,
    isLabelHidden: Boolean = false,
    description: String? = null,
    labelIcon: ImageVector? = null,
    colors: CheckboxColors = CheckboxDefaults.colors(),
) {
    CheckboxRow(
        label = label,
        state = when {
            indeterminate -> CheckboxValue.Indeterminate
            checked -> CheckboxValue.Checked
            else -> CheckboxValue.Unchecked
        },
        onToggle = onCheckedChange,
        modifier = modifier,
        size = size,
        enabled = enabled,
        isLoading = isLoading,
        isLabelHidden = isLabelHidden,
        description = description,
        labelIcon = labelIcon,
        colors = colors,
    )
}

/**
 * Checkbox overload taking the tri-state [CheckboxValue]. Clicking an indeterminate checkbox
 * checks it; clicking a checked checkbox unchecks it.
 */
@Composable
public fun CheckboxInput(
    label: String,
    value: CheckboxValue,
    onValueChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    size: ChoiceSize = ChoiceSize.Md,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    isLabelHidden: Boolean = false,
    description: String? = null,
    labelIcon: ImageVector? = null,
    colors: CheckboxColors = CheckboxDefaults.colors(),
) {
    CheckboxRow(
        label = label,
        state = value,
        onToggle = onValueChange,
        modifier = modifier,
        size = size,
        enabled = enabled,
        isLoading = isLoading,
        isLabelHidden = isLabelHidden,
        description = description,
        labelIcon = labelIcon,
        colors = colors,
    )
}

/**
 * A checkbox row in a [CheckboxList] (or used standalone): checkbox + label with optional
 * description and end content.
 */
@Composable
public fun CheckboxListItem(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    indeterminate: Boolean = false,
    isLabelHidden: Boolean = false,
    endContent: (@Composable RowScope.() -> Unit)? = null,
    colors: CheckboxColors = CheckboxDefaults.colors(),
) {
    CheckboxRow(
        label = label,
        state = when {
            indeterminate -> CheckboxValue.Indeterminate
            checked -> CheckboxValue.Checked
            else -> CheckboxValue.Unchecked
        },
        onToggle = onCheckedChange,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = CheckboxTokens.ListItemMinHeight),
        size = ChoiceSize.Md,
        enabled = enabled,
        isLoading = isLoading,
        isLabelHidden = isLabelHidden,
        description = description,
        endContent = endContent,
        colors = colors,
        rowPadding = PaddingValues(
            horizontal = CheckboxTokens.RowPaddingHorizontal,
            vertical = CheckboxTokens.RowPaddingVertical,
        ),
    )
}

/** Builder scope for the items inside a [CheckboxList]. */
public interface CheckboxListScope {
    /** Adds a checkbox item with identity [value]; selection state lives in the group's `value`. */
    public fun item(
        value: String,
        label: String,
        description: String? = null,
        enabled: Boolean = true,
        isLoading: Boolean = false,
    )
}

/**
 * Group of checkboxes with a required group [label] and collection [value] (checked item keys).
 * Items stack vertically with [density] spacing and optional dividers.
 */
@Composable
public fun CheckboxList(
    label: String,
    value: Set<String>,
    onValueChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLabelHidden: Boolean = false,
    description: String? = null,
    density: ListDensity = ListDensity.Balanced,
    hasDividers: Boolean = false,
    size: ChoiceSize = ChoiceSize.Md,
    colors: CheckboxColors = CheckboxDefaults.colors(),
    content: CheckboxListScope.() -> Unit,
) {
    val scope = remember { CheckboxListScopeImpl() }
    scope.items.clear()
    scope.content()
    val items = scope.items

    val spacing = when (density) {
        ListDensity.Compact -> CheckboxTokens.ListGapCompact
        ListDensity.Balanced -> CheckboxTokens.ListGapBalanced
        ListDensity.Spacious -> CheckboxTokens.ListGapSpacious
    }
    val labelColor = if (enabled) colors.labelColor else colors.disabledLabelColor

    Column(
        modifier = modifier.semantics { contentDescription = label },
        verticalArrangement = Arrangement.spacedBy(CheckboxTokens.FieldGap),
    ) {
        if (!isLabelHidden) {
            Text(
                text = label,
                style = CheckboxTokens.FieldLabelStyle.value,
                color = labelColor,
            )
        }
        if (description != null) {
            Text(
                text = description,
                style = CheckboxTokens.DescriptionStyle.value,
                color = colors.descriptionColor,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
            items.forEachIndexed { index, item ->
                if (hasDividers && index > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(CheckboxTokens.BorderWidth)
                            .background(C5Theme.colorScheme.border),
                    )
                }
                CheckboxRow(
                    label = item.label,
                    state = if (item.value in value) CheckboxValue.Checked else CheckboxValue.Unchecked,
                    onToggle = { checked ->
                        onValueChange(
                            if (checked) value + item.value else value - item.value,
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = CheckboxTokens.ListItemMinHeight),
                    size = size,
                    enabled = enabled && item.enabled,
                    isLoading = item.isLoading,
                    isLabelHidden = false,
                    description = item.description,
                    endContent = null,
                    colors = colors,
                    rowPadding = PaddingValues(
                        horizontal = CheckboxTokens.RowPaddingHorizontal,
                        vertical = CheckboxTokens.RowPaddingVertical,
                    ),
                )
            }
        }
    }
}

@Composable
private fun CheckboxRow(
    label: String,
    state: CheckboxValue,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier,
    size: ChoiceSize,
    enabled: Boolean,
    isLoading: Boolean,
    isLabelHidden: Boolean,
    description: String?,
    colors: CheckboxColors,
    labelIcon: ImageVector? = null,
    endContent: (@Composable RowScope.() -> Unit)? = null,
    rowPadding: PaddingValues = PaddingValues(0.dp),
) {
    val scheme = C5Theme.colorScheme
    val sizes = C5Theme.sizes
    val rowShape = CheckboxTokens.RowShape.value
    val interactionSource = remember { MutableInteractionSource() }
    val indication = remember(scheme.overlayHover, scheme.overlayPressed, scheme.accent, sizes.focusWidth, sizes.focusOffset, rowShape) {
        C5OverlayIndication(
            hoverColor = scheme.overlayHover,
            pressedColor = scheme.overlayPressed,
            focusColor = scheme.accent,
            focusWidth = sizes.focusWidth,
            focusOffset = sizes.focusOffset,
            shape = rowShape,
        )
    }
    val toggleState = when (state) {
        CheckboxValue.Unchecked -> ToggleableState.Off
        CheckboxValue.Checked -> ToggleableState.On
        CheckboxValue.Indeterminate -> ToggleableState.Indeterminate
    }
    val toggleEnabled = enabled && !isLoading
    val rowModifier = modifier
        .clip(rowShape)
        .triStateToggleable(
            state = toggleState,
            interactionSource = interactionSource,
            indication = indication,
            enabled = toggleEnabled,
            role = Role.Checkbox,
            onClick = { onToggle(state != CheckboxValue.Checked) },
        )
        .semantics {
            if (isLabelHidden) contentDescription = label
        }
        .padding(rowPadding)

    Row(
        modifier = rowModifier,
        horizontalArrangement = Arrangement.spacedBy(CheckboxTokens.Gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CheckboxIndicator(
            state = state,
            size = size,
            enabled = enabled,
            isLoading = isLoading,
            colors = colors,
        )
        if (!isLabelHidden) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(CheckboxTokens.LabelGap),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(CheckboxTokens.LabelGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (labelIcon != null) {
                        Icon(
                            imageVector = labelIcon,
                            contentDescription = null,
                            size = if (size == ChoiceSize.Sm) CheckboxTokens.CheckIconSizeSm else CheckboxTokens.CheckIconSizeMd,
                            tint = if (enabled) colors.labelColor else colors.disabledLabelColor,
                        )
                    }
                    Text(
                        text = label,
                        style = CheckboxTokens.LabelStyle.value,
                        color = if (enabled) colors.labelColor else colors.disabledLabelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (description != null) {
                    Text(
                        text = description,
                        style = CheckboxTokens.DescriptionStyle.value,
                        color = colors.descriptionColor,
                    )
                }
            }
        }
        if (endContent != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(CheckboxTokens.LabelGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                endContent()
            }
        }
    }
}

@Composable
private fun CheckboxIndicator(
    state: CheckboxValue,
    size: ChoiceSize,
    enabled: Boolean,
    isLoading: Boolean,
    colors: CheckboxColors,
) {
    val boxSize = checkboxBoxSize(size)
    val boxShape: Shape = CheckboxTokens.BoxShape.value
    val filled = state != CheckboxValue.Unchecked || isLoading
    val containerColor = when {
        !enabled && !filled -> colors.disabledContainerColor
        filled -> colors.checkedContainerColor
        else -> colors.uncheckedContainerColor
    }
    val borderColor = if (enabled) colors.uncheckedBorderColor else colors.disabledBorderColor
    val contentColor = colors.checkedContentColor
    val boxModifier = Modifier
        .size(boxSize)
        .alpha(if (enabled) 1f else CheckboxTokens.DisabledAlpha)
        .clip(boxShape)
        .background(containerColor)
        .then(
            if (!filled) {
                Modifier.border(CheckboxTokens.BorderWidth, borderColor, boxShape)
            } else {
                Modifier
            },
        )
    Box(modifier = boxModifier, contentAlignment = Alignment.Center) {
        when {
            isLoading -> ButtonSpinner(
                size = if (size == ChoiceSize.Sm) CheckboxTokens.SpinnerSizeSm else CheckboxTokens.SpinnerSizeMd,
                strokeWidth = CheckboxTokens.SpinnerStroke,
                color = contentColor,
            )
            state == CheckboxValue.Checked -> Icon(
                imageVector = C5Icons.Check,
                contentDescription = null,
                size = if (size == ChoiceSize.Sm) CheckboxTokens.CheckIconSizeSm else CheckboxTokens.CheckIconSizeMd,
                tint = contentColor,
            )
            state == CheckboxValue.Indeterminate -> Box(
                modifier = Modifier
                    .fillMaxWidth(CheckboxTokens.IndeterminateBarWidthRatio)
                    .height(CheckboxTokens.IndeterminateBarHeight)
                    .clip(C5Theme.shapes.full)
                    .background(contentColor),
            )
        }
    }
}

private fun checkboxBoxSize(size: ChoiceSize): Dp = when (size) {
    ChoiceSize.Sm -> CheckboxTokens.BoxSizeSm
    ChoiceSize.Md -> CheckboxTokens.BoxSizeMd
}

private data class CheckboxListItemModel(
    val value: String,
    val label: String,
    val description: String?,
    val enabled: Boolean,
    val isLoading: Boolean,
)

private class CheckboxListScopeImpl : CheckboxListScope {
    val items = mutableListOf<CheckboxListItemModel>()

    override fun item(
        value: String,
        label: String,
        description: String?,
        enabled: Boolean,
        isLoading: Boolean,
    ) {
        items += CheckboxListItemModel(
            value = value,
            label = label,
            description = description,
            enabled = enabled,
            isLoading = isLoading,
        )
    }
}
