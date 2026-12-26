package io.c5s.astryx

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.icons.C5Icons

/**
 * Overflow menu: an icon-only, ghost three-dot trigger that opens a [DropdownMenu] of actions.
 *
 * Uncontrolled by default; pass [expanded] and [onExpandedChange] to hoist the open state. The
 * trigger is disabled with the rest of the component when [enabled] is `false`.
 *
 * @param modifier modifier applied to the trigger wrapper box.
 * @param expanded controlled open state; `null` lets the menu manage its own state.
 * @param onExpandedChange called with the requested open state whenever the menu opens or closes.
 * @param label accessible label of the trigger button and menu pane; defaults to "More options".
 * @param icon trigger icon; defaults to the horizontal three-dot [C5Icons.More].
 * @param enabled when `false` the trigger ignores input.
 * @param variant visual style of the trigger button; defaults to ghost.
 * @param size trigger button size.
 * @param placement preferred side of the trigger; flips when it would overflow the window.
 * @param alignment alignment along the trigger's cross axis.
 * @param menuSize row density inherited by menu rows.
 * @param colors colors inherited by the menu surface and rows.
 * @param content rows of the menu.
 */
@Composable
public fun MoreMenu(
    modifier: Modifier = Modifier,
    expanded: Boolean? = null,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    label: String = "More options",
    icon: ImageVector = C5Icons.More,
    enabled: Boolean = true,
    variant: ButtonVariant = ButtonVariant.Ghost,
    size: ButtonSize = ButtonSize.Md,
    placement: PopupPlacement = PopupPlacement.Below,
    alignment: PopupAlignment = PopupAlignment.Start,
    menuSize: MenuSize = MenuSize.Md,
    colors: MenuColors = MenuDefaults.colors(),
    content: @Composable ColumnScope.() -> Unit,
) {
    var internalExpanded by remember { mutableStateOf(false) }
    val isOpen = expanded ?: internalExpanded
    val setOpen: (Boolean) -> Unit = { open ->
        if (expanded == null) internalExpanded = open
        onExpandedChange?.invoke(open)
    }
    DropdownMenu(
        expanded = isOpen,
        onDismissRequest = { setOpen(false) },
        modifier = modifier,
        trigger = {
            IconButton(
                label = label,
                icon = icon,
                onClick = { setOpen(!isOpen) },
                enabled = enabled,
                variant = variant,
                size = size,
            )
        },
        placement = placement,
        alignment = alignment,
        size = menuSize,
        colors = colors,
        label = label,
        content = content,
    )
}
