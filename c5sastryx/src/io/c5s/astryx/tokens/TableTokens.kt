package io.c5s.astryx.tokens

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

internal object TableTokens {
    val PaddingBlockCompact = SpacingTokens.spacing1
    val PaddingInlineCompact = SpacingTokens.spacing2
    val PaddingBlockBalanced = SpacingTokens.spacing2
    val PaddingInlineBalanced = SpacingTokens.spacing3
    val PaddingBlockSpacious = SpacingTokens.spacing3
    val PaddingInlineSpacious = SpacingTokens.spacing4

    val HeaderTextStyle = TypographyKeyTokens.Label
    val HeaderFontWeight = FontWeight.SemiBold
    val HeaderTextColor = ColorSchemeKeyTokens.TextSecondary
    val BodyTextStyle = TypographyKeyTokens.Body
    val BodyTextColor = ColorSchemeKeyTokens.TextPrimary

    val BorderColor = ColorSchemeKeyTokens.Border
    val BorderWidth = SizeTokens.borderWidth
    val StripedBackground = ColorSchemeKeyTokens.BackgroundMuted
    val HoverBackground = ColorSchemeKeyTokens.OverlayHover
    val SelectedBackground = ColorSchemeKeyTokens.AccentMuted

    val HeaderGap = SpacingTokens.spacing1
    val SortIconSize = 20.dp
}
