package io.c5s.astryx.tokens

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Astryx control heights and border width (px → dp, 1:1).
 *
 * Control heights keep buttons, inputs and selectors consistent: use [elementSm]/[elementMd]/
 * [elementLg] instead of inventing heights.
 */
internal object SizeTokens {
    internal val elementSm: Dp = 28.dp
    internal val elementMd: Dp = 32.dp
    internal val elementLg: Dp = 36.dp

    /** Border width for cards and input borders (`--border-width`). */
    internal val borderWidth: Dp = 1.dp
}
