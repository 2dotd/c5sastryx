package io.c5s.astryx.tokens

internal object MarkdownTokens {
    val BlockGap = SpacingTokens.spacing4
    val CompactBlockGap = SpacingTokens.spacing2
    val NestedGap = SpacingTokens.spacing2
    val CompactNestedGap = SpacingTokens.spacing1

    val BodyStyle = TypographyKeyTokens.Body
    val BodyColor = ColorSchemeKeyTokens.TextPrimary
    val MutedColor = ColorSchemeKeyTokens.TextSecondary

    val LinkColor = ColorSchemeKeyTokens.TextAccent
    val InlineCodeBackground = ColorSchemeKeyTokens.BackgroundMuted
    val InlineCodeColor = ColorSchemeKeyTokens.TextPrimary

    val ListGap = SpacingTokens.spacing2
    val CompactListGap = SpacingTokens.spacing1
    val ListMarkerMinWidth = SpacingTokens.spacing6
    val ListMarkerGap = SpacingTokens.spacing2
    val ListBullet = "\u2022"

    val TaskMarkerSize = SpacingTokens.spacing4
    val TaskMarkerShape = ShapeKeyTokens.Element
    val TaskBorderColor = ColorSchemeKeyTokens.Border
    val TaskBorderWidth = SizeTokens.borderWidth
    val TaskCheckedBackground = ColorSchemeKeyTokens.Accent
    val TaskCheckColor = ColorSchemeKeyTokens.OnAccent
    val TaskCheckIconSize = SpacingTokens.spacing3
    val TaskMarkerTop = SpacingTokens.spacing05

    val CitationStyle = TypographyKeyTokens.Supporting
    val CitationLabelColor = ColorSchemeKeyTokens.TextSecondary
    val CitationLabelBackground = ColorSchemeKeyTokens.BackgroundSurface
    val CitationNumberColor = ColorSchemeKeyTokens.TextSecondary
    val CitationNumberBackground = ColorSchemeKeyTokens.AccentMuted
    val CitationWeight = 600

    val ImageBackground = ColorSchemeKeyTokens.BackgroundMuted
    val ImageColor = ColorSchemeKeyTokens.TextSecondary
    val ImagePadding = SpacingTokens.spacing3
    val ImageShape = ShapeKeyTokens.Element
    val ImageTextStyle = TypographyKeyTokens.Supporting
    val ImageFallbackStyle = TypographyKeyTokens.Body

    val TableMinColumnWeight: Float = 1f
    val TableMaxColumnWeight: Float = 40f
}
