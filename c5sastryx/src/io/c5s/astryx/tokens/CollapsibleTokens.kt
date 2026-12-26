package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object CollapsibleTokens {
    val TriggerStyle = TypographyKeyTokens.Large
    val TriggerColor = ColorSchemeKeyTokens.TextPrimary
    val ContentStyle = TypographyKeyTokens.Body
    val ContentColor = ColorSchemeKeyTokens.TextPrimary

    val ChevronSize = 17.dp
    val ChevronColor = ColorSchemeKeyTokens.IconSecondary
    val ChevronStartMarginEnd = SpacingTokens.spacing2

    val ContentPaddingBlockStart = SpacingTokens.spacing1
    val TriggerPaddingBlockCompact = SpacingTokens.spacing1
    val TriggerPaddingBlockBalanced = SpacingTokens.spacing2
    val TriggerPaddingBlockSpacious = SpacingTokens.spacing3
    val ContentPaddingBlockEndCompact = SpacingTokens.spacing1
    val ContentPaddingBlockEndBalanced = SpacingTokens.spacing2
    val ContentPaddingBlockEndSpacious = SpacingTokens.spacing3

    val DividerWidth = SizeTokens.borderWidth
    val DividerColor = ColorSchemeKeyTokens.Border
    val DisabledAlpha = 0.5f

    const val StateExpanded = "Expanded"
    const val StateCollapsed = "Collapsed"
}
