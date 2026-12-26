package io.c5s.astryx

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.TreeListTokens

/** Vertical density of [TreeList] rows; the label style is the same at every density. */
public enum class TreeListDensity {
    Compact,
    Balanced,
    Spacious,
}

/** Visual treatment of the hierarchy connector lines. */
public enum class TreeListVariant {
    LineGuides,
    NoGuides,
}

/**
 * One node in a [TreeList]. [children] renders an expand/collapse chevron; [expanded] seeds the
 * initial state (a row the user toggled keeps the user's state). [onClick] makes the whole row
 * clickable; without it, clicking a row with children toggles its children.
 */
public data class TreeListItemData(
    val id: String,
    val label: String,
    val description: String? = null,
    val startContent: (@Composable () -> Unit)? = null,
    val endContent: (@Composable () -> Unit)? = null,
    val children: List<TreeListItemData> = emptyList(),
    val onClick: (() -> Unit)? = null,
    val enabled: Boolean = true,
    val selected: Boolean = false,
    val expanded: Boolean = false,
)

/**
 * Expandable tree for hierarchical data. [items] are provided as recursive [TreeListItemData];
 * rows indent by a 16dp step per nesting level and, in [TreeListVariant.LineGuides] (the default),
 * draw connector lines aligned to parent chevrons. Rows are separated by a 2dp gap.
 *
 * Rows with children render a chevron toggle; leaf rows reserve the chevron column whenever the
 * tree contains any expandable item so labels line up under their ancestors. [header] is rendered
 * above the rows with an 8dp bottom margin.
 */
@Composable
public fun TreeList(
    items: List<TreeListItemData>,
    modifier: Modifier = Modifier,
    density: TreeListDensity = TreeListDensity.Balanced,
    variant: TreeListVariant = TreeListVariant.LineGuides,
    header: (@Composable () -> Unit)? = null,
    toggleChildrenLabel: String = TreeListTokens.ToggleChildrenLabel,
) {
    val expandedFromItems = remember(items) { collectExpandedKeys(items) }
    var overrides by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    val hasExpandableItems = remember(items) { items.any(::containsExpandable) }
    val isExpanded: (String) -> Boolean = { id ->
        overrides[id] ?: (id in expandedFromItems)
    }
    val onToggle: (String) -> Unit = { id ->
        val current = overrides[id] ?: (id in expandedFromItems)
        overrides = overrides + (id to !current)
    }
    Column(modifier = modifier) {
        if (header != null) {
            Box(modifier = Modifier.padding(bottom = TreeListTokens.HeaderMarginBottom)) {
                header()
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(TreeListTokens.RowGap)) {
            TreeListRows(
                items = items,
                nestedLevel = 0,
                ancestorsIsLast = emptyList(),
                hasExpandableItems = hasExpandableItems,
                density = density,
                variant = variant,
                isExpanded = isExpanded,
                onToggle = onToggle,
                toggleChildrenLabel = toggleChildrenLabel,
            )
        }
    }
}

@Composable
private fun TreeListRows(
    items: List<TreeListItemData>,
    nestedLevel: Int,
    ancestorsIsLast: List<Boolean>,
    hasExpandableItems: Boolean,
    density: TreeListDensity,
    variant: TreeListVariant,
    isExpanded: (String) -> Boolean,
    onToggle: (String) -> Unit,
    toggleChildrenLabel: String,
) {
    val lastIndex = items.lastIndex
    items.forEachIndexed { index, item ->
        val hasChildren = item.children.isNotEmpty()
        val isLast = index == lastIndex
        val expanded = hasChildren && isExpanded(item.id)
        TreeListRow(
            item = item,
            hasChildren = hasChildren,
            expanded = expanded,
            hasExpandableItems = hasExpandableItems,
            nestedLevel = nestedLevel,
            isLast = isLast,
            ancestorsIsLast = ancestorsIsLast,
            density = density,
            variant = variant,
            onToggle = { onToggle(item.id) },
            toggleChildrenLabel = toggleChildrenLabel,
        )
        if (expanded) {
            TreeListRows(
                items = item.children,
                nestedLevel = nestedLevel + 1,
                ancestorsIsLast = ancestorsIsLast + isLast,
                hasExpandableItems = hasExpandableItems,
                density = density,
                variant = variant,
                isExpanded = isExpanded,
                onToggle = onToggle,
                toggleChildrenLabel = toggleChildrenLabel,
            )
        }
    }
}

@Composable
private fun TreeListRow(
    item: TreeListItemData,
    hasChildren: Boolean,
    expanded: Boolean,
    hasExpandableItems: Boolean,
    nestedLevel: Int,
    isLast: Boolean,
    ancestorsIsLast: List<Boolean>,
    density: TreeListDensity,
    variant: TreeListVariant,
    onToggle: () -> Unit,
    toggleChildrenLabel: String,
) {
    val reservesChevronColumn = !hasChildren && hasExpandableItems
    val indent = TreeListTokens.LevelIndent * nestedLevel +
        if (reservesChevronColumn) {
            TreeListTokens.ChevronSize + TreeListTokens.ContentGap
        } else {
            0.dp
        }
    val shape = TreeListTokens.Shape.value
    val labelColor = C5Theme.colorScheme.fromToken(TreeListTokens.LabelColor)
    val descriptionColor = C5Theme.colorScheme.fromToken(TreeListTokens.DescriptionColor)
    val selectedColor = C5Theme.colorScheme.fromToken(TreeListTokens.SelectedBackground)
    val chevronColor = C5Theme.colorScheme.fromToken(TreeListTokens.ChevronColor)
    val background = if (item.selected) selectedColor else Color.Transparent
    val rowAction: (() -> Unit)? = when {
        item.onClick != null -> item.onClick
        hasChildren -> onToggle
        else -> null
    }
    val verticalPadding = when (density) {
        TreeListDensity.Compact -> TreeListTokens.PaddingBlockCompact
        TreeListDensity.Balanced -> TreeListTokens.PaddingBlockBalanced
        TreeListDensity.Spacious -> TreeListTokens.PaddingBlockSpacious
    }
    val rowModifier = Modifier
        .fillMaxWidth()
        .alpha(if (item.enabled) 1f else TreeListTokens.DisabledAlpha)
        .background(background, shape)
        .then(
            if (rowAction != null) {
                Modifier.clickable(
                    enabled = item.enabled,
                    role = Role.Button,
                    onClick = rowAction,
                )
            } else {
                Modifier
            },
        )
        .clip(shape)
        .semantics { if (item.selected) selected = true }
        .padding(horizontal = TreeListTokens.PaddingInline, vertical = verticalPadding)
        .padding(start = indent)
    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = rowModifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TreeListTokens.ContentGap),
        ) {
            if (hasChildren) {
                TreeListChevron(
                    expanded = expanded,
                    enabled = item.enabled,
                    tint = chevronColor,
                    contentDescription = toggleChildrenLabel,
                    onClick = onToggle,
                )
            }
            item.startContent?.invoke()
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.label,
                    style = TreeListTokens.LabelStyle.value,
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.description != null) {
                    Text(
                        text = item.description,
                        style = TreeListTokens.DescriptionStyle.value,
                        color = descriptionColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            item.endContent?.invoke()
        }
        if (variant == TreeListVariant.LineGuides) {
            TreeListGuides(
                ancestorsIsLast = ancestorsIsLast,
                nestedLevel = nestedLevel,
                isLast = isLast,
            )
        }
    }
}

