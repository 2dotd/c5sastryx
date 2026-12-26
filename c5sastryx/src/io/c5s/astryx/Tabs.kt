package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.TabsTokens

/** Size of tabs in [TabList]: sm 28dp, md 32dp, lg 36dp. */
public enum class TabListSize {
    Sm,
    Md,
    Lg,
}

/** Tab strip layout: [Hug] content width with horizontal scrolling, or [Fill] equal width. */
public enum class TabListLayout {
    Hug,
    Fill,
}

internal data class TabListContext(
    val selectedValue: String?,
    val onSelect: (String) -> Unit,
    val size: TabListSize,
    val indicatorOffset: Dp,
)

internal val LocalTabListContext = compositionLocalOf<TabListContext?> { null }

private fun TabListSize.height(): Dp = when (this) {
    TabListSize.Sm -> TabsTokens.HeightSm
    TabListSize.Md -> TabsTokens.HeightMd
    TabListSize.Lg -> TabsTokens.HeightLg
}

private fun TabListSize.iconSize(): Dp = when (this) {
    TabListSize.Sm -> TabsTokens.IconSm
    TabListSize.Md -> TabsTokens.IconMd
    TabListSize.Lg -> TabsTokens.IconLg
}

/**
 * Horizontal tab strip with 2dp accent indicator under the selected tab. With [hasDivider] a 1dp
 * bottom border is drawn and the indicator overlaps it. Use [Tab] children and controlled [value].
 */
@Composable
public fun TabList(
    value: String?,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    size: TabListSize = TabListSize.Md,
    layout: TabListLayout = TabListLayout.Hug,
    hasDivider: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val dividerColor = C5Theme.colorScheme.fromToken(TabsTokens.DividerColor)
    val dividerWidth = C5Theme.sizes.borderWidth
    val borderModifier = if (hasDivider) {
        Modifier
            .fillMaxWidth()
            .drawBehind {
                val stroke = dividerWidth.toPx()
                val canvasWidth = this.size.width
                val canvasHeight = this.size.height
                drawRect(
                    color = dividerColor,
                    topLeft = androidx.compose.ui.geometry.Offset(0f, canvasHeight - stroke),
                    size = androidx.compose.ui.geometry.Size(canvasWidth, stroke),
                )
            }
            .padding(bottom = TabsTokens.DividerPaddingBottom)
    } else {
        Modifier.fillMaxWidth()
    }
    val context = TabListContext(
        selectedValue = value,
        onSelect = onChange,
        size = size,
        indicatorOffset = if (hasDivider) 5.dp else 0.dp,
    )
    CompositionLocalProvider(LocalTabListContext provides context) {
        val rowModifier = when (layout) {
            TabListLayout.Hug -> Modifier.horizontalScroll(rememberScrollState())
            TabListLayout.Fill -> Modifier.fillMaxWidth()
        }
        Box(modifier = modifier) {
            Row(
                modifier = if (layout == TabListLayout.Fill) borderModifier else Modifier.then(borderModifier),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(TabsTokens.Gap),
            ) {
                Row(
                    modifier = rowModifier,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(TabsTokens.Gap),
                    content = content,
                )
            }
        }
    }
}

/** Individual tab inside [TabList]; controlled by the enclosing list's value. */
@Composable
public fun Tab(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    selectedIcon: ImageVector? = null,
    endContent: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val context = LocalTabListContext.current
    val isSelected = context?.selectedValue == value
    val size = context?.size ?: TabListSize.Md
    val shape = C5Theme.shapes.fromToken(TabsTokens.Shape)
    val textColor = when {
        !enabled -> C5Theme.colorScheme.fromToken(TabsTokens.DisabledText)
        isSelected -> C5Theme.colorScheme.fromToken(TabsTokens.SelectedText)
        else -> C5Theme.colorScheme.fromToken(TabsTokens.Text)
    }
    val indicatorColor = C5Theme.colorScheme.fromToken(TabsTokens.IndicatorColor)
    val iconVector = if (isSelected) selectedIcon ?: icon else icon
    val indicatorOffset = context?.indicatorOffset ?: 0.dp
    Box(
        modifier = modifier
            .height(size.height())
            .clip(shape)
            .selectable(
                selected = isSelected,
                enabled = enabled,
                role = Role.Tab,
                onClick = {
                    context?.onSelect?.invoke(value)
                    onClick?.invoke()
                },
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = TabsTokens.PaddingInline),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (iconVector != null) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = null,
                    size = size.iconSize(),
                    tint = textColor,
                )
                Spacer(Modifier.width(TabsTokens.IconGap))
            }
            Text(
                text = label,
                style = C5Theme.typography.fromToken(TabsTokens.Style).copy(
                    fontWeight = FontWeight(
                        if (isSelected) TabsTokens.WeightSemiBold else TabsTokens.WeightRegular,
                    ),
                ),
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (endContent != null) endContent()
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = indicatorOffset)
                .fillMaxWidth()
                .height(TabsTokens.IndicatorHeight)
                .background(if (isSelected) indicatorColor else Color.Transparent),
        )
    }
}

