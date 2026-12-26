package io.c5s.astryx.tokens

internal object ItemTokens {
    val Shape = ShapeKeyTokens.Element

    val Gap = SpacingTokens.spacing2
    val InlineGap = SpacingTokens.spacing1
    val PaddingInline = SpacingTokens.spacing2
    val PaddingInlineSpacious = SpacingTokens.spacing3
    val PaddingBlockCompact = SpacingTokens.spacing1
    val PaddingBlockBalanced = SpacingTokens.spacing2
    val PaddingBlockSpacious = SpacingTokens.spacing3

    val LabelStyle = TypographyKeyTokens.Body
    val DescriptionStyle = TypographyKeyTokens.Supporting
    val LabelColor = ColorSchemeKeyTokens.TextPrimary
    val DescriptionColor = ColorSchemeKeyTokens.TextSecondary

    val HighlightedBackground = ColorSchemeKeyTokens.OverlayHover
    val SelectedBackground = ColorSchemeKeyTokens.AccentMuted

    val DisabledAlpha = 0.5f
}
