package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.tokens.OutlineTokens

/** Heading entry rendered by [Outline]. */
public data class OutlineItem(
    val id: String,
    val label: String,
    val level: Int = 2,
)

/** Density of [Outline] items: default 8dp block padding, compact 4dp. */
public enum class OutlineDensity {
    Default,
    Compact,
}

/**
 * Table-of-contents navigation: a 2dp vertical track with an active indicator strip beside each
 * heading link. Links are indented by heading [OutlineItem.level] (2 → 12dp, 3 → 28dp, 4 → 44dp,
 * 5+ → 48dp) and the active link is semibold with primary text. Controlled when [activeId] is
 * provided, otherwise keeps the first item (or the last clicked item) active.
 */
@Composable
public fun Outline(
    items: List<OutlineItem>,
    modifier: Modifier = Modifier,
    activeId: String? = null,
    onActiveIdChange: ((String) -> Unit)? = null,
    label: String = "Table of contents",
    density: OutlineDensity = OutlineDensity.Default,
    onNavigateStart: ((String) -> Unit)? = null,
    onNavigateEnd: ((String) -> Unit)? = null,
    onClick: ((OutlineItem) -> Unit)? = null,
) {
    var internalActive by remember(items) { mutableStateOf(items.firstOrNull()?.id) }
    val currentActive = activeId ?: internalActive
    val trackColor = C5Theme.colorScheme.fromToken(OutlineTokens.TrackColor)
    val indicatorColor = C5Theme.colorScheme.fromToken(OutlineTokens.IndicatorColor)
    val textSecondary = C5Theme.colorScheme.fromToken(OutlineTokens.LinkColor)
    val textPrimary = C5Theme.colorScheme.fromToken(OutlineTokens.ActiveColor)
    val style = C5Theme.typography.fromToken(OutlineTokens.Style)
    val trackWidth = OutlineTokens.TrackWidth
    val shape = C5Theme.shapes.fromToken(OutlineTokens.LinkShape)
    val blockPadding = if (density == OutlineDensity.Compact) {
        OutlineTokens.LinkPaddingBlockCompact
    } else {
        OutlineTokens.LinkPaddingBlockDefault
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = label }
            .drawBehind {
                val width = trackWidth.toPx()
                drawRect(
                    color = trackColor,
                    size = Size(width, size.height),
                )
            },
        verticalArrangement = Arrangement.spacedBy(OutlineTokens.ItemGap),
    ) {
        items.forEach { item ->
            val isActive = item.id == currentActive
            val indent = indentFor(item.level)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        if (isActive) {
                            drawRect(
                                color = indicatorColor,
                                size = Size(trackWidth.toPx(), size.height),
                            )
                        }
                    },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .clickable(role = Role.Button) {
                            onNavigateStart?.invoke(item.id)
                            if (activeId == null) internalActive = item.id
                            onActiveIdChange?.invoke(item.id)
                            onClick?.invoke(item)
                            onNavigateEnd?.invoke(item.id)
                        }
                        .semantics(mergeDescendants = true) { selected = isActive }
                        .padding(
                            start = OutlineTokens.TrackWidth + OutlineTokens.Gap + indent,
                            end = OutlineTokens.LinkPaddingInlineEnd,
                            top = blockPadding,
                            bottom = blockPadding,
                        ),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.label,
                        modifier = Modifier.weight(1f),
                        style = style.copy(
                            fontWeight = FontWeight(
                                if (isActive) OutlineTokens.ActiveWeight else OutlineTokens.RegularWeight,
                            ),
                        ),
                        color = if (isActive) textPrimary else textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private fun indentFor(level: Int): Dp {
    val indentLevel = (level - 1).coerceIn(1, 4)
    return when (indentLevel) {
        1 -> OutlineTokens.IndentLevel1
        2 -> OutlineTokens.IndentLevel2
        3 -> OutlineTokens.IndentLevel3
        else -> OutlineTokens.IndentLevel4
    }
}
