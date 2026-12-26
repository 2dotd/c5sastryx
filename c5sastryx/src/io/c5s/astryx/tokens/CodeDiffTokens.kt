package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object CodeDiffTokens {
    val ContainerShape = ShapeKeyTokens.Element
    val Background = ColorSchemeKeyTokens.BackgroundMuted
    val BorderColor = ColorSchemeKeyTokens.Border
    val BorderWidth: androidx.compose.ui.unit.Dp = 1.dp
    val HeaderPaddingInline = SpacingTokens.spacing4
    val HeaderPaddingBlock = SpacingTokens.spacing2
    val HeaderGap = SpacingTokens.spacing2
    val PathStyle = TypographyKeyTokens.Supporting
    val PathWeight: Int = 500
    val PathColor = ColorSchemeKeyTokens.TextPrimary
    val ChevronSize: androidx.compose.ui.unit.Dp = 16.dp
    val StatusStyle = TypographyKeyTokens.Supporting
    val StatusWeight: Int = 500
    val StatusAddedColor = ColorSchemeKeyTokens.TextSuccess
    val StatusDeletedColor = ColorSchemeKeyTokens.TextError
    val StatusRenamedColor = ColorSchemeKeyTokens.TextInfo
    val AddedStatColor = ColorSchemeKeyTokens.TextSuccess
    val RemovedStatColor = ColorSchemeKeyTokens.TextError
    val BodyStyle = TypographyKeyTokens.Code
    val BodyColor = ColorSchemeKeyTokens.TextPrimary
    val LineNumberColor = ColorSchemeKeyTokens.TextSecondary
    val HunkBackground = ColorSchemeKeyTokens.BackgroundMuted
    val HunkTextColor = ColorSchemeKeyTokens.TextSecondary
    val HunkPaddingBlock = SpacingTokens.spacing1
    val HunkPaddingInline = SpacingTokens.spacing3
    val AddedBackground = ColorSchemeKeyTokens.SuccessMuted
    val RemovedBackground = ColorSchemeKeyTokens.ErrorMuted
    val ChangeTintAlpha: Float = 0.25f
    val InlineHighlightBackground = ColorSchemeKeyTokens.AccentMuted
    val AddedMarkerColor = ColorSchemeKeyTokens.TextSuccess
    val RemovedMarkerColor = ColorSchemeKeyTokens.TextError
    val ContextMarkerColor = ColorSchemeKeyTokens.TextSecondary
    val BarAddedColor = ColorSchemeKeyTokens.TextSuccess
    val BarRemovedColor = ColorSchemeKeyTokens.TextError
    val GutterPaddingInline = SpacingTokens.spacing2
    val GutterCharWidth: androidx.compose.ui.unit.Dp = 9.dp
    val MarkerWidth: androidx.compose.ui.unit.Dp = 14.dp
    val BarWidth: androidx.compose.ui.unit.Dp = 3.dp
    val CodePaddingInlineEnd = SpacingTokens.spacing4
    val MessagePaddingBlock = SpacingTokens.spacing3
    val MessagePaddingInline = SpacingTokens.spacing4
    val MessageColor = ColorSchemeKeyTokens.TextSecondary
    val MessageStyle = TypographyKeyTokens.Supporting
    val SplitDividerColor = ColorSchemeKeyTokens.Border
    val AnnotationBackground = ColorSchemeKeyTokens.BackgroundSurface
    val FoldPaddingBlock = SpacingTokens.spacing2
    val FoldPaddingInline = SpacingTokens.spacing3
    val FoldGap = SpacingTokens.spacing3
    val FoldBackground = ColorSchemeKeyTokens.BackgroundMuted
    val FoldTextColor = ColorSchemeKeyTokens.TextSecondary
    val FoldStyle = TypographyKeyTokens.Supporting
}
