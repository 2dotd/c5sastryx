package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object MenuTokens {
    val ContainerColor = ColorSchemeKeyTokens.BackgroundPopover
    val ContentColor = ColorSchemeKeyTokens.TextPrimary
    val Shape = ShapeKeyTokens.Container
    val Padding = SpacingTokens.spacing1
    val Gap = SpacingTokens.spacing05
    val MaxHeight = 300.dp
    val ContextMinWidth = 160.dp
    val AnchorGap = SpacingTokens.spacing1

    val ItemShape = ShapeKeyTokens.Element
    val ItemPaddingInline = SpacingTokens.spacing2
    val ItemPaddingBlockSm = SpacingTokens.spacing1
    val ItemPaddingBlockMd = SpacingTokens.spacing15
    val ItemPaddingBlockLg = SpacingTokens.spacing2
    val ItemGap = SpacingTokens.spacing2
    val ItemIconSize = 16.dp
    val ItemLabelStyle = TypographyKeyTokens.Label
    val ItemDescriptionStyle = TypographyKeyTokens.Supporting
    val ItemIconColor = ColorSchemeKeyTokens.IconSecondary
    val ItemDescriptionColor = ColorSchemeKeyTokens.TextSecondary
    val ItemHoverColor = ColorSchemeKeyTokens.OverlayHover
    val ItemPressedColor = ColorSchemeKeyTokens.OverlayPressed
    val ItemDestructiveColor = ColorSchemeKeyTokens.TextError
    const val ItemDisabledAlpha = 0.5f

    val DividerColor = ColorSchemeKeyTokens.Border
    val DividerHeight = SizeTokens.borderWidth
    val DividerMarginBlock = SpacingTokens.spacing1

    val GroupHeadingStyle = TypographyKeyTokens.Supporting
    val GroupHeadingColor = ColorSchemeKeyTokens.TextSecondary
    val GroupHeadingPaddingInline = SpacingTokens.spacing2
    val GroupHeadingPaddingBlock = SpacingTokens.spacing1
}
