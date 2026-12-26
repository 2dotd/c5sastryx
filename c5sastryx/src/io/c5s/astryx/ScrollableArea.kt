package io.c5s.astryx

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.tokens.ScrollableAreaTokens

/** Scroll axes allowed by [ScrollableArea]. */
public enum class ScrollableAxis {
    Inline,
    Block,
    Both,
}

/** Whether [ScrollableArea] is a plain group or a landmark region. */
public enum class ScrollableRole {
    Group,
    Region,
}

/**
 * Scrollable viewport around [content]. [label] names the viewport for accessibility; [axis]
 * picks native horizontal, vertical or nested scrolling.
 */
@Composable
public fun ScrollableArea(
    modifier: Modifier = Modifier,
    label: String? = null,
    axis: ScrollableAxis = ScrollableAxis.Block,
    role: ScrollableRole = ScrollableRole.Group,
    padding: Dp = ScrollableAreaTokens.PaddingNone,
    content: @Composable BoxScope.() -> Unit,
) {
    val vertical = rememberScrollState()
    val horizontal = rememberScrollState()
    val scrollModifier = when (axis) {
        ScrollableAxis.Block -> Modifier.verticalScroll(vertical)
        ScrollableAxis.Inline -> Modifier.horizontalScroll(horizontal)
        ScrollableAxis.Both -> Modifier.verticalScroll(vertical).horizontalScroll(horizontal)
    }
    val semanticsModifier = Modifier.semantics {
        if (label != null) contentDescription = label
    }
    Box(
        modifier = modifier
            .clipToBounds()
            .then(semanticsModifier)
            .then(scrollModifier)
            .padding(padding),
        content = content,
    )
}
