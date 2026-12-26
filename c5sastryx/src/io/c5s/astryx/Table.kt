package io.c5s.astryx

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import io.c5s.astryx.internal.ProvideContentColorTextStyle
import io.c5s.astryx.tokens.TableTokens

/** Row density controlling cell padding; font size stays the same at every density. */
public enum class TableDensity {
    Compact,
    Balanced,
    Spacious,
}

/** Divider style between cells. */
public enum class TableDividers {
    Rows,
    Columns,
    Grid,
    None,
}

/** How cell text behaves when it exceeds the column width. */
public enum class TableTextOverflow {
    Wrap,
    Truncate,
}

/** Vertical alignment of body cell content. */
public enum class TableVerticalAlign {
    Top,
    Middle,
    Bottom,
}

internal enum class TableSection {
    Header,
    Body,
    Footer,
}

internal data class TableConfig(
    val density: TableDensity,
    val dividers: TableDividers,
    val isStriped: Boolean,
    val hasHover: Boolean,
    val verticalAlign: TableVerticalAlign,
    val textOverflow: TableTextOverflow,
)

internal data class TableRowState(
    val index: Int,
    val isLast: Boolean,
)

internal class TableRowMetrics {
    var widthPx by mutableFloatStateOf(0f)
}

internal val LocalTableConfig = staticCompositionLocalOf {
    TableConfig(
        density = TableDensity.Balanced,
        dividers = TableDividers.Rows,
        isStriped = false,
        hasHover = false,
        verticalAlign = TableVerticalAlign.Middle,
        textOverflow = TableTextOverflow.Wrap,
    )
}

internal val LocalTableSection = staticCompositionLocalOf { TableSection.Body }

internal val LocalTableRowState = staticCompositionLocalOf { TableRowState(index = 0, isLast = false) }

internal val LocalTableRowMetrics = staticCompositionLocalOf<TableRowMetrics?> { null }

internal val LocalTableColors = staticCompositionLocalOf<TableColors?> { null }

/** Defaults for [Table] and its cells. */
public object TableDefaults {
    @Composable
    public fun colors(): TableColors = TableColors(
        headerTextColor = C5Theme.colorScheme.fromToken(TableTokens.HeaderTextColor),
        bodyTextColor = C5Theme.colorScheme.fromToken(TableTokens.BodyTextColor),
        dividerColor = C5Theme.colorScheme.fromToken(TableTokens.BorderColor),
        stripedBackgroundColor = C5Theme.colorScheme.fromToken(TableTokens.StripedBackground),
        hoverBackgroundColor = C5Theme.colorScheme.fromToken(TableTokens.HoverBackground),
        selectedBackgroundColor = C5Theme.colorScheme.fromToken(TableTokens.SelectedBackground),
    )

    /** Cell inner padding for the given [density]; the same padding applies to header and body. */
    public fun paddingValues(density: TableDensity): PaddingValues = when (density) {
        TableDensity.Compact -> PaddingValues(
            horizontal = TableTokens.PaddingInlineCompact,
            vertical = TableTokens.PaddingBlockCompact,
        )
        TableDensity.Balanced -> PaddingValues(
            horizontal = TableTokens.PaddingInlineBalanced,
            vertical = TableTokens.PaddingBlockBalanced,
        )
        TableDensity.Spacious -> PaddingValues(
            horizontal = TableTokens.PaddingInlineSpacious,
            vertical = TableTokens.PaddingBlockSpacious,
        )
    }
}

/** Resolved colors for [Table]. */
@Immutable
public data class TableColors(
    val headerTextColor: Color,
    val bodyTextColor: Color,
    val dividerColor: Color,
    val stripedBackgroundColor: Color,
    val hoverBackgroundColor: Color,
    val selectedBackgroundColor: Color,
)

/**
 * Data table built from [TableHeader], [TableBody], [TableFooter], [TableRow] and
 * [TableHeaderCell]/[TableCell]. Cells share the row width by [weight] (1f each by default), keep
 * equal row height and truncate or wrap text according to [textOverflow]. The header always draws
 * a bottom rule; body rows draw bottom rules for [TableDividers.Rows]/[TableDividers.Grid]
 * (none after the last row) and end dividers for [TableDividers.Columns]/[TableDividers.Grid].
 */
@Composable
public fun Table(
    modifier: Modifier = Modifier,
    density: TableDensity = TableDensity.Balanced,
    dividers: TableDividers = TableDividers.Rows,
    isStriped: Boolean = false,
    hasHover: Boolean = false,
    verticalAlign: TableVerticalAlign = TableVerticalAlign.Middle,
    textOverflow: TableTextOverflow = TableTextOverflow.Wrap,
    colors: TableColors = TableDefaults.colors(),
    content: @Composable () -> Unit,
) {
    val config = TableConfig(
        density = density,
        dividers = dividers,
        isStriped = isStriped,
        hasHover = hasHover,
        verticalAlign = verticalAlign,
        textOverflow = textOverflow,
    )
    CompositionLocalProvider(
        LocalTableConfig provides config,
        LocalTableColors provides colors,
    ) {
        Column(modifier = modifier) {
            content()
        }
    }
}

