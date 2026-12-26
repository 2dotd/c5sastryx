package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object CodeBlockTokens {
    val ContainerShape = ShapeKeyTokens.Element
    val Background = ColorSchemeKeyTokens.BackgroundMuted
    val BorderColor = ColorSchemeKeyTokens.Border
    val HeaderPaddingInline = SpacingTokens.spacing4
    val HeaderPaddingBlock = SpacingTokens.spacing2
    val HeaderTitleColor = ColorSchemeKeyTokens.TextSecondary
    val HeaderTitleStyle = TypographyKeyTokens.Supporting
    val HeaderTitleWeight: Int = 500
    val BodyPaddingBlock = SpacingTokens.spacing3
    val BodyPaddingInline = SpacingTokens.spacing4
    val BodyColor = ColorSchemeKeyTokens.TextPrimary
    val BodyStyleMd = TypographyKeyTokens.Code
    val BodyStyleSm = TypographyKeyTokens.Supporting
    val LineNumberColor = ColorSchemeKeyTokens.TextSecondary
    val HighlightBackground = ColorSchemeKeyTokens.AccentMuted
    val AddedBackground = ColorSchemeKeyTokens.SuccessMuted
    val RemovedBackground = ColorSchemeKeyTokens.ErrorMuted
    val DiffTintAlpha: Float = 0.25f
    val DiffHeaderBackground = ColorSchemeKeyTokens.BackgroundMuted
    val AddedMarkerColor = ColorSchemeKeyTokens.TextSuccess
    val RemovedMarkerColor = ColorSchemeKeyTokens.TextError
    val DividerColor = ColorSchemeKeyTokens.Border
    val GutterGap = SpacingTokens.spacing3
    val MarkerGap = SpacingTokens.spacing2
    val MarkerWidth: androidx.compose.ui.unit.Dp = 8.dp
    val ControlsGap = SpacingTokens.spacing1
    val CornerMarginInline = SpacingTokens.spacing2
    val CornerMarginBlock = SpacingTokens.spacing1
    val GutterCharWidth: androidx.compose.ui.unit.Dp = 9.dp
    val ChevronSize: androidx.compose.ui.unit.Dp = 16.dp
    val ChevronGap = SpacingTokens.spacing1
    val CopyResetMillis: Long = 2000L
    val BorderWidth: androidx.compose.ui.unit.Dp = 1.dp
}
