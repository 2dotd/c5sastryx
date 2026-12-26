package io.c5s.astryx

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.c5s.astryx.tokens.ToolbarTokens

/** Layout direction of [Toolbar]. */
public enum class ToolbarOrientation {
    Horizontal,
    Vertical,
}

/** Control height tier of [Toolbar]: sm 28dp, md 32dp, lg 36dp. */
public enum class ToolbarSize {
    Sm,
    Md,
    Lg,
}

/**
 * Toolbar container with start, center and end slots.
 *
 * Horizontal (default): start items on the left, center group centered, end items right-aligned,
 * all on one wrapping row with a minimum height matching [size]. Vertical stacks the three slots.
 */
@Composable
public fun Toolbar(
    modifier: Modifier = Modifier,
    label: String? = null,
    size: ToolbarSize = ToolbarSize.Md,
    gap: Dp = C5Theme.spacing.spacing1,
    orientation: ToolbarOrientation = ToolbarOrientation.Horizontal,
    startContent: (@Composable RowScope.() -> Unit)? = null,
    centerContent: (@Composable RowScope.() -> Unit)? = null,
    endContent: (@Composable RowScope.() -> Unit)? = null,
) {
    val minHeight = when (size) {
        ToolbarSize.Sm -> ToolbarTokens.MinHeightSm
        ToolbarSize.Md -> ToolbarTokens.MinHeightMd
        ToolbarSize.Lg -> ToolbarTokens.MinHeightLg
    }
    val labelModifier = if (label != null) {
        Modifier.semantics { contentDescription = label }
    } else {
        Modifier
    }
    when (orientation) {
        ToolbarOrientation.Horizontal -> Row(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .then(labelModifier),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            if (startContent != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    content = startContent,
                )
            }
            if (centerContent != null) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
                        content = centerContent,
                    )
                }
            } else {
                Box(modifier = Modifier.weight(1f))
            }
            if (endContent != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(gap, Alignment.End),
                    content = endContent,
                )
            }
        }
        ToolbarOrientation.Vertical -> Column(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .then(labelModifier),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            if (startContent != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    content = startContent,
                )
            }
            if (centerContent != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
                    content = centerContent,
                )
            }
            if (endContent != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(gap, Alignment.End),
                    content = endContent,
                )
            }
        }
    }
}
