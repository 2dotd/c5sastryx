package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object LightboxTokens {
    val ScrimColor = ColorSchemeKeyTokens.Overlay
    val ControlBackingColor = ColorSchemeKeyTokens.OnLight
    const val ControlBackingAlpha = 0.75f
    val ContentColor = ColorSchemeKeyTokens.OnDark
    val Inset = SpacingTokens.spacing3
    val ControlSize = SizeTokens.elementMd
    val ControlIconSize = 16.dp
    const val ControlDisabledAlpha = 0.4f
    const val MaxZoom = 4f

    val CounterShape = ShapeKeyTokens.Full
    val CounterBackingColor = ColorSchemeKeyTokens.OnLight
    const val CounterBackingAlpha = 0.75f
    val CounterTextStyle = TypographyKeyTokens.Body
    val CounterTextColor = ColorSchemeKeyTokens.OnDark
    val CounterPaddingInline = SpacingTokens.spacing2
    val CounterPaddingBlock = 0.dp

    val CaptionMaxWidth = 600.dp
    val CaptionBandHeight = 48.dp
    val CaptionBandPaddingBottom = SpacingTokens.spacing3
    val CaptionBackingColor = ColorSchemeKeyTokens.OnLight
    const val CaptionBackingAlpha = 0.9f
    val CaptionTextStyle = TypographyKeyTokens.Body
    val CaptionTextColor = ColorSchemeKeyTokens.OnDark
    val CaptionPaddingInline = SpacingTokens.spacing3
    val CaptionPaddingTop = SpacingTokens.spacing2
    val CaptionPaddingBottom = 0.dp
}
