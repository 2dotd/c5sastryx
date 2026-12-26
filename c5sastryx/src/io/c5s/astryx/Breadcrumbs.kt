package io.c5s.astryx

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.BreadcrumbsTokens

/** Text scale for [Breadcrumbs] (`default` 14dp and `supporting` 12dp). */
public enum class BreadcrumbsSize {
    Default,
    Supporting,
}

/** Data item for the list-based [Breadcrumbs] overload. */
public data class Breadcrumb(
    val label: String,
    val onClick: (() -> Unit)? = null,
    val icon: ImageVector? = null,
)

/**
 * Hierarchical breadcrumb trail. The last item in [items] renders as the current page (semibold,
 * primary text, selected semantics) and the preceding items render as links.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
public fun Breadcrumbs(
    items: List<Breadcrumb>,
    modifier: Modifier = Modifier,
    size: BreadcrumbsSize = BreadcrumbsSize.Default,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(BreadcrumbsTokens.Gap),
        verticalArrangement = Arrangement.spacedBy(0.dp, Alignment.CenterVertically),
    ) {
        items.forEachIndexed { index, item ->
            val isLast = index == items.lastIndex
            BreadcrumbItem(
                label = item.label,
                isCurrent = isLast,
                icon = item.icon,
                onClick = if (isLast) null else item.onClick,
                showSeparator = index > 0,
                size = size,
            )
        }
    }
}

/** Slot-based [Breadcrumbs] row; supply [BreadcrumbItem]s yourself. */
@Composable
public fun Breadcrumbs(
    modifier: Modifier = Modifier,
    size: BreadcrumbsSize = BreadcrumbsSize.Default,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BreadcrumbsTokens.Gap),
    ) {
        content()
    }
}

/**
 * One breadcrumb entry: optional leading icon, label, and optional leading chevron separator.
 * Current entries are semibold and marked selected; links use secondary text.
 */
@Composable
public fun BreadcrumbItem(
    label: String,
    modifier: Modifier = Modifier,
    isCurrent: Boolean = false,
    isDisabled: Boolean = false,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    showSeparator: Boolean = false,
    size: BreadcrumbsSize = BreadcrumbsSize.Default,
) {
    val textColor = when {
        isDisabled -> C5Theme.colorScheme.fromToken(BreadcrumbsTokens.DisabledColor)
        isCurrent && size == BreadcrumbsSize.Supporting ->
            C5Theme.colorScheme.fromToken(BreadcrumbsTokens.SupportingCurrentColor)
        isCurrent -> C5Theme.colorScheme.fromToken(BreadcrumbsTokens.CurrentColor)
        else -> C5Theme.colorScheme.fromToken(BreadcrumbsTokens.LinkColor)
    }
    val typographyToken = if (size == BreadcrumbsSize.Supporting) {
        BreadcrumbsTokens.SupportingStyle
    } else {
        BreadcrumbsTokens.DefaultStyle
    }
    val textStyle = C5Theme.typography.fromToken(typographyToken).copy(
        fontWeight = FontWeight(
            if (isCurrent) BreadcrumbsTokens.CurrentWeight else BreadcrumbsTokens.RegularWeight,
        ),
    )
    Row(
        modifier = modifier.semantics(mergeDescendants = true) { selected = isCurrent },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BreadcrumbsTokens.ItemGap),
    ) {
        if (showSeparator) {
            Icon(
                imageVector = C5Icons.ChevronRight,
                contentDescription = null,
                modifier = Modifier.padding(vertical = BreadcrumbsTokens.SeparatorPaddingBlock),
                size = BreadcrumbsTokens.SeparatorSize,
                tint = C5Theme.colorScheme.fromToken(BreadcrumbsTokens.SeparatorColor),
            )
        }
        Row(
            modifier = Modifier
                .height(if (size == BreadcrumbsSize.Supporting) 20.dp else 24.dp)
                .then(
                    if (onClick != null && !isCurrent && !isDisabled) {
                        Modifier.clickable(role = Role.Button, onClick = onClick)
                    } else {
                        Modifier
                    },
                )
                .padding(vertical = BreadcrumbsTokens.ItemPaddingBlock),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BreadcrumbsTokens.ItemGap),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    size = BreadcrumbsTokens.IconSize,
                    tint = if (isDisabled) {
                        C5Theme.colorScheme.fromToken(BreadcrumbsTokens.DisabledColor)
                    } else {
                        C5Theme.colorScheme.fromToken(BreadcrumbsTokens.IconColor)
                    },
                )
            }
            Text(
                text = label,
                style = textStyle,
                color = textColor,
                maxLines = 1,
            )
        }
    }
}
