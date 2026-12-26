package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object TreeListTokens {
    val RowGap = SpacingTokens.spacing05
    val HalfRowGap = SpacingTokens.spacing05 / 2
    val LevelIndent = SpacingTokens.spacing4
    val HeaderMarginBottom = SpacingTokens.spacing2

    val PaddingInline = SpacingTokens.spacing2
    val PaddingBlockCompact = SpacingTokens.spacing1
    val PaddingBlockBalanced = SpacingTokens.spacing2
    val PaddingBlockSpacious = SpacingTokens.spacing3
    val ContentGap = SpacingTokens.spacing2

    val Shape = ShapeKeyTokens.Element
    val ChevronSize = SpacingTokens.spacing4
    val ChevronRadius = ShapeKeyTokens.Inner
    val ChevronColor = ColorSchemeKeyTokens.IconSecondary

    val GuideColumnWidth = SpacingTokens.spacing5
    val GuideColumnStart =
        SpacingTokens.spacing2 + SpacingTokens.spacing4 / 2 - SpacingTokens.spacing5 / 2
    val GuideLineWidth = SizeTokens.borderWidth
    val GuideColor = ColorSchemeKeyTokens.BorderEmphasized

    val LabelStyle = TypographyKeyTokens.Body
    val DescriptionStyle = TypographyKeyTokens.Supporting
    val LabelColor = ColorSchemeKeyTokens.TextPrimary
    val DescriptionColor = ColorSchemeKeyTokens.TextSecondary
    val SelectedBackground = ColorSchemeKeyTokens.AccentMuted
    val DisabledAlpha = 0.5f

    const val ToggleChildrenLabel = "Toggle children"
}
