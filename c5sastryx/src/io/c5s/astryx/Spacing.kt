package io.c5s.astryx

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.tokens.SpacingTokens

/**
 * The c5sastryx spacing system: every Astryx spacing step as a [Dp].
 *
 * Steps: 0, 0.5, 1, 1.5, 2 … 12 — the same numbers Astryx component props take (`gap={4}`).
 */
@Immutable
public data class Spacing(
    val spacing0: Dp = SpacingTokens.spacing0,
    val spacing05: Dp = SpacingTokens.spacing05,
    val spacing1: Dp = SpacingTokens.spacing1,
    val spacing15: Dp = SpacingTokens.spacing15,
    val spacing2: Dp = SpacingTokens.spacing2,
    val spacing3: Dp = SpacingTokens.spacing3,
    val spacing4: Dp = SpacingTokens.spacing4,
    val spacing5: Dp = SpacingTokens.spacing5,
    val spacing6: Dp = SpacingTokens.spacing6,
    val spacing7: Dp = SpacingTokens.spacing7,
    val spacing8: Dp = SpacingTokens.spacing8,
    val spacing9: Dp = SpacingTokens.spacing9,
    val spacing10: Dp = SpacingTokens.spacing10,
    val spacing11: Dp = SpacingTokens.spacing11,
    val spacing12: Dp = SpacingTokens.spacing12,
)

/** The spacing scale at the call site's position — provided by [C5Theme]. */
internal val LocalSpacing: ProvidableCompositionLocal<Spacing> =
    staticCompositionLocalOf { Spacing() }
