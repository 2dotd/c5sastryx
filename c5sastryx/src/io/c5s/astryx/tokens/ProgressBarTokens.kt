package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object ProgressBarTokens {
    val MinWidth = SpacingTokens.spacing12
    val Gap = SpacingTokens.spacing1
    val TrackHeight = SpacingTokens.spacing2
    val Radius = ShapeKeyTokens.Full
    val TrackColor = ColorSchemeKeyTokens.BackgroundMuted
    const val DisabledAlpha = 0.5f

    val AccentFill = ColorSchemeKeyTokens.Accent
    val SuccessFill = ColorSchemeKeyTokens.TextSuccess
    val WarningFill = ColorSchemeKeyTokens.TextWarning
    val ErrorFill = ColorSchemeKeyTokens.TextError
    val NeutralFill = ColorSchemeKeyTokens.TextSecondary

    val LabelStyle = TypographyKeyTokens.Body
    val LabelColor = ColorSchemeKeyTokens.TextPrimary
    val ValueColor = ColorSchemeKeyTokens.TextSecondary
    val DisabledColor = ColorSchemeKeyTokens.TextDisabled
}