/** Header section: rows built with [TableHeaderCell]; never striped or hover-highlighted. */
@Composable
public fun TableHeader(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalTableSection provides TableSection.Header,
        LocalTableRowState provides TableRowState(index = 0, isLast = false),
    ) {
        Column(modifier = modifier) {
            content()
        }
    }
}

/** Body section: renders [count] rows through [rowContent]; the last row has no bottom rule. */
@Composable
public fun TableBody(
    count: Int,
    modifier: Modifier = Modifier,
    rowContent: @Composable (index: Int) -> Unit,
) {
    Column(modifier = modifier) {
        for (index in 0 until count) {
            CompositionLocalProvider(
                LocalTableSection provides TableSection.Body,
                LocalTableRowState provides TableRowState(index = index, isLast = index == count - 1),
            ) {
                rowContent(index)
            }
        }
    }
}

/** Footer section: renders [count] rows through [rowContent] (typically a single totals row). */
@Composable
public fun TableFooter(
    count: Int,
    modifier: Modifier = Modifier,
    rowContent: @Composable (index: Int) -> Unit,
) {
    Column(modifier = modifier) {
        for (index in 0 until count) {
            CompositionLocalProvider(
                LocalTableSection provides TableSection.Footer,
                LocalTableRowState provides TableRowState(index = index, isLast = index == count - 1),
            ) {
                rowContent(index)
            }
        }
    }
}

/**
 * One table row. [isStriped] stripes every even body/footer row with backgroundMuted; hover
 * paints overlayHover (rows with [onClick] use [LocalIndication] for hover/press/focus);
 * [selected] paints accentMuted and exposes selected semantics. A clickable row with
 * [enabled] = false ignores input.
 */
@Composable
public fun TableRow(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    colors: TableColors = LocalTableColors.current ?: TableDefaults.colors(),
    content: @Composable RowScope.() -> Unit,
) {
    val config = LocalTableConfig.current
    val section = LocalTableSection.current
    val rowState = LocalTableRowState.current
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val motion = C5Theme.motionScheme
    val animateRowHover = config.hasHover &&
        onClick == null &&
        !selected &&
        section != TableSection.Header
    val hoverProgress by animateFloatAsState(
        targetValue = if (animateRowHover && hovered) 1f else 0f,
        animationSpec = tween(
            durationMillis = motion.durationFast,
            easing = motion.easeStandard,
        ),
        label = "tableRowHover",
    )
    val baseBackground = when {
        selected -> colors.selectedBackgroundColor
        config.isStriped && section != TableSection.Header && rowState.index % 2 == 1 ->
            colors.stripedBackgroundColor
        else -> Color.Transparent
    }
    val backgroundColor = if (animateRowHover) {
        lerp(baseBackground, colors.hoverBackgroundColor, hoverProgress)
    } else {
        baseBackground
    }
    val showRowDivider = when (section) {
        TableSection.Header -> true
        TableSection.Footer -> false
        TableSection.Body -> (config.dividers == TableDividers.Rows ||
            config.dividers == TableDividers.Grid) && !rowState.isLast
    }
    val metrics = remember { TableRowMetrics() }
    val borderColor = colors.dividerColor
    val borderWidth = C5Theme.sizes.borderWidth
    val interactionModifier = when {
        onClick != null -> Modifier.clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = enabled,
            role = Role.Button,
            onClick = onClick,
        )
        config.hasHover && section != TableSection.Header -> Modifier.hoverable(interactionSource)
        else -> Modifier
    }
    val rowModifier = modifier
        .background(backgroundColor)
        .then(interactionModifier)
        .then(
            if (selected) {
                Modifier.semantics { this.selected = true }
            } else {
                Modifier
            },
        )
        .onGloballyPositioned { coordinates ->
            val width = coordinates.size.width.toFloat()
            if (metrics.widthPx != width) {
                metrics.widthPx = width
            }
        }
    CompositionLocalProvider(
        LocalTableRowMetrics provides metrics,
        LocalTableColors provides colors,
    ) {
        Column(modifier = rowModifier) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.Start,
            ) {
                content()
            }
            if (showRowDivider) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(borderWidth)
                        .background(borderColor),
                )
            }
        }
    }
}

/**
 * Header cell with a plain [text] label and an optional [after] slot (sort icon, control, …)
 * rendered beside it with a 4dp gap. The label truncates with an ellipsis when the table
 * [TableTextOverflow.Truncate] mode is active. [weight] shares the row width between cells.
 */
