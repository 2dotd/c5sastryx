package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import io.c5s.astryx.tokens.OverflowListTokens
import kotlinx.coroutines.flow.distinctUntilChanged

/** Which end of an [OverflowList] collapses when items exceed the available space. */
public enum class OverflowListCollapseFrom {
    Start,
    End,
}

/** Defaults for [OverflowList]. */
public object OverflowListDefaults {
    /** Gap between items: the Astryx spacing-2 token (8dp). */
    public val Gap: Dp = OverflowListTokens.Gap
}

private data class OverflowResult(
    val visibleCount: Int,
    val rows: Int,
)

/**
 * A horizontal list that hides items which do not fit the available width and, when
 * [overflowRenderer] is provided, renders an overflow indicator receiving the hidden items'
 * original indices. With [maxRows] greater than 1 items wrap across up to that many rows before
 * collapsing. [minVisibleItems] and [maxVisibleItems] bound how many items stay visible
 * (the floor wins when both conflict). Items collapse from [collapseFrom], defaulting to [End].
 *
 * [onOverflowChange] fires with the hidden indices whenever the collapsed set changes, and with
 * an empty list once everything fits again; it stays silent while nothing overflows, including on
 * first composition. [itemContent] receives the 0-based item index.
 */
@Composable
public fun OverflowList(
    count: Int,
    modifier: Modifier = Modifier,
    gap: Dp = OverflowListDefaults.Gap,
    minVisibleItems: Int = 0,
    maxVisibleItems: Int? = null,
    maxRows: Int? = null,
    collapseFrom: OverflowListCollapseFrom = OverflowListCollapseFrom.End,
    overflowRenderer: (@Composable (overflowIndices: List<Int>) -> Unit)? = null,
    onOverflowChange: ((overflowIndices: List<Int>) -> Unit)? = null,
    itemContent: @Composable (index: Int) -> Unit,
) {
    val hiddenState = remember { mutableStateOf(emptyList<Int>()) }
    val latestOnOverflowChange by rememberUpdatedState(onOverflowChange)
    LaunchedEffect(Unit) {
        var reported = false
        snapshotFlow { hiddenState.value }
            .distinctUntilChanged()
            .collect { hidden ->
                if (hidden.isNotEmpty()) {
                    reported = true
                    latestOnOverflowChange?.invoke(hidden)
                } else if (reported) {
                    reported = false
                    latestOnOverflowChange?.invoke(emptyList())
                }
            }
    }
    val gapPx = with(LocalDensity.current) { gap.roundToPx() }
    SubcomposeLayout(modifier = modifier.clipToBounds()) { constraints ->
        if (count <= 0) {
            return@SubcomposeLayout layout(0, 0) {}
        }
        val unbounded = Constraints()
        val measureMeasurables = subcompose("overflowMeasureItems") {
            repeat(count) { index ->
                Box(Modifier.clearAndSetSemantics {}) { itemContent(index) }
            }
        }
        val measuredWidths = measureMeasurables.map { it.measure(unbounded).width }
        val indicatorPlaceholder = if (overflowRenderer != null) {
            subcompose("overflowIndicatorPlaceholder") {
                Box(Modifier.clearAndSetSemantics { }) {
                    overflowRenderer((0 until count).toList())
                }
            }.firstOrNull()?.measure(unbounded)
        } else {
            null
        }
        val availableWidth = if (constraints.hasBoundedWidth) {
            constraints.maxWidth
        } else {
            Int.MAX_VALUE / 2
        }
        val result = computeOverflow(
            widths = measuredWidths,
            gap = gapPx,
            availableWidth = availableWidth,
            indicatorWidth = indicatorPlaceholder?.width ?: 0,
            minVisibleItems = minVisibleItems,
            maxVisibleItems = maxVisibleItems,
            maxRows = maxRows,
            collapseFrom = collapseFrom,
        )
        val visibleCount = result.visibleCount
        val visibleIndices: List<Int>
        val hiddenIndices: List<Int>
        if (collapseFrom == OverflowListCollapseFrom.End) {
            visibleIndices = (0 until visibleCount).toList()
            hiddenIndices = (visibleCount until count).toList()
        } else {
            visibleIndices = (count - visibleCount until count).toList()
            hiddenIndices = (0 until count - visibleCount).toList()
        }
        if (hiddenState.value != hiddenIndices) {
            hiddenState.value = hiddenIndices
        }
        val visiblePlaceables = subcompose("overflowVisibleItems") {
            for (index in visibleIndices) {
                Box { itemContent(index) }
            }
        }.map { it.measure(unbounded) }
        val showIndicator = hiddenIndices.isNotEmpty() && overflowRenderer != null
        val indicatorPlaceable = if (showIndicator) {
            subcompose("overflowIndicator") {
                Box { overflowRenderer(hiddenIndices) }
            }.firstOrNull()?.measure(unbounded)
        } else {
            null
        }
        val multiRow = maxRows != null && maxRows > 1
        if (!multiRow) {
            val ordered: List<Placeable> = buildList {
                if (showIndicator && collapseFrom == OverflowListCollapseFrom.Start && indicatorPlaceable != null) {
                    add(indicatorPlaceable)
                }
                for (placeable in visiblePlaceables) {
                    add(placeable)
                }
                if (showIndicator && collapseFrom == OverflowListCollapseFrom.End && indicatorPlaceable != null) {
                    add(indicatorPlaceable)
                }
            }
            var x = 0
            var maxHeight = 0
            val positions = ArrayList<Pair<Placeable, Int>>(ordered.size)
            for (placeable in ordered) {
                positions += placeable to x
                x += placeable.width + gapPx
                if (placeable.height > maxHeight) {
                    maxHeight = placeable.height
                }
            }
            val contentWidth = (x - gapPx).coerceAtLeast(0)
            val width = constraints.constrainWidth(contentWidth)
            val height = constraints.constrainHeight(maxHeight)
            layout(width, height) {
                for ((placeable, itemX) in positions) {
                    placeable.placeRelative(itemX, 0)
                }
            }
        } else {
            val rowLimit = maxRows.coerceAtLeast(1)
            val ordered: List<Placeable> = buildList {
                if (showIndicator && collapseFrom == OverflowListCollapseFrom.Start && indicatorPlaceable != null) {
                    add(indicatorPlaceable)
                }
                for (placeable in visiblePlaceables) {
                    add(placeable)
                }
                if (showIndicator && collapseFrom == OverflowListCollapseFrom.End && indicatorPlaceable != null) {
                    add(indicatorPlaceable)
                }
            }
            var x = 0
            var y = 0
            var rowHeight = 0
            var rowsUsed = 0
            var maxLineWidth = 0
            val placements = ArrayList<Triple<Placeable, Int, Int>>(ordered.size)
            for (placeable in ordered) {
                if (x > 0 && x + placeable.width > availableWidth && rowsUsed + 1 < rowLimit) {
                    if (x - gapPx > maxLineWidth) {
                        maxLineWidth = x - gapPx
                    }
                    y += rowHeight + gapPx
                    x = 0
                    rowHeight = 0
                    rowsUsed++
                }
                placements += Triple(placeable, x, y)
                x += placeable.width + gapPx
                if (placeable.height > rowHeight) {
                    rowHeight = placeable.height
                }
            }
            if (x - gapPx > maxLineWidth) {
                maxLineWidth = x - gapPx
            }
            val contentHeight = if (placements.isEmpty()) 0 else y + rowHeight
            val width = constraints.constrainWidth(maxLineWidth.coerceAtLeast(0))
            val height = constraints.constrainHeight(contentHeight)
            layout(width, height) {
                for ((placeable, itemX, itemY) in placements) {
                    placeable.placeRelative(itemX, itemY)
                }
            }
        }
    }
}

