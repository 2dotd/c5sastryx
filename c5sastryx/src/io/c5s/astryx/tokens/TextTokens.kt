package io.c5s.astryx.tokens

/** Maps the Astryx `Text` type scale onto [TypographyKeyTokens]. */
internal object TextTokens {
    val Body = TypographyKeyTokens.Body
    val Large = TypographyKeyTokens.Large
    val Label = TypographyKeyTokens.Label
    val Supporting = TypographyKeyTokens.Supporting
    val Code = TypographyKeyTokens.Code
    val Display1 = TypographyKeyTokens.Display1
    val Display2 = TypographyKeyTokens.Display2
    val Display3 = TypographyKeyTokens.Display3

    val ColorPrimary = ColorSchemeKeyTokens.TextPrimary
    val ColorSecondary = ColorSchemeKeyTokens.TextSecondary
    val ColorDisabled = ColorSchemeKeyTokens.TextDisabled
    val ColorPlaceholder = ColorSchemeKeyTokens.TextSecondary
    val ColorAccent = ColorSchemeKeyTokens.TextAccent
}
