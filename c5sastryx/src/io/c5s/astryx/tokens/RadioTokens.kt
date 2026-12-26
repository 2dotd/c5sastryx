package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object RadioTokens {
    val CheckedContainerColor = ColorSchemeKeyTokens.Accent
    val CheckedContentColor = ColorSchemeKeyTokens.OnAccent
    val UncheckedContainerColor = ColorSchemeKeyTokens.BackgroundSurface
    val UncheckedBorderColor = ColorSchemeKeyTokens.BorderControl
    val DisabledContainerColor = ColorSchemeKeyTokens.BackgroundMuted
    val DisabledBorderColor = ColorSchemeKeyTokens.Border
    val LabelColor = ColorSchemeKeyTokens.TextPrimary
    val DisabledLabelColor = ColorSchemeKeyTokens.TextDisabled
    val DescriptionColor = ColorSchemeKeyTokens.TextSecondary

    val CircleShape = ShapeKeyTokens.Full
    val RowShape = ShapeKeyTokens.Inner
    val LabelStyle = TypographyKeyTokens.Body
    val DescriptionStyle = TypographyKeyTokens.Supporting
    val FieldLabelStyle = TypographyKeyTokens.Label

    val SizeSm = 20.dp
    val SizeMd = 24.dp
    val DotSizeSm = 9.dp
    val DotSizeMd = 11.dp

    val BorderWidth = SizeTokens.borderWidth
    val DisabledAlpha = 0.5f

    val Gap = SpacingTokens.spacing2
    val LabelGap = SpacingTokens.spacing1
    val FieldGap = SpacingTokens.spacing2
    val ListGapCompact = SpacingTokens.spacing1
    val ListGapBalanced = SpacingTokens.spacing2
    val ListGapSpacious = SpacingTokens.spacing3
    val HorizontalGap = SpacingTokens.spacing4
    val RowPaddingHorizontal = SpacingTokens.spacing1
    val RowPaddingVertical = SpacingTokens.spacing1
    val ListItemMinHeight = SpacingTokens.spacing8
}