@Composable
public fun RowScope.TableHeaderCell(
    text: String,
    modifier: Modifier = Modifier,
    weight: Float = 1f,
    after: (@Composable () -> Unit)? = null,
    colors: TableColors = LocalTableColors.current ?: TableDefaults.colors(),
) {
    val config = LocalTableConfig.current
    val truncate = config.textOverflow == TableTextOverflow.Truncate
    val style = C5Theme.typography.fromToken(TableTokens.HeaderTextStyle)
        .copy(fontWeight = TableTokens.HeaderFontWeight)
    TableCellContainer(
        modifier = modifier,
        weight = weight,
        colors = colors,
    ) {
        if (after != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(TableTokens.HeaderGap),
            ) {
                Text(
                    text = text,
                    modifier = Modifier.weight(1f, fill = false),
                    style = style,
                    color = colors.headerTextColor,
                    maxLines = if (truncate) 1 else Int.MAX_VALUE,
                    overflow = if (truncate) TextOverflow.Ellipsis else TextOverflow.Clip,
                    softWrap = !truncate,
                )
                after()
            }
        } else {
            Text(
                text = text,
                style = style,
                color = colors.headerTextColor,
                maxLines = if (truncate) 1 else Int.MAX_VALUE,
                overflow = if (truncate) TextOverflow.Ellipsis else TextOverflow.Clip,
                softWrap = !truncate,
            )
        }
    }
}

/** Header cell with custom [content] laid out beside any [after] controls. */
@Composable
public fun RowScope.TableHeaderCell(
    modifier: Modifier = Modifier,
    weight: Float = 1f,
    colors: TableColors = LocalTableColors.current ?: TableDefaults.colors(),
    content: @Composable () -> Unit,
) {
    val style = C5Theme.typography.fromToken(TableTokens.HeaderTextStyle)
        .copy(fontWeight = TableTokens.HeaderFontWeight)
    TableCellContainer(
        modifier = modifier,
        weight = weight,
        colors = colors,
    ) {
        ProvideContentColorTextStyle(
            contentColor = colors.headerTextColor,
            textStyle = style,
            content = content,
        )
    }
}

/**
 * Body/footer cell with a plain [text] value. [weight] shares the row width between cells;
 * text wraps or truncates with the table's [TableTextOverflow] mode.
 */
@Composable
public fun RowScope.TableCell(
    text: String,
    modifier: Modifier = Modifier,
    weight: Float = 1f,
    colors: TableColors = LocalTableColors.current ?: TableDefaults.colors(),
) {
    val config = LocalTableConfig.current
    val truncate = config.textOverflow == TableTextOverflow.Truncate
    TableCellContainer(
        modifier = modifier,
        weight = weight,
        colors = colors,
    ) {
        Text(
            text = text,
            style = C5Theme.typography.fromToken(TableTokens.BodyTextStyle),
            color = colors.bodyTextColor,
            maxLines = if (truncate) 1 else Int.MAX_VALUE,
            overflow = if (truncate) TextOverflow.Ellipsis else TextOverflow.Clip,
            softWrap = !truncate,
        )
    }
}

/** Body/footer cell with custom [content]. */
@Composable
public fun RowScope.TableCell(
    modifier: Modifier = Modifier,
    weight: Float = 1f,
    colors: TableColors = LocalTableColors.current ?: TableDefaults.colors(),
    content: @Composable () -> Unit,
) {
    TableCellContainer(
        modifier = modifier,
        weight = weight,
        colors = colors,
    ) {
        ProvideContentColorTextStyle(
            contentColor = colors.bodyTextColor,
            textStyle = C5Theme.typography.fromToken(TableTokens.BodyTextStyle),
            content = content,
        )
    }
}

@Composable
private fun RowScope.TableCellContainer(
    modifier: Modifier,
    weight: Float,
    colors: TableColors,
    content: @Composable () -> Unit,
) {
    val config = LocalTableConfig.current
    val section = LocalTableSection.current
    val metrics = LocalTableRowMetrics.current
    val borderColor = colors.dividerColor
    val borderWidth = C5Theme.sizes.borderWidth
    val showColumnDivider = config.dividers == TableDividers.Columns ||
        config.dividers == TableDividers.Grid
    val rightEdge = remember { mutableFloatStateOf(0f) }
    val alignment = when (section) {
        TableSection.Header, TableSection.Footer -> Alignment.CenterStart
        TableSection.Body -> when (config.verticalAlign) {
            TableVerticalAlign.Top -> Alignment.TopStart
            TableVerticalAlign.Middle -> Alignment.CenterStart
            TableVerticalAlign.Bottom -> Alignment.BottomStart
        }
    }
    val padding = TableDefaults.paddingValues(config.density)
    val cellModifier = modifier
        .weight(weight)
        .fillMaxHeight()
        .onGloballyPositioned { coordinates ->
            val right = coordinates.positionInParent().x + coordinates.size.width
            if (rightEdge.floatValue != right) {
                rightEdge.floatValue = right
            }
        }
        .drawBehind {
            val rowWidth = metrics?.widthPx ?: 0f
            if (showColumnDivider && rowWidth > 0f && rightEdge.floatValue < rowWidth - 0.5f) {
                val stroke = borderWidth.toPx()
                drawRect(
                    color = borderColor,
                    topLeft = Offset(size.width - stroke, 0f),
                    size = Size(stroke, size.height),
                )
            }
        }
        .padding(padding)
    Box(modifier = cellModifier, contentAlignment = alignment) {
        content()
    }
}
