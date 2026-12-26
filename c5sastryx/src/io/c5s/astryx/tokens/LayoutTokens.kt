package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object LayoutTokens {
    val PaddingInner = SpacingTokens.spacing4
    val PaddingOuter = SpacingTokens.spacing4
    val DividerColor = ColorSchemeKeyTokens.Border
    val DividerWidth = SizeTokens.borderWidth
    val ContentShape = ShapeKeyTokens.Container
    val ScrollbarFade: Int = 0
}

internal object AppShellTokens {
    val BackgroundWash = ColorSchemeKeyTokens.BackgroundBody
    val BackgroundSurface = ColorSchemeKeyTokens.BackgroundSurface
    val BackgroundElevated = ColorSchemeKeyTokens.BackgroundBody
    val MainSurface = ColorSchemeKeyTokens.BackgroundSurface
    val ElevatedCorner = ShapeKeyTokens.Page
    val MobileTopBarHeight = SpacingTokens.spacing12
    val MobileTopBarPadding = SpacingTokens.spacing2
    val SkipLinkBackground = ColorSchemeKeyTokens.BackgroundSurface
    val SkipLinkText = ColorSchemeKeyTokens.TextAccent
    val SkipLinkGap = SpacingTokens.spacing1
    val SkipLinkPaddingInline = SpacingTokens.spacing4
    val SkipLinkPaddingBlock = SpacingTokens.spacing2
    val HeaderStickyOffset = 0.dp
}
