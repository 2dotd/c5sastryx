package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.c5s.astryx.tokens.RadioTokens

/** Colors of a [RadioList] / [RadioListItem]. */
@Immutable
public data class RadioColors(
    val selectedContainerColor: Color,
    val selectedContentColor: Color,
    val unselectedContainerColor: Color,
    val unselectedBorderColor: Color,
    val disabledContainerColor: Color,
    val disabledBorderColor: Color,
    val labelColor: Color,
    val disabledLabelColor: Color,
    val descriptionColor: Color,
)

/** Defaults for [RadioList] and [RadioListItem]. */
public object RadioDefaults {
    @Composable
    public fun colors(
        selectedContainerColor: Color = RadioTokens.CheckedContainerColor.value,
        selectedContentColor: Color = RadioTokens.CheckedContentColor.value,
        unselectedContainerColor: Color = RadioTokens.UncheckedContainerColor.value,
        unselectedBorderColor: Color = RadioTokens.UncheckedBorderColor.value,
        disabledContainerColor: Color = RadioTokens.DisabledContainerColor.value,
        disabledBorderColor: Color = RadioTokens.DisabledBorderColor.value,
        labelColor: Color = RadioTokens.LabelColor.value,
        disabledLabelColor: Color = RadioTokens.DisabledLabelColor.value,
        descriptionColor: Color = RadioTokens.DescriptionColor.value,
    ): RadioColors = RadioColors(
        selectedContainerColor = selectedContainerColor,
        selectedContentColor = selectedContentColor,
        unselectedContainerColor = unselectedContainerColor,
        unselectedBorderColor = unselectedBorderColor,
        disabledContainerColor = disabledContainerColor,
        disabledBorderColor = disabledBorderColor,
        labelColor = labelColor,
        disabledLabelColor = disabledLabelColor,
        descriptionColor = descriptionColor,
    )
}

/** Builder scope for the items inside a [RadioList]. */
public interface RadioListScope {
    /** Adds a radio option identified by [value] with its visible [label] and optional [description]. */
    public fun item(
        value: String,
        label: String,
        description: String? = null,
        enabled: Boolean = true,
    )
}

/**
 * Single-select radio group with a required [label] and nullable [value]. Renders vertically by
 * default; pass [ButtonOrientation.Horizontal] to lay items in a row. Each radio is a 20dp (sm) /
 * 24dp (md) circle with an inner-radius dot. When [isClearable] is true, clicking the selected
 * option clears the selection to null.
 */
@Composable
public fun RadioList(
    label: String,
    value: String?,
    onValueChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
    orientation: ButtonOrientation = ButtonOrientation.Vertical,
    size: ChoiceSize = ChoiceSize.Md,
    enabled: Boolean = true,
    isClearable: Boolean = false,
    isLabelHidden: Boolean = false,
    description: String? = null,
    density: ListDensity = ListDensity.Balanced,
    colors: RadioColors = RadioDefaults.colors(),
    content: RadioListScope.() -> Unit,
) {
    val scope = remember { RadioListScopeImpl() }
    scope.items.clear()
    scope.content()
    val items = scope.items

    val spacing = when (density) {
        ListDensity.Compact -> RadioTokens.ListGapCompact
        ListDensity.Balanced -> RadioTokens.ListGapBalanced
        ListDensity.Spacious -> RadioTokens.ListGapSpacious
    }
    val labelColor = if (enabled) colors.labelColor else colors.disabledLabelColor

    Column(
        modifier = modifier
            .selectableGroup()
            .semantics { contentDescription = label },
        verticalArrangement = Arrangement.spacedBy(RadioTokens.FieldGap),
    ) {
        if (!isLabelHidden) {
            Text(
                text = label,
                style = RadioTokens.FieldLabelStyle.value,
                color = labelColor,
            )
        }
        if (description != null) {
            Text(
                text = description,
                style = RadioTokens.DescriptionStyle.value,
                color = colors.descriptionColor,
            )
        }
        val itemContent: @Composable () -> Unit = {
            items.forEach { item ->
                val selected = item.value == value
                RadioRow(
                    label = item.label,
                    selected = selected,
                    onClick = {
                        onValueChange(
                            if (selected && isClearable) null else item.value,
                        )
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = RadioTokens.ListItemMinHeight),
                    size = size,
                    enabled = enabled && item.enabled,
                    description = item.description,
                    colors = colors,
                    rowPadding = PaddingValues(
                        horizontal = RadioTokens.RowPaddingHorizontal,
                        vertical = RadioTokens.RowPaddingVertical,
                    ),
                )
            }
        }
        if (orientation == ButtonOrientation.Horizontal) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(RadioTokens.HorizontalGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                itemContent()
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
                itemContent()
            }
        }
    }
}

