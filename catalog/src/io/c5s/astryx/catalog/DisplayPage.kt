package io.c5s.astryx.catalog

import androidx.compose.runtime.Composable

/**
 * Display page — q3's scope: Card, Item, List (+ListItem), MetadataList (+Item), Table,
 * Pagination, TreeList, OverflowList, EmptyState, Banner, Toast, Timer, Collapsible, Carousel,
 * Markdown, CodeBlock, CodeDiff, Citation, Outline, CommentPin.
 */
@Composable
public fun DisplayPage() {
    StubPage(
        title = "Display",
        scope = "Card, Item, List, MetadataList, Table, Pagination, TreeList, OverflowList, " +
            "EmptyState, Banner, Toast, Timer, Collapsible, Carousel, Markdown, CodeBlock, " +
            "CodeDiff, Citation, Outline, CommentPin.",
    )
}
