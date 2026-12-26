package io.c5s.astryx.tokens

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Astryx spacing scale (px → dp, 1:1).
 *
 * Steps: 0, 0.5, 1, 1.5, 2 … 12. Component `gap`/padding props in Astryx take the step number
 * (`gap={4}` → [spacing4]); keep that mapping here so code reads like the design system.
 */
internal object SpacingTokens {
    internal val spacing0: Dp = 0.dp
    internal val spacing05: Dp = 2.dp
    internal val spacing1: Dp = 4.dp
    internal val spacing15: Dp = 6.dp
    internal val spacing2: Dp = 8.dp
    internal val spacing3: Dp = 12.dp
    internal val spacing4: Dp = 16.dp
    internal val spacing5: Dp = 20.dp
    internal val spacing6: Dp = 24.dp
    internal val spacing7: Dp = 28.dp
    internal val spacing8: Dp = 32.dp
    internal val spacing9: Dp = 36.dp
    internal val spacing10: Dp = 40.dp
    internal val spacing11: Dp = 44.dp
    internal val spacing12: Dp = 48.dp
}
