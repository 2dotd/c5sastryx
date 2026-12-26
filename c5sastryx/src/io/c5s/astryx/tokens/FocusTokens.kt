package io.c5s.astryx.tokens

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Astryx keyboard focus ring (`--focus-*`): a 2dp accent ring drawn 3dp off the element.
 *
 * The ring color resolves to the active scheme's `accent` at draw time; only geometry lives here.
 */
internal object FocusTokens {
    /** Ring stroke width (`--focus-width`). */
    internal val width: Dp = 2.dp

    /** Gap between the element edge and the ring (`--focus-offset`). */
    internal val offset: Dp = 3.dp
}
