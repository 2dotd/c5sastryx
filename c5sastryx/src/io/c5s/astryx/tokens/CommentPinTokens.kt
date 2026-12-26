package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object CommentPinTokens {
    val Background = ColorSchemeKeyTokens.BackgroundPopover
    val BorderWidth = SizeTokens.borderWidth
    val AnchorRadius = 2.dp
    val TextColor = ColorSchemeKeyTokens.TextSecondary
    val TextStyle = TypographyKeyTokens.Supporting
    const val TextWeight = TypeScaleTokens.FontWeights.SEMIBOLD
    const val DisabledAlpha = 0.5f

    val HighlightRingWidth = 2.dp
    val HighlightColor = ColorSchemeKeyTokens.Accent

    val ElementSm = SizeTokens.elementSm
    val ElementMd = SizeTokens.elementMd
    val ElementLg = SizeTokens.elementLg

    val FaceSm = 20.dp
    val FaceMd = 24.dp
    val FaceLg = 28.dp

    val RingWidth = AvatarTokens.RingWidth
    val RingColor = AvatarTokens.RingColor
    val FaceBackground = AvatarTokens.Background
    val FaceContent = AvatarTokens.Content
    const val FaceInitialsRatio = AvatarTokens.InitialsFontRatio
    const val FaceIconRatio = AvatarTokens.DefaultIconRatio
    const val FaceOverlapRatio = AvatarTokens.OverlapRatio

    val OverflowBackground = ColorSchemeKeyTokens.BackgroundSurface
    val OverflowTint = ColorSchemeKeyTokens.Neutral
    val OverflowContent = ColorSchemeKeyTokens.TextSecondary

    val Gap = SpacingTokens.spacing1
    val TrailingPaddingEnd = SpacingTokens.spacing1
    val IconSizeSm = 12.dp
    val IconSizeLg = 16.dp

    val UnreadDotSize = StatusDotTokens.Size
    val UnreadDotColor = ColorSchemeKeyTokens.Accent
}
