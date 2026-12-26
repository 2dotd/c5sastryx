package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.tokens.AppShellTokens
import io.c5s.astryx.tokens.LayoutTokens

/** Vertical sizing mode shared by [Layout] and [AppShell]. */
public enum class LayoutHeight {
    /** Occupy the full available height (100% of the parent). */
    Fill,

    /** Size to content with `minHeight` equal to the available height. */
    Auto,
}

/**
 * Page layout container: optional header and footer plus optional start/end side panels around a
 * scrollable content region. Matches Astryx `Layout`: inner padding 16, content fills remaining
 * space, and dividers use the 1dp border token.
 */
@Composable
public fun Layout(
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    start: (@Composable () -> Unit)? = null,
    end: (@Composable () -> Unit)? = null,
    height: LayoutHeight = LayoutHeight.Fill,
    contentWidth: Dp? = null,
    padding: Dp = LayoutTokens.PaddingOuter,
    content: @Composable () -> Unit,
) {
    val heightModifier = when (height) {
        LayoutHeight.Fill -> Modifier.fillMaxSize()
        LayoutHeight.Auto -> Modifier.fillMaxWidth()
    }
    Column(
        modifier = modifier
            .then(heightModifier)
            .clipToBounds(),
    ) {
        if (header != null) {
            LayoutHeader(padding = padding) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    content = { header() },
                )
            }
        }
        Row(
            modifier = Modifier
                .then(
                    if (height == LayoutHeight.Fill) Modifier.weight(1f) else Modifier,
                )
                .fillMaxWidth(),
        ) {
            if (start != null) start()
            val contentModifier = if (start != null || end != null) {
                Modifier.weight(1f)
            } else {
                Modifier
            }
            LayoutContent(
                modifier = contentModifier,
                padding = padding,
            ) {
                if (contentWidth != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = contentWidth),
                    ) {
                        content()
                    }
                } else {
                    content()
                }
            }
            if (end != null) end()
        }
        if (footer != null) {
            LayoutFooter(padding = padding) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    content = { footer() },
                )
            }
        }
    }
}

/** Top region of a [Layout], with optional height and bottom divider. */
@Composable
public fun LayoutHeader(
    modifier: Modifier = Modifier,
    height: Dp? = null,
    hasDivider: Boolean = false,
    label: String? = null,
    padding: Dp = LayoutTokens.PaddingOuter,
    content: @Composable RowScope.() -> Unit,
) {
    val dividerColor = C5Theme.colorScheme.fromToken(LayoutTokens.DividerColor)
    val dividerWidth = LayoutTokens.DividerWidth
    val dividerModifier = if (hasDivider) {
        Modifier.drawBehind {
            val stroke = dividerWidth.toPx()
            drawRect(
                color = dividerColor,
                topLeft = Offset(0f, size.height - stroke),
                size = Size(size.width, stroke),
            )
        }
    } else {
        Modifier
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (height != null) Modifier.height(height) else Modifier)
            .then(dividerModifier)
            .padding(padding)
            .then(
                if (label != null) {
                    Modifier.semantics { contentDescription = label }
                } else {
                    Modifier
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** Start or end side panel of a [Layout]; clips overflow and optionally scrolls. */
@Composable
public fun LayoutPanel(
    modifier: Modifier = Modifier,
    width: Dp? = null,
    hasDivider: Boolean = false,
    isScrollable: Boolean = true,
    padding: Dp = LayoutTokens.PaddingOuter,
    label: String? = null,
    dividerSide: LayoutPanelDivider = LayoutPanelDivider.End,
    content: @Composable ColumnScope.() -> Unit,
) {
    val dividerColor = C5Theme.colorScheme.fromToken(LayoutTokens.DividerColor)
    val dividerWidth = LayoutTokens.DividerWidth
    val dividerModifier = if (hasDivider) {
        when (dividerSide) {
            LayoutPanelDivider.Start -> Modifier.drawBehind {
                drawRect(color = dividerColor, size = Size(dividerWidth.toPx(), size.height))
            }
            LayoutPanelDivider.End -> Modifier.drawBehind {
                val stroke = dividerWidth.toPx()
                drawRect(
                    color = dividerColor,
                    topLeft = Offset(size.width - stroke, 0f),
                    size = Size(stroke, size.height),
                )
            }
            LayoutPanelDivider.None -> Modifier
        }
    } else {
        Modifier
    }
    val scrollModifier = if (isScrollable) {
        Modifier.verticalScroll(rememberScrollState())
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .then(if (width != null) Modifier.width(width) else Modifier)
            .clipToBounds()
            .then(dividerModifier)
            .padding(padding)
            .then(scrollModifier)
            .then(
                if (label != null) {
                    Modifier.semantics { contentDescription = label }
                } else {
                    Modifier
                },
            ),
        content = content,
    )
}

/** Divider edge of [LayoutPanel]. */
public enum class LayoutPanelDivider {
    None,
    Start,
    End,
}

/** Scrollable center region of a [Layout]. */
@Composable
public fun LayoutContent(
    modifier: Modifier = Modifier,
    isScrollable: Boolean = true,
    padding: Dp = LayoutTokens.PaddingOuter,
    label: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scrollModifier = if (isScrollable) {
        Modifier.verticalScroll(rememberScrollState())
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .then(scrollModifier)
            .padding(padding)
            .then(
                if (label != null) {
                    Modifier.semantics { contentDescription = label }
                } else {
                    Modifier
                },
            ),
        verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing3),
        content = content,
    )
}

/** Bottom region of a [Layout], with optional height and top divider. */
@Composable
public fun LayoutFooter(
    modifier: Modifier = Modifier,
    height: Dp? = null,
    hasDivider: Boolean = false,
    label: String? = null,
    padding: Dp = LayoutTokens.PaddingOuter,
    content: @Composable RowScope.() -> Unit,
) {
    val dividerColor = C5Theme.colorScheme.fromToken(LayoutTokens.DividerColor)
    val dividerWidth = LayoutTokens.DividerWidth
    val dividerModifier = if (hasDivider) {
        Modifier.drawBehind {
            drawRect(color = dividerColor, size = Size(size.width, dividerWidth.toPx()))
        }
    } else {
        Modifier
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (height != null) Modifier.height(height) else Modifier)
            .then(dividerModifier)
            .padding(padding)
            .then(
                if (label != null) {
                    Modifier.semantics { contentDescription = label }
                } else {
                    Modifier
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}
