package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import io.c5s.astryx.internal.LocalMenuColors
import io.c5s.astryx.internal.LocalMenuDismiss
import io.c5s.astryx.internal.LocalMenuSize
import io.c5s.astryx.internal.MenuSurface
import io.c5s.astryx.internal.rememberAnchorPositionProvider
import io.c5s.astryx.tokens.MenuTokens
import io.c5s.astryx.tokens.ShapeKeyTokens

/** Row density of a menu: block padding 4dp (sm), 6dp (md) or 8dp (lg). */
public enum class MenuSize {
    Sm,
    Md,
    Lg,
}

/** Visual intent of a menu row. */
public enum class MenuItemVariant {
    Default,

    /** Recolors label, description and icon with the error foreground; overlay stays neutral. */
    Destructive,
}

/** Resolved colors for menu surfaces and rows. */
@Immutable
public data class MenuColors(
    val containerColor: Color,
    val contentColor: Color,
    val itemHoverColor: Color,
    val itemPressedColor: Color,
    val itemIconColor: Color,
    val itemDescriptionColor: Color,
    val destructiveColor: Color,
    val dividerColor: Color,
    val groupHeadingColor: Color,
)

/** Defaults and token accessors shared by [DropdownMenu], [ContextMenu], [MoreMenu] and their rows. */
public object MenuDefaults {
    /** Menu surface shape: the Astryx container radius (12dp). */
    public val shape: Shape
        @Composable @ReadOnlyComposable get() = ShapeKeyTokens.Container.value

    /** Menu row shape: the Astryx element radius (8dp), i.e. container radius minus the 4dp inset. */
    public val itemShape: Shape
        @Composable @ReadOnlyComposable get() = ShapeKeyTokens.Element.value

    /** Menus float just above content (Astryx `--shadow-low`). */
    public val elevation: ElevationLevel = ElevationLevel.Low

    /** Surface inset around rows (Astryx `--spacing-1` = 4dp). */
    public val padding: Dp = MenuTokens.Padding

    /** Gap between rows (Astryx `--spacing-0-5` = 2dp). */
    public val gap: Dp = MenuTokens.Gap

    /** Height cap before the menu scrolls (Astryx 300dp). */
    public val maxHeight: Dp = MenuTokens.MaxHeight

    /** Row inline padding (Astryx `--spacing-2` = 8dp). */
    public val itemPaddingInline: Dp = MenuTokens.ItemPaddingInline

    /** Gap between a row's icon, text block and end content (8dp). */
    public val itemGap: Dp = MenuTokens.ItemGap

    /** Icon size used in menu rows (Astryx sm = 16dp). */
    public val itemIconSize: Dp = MenuTokens.ItemIconSize

    /** Minimum width of a [ContextMenu] surface (Astryx 160dp). */
    public val contextMinWidth: Dp = MenuTokens.ContextMinWidth

    /** Row block padding for [size]: 4 / 6 / 8 dp. */
    public fun itemPaddingBlock(size: MenuSize = MenuSize.Md): Dp = when (size) {
        MenuSize.Sm -> MenuTokens.ItemPaddingBlockSm
        MenuSize.Md -> MenuTokens.ItemPaddingBlockMd
        MenuSize.Lg -> MenuTokens.ItemPaddingBlockLg
    }

    /** Resolved menu surface, row and divider colors in the current theme. */
    @Composable
    public fun colors(): MenuColors {
        val scheme = C5Theme.colorScheme
        return MenuColors(
            containerColor = scheme.fromToken(MenuTokens.ContainerColor),
            contentColor = scheme.fromToken(MenuTokens.ContentColor),
            itemHoverColor = scheme.fromToken(MenuTokens.ItemHoverColor),
            itemPressedColor = scheme.fromToken(MenuTokens.ItemPressedColor),
            itemIconColor = scheme.fromToken(MenuTokens.ItemIconColor),
            itemDescriptionColor = scheme.fromToken(MenuTokens.ItemDescriptionColor),
            destructiveColor = scheme.fromToken(MenuTokens.ItemDestructiveColor),
            dividerColor = scheme.fromToken(MenuTokens.DividerColor),
            groupHeadingColor = scheme.fromToken(MenuTokens.GroupHeadingColor),
        )
    }
}

/**
 * An anchored dropdown menu. Compose [trigger] and a [content] column of [DropdownMenuItem]s,
 * [DropdownMenuDivider]s and [DropdownMenuGroup]s in a popup under (or beside) the trigger.
 *
 * The popup matches the trigger's width as a minimum unless an explicit [width] is given, closes
 * on Escape and outside presses, and dismisses automatically when a row without
 * `hasCloseOnSelect = false` is activated.
 *
 * @param expanded whether the menu popup is shown.
 * @param onDismissRequest called when Escape, an outside press or a row activation closes the menu.
 * @param modifier modifier applied to the trigger wrapper box.
 * @param trigger content that opens the menu (typically a button); measured for the min width.
 * @param placement preferred side of the trigger; flips when it would overflow the window.
 * @param alignment alignment along the trigger's cross axis.
 * @param width explicit fixed menu width; when `null` the menu grows to its content and is at least as wide as the trigger.
 * @param size row density inherited by menu rows.
 * @param colors colors inherited by the surface and rows; defaults to [MenuDefaults.colors].
 * @param matchTriggerWidth makes the menu at least as wide as the trigger when [width] is `null`.
 * @param label optional accessibility pane title for the menu popup.
 * @param content rows of the menu.
 */
