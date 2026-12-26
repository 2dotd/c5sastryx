package io.c5s.astryx.tokens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.c5s.astryx.ShadowLayer

/**
 * Astryx elevation shadows (`--shadow-*`), light and dark variants.
 *
 * Levels encode stacking order, not shadow strength: `low` = in-flow but distinct, `med` =
 * floating over page content (popovers), `high` = over the whole UI (dialogs). Inset shadows are
 * input state rings (hover / selected / status), a separate concept from elevation.
 */
internal object ElevationTokens {

    private val black10 = Color(0x1A000000)
    private val black20 = Color(0x33000000)
    private val black30 = Color(0x4D000000)

    internal val lowLight: List<ShadowLayer> = listOf(
        ShadowLayer(black10, 0.dp, 1.dp, 1.dp),
        ShadowLayer(black10, 0.dp, 2.dp, 8.dp),
    )

    internal val lowDark: List<ShadowLayer> = listOf(
        ShadowLayer(black20, 0.dp, 1.dp, 1.dp),
        ShadowLayer(black20, 0.dp, 2.dp, 8.dp),
    )

    internal val medLight: List<ShadowLayer> = listOf(
        ShadowLayer(black10, 0.dp, 1.dp, 2.dp),
        ShadowLayer(black10, 0.dp, 2.dp, 12.dp),
    )

    internal val medDark: List<ShadowLayer> = listOf(
        ShadowLayer(black20, 0.dp, 1.dp, 2.dp),
        ShadowLayer(black20, 0.dp, 2.dp, 12.dp),
    )

    internal val highLight: List<ShadowLayer> = listOf(
        ShadowLayer(black10, 0.dp, 2.dp, 2.dp),
        ShadowLayer(black30, 0.dp, 8.dp, 24.dp),
    )

    internal val highDark: List<ShadowLayer> = listOf(
        ShadowLayer(black20, 0.dp, 2.dp, 2.dp),
        ShadowLayer(black30, 0.dp, 8.dp, 24.dp),
    )

    // ── Inset state rings (2px) ────────────────────────────────────────────

    /** `--shadow-inset-hover`: light rgba(5,54,89,0.15), dark rgba(223,226,229,0.2). */
    internal val insetHoverLight: Color = Color(0x26053659)
    internal val insetHoverDark: Color = Color(0x33DFE2E5)

    /** `--shadow-inset-selected`: rgba(1,113,227,0.5), same in both modes. */
    internal val insetSelected: Color = Color(0x800171E3)

    /** `--shadow-inset-success`: rgba(38,167,86,0.3). */
    internal val insetSuccess: Color = Color(0x4D26A756)

    /** `--shadow-inset-warning`: rgba(226,164,0,0.3). */
    internal val insetWarning: Color = Color(0x4DE2A400)

    /** `--shadow-inset-error`: rgba(227,25,59,0.3). */
    internal val insetError: Color = Color(0x4DE3193B)

    /** Ring width shared by every inset state ring. */
    internal val insetWidth: Dp = 2.dp
}
