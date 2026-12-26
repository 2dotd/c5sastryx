package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import io.c5s.astryx.tokens.ItemTokens
import io.c5s.astryx.tokens.ShapeKeyTokens

/** Vertical density of [Item] rows. */
public enum class ItemDensity {
    Compact,
    Balanced,
    Spacious,
}

/** Vertical alignment of the start/end slots against the label block. */
public enum class ItemAlign {
    Center,
    Start,
    FirstLine,
}

/** How the label and description sit together. */
public enum class ItemLayout {
    Stacked,
    Inline,
}

/** Defaults for [Item] and [ListItem]. */
public object ItemDefaults {
    /** Item corner shape: the Astryx element radius (8dp). */
    public val shape: Shape
        @Composable @ReadOnlyComposable get() = ShapeKeyTokens.Element.value

    @Composable
    public fun colors(): ItemColors = ItemColors(
        labelColor = C5Theme.colorScheme.fromToken(ItemTokens.LabelColor),
        descriptionColor = C5Theme.colorScheme.fromToken(ItemTokens.DescriptionColor),
        highlightedColor = C5Theme.colorScheme.fromToken(ItemTokens.HighlightedBackground),
        selectedColor = C5Theme.colorScheme.fromToken(ItemTokens.SelectedBackground),
    )

    /** Inner padding for a row of the given [density]. */
    public fun paddingValues(density: ItemDensity): PaddingValues = when (density) {
        ItemDensity.Compact -> PaddingValues(
            horizontal = ItemTokens.PaddingInline,
            vertical = ItemTokens.PaddingBlockCompact,
        )
        ItemDensity.Balanced -> PaddingValues(
            horizontal = ItemTokens.PaddingInline,
            vertical = ItemTokens.PaddingBlockBalanced,
        )
        ItemDensity.Spacious -> PaddingValues(
            horizontal = ItemTokens.PaddingInlineSpacious,
            vertical = ItemTokens.PaddingBlockSpacious,
        )
    }
}

/** Resolved colors for [Item]. */
@Immutable
public data class ItemColors(
    val labelColor: Color,
    val descriptionColor: Color,
    val highlightedColor: Color,
    val selectedColor: Color,
) {
    /** Row background for the given state; transparent when neither selected nor highlighted. */
    public fun containerColor(selected: Boolean = false, highlighted: Boolean = false): Color = when {
        selected -> selectedColor
        highlighted -> highlightedColor
        else -> Color.Transparent
    }
}

/**
 * A single row: optional marker and start content, a label with optional description, and optional
 * end content. With [onClick] it becomes a clickable button row with hover/pressed indication;
 * [selected] paints the accent-muted background and [highlighted] the hover overlay.
 */
@Composable
public fun Item(
    label: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    startContent: (@Composable () -> Unit)? = null,
    endContent: (@Composable () -> Unit)? = null,
    marker: (@Composable () -> Unit)? = null,
    align: ItemAlign = ItemAlign.Center,
    density: ItemDensity = ItemDensity.Balanced,
    layout: ItemLayout = ItemLayout.Stacked,
    labelLines: Int = Int.MAX_VALUE,
    descriptionLines: Int = Int.MAX_VALUE,
    highlighted: Boolean = false,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    colors: ItemColors = ItemDefaults.colors(),
) {
    val isSelected = selected
    val shape = ItemDefaults.shape
    val background = colors.containerColor(selected = isSelected, highlighted = highlighted)
    val verticalAlignment = when (align) {
        ItemAlign.Center -> Alignment.CenterVertically
        ItemAlign.Start, ItemAlign.FirstLine -> Alignment.Top
    }
    val rowModifier = modifier
        .alpha(if (enabled) 1f else ItemTokens.DisabledAlpha)
        .background(color = background, shape = shape)
        .then(
            if (onClick != null) {
                Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            } else {
                Modifier
            },
        )
        .clip(shape)
        .semantics { if (isSelected) this.selected = true }
        .padding(ItemDefaults.paddingValues(density))
    Row(
        modifier = rowModifier,
        verticalAlignment = verticalAlignment,
        horizontalArrangement = Arrangement.spacedBy(ItemTokens.Gap),
    ) {
        if (marker != null) {
            marker()
        }
        if (startContent != null) {
            startContent()
        }
        ItemTextContent(
            label = label,
            description = description,
            layout = layout,
            labelLines = labelLines,
            descriptionLines = descriptionLines,
            colors = colors,
            modifier = Modifier.weight(1f),
        )
        if (endContent != null) {
            endContent()
        }
    }
}

@Composable
internal fun ItemTextContent(
    label: String,
    description: String?,
    layout: ItemLayout,
    labelLines: Int,
    descriptionLines: Int,
    colors: ItemColors,
    modifier: Modifier = Modifier,
) {
    when (layout) {
        ItemLayout.Stacked -> Column(modifier = modifier) {
            Text(
                text = label,
                style = ItemTokens.LabelStyle.value,
                color = colors.labelColor,
                maxLines = labelLines,
                overflow = TextOverflow.Ellipsis,
            )
            if (description != null) {
                Text(
                    text = description,
                    style = ItemTokens.DescriptionStyle.value,
                    color = colors.descriptionColor,
                    maxLines = descriptionLines,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        ItemLayout.Inline -> Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ItemTokens.InlineGap),
        ) {
            Text(
                text = label,
                style = ItemTokens.LabelStyle.value,
                color = colors.labelColor,
                maxLines = labelLines,
                overflow = TextOverflow.Ellipsis,
            )
            if (description != null) {
                Text(
                    text = description,
                    style = ItemTokens.DescriptionStyle.value,
                    color = colors.descriptionColor,
                    maxLines = descriptionLines,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
