package io.c5s.astryx.tokens

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

internal object CitationTokens {
    val LabelStyle = TypographyKeyTokens.Supporting
    val LabelColor = ColorSchemeKeyTokens.TextSecondary
    val LabelHoverColor = ColorSchemeKeyTokens.TextPrimary
    val LabelShape = ShapeKeyTokens.Element
    val LabelMinHeight = SpacingTokens.spacing5
    val LabelPaddingInline = SpacingTokens.spacing2
    val LabelPaddingInlineWithIcon = SpacingTokens.spacing05
    val LabelMarginInlineStart = SpacingTokens.spacing05
    val LabelGap = SpacingTokens.spacing1
    val LabelMaxWidth = 180.dp

    val BorderWidth = SizeTokens.borderWidth
    val BorderColor = ColorSchemeKeyTokens.Border
    val HoverBackground = ColorSchemeKeyTokens.OverlayHover

    val IconWrapSize = SpacingTokens.spacing4
    val IconSize = SpacingTokens.spacing3
    val IconWrapBackground = ColorSchemeKeyTokens.BackgroundSurface
    val IconWrapBorder = ColorSchemeKeyTokens.Border
    val IconColor = ColorSchemeKeyTokens.IconSecondary

    val NumberStyle = TypographyKeyTokens.Supporting
    val NumberWeight = FontWeight(TypeScaleTokens.FontWeights.SEMIBOLD)
    val NumberColor = ColorSchemeKeyTokens.TextSecondary
    val NumberBackground = ColorSchemeKeyTokens.AccentMuted
    val NumberHoverBackground = ColorSchemeKeyTokens.OverlayHover
    val NumberShape = ShapeKeyTokens.Full
    val NumberMinWidth = SpacingTokens.spacing5
    val NumberPaddingInline = SpacingTokens.spacing1
}
