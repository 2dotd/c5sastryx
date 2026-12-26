package io.c5s.astryx

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.tokens.CardTokens
import io.c5s.astryx.tokens.ColorToken
import io.c5s.astryx.tokens.ShapeKeyTokens

/** Card background variant: `default` (bordered), `transparent`, `muted` and the palette tints. */
public enum class CardVariant {
    Default,
    Transparent,
    Muted,
    Blue,
    Cyan,
    Gray,
    Green,
    Orange,
    Pink,
    Purple,
    Red,
    Teal,
    Yellow,
}

/** Defaults for the Card family. */
public object CardDefaults {
    /** Default inner padding (spacing step 4 = 16dp). */
    public val padding: Dp = CardTokens.Padding

    /** Card corner shape: the Astryx container radius (12dp). */
    public val shape: Shape
        @Composable @ReadOnlyComposable get() = ShapeKeyTokens.Container.value

    /** Resolves the colors for [variant]. Only [CardVariant.Default] draws a border. */
    @Composable
    public fun colors(variant: CardVariant = CardVariant.Default): CardColors = CardColors(
        containerColor = containerColor(variant),
        contentColor = C5Theme.colorScheme.fromToken(CardTokens.ContentColor),
        borderColor = C5Theme.colorScheme.fromToken(CardTokens.BorderColor),
    )

    /** Border color a bordered card emphasizes to on hover. */
    @Composable
    public fun emphasizedBorderColor(): Color =
        C5Theme.colorScheme.fromToken(CardTokens.BorderColorHover)

    /** Border and selection-ring color for a selected [SelectableCard]. */
    @Composable
    public fun selectedBorderColor(variant: CardVariant = CardVariant.Default): Color =
        C5Theme.colorScheme.fromToken(selectedToken(variant))

    @Composable
    private fun containerColor(variant: CardVariant): Color = when (variant) {
        CardVariant.Default -> C5Theme.colorScheme.fromToken(CardTokens.Background)
        CardVariant.Transparent -> Color.Transparent
        CardVariant.Muted -> C5Theme.colorScheme.fromToken(CardTokens.BackgroundMuted)
        CardVariant.Blue -> C5Theme.colorScheme.fromToken(CardTokens.BackgroundBlue)
        CardVariant.Cyan -> C5Theme.colorScheme.fromToken(CardTokens.BackgroundCyan)
        CardVariant.Gray -> C5Theme.colorScheme.fromToken(CardTokens.BackgroundGray)
        CardVariant.Green -> C5Theme.colorScheme.fromToken(CardTokens.BackgroundGreen)
        CardVariant.Orange -> C5Theme.colorScheme.fromToken(CardTokens.BackgroundOrange)
        CardVariant.Pink -> C5Theme.colorScheme.fromToken(CardTokens.BackgroundPink)
        CardVariant.Purple -> C5Theme.colorScheme.fromToken(CardTokens.BackgroundPurple)
        CardVariant.Red -> C5Theme.colorScheme.fromToken(CardTokens.BackgroundRed)
        CardVariant.Teal -> C5Theme.colorScheme.fromToken(CardTokens.BackgroundTeal)
        CardVariant.Yellow -> C5Theme.colorScheme.fromToken(CardTokens.BackgroundYellow)
    }

    private fun selectedToken(variant: CardVariant): ColorToken = when (variant) {
        CardVariant.Blue -> CardTokens.SelectedBorderBlue
        CardVariant.Cyan -> CardTokens.SelectedBorderCyan
        CardVariant.Gray -> CardTokens.SelectedBorderGray
        CardVariant.Green -> CardTokens.SelectedBorderGreen
        CardVariant.Orange -> CardTokens.SelectedBorderOrange
        CardVariant.Pink -> CardTokens.SelectedBorderPink
        CardVariant.Purple -> CardTokens.SelectedBorderPurple
        CardVariant.Red -> CardTokens.SelectedBorderRed
        CardVariant.Teal -> CardTokens.SelectedBorderTeal
        CardVariant.Yellow -> CardTokens.SelectedBorderYellow
        CardVariant.Default, CardVariant.Transparent, CardVariant.Muted -> CardTokens.SelectedBorder
    }
}

/** Resolved colors for a [Card] variant. */
@Immutable
public data class CardColors(
    val containerColor: Color,
    val contentColor: Color,
    val borderColor: Color,
)

/**
 * A bordered container for a discrete, self-contained item.
 *
 * Only [CardVariant.Default] draws the 1dp border; the border is drawn inside the padding so the
 * total inset (border + padding) equals [padding] for every variant. Raise the card with
 * [elevation] only when it needs to float above surrounding content.
 */
@Composable
public fun Card(
    modifier: Modifier = Modifier,
    variant: CardVariant = CardVariant.Default,
    elevation: ElevationLevel = ElevationLevel.None,
    padding: Dp = CardDefaults.padding,
    content: @Composable () -> Unit,
) {
    val colors = CardDefaults.colors(variant)
    val shape = CardDefaults.shape
    val borderWidth = C5Theme.sizes.borderWidth
    val hasBorder = variant == CardVariant.Default
    Surface(
        modifier = modifier.c5Elevation(elevation, shape),
        shape = shape,
        color = colors.containerColor,
        contentColor = colors.contentColor,
        border = if (hasBorder) BorderStroke(borderWidth, colors.borderColor) else null,
    ) {
        Box(modifier = Modifier.padding(contentPadding(padding))) {
            content()
        }
    }
}

