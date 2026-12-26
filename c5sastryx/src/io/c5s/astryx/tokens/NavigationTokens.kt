package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object NavigationTokens {
    // SideNav shell
    val SideNavWidthExplicit: androidx.compose.ui.unit.Dp = 260.dp
    val SideNavCollapsedWidth: androidx.compose.ui.unit.Dp = 48.dp
    val SideNavPaddingInline = SpacingTokens.spacing2
    val SideNavPaddingBlock = SpacingTokens.spacing2
    val SideNavGap = SpacingTokens.spacing2
    val SideNavTopGap = SpacingTokens.spacing2
    val SideNavBackground = ColorSchemeKeyTokens.BackgroundSurface
    val SideNavBorder = ColorSchemeKeyTokens.Border

    // Nav items (shared by SideNavItem)
    val ItemSelectedBackground = ColorSchemeKeyTokens.Neutral
    val ItemText = ColorSchemeKeyTokens.TextPrimary
    val ItemTextSecondary = ColorSchemeKeyTokens.TextSecondary
    val ItemTextDisabled = ColorSchemeKeyTokens.TextDisabled
    val ItemIcon = ColorSchemeKeyTokens.IconSecondary
    val ItemIconSelected = ColorSchemeKeyTokens.IconPrimary
    val ItemShape = ShapeKeyTokens.Element
    val ItemStyle = TypographyKeyTokens.Label
    val ItemGap = SpacingTokens.spacing2
    val ItemPaddingInlineSm = SpacingTokens.spacing1
    val ItemPaddingInline = SpacingTokens.spacing2
    val ItemHeightSm = SizeTokens.elementSm
    val ItemHeightMd = SizeTokens.elementMd
    val ItemHeightLg = SizeTokens.elementLg
    val ItemIconSize: androidx.compose.ui.unit.Dp = 16.dp
    val ItemChevronSize: androidx.compose.ui.unit.Dp = 16.dp

    // SideNavSection
    val SectionTitleStyle = TypographyKeyTokens.Supporting
    val SectionPaddingBlock = SpacingTokens.spacing1
    val SectionHeaderPaddingInline = SpacingTokens.spacing2
    val SectionHeaderPaddingBlock = SpacingTokens.spacing1
    val SectionGap = SpacingTokens.spacing2
    val SectionItemsGap = SpacingTokens.spacing05
    val SectionTitleWeight: Int = 600

    // SideNavHeading
    val HeadingMinHeight = SizeTokens.elementMd
    val HeadingGap = SpacingTokens.spacing2
    val HeadingPaddingInline = SpacingTokens.spacing2
    val HeadingStyle = TypographyKeyTokens.Heading5
    val SuperheadingStyle = TypographyKeyTokens.Supporting
    val NavIconSize = SizeTokens.elementMd
    val NavIconBackground = ColorSchemeKeyTokens.Accent
    val NavIconTint = ColorSchemeKeyTokens.OnAccent
    val NavIconGlyphSize: androidx.compose.ui.unit.Dp = 16.dp

    // Collapse button
    val CollapseButtonSize = SizeTokens.elementSm
    val CollapseButtonIconSize: androidx.compose.ui.unit.Dp = 16.dp

    // TopNav
    val TopNavPadding = SpacingTokens.spacing4
    val TopNavGap = SpacingTokens.spacing1
    val TopNavLeftGap = SpacingTokens.spacing4
    val TopNavHeadingMinHeight = SizeTokens.elementMd
    val TopNavHeadingGap = SpacingTokens.spacing2
    val TopNavHeadingPaddingInline = SpacingTokens.spacing2
    val TopNavHeadingStyle = TypographyKeyTokens.Heading5
    val TopNavItemPaddingBlock: androidx.compose.ui.unit.Dp = 6.dp
    val TopNavItemPaddingInline = SpacingTokens.spacing3
    val TopNavItemShape = ShapeKeyTokens.Element
    val TopNavItemStyle = TypographyKeyTokens.Label
    val TopNavItemSelectedBackground = ColorSchemeKeyTokens.Neutral
    val TopNavItemText = ColorSchemeKeyTokens.TextSecondary
    val TopNavItemTextSelected = ColorSchemeKeyTokens.TextPrimary
    val TopNavItemGap = SpacingTokens.spacing2
    val TopNavItemIconSize: androidx.compose.ui.unit.Dp = 16.dp
    val TopNavChevronSize: androidx.compose.ui.unit.Dp = 16.dp
    val TopNavMenuOpenBackground = ColorSchemeKeyTokens.BackgroundMuted
    val TopNavMenuMinWidth: androidx.compose.ui.unit.Dp = 280.dp
    val TopNavMenuGap = SpacingTokens.spacing1
    val TopNavMenuPadding = SpacingTokens.spacing1
    val TopNavMenuItemPaddingBlock = SpacingTokens.spacing3
    val TopNavMenuItemPaddingInline = SpacingTokens.spacing3
    val TopNavMenuItemGap = SpacingTokens.spacing3
    val TopNavMenuItemIconBox = SpacingTokens.spacing10
    val TopNavMenuItemIconShape = ShapeKeyTokens.Element
    val TopNavMenuItemIconBackground = ColorSchemeKeyTokens.Neutral
    val TopNavMenuItemIconTint = ColorSchemeKeyTokens.IconSecondary
    val TopNavMenuItemTitle = ColorSchemeKeyTokens.TextPrimary
    val TopNavMenuItemDescription = ColorSchemeKeyTokens.TextSecondary
    val TopNavMenuPanelMaxWidth: androidx.compose.ui.unit.Dp = 960.dp
    val TopNavMenuPanelPadding = SpacingTokens.spacing3
    val TopNavMenuPanelGap = SpacingTokens.spacing6
    val TopNavMenuBorder = ColorSchemeKeyTokens.Border

    // Typography weights
    val WeightRegular: Int = 400
    val WeightMedium: Int = 500
    val WeightSemiBold: Int = 600
}
