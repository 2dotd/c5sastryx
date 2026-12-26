package io.c5s.astryx

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.NavigationTokens

internal val LocalSideNavCollapsed = staticCompositionLocalOf { false }

/** Sizes for [SideNavItem] and [TopNavItem] (`sm` 28, `md` 32, `lg` 36). */
public enum class NavItemSize {
    Sm,
    Md,
    Lg,
}

/** Navigation item sizes shared by [SideNavItem]; default [NavItemSize.Lg] (36dp) per N4 QA. */
@Composable
public fun SideNavItem(
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    selectedIcon: ImageVector? = null,
    isSelected: Boolean = false,
    isDisabled: Boolean = false,
    size: NavItemSize = NavItemSize.Lg,
    endContent: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val collapsed = LocalSideNavCollapsed.current
    val height = when (size) {
        NavItemSize.Sm -> NavigationTokens.ItemHeightSm
        NavItemSize.Md -> NavigationTokens.ItemHeightMd
        NavItemSize.Lg -> NavigationTokens.ItemHeightLg
    }
    val paddingInline = if (collapsed) {
        C5Theme.spacing.spacing0
    } else if (size == NavItemSize.Sm) {
        NavigationTokens.ItemPaddingInlineSm
    } else {
        NavigationTokens.ItemPaddingInline
    }
    val shape = C5Theme.shapes.fromToken(NavigationTokens.ItemShape)
    val bg = if (isSelected) {
        C5Theme.colorScheme.fromToken(NavigationTokens.ItemSelectedBackground)
    } else {
        Color.Transparent
    }
    val contentColor = when {
        isDisabled -> C5Theme.colorScheme.fromToken(NavigationTokens.ItemTextDisabled)
        isSelected -> C5Theme.colorScheme.fromToken(NavigationTokens.ItemText)
        else -> C5Theme.colorScheme.fromToken(NavigationTokens.ItemText)
    }
    val iconColor = when {
        isDisabled -> C5Theme.colorScheme.fromToken(NavigationTokens.ItemTextDisabled)
        isSelected -> C5Theme.colorScheme.fromToken(NavigationTokens.ItemIconSelected)
        else -> C5Theme.colorScheme.fromToken(NavigationTokens.ItemIcon)
    }
    val iconVector = if (isSelected) selectedIcon ?: icon else icon
    val baseModifier = modifier
        .fillMaxWidth()
        .heightIn(min = height)
        .clip(shape)
        .background(bg)
        .then(
            if (onClick != null) {
                Modifier.selectable(
                    selected = isSelected,
                    enabled = !isDisabled,
                    role = Role.Tab,
                    onClick = onClick,
                )
            } else {
                Modifier.semantics(mergeDescendants = true) {
                    this.selected = isSelected
                    role = Role.Tab
                }
            },
        )
        .padding(horizontal = paddingInline)
    Row(
        modifier = baseModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.Start,
    ) {
        if (iconVector != null) {
            Icon(
                imageVector = iconVector,
                contentDescription = null,
                size = NavigationTokens.ItemIconSize,
                tint = iconColor,
            )
        }
        if (!collapsed) {
            if (iconVector != null) {
                Spacer(Modifier.width(NavigationTokens.ItemGap))
            }
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = C5Theme.typography.fromToken(NavigationTokens.ItemStyle).copy(
                    fontWeight = FontWeight(if (isSelected) 600 else 400),
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (endContent != null) {
                endContent()
            }
        }
    }
}

/** Titled group inside [SideNav]: 12/600 secondary title, optional subtitle and end content. */
@Composable
public fun SideNavSection(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    isHeaderHidden: Boolean = false,
    endContent: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val collapsed = LocalSideNavCollapsed.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = NavigationTokens.SectionPaddingBlock),
    ) {
        if (!isHeaderHidden && !collapsed && (title != null || subtitle != null)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = NavigationTokens.SectionHeaderPaddingInline,
                        vertical = NavigationTokens.SectionHeaderPaddingBlock,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(NavigationTokens.SectionGap),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (title != null) {
                        Text(
                            text = title,
                            style = C5Theme.typography.fromToken(NavigationTokens.SectionTitleStyle)
                                .copy(fontWeight = FontWeight(NavigationTokens.SectionTitleWeight)),
                            color = C5Theme.colorScheme.fromToken(NavigationTokens.ItemTextSecondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = C5Theme.typography.fromToken(NavigationTokens.SectionTitleStyle),
                            color = C5Theme.colorScheme.fromToken(NavigationTokens.ItemTextSecondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (endContent != null) endContent()
            }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(NavigationTokens.SectionItemsGap),
            content = content,
        )
    }
}

/** Round product icon used by [SideNavHeading] and [TopNavHeading]. */
@Composable
public fun NavIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    Box(
        modifier = modifier
            .size(NavigationTokens.NavIconSize)
            .clip(CircleShape)
            .background(C5Theme.colorScheme.fromToken(NavigationTokens.NavIconBackground)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            size = NavigationTokens.NavIconGlyphSize,
            tint = C5Theme.colorScheme.fromToken(NavigationTokens.NavIconTint),
        )
    }
}

/** Product/brand heading at the top of [SideNav]: optional NavIcon, superheading, heading, subheading. */
@Composable
public fun SideNavHeading(
    heading: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    superheading: String? = null,
    subheading: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val collapsed = LocalSideNavCollapsed.current
    val shape = C5Theme.shapes.fromToken(NavigationTokens.ItemShape)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = NavigationTokens.HeadingMinHeight)
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(
                horizontal = if (collapsed || icon != null) C5Theme.spacing.spacing0 else NavigationTokens.HeadingPaddingInline,
                vertical = C5Theme.spacing.spacing0,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.Start,
    ) {
        if (icon != null) {
            NavIcon(icon = icon)
        }
        if (!collapsed) {
            if (icon != null) Spacer(Modifier.width(NavigationTokens.HeadingGap))
            Column(modifier = Modifier.weight(1f)) {
                if (superheading != null) {
                    Text(
                        text = superheading,
                        style = C5Theme.typography.fromToken(NavigationTokens.SuperheadingStyle),
                        color = C5Theme.colorScheme.fromToken(NavigationTokens.ItemTextSecondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = heading,
                    style = C5Theme.typography.fromToken(NavigationTokens.HeadingStyle).copy(
                        fontWeight = FontWeight(NavigationTokens.WeightSemiBold),
                    ),
                    color = C5Theme.colorScheme.fromToken(NavigationTokens.ItemText),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subheading != null) {
                    Text(
                        text = subheading,
                        style = C5Theme.typography.fromToken(NavigationTokens.SuperheadingStyle),
                        color = C5Theme.colorScheme.fromToken(NavigationTokens.ItemTextSecondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** Collapse/expand toggle for [SideNav]; chevron mirrors when [isCollapsed]. */
@Composable
public fun SideNavCollapseButton(
    isCollapsed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = if (isCollapsed) "Expand navigation" else "Collapse navigation",
) {
    val shape = C5Theme.shapes.fromToken(NavigationTokens.ItemShape)
    Box(
        modifier = modifier
            .size(NavigationTokens.CollapseButtonSize)
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (isCollapsed) C5Icons.ChevronRight else C5Icons.ChevronLeft,
            contentDescription = null,
            size = NavigationTokens.CollapseButtonIconSize,
            tint = C5Theme.colorScheme.fromToken(NavigationTokens.ItemIcon),
        )
    }
}

/**
 * Side navigation rail: 260dp wide (48dp collapsed) with 8dp inline padding, optional header,
 * top content, scrollable items, footer and footer icons. Provide [onCollapsedChange] to show the
 * collapse button in the footer.
 */
@Composable
public fun SideNav(
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    topContent: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    footerIcons: (@Composable () -> Unit)? = null,
    isCollapsed: Boolean = false,
    onCollapsedChange: ((Boolean) -> Unit)? = null,
    width: Dp = NavigationTokens.SideNavWidthExplicit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val background = C5Theme.colorScheme.fromToken(NavigationTokens.SideNavBackground)
    val borderColor = C5Theme.colorScheme.fromToken(NavigationTokens.SideNavBorder)
    val borderWidth = C5Theme.sizes.borderWidth
    Column(
        modifier = modifier
            .width(if (isCollapsed) NavigationTokens.SideNavCollapsedWidth else width)
            .fillMaxHeight()
            .background(background)
            .then(
                Modifier.semantics { if (isCollapsed) contentDescription = "Collapsed navigation" },
            ),
    ) {
        CompositionLocalProvider(LocalSideNavCollapsed provides isCollapsed) {
            val topModifier = if (isCollapsed) {
                Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = C5Theme.spacing.spacing0,
                        vertical = NavigationTokens.SideNavPaddingBlock,
                    )
            } else {
                Modifier
                    .fillMaxWidth()
                    .padding(NavigationTokens.SideNavPaddingInline)
                    .padding(vertical = NavigationTokens.SideNavPaddingBlock)
            }
            Column(
                modifier = topModifier,
                verticalArrangement = Arrangement.spacedBy(NavigationTokens.SideNavTopGap),
                horizontalAlignment = if (isCollapsed) Alignment.CenterHorizontally else Alignment.Start,
            ) {
                if (header != null) header()
                if (topContent != null) {
                    Box(
                        modifier = if (isCollapsed) Modifier else Modifier.fillMaxWidth(),
                    ) { topContent() }
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (isCollapsed) C5Theme.spacing.spacing0 else NavigationTokens.SideNavPaddingInline)
                    .padding(top = NavigationTokens.SideNavPaddingInline, bottom = NavigationTokens.SideNavPaddingInline),
                horizontalAlignment = if (isCollapsed) Alignment.CenterHorizontally else Alignment.Start,
                content = content,
            )
            if (footer != null || footerIcons != null || onCollapsedChange != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (isCollapsed) C5Theme.spacing.spacing0 else NavigationTokens.SideNavPaddingInline,
                            vertical = NavigationTokens.SideNavPaddingBlock,
                        ),
                    verticalArrangement = Arrangement.spacedBy(NavigationTokens.SideNavGap),
                    horizontalAlignment = if (isCollapsed) Alignment.CenterHorizontally else Alignment.Start,
                ) {
                    if (footer != null) footer()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(NavigationTokens.SideNavGap),
                    ) {
                        if (footerIcons != null) {
                            Box(modifier = Modifier.weight(1f, fill = !isCollapsed)) { footerIcons() }
                        }
                        if (onCollapsedChange != null) {
                            SideNavCollapseButton(
                                isCollapsed = isCollapsed,
                                onClick = { onCollapsedChange(!isCollapsed) },
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Product/brand heading for [TopNav]: optional NavIcon/logo, superheading, heading, subheading. */
@Composable
public fun TopNavHeading(
    heading: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    superheading: String? = null,
    subheading: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val shape = C5Theme.shapes.fromToken(NavigationTokens.ItemShape)
    Row(
        modifier = modifier
            .heightIn(min = NavigationTokens.TopNavHeadingMinHeight)
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(
                horizontal = if (icon != null) C5Theme.spacing.spacing0 else NavigationTokens.TopNavHeadingPaddingInline,
                vertical = C5Theme.spacing.spacing0,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(NavigationTokens.TopNavHeadingGap),
    ) {
        if (icon != null) NavIcon(icon = icon)
        Column {
            if (superheading != null) {
                Text(
                    text = superheading,
                    style = C5Theme.typography.fromToken(NavigationTokens.SuperheadingStyle),
                    color = C5Theme.colorScheme.fromToken(NavigationTokens.ItemTextSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = heading,
                style = C5Theme.typography.fromToken(NavigationTokens.TopNavHeadingStyle).copy(
                    fontWeight = FontWeight(NavigationTokens.WeightSemiBold),
                ),
                color = C5Theme.colorScheme.fromToken(NavigationTokens.ItemText),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subheading != null) {
                Text(
                    text = subheading,
                    style = C5Theme.typography.fromToken(NavigationTokens.SuperheadingStyle),
                    color = C5Theme.colorScheme.fromToken(NavigationTokens.ItemTextSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Top navigation item: 6dp×12dp padding, 8dp radius, label 14/400; selected is semibold on neutral. */
@Composable
public fun TopNavItem(
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isSelected: Boolean = false,
    isDisabled: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val shape = C5Theme.shapes.fromToken(NavigationTokens.TopNavItemShape)
    val background = if (isSelected) {
        C5Theme.colorScheme.fromToken(NavigationTokens.TopNavItemSelectedBackground)
    } else {
        Color.Transparent
    }
    val textColor = when {
        isDisabled -> C5Theme.colorScheme.fromToken(NavigationTokens.ItemTextDisabled)
        isSelected -> C5Theme.colorScheme.fromToken(NavigationTokens.TopNavItemTextSelected)
        else -> C5Theme.colorScheme.fromToken(NavigationTokens.TopNavItemText)
    }
    Row(
        modifier = modifier
            .clip(shape)
            .background(background)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        enabled = !isDisabled,
                        role = Role.Tab,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            )
            .semantics(mergeDescendants = true) {
                this.selected = isSelected
                role = Role.Tab
            }
            .padding(
                horizontal = NavigationTokens.TopNavItemPaddingInline,
                vertical = NavigationTokens.TopNavItemPaddingBlock,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(NavigationTokens.TopNavItemGap),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                size = NavigationTokens.TopNavItemIconSize,
                tint = if (isSelected) {
                    C5Theme.colorScheme.fromToken(NavigationTokens.ItemIconSelected)
                } else {
                    C5Theme.colorScheme.fromToken(NavigationTokens.ItemIcon)
                },
            )
        }
        Text(
            text = label,
            style = C5Theme.typography.fromToken(NavigationTokens.TopNavItemStyle).copy(
                fontWeight = FontWeight(
                    if (isSelected) NavigationTokens.WeightSemiBold else NavigationTokens.WeightRegular,
                ),
            ),
            color = textColor,
            maxLines = 1,
        )
    }
}

/**
 * Top navigation bar: 16dp padding, optional heading + start items, centered content and
 * right-aligned end content. Mirrors Astryx `TopNav`.
 */
@Composable
public fun TopNav(
    modifier: Modifier = Modifier,
    heading: (@Composable () -> Unit)? = null,
    startContent: (@Composable RowScope.() -> Unit)? = null,
    centerContent: (@Composable RowScope.() -> Unit)? = null,
    endContent: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(NavigationTokens.TopNavPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(NavigationTokens.TopNavGap),
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(NavigationTokens.TopNavLeftGap),
        ) {
            if (heading != null) heading()
            if (startContent != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(NavigationTokens.TopNavGap),
                    content = startContent,
                )
            }
        }
        if (centerContent != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(NavigationTokens.TopNavGap),
                content = centerContent,
            )
        }
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(NavigationTokens.TopNavGap, Alignment.End),
        ) {
            if (endContent != null) endContent()
        }
    }
}

/** Dropdown trigger used by [TopNavMenu] and [TopNavMegaMenu]: label + chevron, open state tinted. */
@Composable
private fun TopNavMenuTrigger(
    label: String,
    isOpen: Boolean,
    isDisabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = C5Theme.shapes.fromToken(NavigationTokens.TopNavItemShape)
    val bg = if (isOpen) {
        C5Theme.colorScheme.fromToken(NavigationTokens.TopNavMenuOpenBackground)
    } else {
        Color.Transparent
    }
    val textColor = if (isOpen) {
        C5Theme.colorScheme.fromToken(NavigationTokens.TopNavItemTextSelected)
    } else {
        C5Theme.colorScheme.fromToken(NavigationTokens.TopNavItemText)
    }
    Row(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .clickable(enabled = !isDisabled, role = Role.Button, onClick = onClick)
            .padding(
                horizontal = NavigationTokens.TopNavItemPaddingInline,
                vertical = NavigationTokens.TopNavItemPaddingBlock,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(NavigationTokens.TopNavItemGap),
    ) {
        Text(
            text = label,
            style = C5Theme.typography.fromToken(NavigationTokens.TopNavItemStyle),
            color = textColor,
            maxLines = 1,
        )
        Icon(
            imageVector = if (isOpen) C5Icons.ChevronUp else C5Icons.ChevronDown,
            contentDescription = null,
            size = NavigationTokens.TopNavChevronSize,
            tint = textColor,
        )
    }
}

/** Menu item for [TopNavMenu]: 40dp icon box, semibold title and supporting description. */
@Composable
public fun TopNavMenuItem(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
) {
    val shape = C5Theme.shapes.fromToken(NavigationTokens.TopNavItemShape)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(
                horizontal = NavigationTokens.TopNavMenuItemPaddingInline,
                vertical = NavigationTokens.TopNavMenuItemPaddingBlock,
            ),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(NavigationTokens.TopNavMenuItemGap),
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(NavigationTokens.TopNavMenuItemIconBox)
                    .clip(C5Theme.shapes.fromToken(NavigationTokens.TopNavMenuItemIconShape))
                    .background(
                        C5Theme.colorScheme.fromToken(NavigationTokens.TopNavMenuItemIconBackground),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    size = NavigationTokens.ItemIconSize,
                    tint = C5Theme.colorScheme.fromToken(NavigationTokens.TopNavMenuItemIconTint),
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing1),
        ) {
            Text(
                text = title,
                style = C5Theme.typography.fromToken(NavigationTokens.TopNavItemStyle).copy(
                    fontWeight = FontWeight(NavigationTokens.WeightSemiBold),
                ),
                color = C5Theme.colorScheme.fromToken(NavigationTokens.TopNavMenuItemTitle),
            )
            if (description != null) {
                Text(
                    text = description,
                    style = C5Theme.typography.fromToken(NavigationTokens.SuperheadingStyle),
                    color = C5Theme.colorScheme.fromToken(NavigationTokens.TopNavMenuItemDescription),
                )
            }
        }
    }
}

/** Menu item used inside [TopNavMegaMenu]: 12dp padding, 40dp icon box, title and description. */
@Composable
public fun TopNavMegaMenuItem(
    title: String,
    description: String? = null,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
) {
    TopNavMenuItem(
        title = title,
        modifier = modifier,
        description = description,
        icon = icon,
        onClick = onClick,
    )
}

/** Simple top-nav dropdown menu; items are [TopNavMenuItem]s inside [content]. */
@Composable
public fun TopNavMenu(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        TopNavMenuTrigger(
            label = label,
            isOpen = open,
            isDisabled = !enabled,
            onClick = { open = !open },
        )
        if (open) {
            Popup(
                onDismissRequest = { open = false },
                properties = PopupProperties(focusable = true),
            ) {
                Surface(
                    modifier = Modifier
                        .padding(top = C5Theme.spacing.spacing1)
                        .widthIn(min = NavigationTokens.TopNavMenuMinWidth),
                    shape = C5Theme.shapes.fromToken(NavigationTokens.ItemShape),
                    color = C5Theme.colorScheme.backgroundPopover,
                    border = BorderStroke(
                        C5Theme.sizes.borderWidth,
                        C5Theme.colorScheme.fromToken(NavigationTokens.TopNavMenuBorder),
                    ),
                    shadowElevation = C5Theme.spacing.spacing2,
                ) {
                    Column(
                        modifier = Modifier.padding(NavigationTokens.TopNavMenuPadding),
                        verticalArrangement = Arrangement.spacedBy(NavigationTokens.TopNavMenuGap),
                        content = content,
                    )
                }
            }
        }
    }
}

/** Wide mega-menu panel (max 960dp) for [TopNavMegaMenu]; content is laid out in a wrapping row. */
@Composable
public fun TopNavMegaMenu(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        TopNavMenuTrigger(
            label = label,
            isOpen = open,
            isDisabled = false,
            onClick = { open = !open },
        )
        if (open) {
            Popup(
                onDismissRequest = { open = false },
                properties = PopupProperties(focusable = true),
            ) {
                Surface(
                    modifier = Modifier
                        .padding(top = C5Theme.spacing.spacing1)
                        .widthIn(max = NavigationTokens.TopNavMenuPanelMaxWidth),
                    shape = C5Theme.shapes.fromToken(ShapeKeyTokensContainer),
                    color = C5Theme.colorScheme.backgroundPopover,
                    border = BorderStroke(
                        C5Theme.sizes.borderWidth,
                        C5Theme.colorScheme.fromToken(NavigationTokens.TopNavMenuBorder),
                    ),
                    shadowElevation = C5Theme.spacing.spacing2,
                ) {
                    Box(
                        modifier = Modifier.padding(NavigationTokens.TopNavMenuPanelPadding),
                    ) { content() }
                }
            }
        }
    }
}

/** Card shown in the featured column of [TopNavMegaMenu]: title, description and optional link. */
@Composable
public fun TopNavMegaMenuFeaturedCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    linkLabel: String? = null,
    onClick: (() -> Unit)? = null,
    image: (@Composable () -> Unit)? = null,
) {
    val shape = C5Theme.shapes.fromToken(NavigationTokens.ItemShape)
    Column(
        modifier = modifier
            .clip(shape)
            .background(C5Theme.colorScheme.fromToken(NavigationTokens.TopNavMenuOpenBackground))
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            ),
    ) {
        if (image != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(C5Theme.spacing.spacing11 + C5Theme.spacing.spacing9),
            ) { image() }
        }
        Column(
            modifier = Modifier.padding(C5Theme.spacing.spacing4),
            verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2),
        ) {
            Text(
                text = title,
                style = C5Theme.typography.fromToken(NavigationTokens.TopNavItemStyle).copy(
                    fontWeight = FontWeight(NavigationTokens.WeightSemiBold),
                ),
                color = C5Theme.colorScheme.fromToken(NavigationTokens.TopNavMenuItemTitle),
            )
            Text(
                text = description,
                style = C5Theme.typography.fromToken(NavigationTokens.SuperheadingStyle),
                color = C5Theme.colorScheme.fromToken(NavigationTokens.TopNavMenuItemDescription),
            )
            if (linkLabel != null) {
                Text(
                    text = linkLabel,
                    style = C5Theme.typography.fromToken(NavigationTokens.SuperheadingStyle).copy(
                        fontWeight = FontWeight(NavigationTokens.WeightSemiBold),
                    ),
                    color = C5Theme.colorScheme.textAccent,
                )
            }
        }
    }
}

private val ShapeKeyTokensContainer = io.c5s.astryx.tokens.ShapeKeyTokens.Container