private fun resolveBounds(
    itemCount: Int,
    minVisibleItems: Int,
    maxVisibleItems: Int?,
): Pair<Int, Int> {
    val floor = minVisibleItems.coerceAtLeast(0).coerceAtMost(itemCount)
    val rawCeiling = maxVisibleItems ?: itemCount
    val ceiling = rawCeiling.coerceAtLeast(0).coerceAtMost(itemCount)
    return floor to ceiling
}

private fun computeOverflow(
    widths: List<Int>,
    gap: Int,
    availableWidth: Int,
    indicatorWidth: Int,
    minVisibleItems: Int,
    maxVisibleItems: Int?,
    maxRows: Int?,
    collapseFrom: OverflowListCollapseFrom,
): OverflowResult {
    val itemCount = widths.size
    if (itemCount == 0) {
        return OverflowResult(visibleCount = 0, rows = 0)
    }
    val (floor, ceiling) = resolveBounds(itemCount, minVisibleItems, maxVisibleItems)
    val orderedWidths = if (collapseFrom == OverflowListCollapseFrom.End) {
        widths
    } else {
        widths.reversed()
    }
    val multiRow = maxRows != null && maxRows > 1
    if (!multiRow) {
        val fitCount = computeSingleLineFit(
            orderedWidths = orderedWidths,
            gap = gap,
            availableWidth = availableWidth,
            indicatorWidth = indicatorWidth,
            floor = floor,
            ceiling = ceiling,
        )
        val visibleCount = fitCount.coerceIn(floor, ceiling)
        return OverflowResult(visibleCount = visibleCount, rows = if (visibleCount > 0) 1 else 0)
    }
    val (count, rows) = computeMultiRowFit(
        orderedWidths = orderedWidths,
        gap = gap,
        availableWidth = availableWidth,
        indicatorWidth = indicatorWidth,
        maxRows = maxRows,
    )
    val visibleCount = count.coerceIn(floor, ceiling)
    val resolvedRows = if (visibleCount == count) {
        rows
    } else {
        countRows(orderedWidths.take(visibleCount), gap, availableWidth)
    }
    return OverflowResult(
        visibleCount = visibleCount,
        rows = if (visibleCount > 0) maxOf(1, resolvedRows) else 0,
    )
}

