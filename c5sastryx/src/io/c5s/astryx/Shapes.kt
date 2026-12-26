package io.c5s.astryx

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import io.c5s.astryx.tokens.RadiusTokens
import io.c5s.astryx.tokens.ShapeKeyTokens
import io.c5s.astryx.tokens.ShapeToken

/**
 * The c5sastryx shape system: every Astryx radius token as a [Shape].
 *
 * Semantic levels: `inner` (nested bits) → `element` (buttons, inputs) → `container` (cards,
 * panels, dialogs) → `page` (page-level containers). `full` is the pill anchor; `dataKey` is the
 * small chart-legend corner.
 *
 * Components resolve shapes through [ShapeKeyTokens] + [fromToken] instead of hard-coded fields,
 * mirroring material3's `Shapes`.
 */
@Immutable
public data class Shapes(
    val none: Shape = RectangleShape,
    val inner: Shape = RoundedCornerShape(RadiusTokens.inner),
    val element: Shape = RoundedCornerShape(RadiusTokens.element),
    val container: Shape = RoundedCornerShape(RadiusTokens.container),
    val page: Shape = RoundedCornerShape(RadiusTokens.page),
    val chat: Shape = RoundedCornerShape(RadiusTokens.chat),
    val full: Shape = RoundedCornerShape(percent = 50),
    val dataKey: Shape = RoundedCornerShape(RadiusTokens.dataKey),
) {
    /** Corner radii per token, for components that need raw radii (concentric-radius math). */
    public val radii: Radii get() = Radii()
}

/** Raw corner radii mirroring [Shapes], for concentric-radius computation. */
@Immutable
public data class Radii(
    val none: CornerRadius = CornerRadius(0f),
    val inner: CornerRadius = CornerRadius(4f),
    val element: CornerRadius = CornerRadius(8f),
    val container: CornerRadius = CornerRadius(12f),
    val page: CornerRadius = CornerRadius(28f),
    val chat: CornerRadius = CornerRadius(12f),
    val dataKey: CornerRadius = CornerRadius(2f),
)

/** The shape scale at the call site's position — provided by [C5Theme]. */
internal val LocalShapes: ProvidableCompositionLocal<Shapes> =
    staticCompositionLocalOf { Shapes() }

/** Resolves [value] (one [ShapeKeyTokens] slot) against this scale. */
internal fun Shapes.fromToken(value: ShapeToken): Shape =
    when (value.id) {
        0 -> none
        1 -> inner
        2 -> element
        3 -> container
        4 -> page
        5 -> chat
        6 -> full
        7 -> dataKey
        else -> throw IllegalArgumentException("Unknown shape token ${value.id}")
    }

/** The shape this token resolves to in the current [C5Theme]. */
internal val ShapeToken.value: Shape
    @Composable @ReadOnlyComposable get() = C5Theme.shapes.fromToken(this)
