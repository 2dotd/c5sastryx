package io.c5s.astryx.tokens

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Astryx radius scale (px → dp, 1:1), a 4dp-based unit.
 *
 * Semantic levels: inner → element → container → page. [full] and [dataKey] are fixed anchors.
 */
internal object RadiusTokens {
    internal val none: Dp = 0.dp
    internal val inner: Dp = 4.dp
    internal val element: Dp = 8.dp
    internal val container: Dp = 12.dp
    internal val page: Dp = 28.dp
    internal val chat: Dp = 12.dp
    internal val full: Dp = 9999.dp
    internal val dataKey: Dp = 2.dp
}