/** Option rendered in a [TabMenu] dropdown. */
public data class TabMenuOption(
    val value: String,
    val label: String,
    val icon: ImageVector? = null,
)

/**
 * Dropdown tab menu: trigger shaped like a tab with a rotating chevron and a 2dp indicator when a
 * [selectedValue] is present. Options render in a popup with a checkmark on the selected entry.
 */
@Composable
public fun TabMenu(
    label: String,
    options: List<TabMenuOption>,
    modifier: Modifier = Modifier,
    selectedValue: String? = null,
    onSelect: (String) -> Unit = {},
    enabled: Boolean = true,
) {
    var open by remember { mutableStateOf(false) }
    val shape = C5Theme.shapes.fromToken(TabsTokens.Shape)
    val textColor = when {
        !enabled -> C5Theme.colorScheme.fromToken(TabsTokens.DisabledText)
        selectedValue != null -> C5Theme.colorScheme.fromToken(TabsTokens.SelectedText)
        else -> C5Theme.colorScheme.fromToken(TabsTokens.Text)
    }
    val hasSelection = selectedValue != null
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .height(TabListSize.Md.height())
                .clip(shape)
                .clickable(enabled = enabled, role = Role.Button) { open = !open }
                .semantics(mergeDescendants = true) { selected = hasSelection },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = TabsTokens.PaddingInline),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = label,
                    style = C5Theme.typography.fromToken(TabsTokens.Style).copy(
                        fontWeight = FontWeight(
                            if (hasSelection) TabsTokens.WeightSemiBold else TabsTokens.WeightRegular,
                        ),
                    ),
                    color = textColor,
                    maxLines = 1,
                )
                Spacer(Modifier.width(TabsTokens.ChevronGap))
                Icon(
                    imageVector = if (open) C5Icons.ChevronUp else C5Icons.ChevronDown,
                    contentDescription = null,
                    size = TabsTokens.ChevronSize,
                    tint = textColor,
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(TabsTokens.IndicatorHeight)
                    .background(
                        if (hasSelection) {
                            C5Theme.colorScheme.fromToken(TabsTokens.MenuIndicatorColor)
                        } else {
                            Color.Transparent
                        },
                    ),
            )
        }
        if (open) {
            Popup(
                onDismissRequest = { open = false },
                properties = PopupProperties(focusable = true),
            ) {
                Surface(
                    modifier = Modifier
                        .padding(top = C5Theme.spacing.spacing1)
                        .widthIn(min = 160.dp),
                    shape = C5Theme.shapes.fromToken(TabsTokens.MenuRadius),
                    color = C5Theme.colorScheme.backgroundPopover,
                    border = androidx.compose.foundation.BorderStroke(
                        C5Theme.sizes.borderWidth,
                        C5Theme.colorScheme.fromToken(TabsTokens.DividerColor),
                    ),
                    shadowElevation = C5Theme.spacing.spacing2,
                ) {
                    Column(
                        modifier = Modifier.padding(TabsTokens.MenuPadding),
                        verticalArrangement = Arrangement.spacedBy(TabsTokens.MenuGap),
                    ) {
                        options.forEach { option ->
                            val isSelected = option.value == selectedValue
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(C5Theme.shapes.fromToken(TabsTokens.MenuItemRadius))
                                    .clickable(role = Role.Button) {
                                        open = false
                                        onSelect(option.value)
                                    }
                                    .padding(
                                        horizontal = TabsTokens.MenuItemPaddingInline,
                                        vertical = TabsTokens.MenuItemPaddingBlock,
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(TabsTokens.MenuItemGap),
                            ) {
                                if (option.icon != null) {
                                    Icon(
                                        imageVector = option.icon,
                                        contentDescription = null,
                                        size = TabsTokens.ChevronSize,
                                        tint = C5Theme.colorScheme.fromToken(TabsTokens.MenuSecondary),
                                    )
                                }
                                Text(
                                    text = option.label,
                                    modifier = Modifier.weight(1f),
                                    style = C5Theme.typography.fromToken(TabsTokens.MenuItemStyle).copy(
                                        fontWeight = FontWeight(
                                            if (isSelected) TabsTokens.WeightMedium else TabsTokens.WeightRegular,
                                        ),
                                    ),
                                    color = C5Theme.colorScheme.fromToken(TabsTokens.MenuText),
                                    maxLines = 1,
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = C5Icons.Check,
                                        contentDescription = null,
                                        size = TabsTokens.CheckSize,
                                        tint = C5Theme.colorScheme.fromToken(TabsTokens.MenuText),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
