package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object SegmentedControlTokens {
    val TrackColor = ColorSchemeKeyTokens.Neutral
    val SelectedContainerColor = ColorSchemeKeyTokens.BackgroundSurface
    val SelectedContentColor = ColorSchemeKeyTokens.TextPrimary
    val UnselectedContentColor = ColorSchemeKeyTokens.TextSecondary

    val TrackShape = ShapeKeyTokens.Element
    val ItemShape = ShapeKeyTokens.Inner

    val TrackPadding = SpacingTokens.spacing05
    val Gap = SpacingTokens.spacing05
    val ContentGap = SpacingTokens.spacing15

    val HeightSm = SizeTokens.elementSm
    val HeightMd = SizeTokens.elementMd
    val HeightLg = SizeTokens.elementLg
    val ItemHeightSm = SizeTokens.elementSm - SpacingTokens.spacing1
    val ItemHeightMd = SizeTokens.elementMd - SpacingTokens.spacing1
    val ItemHeightLg = SizeTokens.elementLg - SpacingTokens.spacing1

    val ItemPaddingHorizontalSm = SpacingTokens.spacing2
    val ItemPaddingHorizontal = SpacingTokens.spacing3

    val LabelStyleSm = TypographyKeyTokens.Supporting
    val LabelStyle = TypographyKeyTokens.Label

    val SelectedFontWeight: Int = 600
    val UnselectedFontWeight: Int = 400

    val IconSizeSm = 12.dp
    val IconSizeMd = 16.dp
    val IconSizeLg = 20.dp

    val DisabledAlpha: Float = 0.5f
}
