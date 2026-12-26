package io.c5s.astryx.tokens

import kotlin.jvm.JvmInline

/**
 * A stable identifier for one semantic entry of the [io.c5s.astryx.Shapes] scale.
 *
 * Mirrors material3's generated `ShapeToken`: components store the token, never a raw [Shape],
 * and the active theme resolves it via `Shapes.fromToken` or `value`.
 */
@JvmInline
internal value class ShapeToken(val id: Int)

/**
 * Every semantic Astryx radius slot, in [io.c5s.astryx.Shapes] declaration order.
 *
 * Usage inside the module:
 * ```
 * val corner = ShapeKeyTokens.Element.value   // @Composable
 * val shape = shapes.fromToken(ShapeKeyTokens.Container)
 * ```
 */
internal object ShapeKeyTokens {
    val None = ShapeToken(0)
    val Inner = ShapeToken(1)
    val Element = ShapeToken(2)
    val Container = ShapeToken(3)
    val Page = ShapeToken(4)
    val Chat = ShapeToken(5)
    val Full = ShapeToken(6)
    val DataKey = ShapeToken(7)
}
