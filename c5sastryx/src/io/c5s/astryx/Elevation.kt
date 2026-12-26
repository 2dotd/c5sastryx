package io.c5s.astryx

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.tokens.ElevationTokens

/** One shadow layer of an elevation token: color, offset and blur (px → dp, 1:1). */
public data class ShadowLayer(
    val color: Color,
    val offsetX: Dp,
    val offsetY: Dp,
    val blur: Dp,
)

/** Which elevation a surface sits at. Mirrors Astryx's `elevation` prop scale. */
public enum class ElevationLevel {
    /** Flat, embedded in the surface; the default for every surface except ChatComposer. */
    None,

    /** In the page flow but distinct: raised cards, chat composers. */
    Low,

    /** Floating over page content: popovers, floating banners, FABs. */
    Med,

    /** Over the whole UI: dialogs, full-screen overlays. */
    High,
}

/**
 * The c5sastryx elevation system: the `--shadow-low/med/high` layers plus the inset state rings.
 *
 * Choose a level by how far the surface sits from the page, never by shadow taste. Inset rings
 * (hover / selected / status) are a separate concept used by input state drawing.
 */
@Immutable
public data class Elevation(
    val low: List<ShadowLayer> = ElevationTokens.lowLight,
    val med: List<ShadowLayer> = ElevationTokens.medLight,
    val high: List<ShadowLayer> = ElevationTokens.highLight,
    val insetHover: Color = ElevationTokens.insetHoverLight,
    val insetSelected: Color = ElevationTokens.insetSelected,
    val insetSuccess: Color = ElevationTokens.insetSuccess,
    val insetWarning: Color = ElevationTokens.insetWarning,
    val insetError: Color = ElevationTokens.insetError,
) {
    /** The shadow layers for [level]; empty for [ElevationLevel.None]. */
    public fun layers(level: ElevationLevel): List<ShadowLayer> = when (level) {
        ElevationLevel.None -> emptyList()
        ElevationLevel.Low -> low
        ElevationLevel.Med -> med
        ElevationLevel.High -> high
    }

    public companion object {
        /** The light-mode elevation set (Astryx defaults). */
        public fun light(): Elevation = Elevation()

        /** The dark-mode elevation set: deeper shadow colors, lighter hover ring. */
        public fun dark(): Elevation = Elevation(
            low = ElevationTokens.lowDark,
            med = ElevationTokens.medDark,
            high = ElevationTokens.highDark,
            insetHover = ElevationTokens.insetHoverDark,
        )
    }
}

/** The elevation set at the call site's position — provided by [C5Theme]. */
internal val LocalElevation: ProvidableCompositionLocal<Elevation> =
    staticCompositionLocalOf { Elevation.light() }
