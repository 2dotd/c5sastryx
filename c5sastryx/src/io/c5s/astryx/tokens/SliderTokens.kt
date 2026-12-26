package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object SliderTokens {
    val TrackColor = ColorSchemeKeyTokens.Track
    val ActiveColor = ColorSchemeKeyTokens.Accent
    val ThumbColor = ColorSchemeKeyTokens.Accent
    val LabelColor = ColorSchemeKeyTokens.TextPrimary
    val DisabledLabelColor = ColorSchemeKeyTokens.TextDisabled
    val DescriptionColor = ColorSchemeKeyTokens.TextSecondary

    val TrackShape = ShapeKeyTokens.Full
    val ThumbShape = ShapeKeyTokens.Full
    val LabelStyle = TypographyKeyTokens.Body
    val DescriptionStyle = TypographyKeyTokens.Supporting
    val FieldLabelStyle = TypographyKeyTokens.Label

    val TrackHeight = 4.dp
    val ThumbSize = 20.dp
    val MinHeight = 20.dp
    val DefaultWidth = 240.dp

    val FieldGap = SpacingTokens.spacing2
    val LabelGap = SpacingTokens.spacing1
    val DisabledAlpha = 0.5f
}