@Composable
public fun DropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    trigger: @Composable () -> Unit,
    placement: PopupPlacement = PopupPlacement.Below,
    alignment: PopupAlignment = PopupAlignment.Start,
    width: Dp? = null,
    size: MenuSize = MenuSize.Md,
    colors: MenuColors = MenuDefaults.colors(),
    matchTriggerWidth: Boolean = true,
    label: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    var triggerWidthPx by remember { mutableIntStateOf(0) }
    val triggerWidth = with(LocalDensity.current) { triggerWidthPx.toDp() }
    val positionProvider = rememberAnchorPositionProvider(
        placement = placement,
        alignment = alignment,
        gap = MenuTokens.AnchorGap,
    )
    Box(
        modifier = modifier.onGloballyPositioned { triggerWidthPx = it.size.width },
    ) {
        trigger()
        if (expanded) {
            Popup(
                popupPositionProvider = positionProvider,
                onDismissRequest = onDismissRequest,
                properties = PopupProperties(
                    focusable = true,
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true,
                ),
            ) {
                MenuSurface(
                    modifier = if (label != null) {
                        Modifier.semantics { paneTitle = label }
                    } else {
                        Modifier
                    },
                    width = width,
                    minWidth = if (matchTriggerWidth) triggerWidth else 0.dp,
                    colors = colors,
                ) {
                    CompositionLocalProvider(
                        LocalMenuSize provides size,
                        LocalMenuColors provides colors,
                        LocalMenuDismiss provides onDismissRequest,
                    ) {
                        content()
                    }
                }
            }
        }
    }
}

/**
 * A single actionable row inside a menu: optional leading [icon], [label], optional secondary
 * [description] and trailing [endContent].
 *
 * Hover/focus paint the shared neutral overlay and press paints the pressed overlay; a disabled
 * row sits at 50% opacity; [MenuItemVariant.Destructive] recolors the label, description and icon
 * with the error foreground. Activating the row runs [onClick] and then closes the enclosing menu
 * unless [hasCloseOnSelect] is `false`.
 *
 * @param label primary row text.
 * @param onClick invoked when the row is activated.
 * @param modifier modifier applied to the row.
 * @param icon optional leading icon.
 * @param description optional supporting text under the label.
 * @param endContent optional trailing content (shortcut hint, badge, …).
 * @param enabled when `false` the row is dimmed and ignores input.
 * @param variant default or destructive styling.
 * @param hasCloseOnSelect closes the enclosing menu after [onClick].
 * @param size row density; defaults to the enclosing menu's size.
 * @param colors row colors; defaults to the enclosing menu's colors.
 */
@Composable
public fun DropdownMenuItem(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    description: String? = null,
    endContent: (@Composable RowScope.() -> Unit)? = null,
    enabled: Boolean = true,
    variant: MenuItemVariant = MenuItemVariant.Default,
    hasCloseOnSelect: Boolean = true,
    size: MenuSize? = null,
    colors: MenuColors? = null,
) {
    val resolvedSize = size ?: LocalMenuSize.current
    val resolvedColors = colors ?: LocalMenuColors.current ?: MenuDefaults.colors()
    val closeMenu = LocalMenuDismiss.current
    val destructive = variant == MenuItemVariant.Destructive
    val labelColor = if (destructive) resolvedColors.destructiveColor else resolvedColors.contentColor
    val descriptionColor = if (destructive) resolvedColors.destructiveColor else resolvedColors.itemDescriptionColor
    val iconTint = if (destructive) resolvedColors.destructiveColor else resolvedColors.itemIconColor
    val shape = MenuDefaults.itemShape
    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else MenuTokens.ItemDisabledAlpha)
            .clip(shape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    onClick()
                    if (hasCloseOnSelect) closeMenu?.invoke()
                },
            )
            .padding(
                horizontal = MenuDefaults.itemPaddingInline,
                vertical = MenuDefaults.itemPaddingBlock(resolvedSize),
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MenuDefaults.itemGap),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                size = MenuDefaults.itemIconSize,
                tint = iconTint,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MenuTokens.ItemLabelStyle.value,
                color = labelColor,
            )
            if (!description.isNullOrEmpty()) {
                Text(
                    text = description,
                    style = MenuTokens.ItemDescriptionStyle.value,
                    color = descriptionColor,
                )
            }
        }
        endContent?.invoke(this)
    }
}

/**
 * A horizontal rule separating groups of menu rows, inset by the menu's row padding vertically.
 */
@Composable
public fun DropdownMenuDivider(
    modifier: Modifier = Modifier,
    colors: MenuColors? = null,
) {
    val resolvedColors = colors ?: LocalMenuColors.current ?: MenuDefaults.colors()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = MenuTokens.DividerMarginBlock)
            .height(MenuTokens.DividerHeight)
            .background(resolvedColors.dividerColor),
    )
}

/**
 * A titled group of menu rows. The optional [title] renders in supporting typography with the
 * secondary text color and is not focusable; rows follow below in the menu's column.
 *
 * @param modifier modifier applied to the group column.
 * @param title optional non-interactive heading above the rows.
 * @param colors colors for the heading; defaults to the enclosing menu's colors.
 * @param content menu rows in the group.
 */
@Composable
public fun DropdownMenuGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    colors: MenuColors? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val resolvedColors = colors ?: LocalMenuColors.current ?: MenuDefaults.colors()
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MenuDefaults.gap),
    ) {
        if (!title.isNullOrEmpty()) {
            Text(
                text = title,
                modifier = Modifier.padding(
                    horizontal = MenuTokens.GroupHeadingPaddingInline,
                    vertical = MenuTokens.GroupHeadingPaddingBlock,
                ),
                style = MenuTokens.GroupHeadingStyle.value,
                color = resolvedColors.groupHeadingColor,
            )
        }
        content()
    }
}
