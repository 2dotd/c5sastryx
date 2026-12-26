package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import io.c5s.astryx.tokens.ListTokens

/** Marker drawn before each row when [List] sets [listStyle]. */
public enum class ListMarkerStyle {
    None,
    Bullet,
    Circle,
    Square,
    Decimal,
}

internal data class ListMarkerSpec(
    val style: ListMarkerStyle,
    val number: Int,
)

internal val LocalListDensity = staticCompositionLocalOf { ItemDensity.Balanced }

internal val LocalListMarker = staticCompositionLocalOf<ListMarkerSpec?> { null }

/**
 * A vertical list of [ListItem] rows.
 *
 * Without [hasDividers] rows sit 2dp apart; with dividers there is no gap and a 1dp border rule
 * separates rows (none after the last). [listStyle] draws a bullet, circle, square or decimal
 * marker for every row; [density] applies to every [ListItem] unless it overrides its own.
 * [itemContent] receives the 0-based row index.
 */
@Composable
public fun List(
    count: Int,
    modifier: Modifier = Modifier,
    density: ItemDensity = ItemDensity.Balanced,
    hasDividers: Boolean = false,
    listStyle: ListMarkerStyle = ListMarkerStyle.None,
    start: Int = 1,
    header: (@Composable () -> Unit)? = null,
    itemContent: @Composable (index: Int) -> Unit,
) {
    val dividerColor = C5Theme.colorScheme.fromToken(ListTokens.DividerColor)
    val dividerWidth = C5Theme.sizes.borderWidth
    Column(modifier = modifier) {
        if (header != null) {
            header()
        }
        Column(
            verticalArrangement = if (hasDividers) {
                Arrangement.Top
            } else {
                Arrangement.spacedBy(ListTokens.Gap)
            },
        ) {
            for (index in 0 until count) {
                val marker = if (listStyle == ListMarkerStyle.None) {
                    null
                } else {
                    ListMarkerSpec(style = listStyle, number = start + index)
                }
                CompositionLocalProvider(
                    LocalListDensity provides density,
                    LocalListMarker provides marker,
                ) {
                    itemContent(index)
                }
                if (hasDividers && index < count - 1) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dividerWidth)
                            .background(dividerColor),
                    )
                }
            }
        }
    }
}

/**
 * A row inside a [List]: [Item] with the list's density and marker applied, and single-line
 * truncation for string labels and descriptions by default.
 */
@Composable
public fun ListItem(
    label: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    startContent: (@Composable () -> Unit)? = null,
    endContent: (@Composable () -> Unit)? = null,
    align: ItemAlign = ItemAlign.Center,
    density: ItemDensity = LocalListDensity.current,
    labelLines: Int = 1,
    descriptionLines: Int = 1,
    selected: Boolean = false,
    enabled: Boolean = true,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    colors: ItemColors = ItemDefaults.colors(),
) {
    val markerSpec = LocalListMarker.current
    val marker: (@Composable () -> Unit)? = markerSpec?.let { spec ->
        { ListMarker(spec = spec, color = colors.labelColor) }
    }
    Item(
        label = label,
        modifier = modifier,
        description = description,
        startContent = startContent,
        endContent = endContent,
        marker = marker,
        align = align,
        density = density,
        labelLines = labelLines,
        descriptionLines = descriptionLines,
        highlighted = highlighted,
        selected = selected,
        enabled = enabled,
        onClick = onClick,
        colors = colors,
    )
}

@Composable
private fun ListMarker(spec: ListMarkerSpec, color: Color) {
    val shape = C5Theme.shapes.full
    when (spec.style) {
        ListMarkerStyle.None -> Unit
        ListMarkerStyle.Bullet -> Box(
            modifier = Modifier.width(ListTokens.MarkerWidth),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(ListTokens.MarkerDotSize)
                    .clip(shape)
                    .background(color),
            )
        }

        ListMarkerStyle.Circle -> Box(
            modifier = Modifier.width(ListTokens.MarkerWidth),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(ListTokens.MarkerDotSize)
                    .clip(shape)
                    .border(C5Theme.sizes.borderWidth, color, shape),
            )
        }

        ListMarkerStyle.Square -> Box(
            modifier = Modifier.width(ListTokens.MarkerWidth),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(ListTokens.MarkerDotSize)
                    .background(color),
            )
        }

        ListMarkerStyle.Decimal -> Text(
            text = "${spec.number}.",
            modifier = Modifier.widthIn(min = ListTokens.MarkerWidth),
            style = ListTokens.MarkerNumberStyle.value,
            color = color,
            textAlign = TextAlign.End,
        )
    }
}
