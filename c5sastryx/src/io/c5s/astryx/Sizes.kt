package io.c5s.astryx

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.tokens.FocusTokens
import io.c5s.astryx.tokens.SizeTokens

/**
 * The c5sastryx control-size system: Astryx control heights, border width and focus-ring
 * geometry as [Dp] (px → dp, 1:1).
 *
 * Control heights keep buttons, inputs and selectors consistent: use [elementSm]/[elementMd]/
 * [elementLg] instead of inventing heights. The focus ring is a 2dp accent stroke drawn 3dp off
 * the element (its color resolves to the active scheme's `accent` at draw time).
 */
@Immutable
public data class Sizes(
    /** Small control height — 28dp. */
    val elementSm: Dp = SizeTokens.elementSm,

    /** Medium control height — 32dp; the default for buttons and inputs. */
    val elementMd: Dp = SizeTokens.elementMd,

    /** Large control height — 36dp. */
    val elementLg: Dp = SizeTokens.elementLg,

    /** Border width for cards and input borders (`--border-width`) — 1dp. */
    val borderWidth: Dp = SizeTokens.borderWidth,

    /** Keyboard focus ring stroke width (`--focus-width`) — 2dp. */
    val focusWidth: Dp = FocusTokens.width,

    /** Gap between the element edge and the focus ring (`--focus-offset`) — 3dp. */
    val focusOffset: Dp = FocusTokens.offset,
)

/** The control sizes at the call site's position — provided by [C5Theme]. */
internal val LocalSizes: ProvidableCompositionLocal<Sizes> =
    staticCompositionLocalOf { Sizes() }
