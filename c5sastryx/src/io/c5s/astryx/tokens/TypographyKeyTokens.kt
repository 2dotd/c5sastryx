package io.c5s.astryx.tokens

import kotlin.jvm.JvmInline

/**
 * A stable identifier for one semantic entry of the [io.c5s.astryx.Typography] scale.
 *
 * Mirrors material3's generated `TypographyToken`: components store the token, never a raw
 * [TextStyle], and the active theme resolves it via `Typography.fromToken` or `value`.
 */
@JvmInline
internal value class TypographyToken(val id: Int)

/**
 * Every semantic Astryx type-scale slot, in [io.c5s.astryx.Typography] declaration order.
 *
 * Usage inside the module:
 * ```
 * val style = TypographyKeyTokens.Heading1.value   // @Composable
 * val body = typography.fromToken(TypographyKeyTokens.Body)
 * ```
 */
internal object TypographyKeyTokens {
    val Display1 = TypographyToken(0)
    val Display2 = TypographyToken(1)
    val Display3 = TypographyToken(2)
    val Heading1 = TypographyToken(3)
    val Heading2 = TypographyToken(4)
    val Heading3 = TypographyToken(5)
    val Heading4 = TypographyToken(6)
    val Heading5 = TypographyToken(7)
    val Heading6 = TypographyToken(8)
    val Body = TypographyToken(9)
    val Large = TypographyToken(10)
    val Label = TypographyToken(11)
    val Code = TypographyToken(12)
    val Supporting = TypographyToken(13)
}
