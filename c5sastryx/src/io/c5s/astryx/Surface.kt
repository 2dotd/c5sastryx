package io.c5s.astryx

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/**
 * The base surface of the c5sastryx kit — the twin of material3's `Surface`.
 *
 * Draws [color] clipped to [shape], with an optional [border] and shadow, and provides
 * [contentColor] as [LocalContentColor] for its subtree so nested [Text] and icons stay legible.
 *
 * For the exact Astryx multi-layer shadows (`--shadow-low/med/high`) use [c5Elevation] on the
 * modifier instead of [shadowElevation]; [shadowElevation] is the simple single-shadow knob.
 */
@Composable
public fun Surface(
    modifier: Modifier = Modifier,
    shape: Shape = C5Theme.shapes.container,
    color: Color = C5Theme.colorScheme.backgroundCard,
    contentColor: Color = C5Theme.colorScheme.textPrimary,
    border: BorderStroke? = null,
    shadowElevation: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    val shadowColor = C5Theme.colorScheme.shadow
    Box(
        modifier
            .c5Surface(
                shape = shape,
                color = color,
                border = border,
                shadowElevation = shadowElevation,
                shadowColor = shadowColor,
            )
            .clip(shape),
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor, content = content)
    }
}

/**
 * A clickable [Surface] — the interactive twin of material3's `Surface(onClick)`.
 *
 * The hover/pressed overlay and focus ring come from [LocalIndication] (the Astryx
 * [C5OverlayIndication] provided by `C5Theme`); pass your own [indication] or an
 * [interactionSource] to control or observe the interaction.
 */
@Composable
public fun Surface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = C5Theme.shapes.container,
    color: Color = C5Theme.colorScheme.backgroundCard,
    contentColor: Color = C5Theme.colorScheme.textPrimary,
    border: BorderStroke? = null,
    shadowElevation: Dp = 0.dp,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable () -> Unit,
) {
    val resolvedInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    val shadowColor = C5Theme.colorScheme.shadow
    Box(
        modifier
            .c5Surface(
                shape = shape,
                color = color,
                border = border,
                shadowElevation = shadowElevation,
                shadowColor = shadowColor,
            )
            // clickable goes AFTER the background so the indication draws on top of it,
            // mirroring material3's Surface ordering.
            .clickable(
                interactionSource = resolvedInteractionSource,
                indication = indication,
                enabled = enabled,
                onClick = onClick,
            )
            .clip(shape),
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor, content = content)
    }
}

/** The shared background/border/shadow chain of every [Surface]. */
private fun Modifier.c5Surface(
    shape: Shape,
    color: Color,
    border: BorderStroke?,
    shadowElevation: Dp,
    shadowColor: Color,
): Modifier {
    return this
        .then(
            if (shadowElevation > 0.dp) {
                Modifier.shadow(
                    elevation = shadowElevation,
                    shape = shape,
                    clip = false,
                    ambientColor = shadowColor,
                    spotColor = shadowColor,
                )
            } else {
                Modifier
            },
        )
        .background(color = color, shape = shape)
        .then(border?.let { Modifier.border(it, shape) } ?: Modifier)
}

/**
 * Applies the exact Astryx elevation shadows ([Elevation]) for [level] with [shape].
 *
 * Prefer this over hand-written shadows: the level you pick encodes how far the surface sits
 * from the page (see [ElevationLevel]).
 */
@Composable
public fun Modifier.c5Elevation(
    level: ElevationLevel,
    shape: Shape = C5Theme.shapes.container,
): Modifier {
    val layers = C5Theme.elevation.layers(level)
    return layers.fold(this@c5Elevation) { acc, layer ->
        acc.dropShadow(
            shape = shape,
            shadow = Shadow(
                radius = layer.blur,
                color = layer.color,
                offset = DpOffset(layer.offsetX, layer.offsetY),
            ),
        )
    }
}
