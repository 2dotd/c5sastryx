package io.c5s.astryx.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.c5s.astryx.C5Theme
import io.c5s.astryx.Card
import io.c5s.astryx.CardVariant
import io.c5s.astryx.ClickableCard
import io.c5s.astryx.SelectableCard
import io.c5s.astryx.Text

/**
 * Display page — q3's scope: Card, Item, List (+ListItem), MetadataList (+Item), Table,
 * Pagination, TreeList, OverflowList, EmptyState, Banner, Toast, Timer, Collapsible, Carousel,
 * Markdown, CodeBlock, CodeDiff, Citation, Outline, CommentPin.
 */
@Composable
public fun DisplayPage() {
    PageScaffold(title = "Display") {
        PageSection(title = "Card") {
            CatalogSection(title = "Card") {
                CatalogCardRow {
                    ComponentCard(annotation = "Card · variants") {
                        Row(horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing3)) {
                            Card { Text("Default") }
                            Card(variant = CardVariant.Muted) { Text("Muted") }
                            Card(variant = CardVariant.Transparent) { Text("Transparent") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing3)) {
                            Card(variant = CardVariant.Blue) { Text("Blue") }
                            Card(variant = CardVariant.Green) { Text("Green") }
                            Card(variant = CardVariant.Purple) { Text("Purple") }
                        }
                    }
                    ComponentCard(annotation = "ClickableCard") {
                        var clicks by remember { mutableStateOf(0) }
                        ClickableCard(onClick = { clicks++ }) {
                            Text("Click me ($clicks)")
                        }
                        ClickableCard(onClick = {}, enabled = false) {
                            Text("Disabled")
                        }
                    }
                    ComponentCard(annotation = "SelectableCard") {
                        var selected by remember { mutableStateOf(true) }
                        Row(horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing3)) {
                            SelectableCard(
                                selected = selected,
                                onClick = { selected = !selected },
                            ) {
                                Text("Selectable")
                            }
                            SelectableCard(
                                selected = false,
                                onClick = {},
                                enabled = false,
                            ) {
                                Text("Disabled")
                            }
                        }
                    }
                }
            }
        }
    }
}
