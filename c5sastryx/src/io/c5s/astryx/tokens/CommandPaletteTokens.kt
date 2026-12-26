package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object CommandPaletteTokens {
    val ContainerColor = ColorSchemeKeyTokens.BackgroundSurface
    val ContentColor = ColorSchemeKeyTokens.TextPrimary
    val ScrimColor = ColorSchemeKeyTokens.Overlay
    val Shape = ShapeKeyTokens.Container
    val Width = 640.dp
    val MaxHeight = 480.dp

    val InputPaddingInline = SpacingTokens.spacing4
    val InputPaddingBlock = SpacingTokens.spacing3
    val InputGap = SpacingTokens.spacing2
    val InputIconSize = 16.dp
    val InputIconColor = ColorSchemeKeyTokens.TextSecondary
    val InputTextStyle = TypographyKeyTokens.Body
    val InputHeight = 20.dp
    val PlaceholderColor = ColorSchemeKeyTokens.TextSecondary
    val DividerColor = ColorSchemeKeyTokens.Border
    val DividerHeight = SizeTokens.borderWidth

    val ListPadding = SpacingTokens.spacing1
    val ListGap = SpacingTokens.spacing05

    val ItemShape = ShapeKeyTokens.Inner
    val ItemPaddingInline = SpacingTokens.spacing3
    val ItemPaddingBlock = SpacingTokens.spacing2
    val ItemGap = SpacingTokens.spacing2
    val ItemIconSize = 16.dp
    val ItemIconColor = ColorSchemeKeyTokens.IconSecondary
    val ItemLabelStyle = TypographyKeyTokens.Label
    val ItemDescriptionStyle = TypographyKeyTokens.Supporting
    val ItemDescriptionColor = ColorSchemeKeyTokens.TextSecondary
    val ItemHighlightedBackground = ColorSchemeKeyTokens.OverlayHover
    val ItemSelectedBackground = ColorSchemeKeyTokens.AccentMuted
    const val ItemDisabledAlpha = 0.5f

    val GroupGap = SpacingTokens.spacing05
    val GroupPaddingBlock = SpacingTokens.spacing1
    val HeadingPaddingInline = SpacingTokens.spacing3
    val HeadingPaddingBlock = SpacingTokens.spacing1
    val HeadingStyle = TypographyKeyTokens.Supporting
    val HeadingColor = ColorSchemeKeyTokens.TextSecondary

    val EmptyPaddingBlock = SpacingTokens.spacing8
    val EmptyPaddingInline = SpacingTokens.spacing4
    val EmptyStyle = TypographyKeyTokens.Supporting
    val EmptyColor = ColorSchemeKeyTokens.TextSecondary

    val FooterGap = SpacingTokens.spacing4
    val FooterPaddingInline = SpacingTokens.spacing4
    val FooterPaddingBlock = SpacingTokens.spacing2
    val FooterStyle = TypographyKeyTokens.Supporting
    val FooterColor = ColorSchemeKeyTokens.TextSecondary
}
