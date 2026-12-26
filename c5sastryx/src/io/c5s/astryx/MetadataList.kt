package io.c5s.astryx

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.internal.ProvideContentColorTextStyle
import io.c5s.astryx.tokens.MetadataListTokens

/** MetadataList layout orientation. */
public enum class MetadataListOrientation {
    Vertical,
    Horizontal,
}

/** Where each metadata label sits relative to its value. */
public enum class MetadataListLabelPosition {
    Start,
    Top,
}

internal data class MetadataListConfig(
    val orientation: MetadataListOrientation,
    val labelPosition: MetadataListLabelPosition,
    val labelWidth: Dp?,
)

internal val LocalMetadataListConfig = staticCompositionLocalOf {
    MetadataListConfig(
        orientation = MetadataListOrientation.Vertical,
        labelPosition = MetadataListLabelPosition.Start,
        labelWidth = null,
    )
}

/** Defaults for [MetadataList] and [MetadataListItem]. */
public object MetadataListDefaults {
    @Composable
    public fun colors(): MetadataListColors = MetadataListColors(
        labelColor = C5Theme.colorScheme.fromToken(MetadataListTokens.LabelColor),
        valueColor = C5Theme.colorScheme.fromToken(MetadataListTokens.ValueColor),
    )
}

/** Resolved colors for [MetadataList]. */
@Immutable
public data class MetadataListColors(
    val labelColor: Color,
    val valueColor: Color,
)

/**
 * A key-value list for object attributes.
 *
 * In vertical single-column mode labels default to the inline start of their values; multi-column
 * and horizontal layouts stack labels above values. [maxNumOfItems] collapses long vertical lists
 * behind a "Show more" / "Show less" toggle. [itemContent] receives the 0-based item index.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
public fun MetadataList(
    count: Int,
    modifier: Modifier = Modifier,
    title: String? = null,
    orientation: MetadataListOrientation = MetadataListOrientation.Vertical,
    columns: Int = 1,
    labelPosition: MetadataListLabelPosition? = null,
    labelWidth: Dp? = null,
    maxNumOfItems: Int? = null,
    itemContent: @Composable (index: Int) -> Unit,
) {
    val colors = MetadataListDefaults.colors()
    val resolvedColumns = columns.coerceAtLeast(1)
    val resolvedPosition = when {
        orientation == MetadataListOrientation.Horizontal -> MetadataListLabelPosition.Top
        labelPosition != null -> labelPosition
        resolvedColumns > 1 -> MetadataListLabelPosition.Top
        else -> MetadataListLabelPosition.Start
    }
    val config = MetadataListConfig(
        orientation = orientation,
        labelPosition = resolvedPosition,
        labelWidth = labelWidth,
    )
    val collapsible = orientation == MetadataListOrientation.Vertical &&
        maxNumOfItems != null &&
        count > maxNumOfItems
    var expanded by remember { mutableStateOf(false) }
    val visibleCount = if (collapsible && !expanded) maxNumOfItems.coerceAtLeast(0) else count

    Column(modifier = modifier) {
        if (title != null) {
            Text(
                text = title,
                modifier = Modifier.padding(bottom = MetadataListTokens.TitleMarginBottom),
                style = MetadataListTokens.TitleStyle.value,
                color = colors.valueColor,
            )
        }
        CompositionLocalProvider(LocalMetadataListConfig provides config) {
            when (orientation) {
                MetadataListOrientation.Horizontal -> FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(MetadataListTokens.HorizontalGap),
                    verticalArrangement = Arrangement.spacedBy(MetadataListTokens.HorizontalGap),
                ) {
                    for (index in 0 until visibleCount) {
                        itemContent(index)
                    }
                }

                MetadataListOrientation.Vertical -> if (resolvedColumns == 1) {
                    val gap = if (resolvedPosition == MetadataListLabelPosition.Top) {
                        MetadataListTokens.StackedGap
                    } else {
                        MetadataListTokens.RowGap
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                        for (index in 0 until visibleCount) {
                            itemContent(index)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(MetadataListTokens.MultiGap)) {
                        for (rowIndices in (0 until visibleCount).chunked(resolvedColumns)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(MetadataListTokens.MultiGap)) {
                                for (index in rowIndices) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        itemContent(index)
                                    }
                                }
                                repeat(resolvedColumns - rowIndices.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
        if (collapsible) {
            Text(
                text = if (expanded) {
                    MetadataListTokens.ShowLessText
                } else {
                    MetadataListTokens.ShowMoreText
                },
                modifier = Modifier
                    .clickable(role = Role.Button) { expanded = !expanded }
                    .padding(vertical = MetadataListTokens.TogglePaddingVertical),
                style = MetadataListTokens.ToggleStyle.value,
                color = C5Theme.colorScheme.fromToken(MetadataListTokens.ToggleColor),
            )
        }
    }
}

/**
 * One label/value pair inside a [MetadataList]. [labelPosition] and [orientation] come from the
 * enclosing list; [icon] renders before the label, tinted as the label.
 */
@Composable
public fun MetadataListItem(
    label: String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    colors: MetadataListColors = MetadataListDefaults.colors(),
    content: @Composable () -> Unit,
) {
    val config = LocalMetadataListConfig.current

    val labelContent: @Composable () -> Unit = {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MetadataListTokens.LabelGap),
        ) {
            if (icon != null) {
                CompositionLocalProvider(LocalContentColor provides colors.labelColor) {
                    icon()
                }
            }
            Text(
                text = label,
                style = MetadataListTokens.LabelStyle.value,
                color = colors.labelColor,
            )
        }
    }
    val valueContent: @Composable () -> Unit = {
        ProvideContentColorTextStyle(
            contentColor = colors.valueColor,
            textStyle = MetadataListTokens.ValueStyle.value,
            content = content,
        )
    }

    when (config.orientation) {
        MetadataListOrientation.Horizontal -> Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(MetadataListTokens.StackedValueGap),
        ) {
            labelContent()
            valueContent()
        }

        MetadataListOrientation.Vertical -> when (config.labelPosition) {
            MetadataListLabelPosition.Top -> Column(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(MetadataListTokens.StackedValueGap),
            ) {
                labelContent()
                valueContent()
            }

            MetadataListLabelPosition.Start -> Row(
                modifier = modifier,
                horizontalArrangement = Arrangement.spacedBy(MetadataListTokens.ColumnGap),
                verticalAlignment = Alignment.Top,
            ) {
                val labelModifier = (if (config.labelWidth != null) {
                    Modifier.width(config.labelWidth)
                } else {
                    Modifier
                }).heightIn(min = MetadataListTokens.LabelMinHeight)
                Box(modifier = labelModifier, contentAlignment = Alignment.CenterStart) {
                    labelContent()
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = MetadataListTokens.ValueMinHeight),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    valueContent()
                }
            }
        }
    }
}