/**
 * An interactive card for navigation or a single action.
 *
 * Hover and pressed overlays come from [LocalIndication]; a bordered card emphasizes its border on
 * hover. Disabled cards dim to 50% and ignore clicks.
 */
@Composable
public fun ClickableCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: CardVariant = CardVariant.Default,
    elevation: ElevationLevel = ElevationLevel.None,
    padding: Dp = CardDefaults.padding,
    label: String? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val colors = CardDefaults.colors(variant)
    val shape = CardDefaults.shape
    val borderWidth = C5Theme.sizes.borderWidth
    val hasBorder = variant == CardVariant.Default
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val emphasizedBorder = CardDefaults.emphasizedBorderColor()
    val motion = C5Theme.motionScheme
    val hoverFraction by animateFloatAsState(
        targetValue = if (hasBorder && enabled && hovered) 1f else 0f,
        animationSpec = tween(durationMillis = motion.durationFast, easing = motion.easeStandard),
        label = "CardBorderHover",
    )
    val borderColor = lerp(colors.borderColor, emphasizedBorder, hoverFraction)
    Surface(
        onClick = onClick,
        modifier = modifier
            .alpha(if (enabled) 1f else CardTokens.DisabledAlpha)
            .c5Elevation(elevation, shape)
            .then(
                if (label != null) {
                    Modifier.semantics { contentDescription = label }
                } else {
                    Modifier
                },
            ),
        enabled = enabled,
        shape = shape,
        color = colors.containerColor,
        contentColor = colors.contentColor,
        border = if (hasBorder) BorderStroke(borderWidth, borderColor) else null,
        interactionSource = source,
    ) {
        Box(modifier = Modifier.padding(contentPadding(padding))) {
            content()
        }
    }
}

/**
 * A card that toggles between selected and unselected states with an accent border and a 2dp
 * inset selection ring. Exposes checkbox semantics (`Role.Checkbox`, selected state).
 */
@Composable
public fun SelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
    variant: CardVariant = CardVariant.Default,
    elevation: ElevationLevel = ElevationLevel.None,
    padding: Dp = CardDefaults.padding,
    interactionSource: MutableInteractionSource? = null,
    indicator: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = CardDefaults.colors(variant)
    val shape = CardDefaults.shape
    val borderWidth = C5Theme.sizes.borderWidth
    val hasBorder = variant == CardVariant.Default
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val isSelected = selected
    val selectedColor = CardDefaults.selectedBorderColor(variant)
    val emphasizedBorder = CardDefaults.emphasizedBorderColor()
    val motion = C5Theme.motionScheme
    val hoverFraction by animateFloatAsState(
        targetValue = if (hasBorder && enabled && hovered && !isSelected) 1f else 0f,
        animationSpec = tween(durationMillis = motion.durationFast, easing = motion.easeStandard),
        label = "CardBorderHover",
    )
    val restingBorder = if (isSelected) selectedColor else colors.borderColor
    val borderColor = lerp(restingBorder, emphasizedBorder, hoverFraction)
    val contentPadding = contentPadding(padding)
    Surface(
        onClick = onClick,
        modifier = modifier
            .alpha(if (enabled) 1f else CardTokens.DisabledAlpha)
            .c5Elevation(elevation, shape)
            .c5InsetRing(
                visible = isSelected,
                color = selectedColor,
                width = CardTokens.RingWidth,
                shape = shape,
            )
            .semantics {
                role = Role.Checkbox
                this.selected = isSelected
                if (label != null) contentDescription = label
            },
        enabled = enabled,
        shape = shape,
        color = colors.containerColor,
        contentColor = colors.contentColor,
        border = if (hasBorder) BorderStroke(borderWidth, borderColor) else null,
        interactionSource = source,
    ) {
        if (indicator != null) {
            Row(
                modifier = Modifier.padding(contentPadding),
                horizontalArrangement = Arrangement.spacedBy(CardTokens.IndicatorGap),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier.sizeIn(
                        minWidth = CardTokens.IndicatorMinSize,
                        minHeight = CardTokens.IndicatorMinSize,
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    indicator()
                }
                Box(modifier = Modifier.weight(1f)) {
                    content()
                }
            }
        } else {
            Box(modifier = Modifier.padding(contentPadding)) {
                content()
            }
        }
    }
}

private fun contentPadding(padding: Dp): Dp =
    // Surface draws the border as an overlay (it takes no layout space), so keep the full padding
    // to get the Astryx total inset of 16dp from the card edge (1dp border + 15dp gap).
    padding.coerceAtLeast(CardTokens.Zero)

private fun Modifier.c5InsetRing(
    visible: Boolean,
    color: Color,
    width: Dp,
    shape: Shape,
): Modifier = if (!visible) {
    this
} else {
    drawWithContent {
        drawContent()
        val stroke = width.toPx()
        val outline = shape.createOutline(
            size = Size(
                (size.width - stroke).coerceAtLeast(1f),
                (size.height - stroke).coerceAtLeast(1f),
            ),
            layoutDirection = layoutDirection,
            density = this,
        )
        translate(left = stroke / 2f, top = stroke / 2f) {
            drawOutline(outline, color = color, style = Stroke(width = stroke))
        }
    }
}
