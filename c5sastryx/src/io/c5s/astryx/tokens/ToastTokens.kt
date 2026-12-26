package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp
import io.c5s.astryx.ElevationLevel

internal object ToastTokens {
    val Shape = ShapeKeyTokens.Container
    val Width = 400.dp
    val PaddingInline = SpacingTokens.spacing4
    val PaddingBlock = SpacingTokens.spacing4
    val RowGap = SpacingTokens.spacing3
    val EndGap = SpacingTokens.spacing2
    val BodyStyle = TypographyKeyTokens.Body
    val InfoBackground = ColorSchemeKeyTokens.BackgroundInverted
    val ErrorBackground = ColorSchemeKeyTokens.BackgroundErrorInverted
    val OnDark = ColorSchemeKeyTokens.OnDark
    val OnLight = ColorSchemeKeyTokens.OnLight
    val Elevation = ElevationLevel.Med
    val CloseSize = SizeTokens.elementSm
    val CloseIconSize = 16.dp
    const val AutoHideMilliseconds: Long = 5000L
}
