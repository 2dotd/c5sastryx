package io.c5s.astryx

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import io.c5s.astryx.resources.Res
import io.c5s.astryx.resources.inter_bold
import io.c5s.astryx.resources.inter_medium
import io.c5s.astryx.resources.inter_regular
import io.c5s.astryx.resources.inter_semibold
import io.c5s.astryx.resources.jetbrains_mono_regular
import io.c5s.astryx.tokens.TypeScaleTokens
import io.c5s.astryx.tokens.TypographyKeyTokens
import io.c5s.astryx.tokens.TypographyToken
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.Font

/**
 * The c5sastryx type system: every Astryx semantic type-scale token as a [TextStyle].
 *
 * Sizes are px→sp (1:1), line heights resolve from each entry's leading multiplier, weights come
 * from `--font-weight-*`. [C5Theme] loads the embedded Inter and JetBrains Mono fonts and provides
 * the resulting scale; the no-arg constructor keeps platform fallbacks for direct construction.
 * Colors are intentionally left unset — text takes `LocalContentColor`.
 *
 * Components resolve styles through [TypographyKeyTokens] + [fromToken] instead of hard-coded
 * fields, mirroring material3's `Typography`.
 */
@Immutable
public data class Typography(
    val display1: TextStyle = textStyle(TypeScaleTokens.TypeScale.display1),
    val display2: TextStyle = textStyle(TypeScaleTokens.TypeScale.display2),
    val display3: TextStyle = textStyle(TypeScaleTokens.TypeScale.display3),
    val heading1: TextStyle = textStyle(TypeScaleTokens.TypeScale.heading1),
    val heading2: TextStyle = textStyle(TypeScaleTokens.TypeScale.heading2),
    val heading3: TextStyle = textStyle(TypeScaleTokens.TypeScale.heading3),
    val heading4: TextStyle = textStyle(TypeScaleTokens.TypeScale.heading4),
    val heading5: TextStyle = textStyle(TypeScaleTokens.TypeScale.heading5),
    val heading6: TextStyle = textStyle(TypeScaleTokens.TypeScale.heading6),
    val body: TextStyle = textStyle(TypeScaleTokens.TypeScale.body),
    val large: TextStyle = textStyle(TypeScaleTokens.TypeScale.large),
    val label: TextStyle = textStyle(TypeScaleTokens.TypeScale.label),
    val code: TextStyle = textStyle(TypeScaleTokens.TypeScale.code, FontFamily.Monospace),
    val supporting: TextStyle = textStyle(TypeScaleTokens.TypeScale.supporting),
) {
    /** Builds the scale with [fontFamily] for body/heading text and [codeFontFamily] for code. */
    public constructor(fontFamily: FontFamily, codeFontFamily: FontFamily) : this(
        display1 = textStyle(TypeScaleTokens.TypeScale.display1, fontFamily),
        display2 = textStyle(TypeScaleTokens.TypeScale.display2, fontFamily),
        display3 = textStyle(TypeScaleTokens.TypeScale.display3, fontFamily),
        heading1 = textStyle(TypeScaleTokens.TypeScale.heading1, fontFamily),
        heading2 = textStyle(TypeScaleTokens.TypeScale.heading2, fontFamily),
        heading3 = textStyle(TypeScaleTokens.TypeScale.heading3, fontFamily),
        heading4 = textStyle(TypeScaleTokens.TypeScale.heading4, fontFamily),
        heading5 = textStyle(TypeScaleTokens.TypeScale.heading5, fontFamily),
        heading6 = textStyle(TypeScaleTokens.TypeScale.heading6, fontFamily),
        body = textStyle(TypeScaleTokens.TypeScale.body, fontFamily),
        large = textStyle(TypeScaleTokens.TypeScale.large, fontFamily),
        label = textStyle(TypeScaleTokens.TypeScale.label, fontFamily),
        code = textStyle(TypeScaleTokens.TypeScale.code, codeFontFamily),
        supporting = textStyle(TypeScaleTokens.TypeScale.supporting, fontFamily),
    )
}

/** The type scale at the call site's position — provided by [C5Theme]. */
internal val LocalTypography: ProvidableCompositionLocal<Typography?> =
    staticCompositionLocalOf { null }

/** Loads the embedded Inter (400/500/600/700) and JetBrains Mono (400) families. */
@Composable
internal fun rememberDefaultTypography(): Typography {
    val interRegular = Font(Res.font.inter_regular, FontWeight(400))
    val interMedium = Font(Res.font.inter_medium, FontWeight(500))
    val interSemiBold = Font(Res.font.inter_semibold, FontWeight(600))
    val interBold = Font(Res.font.inter_bold, FontWeight(700))
    val monoRegular = Font(Res.font.jetbrains_mono_regular, FontWeight(400))
    val sans = remember(interRegular, interMedium, interSemiBold, interBold) {
        FontFamily(interRegular, interMedium, interSemiBold, interBold)
    }
    val mono = remember(monoRegular) { FontFamily(monoRegular) }
    return remember(sans, mono) { Typography(fontFamily = sans, codeFontFamily = mono) }
}

/** Resolves [value] (one [TypographyKeyTokens] slot) against this scale. */
internal fun Typography.fromToken(value: TypographyToken): TextStyle =
    when (value.id) {
        0 -> display1
        1 -> display2
        2 -> display3
        3 -> heading1
        4 -> heading2
        5 -> heading3
        6 -> heading4
        7 -> heading5
        8 -> heading6
        9 -> body
        10 -> large
        11 -> label
        12 -> code
        13 -> supporting
        else -> throw IllegalArgumentException("Unknown typography token ${value.id}")
    }

/** The text style this token resolves to in the current [C5Theme]. */
internal val TypographyToken.value: TextStyle
    @Composable @ReadOnlyComposable get() = C5Theme.typography.fromToken(this)

/** Resolves one [TypeScaleTokens.TypeStyle] entry to a [TextStyle]. */
internal fun textStyle(
    entry: TypeScaleTokens.TypeStyle,
    fontFamily: FontFamily = FontFamily.SansSerif,
): TextStyle = TextStyle(
    fontFamily = fontFamily,
    fontWeight = FontWeight(entry.weight),
    fontSize = entry.size.sp,
    lineHeight = (entry.size * entry.leading).roundToInt().sp,
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None,
    ),
)