private fun computeSingleLineFit(
    orderedWidths: List<Int>,
    gap: Int,
    availableWidth: Int,
    indicatorWidth: Int,
    floor: Int,
    ceiling: Int,
): Int {
    val allWidth = orderedWidths.sumOf { it.toLong() } +
        gap.toLong() * maxOf(0, orderedWidths.size - 1)
    if (orderedWidths.size <= ceiling && allWidth <= availableWidth.toLong()) {
        return orderedWidths.size
    }
    var totalWidth = 0L
    var count = 0
    for (i in orderedWidths.indices) {
        if (count >= ceiling) {
            break
        }
        val itemWidth = orderedWidths[i].toLong()
        val gapWidth = if (i > 0) gap.toLong() else 0L
        val candidateWidth = totalWidth + itemWidth + gapWidth
        val isLastItem = i == orderedWidths.lastIndex
        val reservedWidth = if (isLastItem) {
            0L
        } else {
            indicatorWidth.toLong() + if (count > 0 || indicatorWidth > 0) gap.toLong() else 0L
        }
        if (candidateWidth + reservedWidth > availableWidth.toLong() && count >= floor) {
            break
        }
        totalWidth = candidateWidth
        count++
    }
    return count
}

private fun packRows(
    orderedWidths: List<Int>,
    gap: Int,
    availableWidth: Int,
    indicatorReserve: Int,
    maxRows: Int,
): Pair<Int, Int> {
    var placed = 0
    var row = 1
    var rowWidth = 0L
    var index = 0
    while (index < orderedWidths.size) {
        val width = orderedWidths[index].toLong()
        val isFirstInRow = rowWidth == 0L
        val candidate = if (isFirstInRow) width else rowWidth + gap + width
        val onLastRow = row == maxRows
        val reserve = if (onLastRow && indicatorReserve > 0) {
            indicatorReserve.toLong() + gap
        } else {
            0L
        }
        if (candidate + reserve <= availableWidth.toLong()) {
            rowWidth = candidate
            placed++
            index++
            continue
        }
        if (isFirstInRow) {
            if (onLastRow && reserve > 0) {
                break
            }
            rowWidth = candidate
            placed++
            index++
            continue
        }
        if (row >= maxRows) {
            break
        }
        row++
        rowWidth = 0L
    }
    return placed to row
}

private fun countRows(
    orderedWidths: List<Int>,
    gap: Int,
    availableWidth: Int,
): Int {
    if (orderedWidths.isEmpty()) {
        return 0
    }
    var rows = 1
    var rowWidth = 0L
    for (width in orderedWidths) {
        val isFirstInRow = rowWidth == 0L
        val candidate = if (isFirstInRow) width.toLong() else rowWidth + gap + width
        if (candidate <= availableWidth.toLong() || isFirstInRow) {
            rowWidth = candidate
        } else {
            rows++
            rowWidth = width.toLong()
        }
    }
    return rows
}

private fun computeMultiRowFit(
    orderedWidths: List<Int>,
    gap: Int,
    availableWidth: Int,
    indicatorWidth: Int,
    maxRows: Int,
): Pair<Int, Int> {
    val n = orderedWidths.size
    if (n == 0) {
        return 0 to 0
    }
    val packAll = packRows(orderedWidths, gap, availableWidth, 0, maxRows)
    if (packAll.first == n) {
        return n to packAll.second
    }
    val packWithIndicator = packRows(orderedWidths, gap, availableWidth, indicatorWidth, maxRows)
    val count = packWithIndicator.first
    val rows = countRows(orderedWidths.take(count), gap, availableWidth)
    return count to maxOf(if (count > 0) 1 else 0, rows)
}
