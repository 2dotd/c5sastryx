package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object CheckboxTokens {
    val CheckedContainerColor = ColorSchemeKeyTokens.Accent
    val CheckedContentColor = ColorSchemeKeyTokens.OnAccent
    val UncheckedContainerColor = ColorSchemeKeyTokens.BackgroundSurface
    val UncheckedBorderColor = ColorSchemeKeyTokens.BorderControl
    val DisabledContainerColor = ColorSchemeKeyTokens.BackgroundMuted
    val DisabledBorderColor = ColorSchemeKeyTokens.Border
    val LabelColor = ColorSchemeKeyTokens.TextPrimary
    val DisabledLabelColor = ColorSchemeKeyTokens.TextDisabled
    val DescriptionColor = ColorSchemeKeyTokens.TextSecondary

    val BoxShape = ShapeKeyTokens.Inner
    val RowShape = ShapeKeyTokens.Inner
    val LabelStyle = TypographyKeyTokens.Body
    val DescriptionStyle = TypographyKeyTokens.Supporting

    val BoxSizeSm = 20.dp
    val BoxSizeMd = 24.dp

    val Gap = SpacingTokens.spacing2
    val LabelGap = SpacingTokens.spacing1
    val ListGapCompact = SpacingTokens.spacing1
    val ListGapBalanced = SpacingTokens.spacing2
    val ListGapSpacious = SpacingTokens.spacing3
    val RowPaddingHorizontal = SpacingTokens.spacing1
    val RowPaddingVertical = SpacingTokens.spacing1
    val ListItemMinHeight = SpacingTokens.spacing8

    val CheckIconSizeSm = 12.dp
    val CheckIconSizeMd = 14.dp
    val IndeterminateBarWidthRatio = 0.6f
    val IndeterminateBarHeight = 2.dp
    val BorderWidth = SizeTokens.borderWidth
    val DisabledAlpha = 0.5f

    val SpinnerSizeSm = 10.dp
    val SpinnerSizeMd = 12.dp
    val SpinnerStroke = 2.dp

    val FieldLabelStyle = TypographyKeyTokens.Label
    val FieldGap = SpacingTokens.spacing2
}
