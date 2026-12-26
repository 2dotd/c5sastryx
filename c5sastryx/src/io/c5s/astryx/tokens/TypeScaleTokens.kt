package io.c5s.astryx.tokens

/**
 * Astryx typography tokens (px → sp, 1:1).
 *
 * Three layers, exactly like Astryx:
 * - [FontSizes]: the geometric scale `round(14 × 1.2^step)`, base 14.
 * - [FontWeights]: normal / medium / semibold / bold.
 * - [TypeScale]: the semantic tokens (headings, body, labels, code, display) that reference the
 *   two layers above. [TypeStyle.leading] is a multiplier; themes resolve it to a line height.
 */
internal object TypeScaleTokens {

    /** One semantic type-scale entry: size in px, weight, leading multiplier. */
    internal data class TypeStyle(
        val size: Int,
        val weight: Int,
        val leading: Double,
    )

    /** `--font-size-*`: geometric scale, base 14px. */
    internal object FontSizes {
        internal val font4xs: Int = 6
        internal val font3xs: Int = 7
        internal val font2xs: Int = 8
        internal val fontXs: Int = 10
        internal val fontSm: Int = 12
        internal val fontBase: Int = 14
        internal val fontLg: Int = 17
        internal val fontXl: Int = 20
        internal val font2xl: Int = 24
        internal val font3xl: Int = 29
        internal val font4xl: Int = 35
        internal val font5xl: Int = 42
    }

    /** `--font-weight-*`. */
    internal object FontWeights {
        internal const val NORMAL: Int = 400
        internal const val MEDIUM: Int = 500
        internal const val SEMIBOLD: Int = 600
        internal const val BOLD: Int = 700
    }

    /** `--text-*`: semantic type scale. */
    internal object TypeScale {
        internal val heading1: TypeStyle = TypeStyle(24, FontWeights.SEMIBOLD, 1.3333)
        internal val heading2: TypeStyle = TypeStyle(20, FontWeights.SEMIBOLD, 1.4)
        internal val heading3: TypeStyle = TypeStyle(17, FontWeights.SEMIBOLD, 1.4118)
        internal val heading4: TypeStyle = TypeStyle(14, FontWeights.SEMIBOLD, 1.4286)
        internal val heading5: TypeStyle = TypeStyle(12, FontWeights.SEMIBOLD, 1.6667)
        internal val heading6: TypeStyle = TypeStyle(10, FontWeights.SEMIBOLD, 1.6)
        internal val body: TypeStyle = TypeStyle(14, FontWeights.NORMAL, 1.4286)
        internal val large: TypeStyle = TypeStyle(17, FontWeights.SEMIBOLD, 1.4118)
        internal val label: TypeStyle = TypeStyle(14, FontWeights.MEDIUM, 1.4286)
        internal val code: TypeStyle = TypeStyle(14, FontWeights.NORMAL, 1.4286)
        internal val supporting: TypeStyle = TypeStyle(12, FontWeights.NORMAL, 1.6667)
        internal val display1: TypeStyle = TypeStyle(42, FontWeights.NORMAL, 1.2381)
        internal val display2: TypeStyle = TypeStyle(35, FontWeights.NORMAL, 1.2571)
        internal val display3: TypeStyle = TypeStyle(29, FontWeights.NORMAL, 1.2414)
    }
}
