package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.tokens.SegmentedControlTokens

/** Colors of a [SegmentedControl]. */
@Immutable
public data class SegmentedControlColors(
    val trackColor: Color,
    val selectedContainerColor: Color,
    val selectedContentColor: Color,
    val unselectedContentColor: Color,
)

/** Defaults for [SegmentedControl] and [SegmentedControlItem]. */
public object SegmentedControlDefaults {
    @Composable
    public fun colors(
        trackColor: Color = SegmentedControlTokens.TrackColor.value,
        selectedContainerColor: Color = SegmentedControlTokens.SelectedContainerColor.value,
        selectedContentColor: Color = SegmentedControlTokens.SelectedContentColor.value,
        unselectedContentColor: Color = SegmentedControlTokens.UnselectedContentColor.value,
    ): SegmentedControlColors = SegmentedControlColors(
        trackColor = trackColor,
        selectedContainerColor = selectedContainerColor,
        selectedContentColor = selectedContentColor,
        unselectedContentColor = unselectedContentColor,
    )
}

/** Builder scope for the segments inside a [SegmentedControl]. */
public interface SegmentedControlScope {
    /**
     * Adds a segment for [value]. [label] is both the visible label and its accessible name
     * (hidden visually when [isLabelHidden] is true); [icon] renders before the label.
     */
    public fun item(
        value: String,
        label: String,
        icon: ImageVector? = null,
        isLabelHidden: Boolean = false,
        enabled: Boolean = true,
    )
}

/**
 * Single-select segmented control: options sit on a translucent neutral track (2dp padding and
 * gap) and the selected segment lifts onto the surface fill with a 600-weight label.
 * [value] is the selected segment; [onValueChange] fires when another segment is chosen.
 */
@Composable
public fun SegmentedControl(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    fill: Boolean = false,
    colors: SegmentedControlColors = SegmentedControlDefaults.colors(),
    content: SegmentedControlScope.() -> Unit,
) {
    val scope = remember { SegmentedControlScopeImpl() }
    scope.items.clear()
    scope.content()
    val items = scope.items

    val controlHeight = segmentedHeight(size)
    val segmentHeight = segmentedItemHeight(size)
    val trackShape = SegmentedControlTokens.TrackShape.value
    val itemShape = SegmentedControlTokens.ItemShape.value
    val scheme = C5Theme.colorScheme
    val sizes = C5Theme.sizes
    val indication = remember(scheme.overlayHover, scheme.overlayPressed, scheme.accent, sizes.focusWidth, sizes.focusOffset, itemShape) {
        C5OverlayIndication(
            hoverColor = scheme.overlayHover,
            pressedColor = scheme.overlayPressed,
            focusColor = scheme.accent,
            focusWidth = sizes.focusWidth,
            focusOffset = sizes.focusOffset,
            shape = itemShape,
        )
    }
    val containerAlpha = if (enabled) 1f else SegmentedControlTokens.DisabledAlpha

    Row(
        modifier = modifier
            .height(controlHeight)
            .then(if (fill) Modifier.fillMaxWidth() else Modifier)
            .alpha(containerAlpha)
            .clip(trackShape)
            .background(colors.trackColor)
            .padding(SegmentedControlTokens.TrackPadding)
            .selectableGroup()
            .semantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(SegmentedControlTokens.Gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { segment ->
            val selected = segment.value == value
            val segmentEnabled = enabled && segment.enabled
            val interactionSource = remember(segment.value) { MutableInteractionSource() }
            val contentColor = if (selected) colors.selectedContentColor else colors.unselectedContentColor
            val alpha = if (segment.enabled) 1f else SegmentedControlTokens.DisabledAlpha
            Row(
                modifier = Modifier
                    .height(segmentHeight)
                    .then(if (fill) Modifier.weight(1f) else Modifier)
                    .alpha(alpha)
                    .clip(itemShape)
                    .background(if (selected) colors.selectedContainerColor else Color.Transparent)
                    .selectable(
                        selected = selected,
                        interactionSource = interactionSource,
                        indication = indication,
                        enabled = segmentEnabled,
                        role = Role.RadioButton,
                        onClick = { onValueChange(segment.value) },
                    )
                    .semantics {
                        if (segment.isLabelHidden) contentDescription = segment.label
                    }
                    .padding(horizontal = segmentedItemPadding(size)),
                horizontalArrangement = Arrangement.spacedBy(
                    SegmentedControlTokens.ContentGap,
                    Alignment.CenterHorizontally,
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (segment.icon != null) {
                    Icon(
                        imageVector = segment.icon,
                        contentDescription = null,
                        size = segmentedIconSize(size),
                        tint = contentColor,
                    )
                }
                if (!segment.isLabelHidden) {
                    Text(
                        text = segment.label,
                        style = segmentedLabelStyle(size, selected),
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

private fun segmentedHeight(size: ButtonSize): Dp = when (size) {
    ButtonSize.Sm -> SegmentedControlTokens.HeightSm
    ButtonSize.Md -> SegmentedControlTokens.HeightMd
    ButtonSize.Lg -> SegmentedControlTokens.HeightLg
}

private fun segmentedItemHeight(size: ButtonSize): Dp = when (size) {
    ButtonSize.Sm -> SegmentedControlTokens.ItemHeightSm
    ButtonSize.Md -> SegmentedControlTokens.ItemHeightMd
    ButtonSize.Lg -> SegmentedControlTokens.ItemHeightLg
}

private fun segmentedItemPadding(size: ButtonSize): Dp =
    if (size == ButtonSize.Sm) {
        SegmentedControlTokens.ItemPaddingHorizontalSm
    } else {
        SegmentedControlTokens.ItemPaddingHorizontal
    }

private fun segmentedIconSize(size: ButtonSize): Dp = when (size) {
    ButtonSize.Sm -> SegmentedControlTokens.IconSizeSm
    ButtonSize.Md -> SegmentedControlTokens.IconSizeMd
    ButtonSize.Lg -> SegmentedControlTokens.IconSizeLg
}

@Composable
private fun segmentedLabelStyle(size: ButtonSize, selected: Boolean): TextStyle {
    val token = if (size == ButtonSize.Sm) {
        SegmentedControlTokens.LabelStyleSm
    } else {
        SegmentedControlTokens.LabelStyle
    }
    val weight = if (selected) {
        SegmentedControlTokens.SelectedFontWeight
    } else {
        SegmentedControlTokens.UnselectedFontWeight
    }
    return token.value.copy(fontWeight = FontWeight(weight))
}

private data class SegmentedItem(
    val value: String,
    val label: String,
    val icon: ImageVector?,
    val isLabelHidden: Boolean,
    val enabled: Boolean,
)

private class SegmentedControlScopeImpl : SegmentedControlScope {
    val items = mutableListOf<SegmentedItem>()

    override fun item(
        value: String,
        label: String,
        icon: ImageVector?,
        isLabelHidden: Boolean,
        enabled: Boolean,
    ) {
        items += SegmentedItem(
            value = value,
            label = label,
            icon = icon,
            isLabelHidden = isLabelHidden,
            enabled = enabled,
        )
    }
}
