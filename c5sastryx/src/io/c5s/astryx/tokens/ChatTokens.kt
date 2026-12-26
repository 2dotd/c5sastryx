package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object ChatTokens {
    // Bubbles
    val BubbleBackground = ColorSchemeKeyTokens.Neutral
    val BubbleText = ColorSchemeKeyTokens.TextPrimary
    val BubbleShape = ShapeKeyTokens.Chat
    val BubbleGroupRadius = ShapeKeyTokens.Inner
    val BubbleNameStyle = TypographyKeyTokens.Supporting
    val BubbleNameColor = ColorSchemeKeyTokens.TextSecondary
    val BubbleTextStyle = TypographyKeyTokens.Label
    val NameRowHeight: androidx.compose.ui.unit.Dp = 20.dp
    val NameMarginBottom = SpacingTokens.spacing1
    val MaxWidthFraction: Float = 0.8f
    val MinBubbleWidthDp: androidx.compose.ui.unit.Dp = 280.dp
    val NameWeight: Int = 600

    // Metadata
    val MetadataGap = SpacingTokens.spacing1
    val MetadataMarginTop = SpacingTokens.spacing1
    val MetadataStyle = TypographyKeyTokens.Supporting
    val MetadataColor = ColorSchemeKeyTokens.TextSecondary
    val MetadataErrorColor = ColorSchemeKeyTokens.TextError
    val MetadataIconSize = SpacingTokens.spacing3

    // System message
    val SystemStyle = TypographyKeyTokens.Supporting
    val SystemColor = ColorSchemeKeyTokens.TextSecondary
    val SystemGap = SpacingTokens.spacing2
    val SystemPaddingBlock = SpacingTokens.spacing1
    val SystemIconSize = SpacingTokens.spacing4
    val SystemDividerColor = ColorSchemeKeyTokens.Border

    // Composer
    val ComposerBackground = ColorSchemeKeyTokens.BackgroundCard
    val ComposerBorder = ColorSchemeKeyTokens.BorderControl
    val ComposerShape = ShapeKeyTokens.Container
    val ComposerPadding = SpacingTokens.spacing3
    val ComposerPaddingCompact = SpacingTokens.spacing2
    val ComposerGap = SpacingTokens.spacing2
    val ComposerGapCompact = SpacingTokens.spacing1
    val ComposerTextStyle = TypographyKeyTokens.Label
    val ComposerText = ColorSchemeKeyTokens.TextPrimary
    val ComposerPlaceholder = ColorSchemeKeyTokens.TextDisabled
    val ComposerCaret = ColorSchemeKeyTokens.Accent
    val ComposerDisabledOpacity: Float = 0.6f
    val InputDisabledOpacity: Float = 0.5f
    val InputPaddingInline = SpacingTokens.spacing1
    val InputLineHeight: androidx.compose.ui.unit.Dp = 20.dp
    val InputMaxHeight = SpacingTokens.spacing12 * 3 + SpacingTokens.spacing8 // 176dp
    val ComposerFooterMinHeight = SpacingTokens.spacing8

    // Send / dictation buttons
    val SendButtonSizeMd = SpacingTokens.spacing8
    val SendButtonSizeSm = SpacingTokens.spacing7
    val SendButtonBackground = ColorSchemeKeyTokens.Accent
    val SendButtonContent = ColorSchemeKeyTokens.OnAccent
    val SendButtonDisabledBackground = ColorSchemeKeyTokens.BackgroundMuted
    val SendButtonDisabledContent = ColorSchemeKeyTokens.TextDisabled
    val SendButtonIconSize = SpacingTokens.spacing4
    val StopSquareSize = SpacingTokens.spacing2 + SpacingTokens.spacing05
    val DictationButtonSize = SpacingTokens.spacing8
    val DictationBackground = ColorSchemeKeyTokens.Neutral
    val DictationActiveBackground = ColorSchemeKeyTokens.AccentMuted
    val DictationContent = ColorSchemeKeyTokens.IconSecondary
    val DictationActiveContent = ColorSchemeKeyTokens.Accent
    val DictationIconSize = SpacingTokens.spacing4

    // Layout metrics
    val LabelStyle = TypographyKeyTokens.Label
    val SupportingStyle = TypographyKeyTokens.Supporting
    val MessageGapCompact = SpacingTokens.spacing15
    val MessageGapBalanced = SpacingTokens.spacing2
    val MessageGapSpacious = SpacingTokens.spacing3
    val ListGapCompact = SpacingTokens.spacing2
    val ListGapBalanced = SpacingTokens.spacing4
    val ListGapSpacious = SpacingTokens.spacing6
    val ListPaddingCompactBlock = SpacingTokens.spacing2
    val ListPaddingCompactInline = SpacingTokens.spacing3
    val ListPaddingBalanced = SpacingTokens.spacing4
    val ListPaddingSpacious = SpacingTokens.spacing6
    val MessageAreaPaddingBottom = SpacingTokens.spacing6
    val EmptyStateMinHeight = SpacingTokens.spacing12 * 4 + SpacingTokens.spacing2 // 200dp
    val DockInnerMaxWidth = SpacingTokens.spacing12 * 16 + SpacingTokens.spacing8 // 800dp
    val MessageAreaSpaciousMaxWidth = SpacingTokens.spacing12 * 16 + SpacingTokens.spacing8
    val MessageAreaSpaciousPaddingInline = SpacingTokens.spacing4
    val LoadingPaddingBlock = SpacingTokens.spacing3
    val ChildrenGapCompact = SpacingTokens.spacing05
    val ChildrenGapBalanced = SpacingTokens.spacing1
    val ChildrenGapSpacious = SpacingTokens.spacing15
    val SystemMaxWidthFraction: Float = 0.9f
}