@Composable
private fun TreeListChevron(
    expanded: Boolean,
    enabled: Boolean,
    tint: Color,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val motion = C5Theme.motionScheme
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = tween(durationMillis = motion.durationFast, easing = motion.easeStandard),
        label = "treeListChevron",
    )
    Box(
        modifier = Modifier
            .size(TreeListTokens.ChevronSize)
            .clip(TreeListTokens.ChevronRadius.value)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = C5Icons.ChevronRight,
            contentDescription = null,
            modifier = Modifier.rotate(rotation),
            size = TreeListTokens.ChevronSize,
            tint = tint,
        )
    }
}

@Composable
private fun BoxScope.TreeListGuides(
    ancestorsIsLast: List<Boolean>,
    nestedLevel: Int,
    isLast: Boolean,
) {
    val guideColor = C5Theme.colorScheme.fromToken(TreeListTokens.GuideColor)
    val density = LocalDensity.current
    val gapPx = with(density) { TreeListTokens.RowGap.toPx() }
    val lineWidthPx = with(density) { TreeListTokens.GuideLineWidth.toPx() }
    val startPx = with(density) { TreeListTokens.GuideColumnStart.toPx() }
    val indentPx = with(density) { TreeListTokens.LevelIndent.toPx() }
    val columnWidthPx = with(density) { TreeListTokens.GuideColumnWidth.toPx() }
    Box(
        modifier = Modifier
            .matchParentSize()
            .drawBehind {
                fun columnX(level: Int): Float =
                    startPx + level * indentPx + (columnWidthPx - lineWidthPx) / 2f
                val bridgedHeight = size.height + gapPx
                val continuationLevels = (nestedLevel - 1).coerceAtLeast(0)
                for (level in 0 until continuationLevels) {
                    if (!ancestorsIsLast.getOrElse(level + 1) { true }) {
                        drawRect(
                            color = guideColor,
                            topLeft = Offset(columnX(level), 0f),
                            size = Size(lineWidthPx, bridgedHeight),
                        )
                    }
                }
                if (nestedLevel > 0) {
                    val height = if (isLast) size.height else bridgedHeight
                    drawRect(
                        color = guideColor,
                        topLeft = Offset(columnX(nestedLevel - 1), 0f),
                        size = Size(lineWidthPx, height),
                    )
                }
            },
    )
}

private fun collectExpandedKeys(items: List<TreeListItemData>): Set<String> {
    val result = LinkedHashSet<String>()
    fun walk(list: List<TreeListItemData>) {
        for (item in list) {
            if (item.expanded && item.children.isNotEmpty()) {
                result += item.id
            }
            if (item.children.isNotEmpty()) {
                walk(item.children)
            }
        }
    }
    walk(items)
    return result
}

private fun containsExpandable(item: TreeListItemData): Boolean {
    if (item.children.isNotEmpty()) {
        return true
    }
    return false
}