/**
 * Standalone radio option row. [selected] drives the accent fill; clicking calls [onClick].
 * Supports optional [startContent] before the label and [endContent] after it.
 */
@Composable
public fun RadioListItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: ChoiceSize = ChoiceSize.Md,
    enabled: Boolean = true,
    description: String? = null,
    startContent: (@Composable () -> Unit)? = null,
    endContent: (@Composable () -> Unit)? = null,
    colors: RadioColors = RadioDefaults.colors(),
) {
    RadioRow(
        label = label,
        selected = selected,
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = RadioTokens.ListItemMinHeight),
        size = size,
        enabled = enabled,
        description = description,
        startContent = startContent,
        endContent = endContent,
        colors = colors,
        rowPadding = PaddingValues(
            horizontal = RadioTokens.RowPaddingHorizontal,
            vertical = RadioTokens.RowPaddingVertical,
        ),
    )
}

@Composable
private fun RadioRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
    size: ChoiceSize,
    enabled: Boolean,
    description: String?,
    colors: RadioColors,
    rowPadding: PaddingValues = PaddingValues(0.dp),
    startContent: (@Composable () -> Unit)? = null,
    endContent: (@Composable () -> Unit)? = null,
) {
    val scheme = C5Theme.colorScheme
    val sizes = C5Theme.sizes
    val rowShape = RadioTokens.RowShape.value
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
    val rowModifier = modifier
        .clip(rowShape)
        .selectable(
            selected = selected,
            interactionSource = interactionSource,
            indication = indication,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = onClick,
        )
        .padding(rowPadding)

    Row(
        modifier = rowModifier,
        horizontalArrangement = Arrangement.spacedBy(RadioTokens.Gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioIndicator(selected = selected, size = size, enabled = enabled, colors = colors)
        if (startContent != null) {
            startContent()
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(RadioTokens.LabelGap),
        ) {
            Text(
                text = label,
                style = RadioTokens.LabelStyle.value,
                color = if (enabled) colors.labelColor else colors.disabledLabelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (description != null) {
                Text(
                    text = description,
                    style = RadioTokens.DescriptionStyle.value,
                    color = colors.descriptionColor,
                )
            }
        }
        if (endContent != null) {
            endContent()
        }
    }
}

@Composable
private fun RadioIndicator(
    selected: Boolean,
    size: ChoiceSize,
    enabled: Boolean,
    colors: RadioColors,
) {
    val circleSize = radioCircleSize(size)
    val circleShape = RadioTokens.CircleShape.value
    val containerColor = when {
        selected -> colors.selectedContainerColor
        !enabled -> colors.disabledContainerColor
        else -> colors.unselectedContainerColor
    }
    val borderColor = if (enabled) colors.unselectedBorderColor else colors.disabledBorderColor
    val circleModifier = Modifier
        .size(circleSize)
        .alpha(if (enabled) 1f else RadioTokens.DisabledAlpha)
        .clip(circleShape)
        .background(containerColor)
        .then(
            if (selected) {
                Modifier
            } else {
                Modifier.border(RadioTokens.BorderWidth, borderColor, circleShape)
            },
        )
    Box(modifier = circleModifier, contentAlignment = Alignment.Center) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(radioDotSize(size))
                    .clip(circleShape)
                    .background(colors.selectedContentColor),
            )
        }
    }
}

private fun radioCircleSize(size: ChoiceSize): Dp = when (size) {
    ChoiceSize.Sm -> RadioTokens.SizeSm
    ChoiceSize.Md -> RadioTokens.SizeMd
}

private fun radioDotSize(size: ChoiceSize): Dp = when (size) {
    ChoiceSize.Sm -> RadioTokens.DotSizeSm
    ChoiceSize.Md -> RadioTokens.DotSizeMd
}

private data class RadioItemModel(
    val value: String,
    val label: String,
    val description: String?,
    val enabled: Boolean,
)

private class RadioListScopeImpl : RadioListScope {
    val items = mutableListOf<RadioItemModel>()

    override fun item(
        value: String,
        label: String,
        description: String?,
        enabled: Boolean,
    ) {
        items += RadioItemModel(
            value = value,
            label = label,
            description = description,
            enabled = enabled,
        )
    }
}
