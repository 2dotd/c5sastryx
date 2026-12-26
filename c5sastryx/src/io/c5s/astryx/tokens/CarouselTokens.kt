package io.c5s.astryx.tokens

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal object CarouselTokens {
    val Gap = SpacingTokens.spacing1
    val PaddingNone: Dp = 0.dp
    val FadeWidth = SpacingTokens.spacing1
    val FadeMidWidth: Dp = 2.dp
    const val FadeMidAlpha = 0.3f

    val PillBackground = ColorSchemeKeyTokens.BackgroundPopover
    val PillShape = ShapeKeyTokens.Full
    val PillInset: Dp = 2.dp
    val ButtonShape = ShapeKeyTokens.Full
    val IconSize: Dp = 12.dp

    const val DefaultLabel = "Carousel"
    const val ScrollPrevLabel = "Scroll left"
    const val ScrollNextLabel = "Scroll right"

    fun slideLabel(current: Int, total: Int): String = "Slide $current of $total"
}
