package io.c5s.astryx.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import io.c5s.astryx.Item
import io.c5s.astryx.List
import io.c5s.astryx.ListItem
import io.c5s.astryx.ListMarkerStyle
import io.c5s.astryx.MetadataList
import io.c5s.astryx.MetadataListItem
import io.c5s.astryx.SelectableCard
import io.c5s.astryx.Table
import io.c5s.astryx.TableBody
import io.c5s.astryx.TableCell
import io.c5s.astryx.TableFooter
import io.c5s.astryx.TableHeader
import io.c5s.astryx.TableHeaderCell
import io.c5s.astryx.TableRow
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

        PageSection(title = "Item & List") {
            CatalogSection(title = "Item & List") {
                CatalogCardRow {
                    ComponentCard(annotation = "Item · variants") {
                        Item(label = "Default item", description = "Supporting description")
                        Item(label = "With end content", endContent = { Text("Meta") }, onClick = {})
                        Item(label = "Selected", selected = true, onClick = {})
                        Item(label = "Disabled", enabled = false, onClick = {})
                    }
                    ComponentCard(annotation = "List") {
                        List(count = 3, hasDividers = true) { index ->
                            ListItem(
                                label = "Row ${index + 1}",
                                description = "Secondary line",
                                onClick = {},
                            )
                        }
                        List(count = 3, listStyle = ListMarkerStyle.Bullet) { index ->
                            ListItem(label = "Bullet ${index + 1}")
                        }
                    }
                    ComponentCard(annotation = "MetadataList") {
                        MetadataList(count = 3, title = "Details", columns = 1) { index ->
                            when (index) {
                                0 -> MetadataListItem(label = "Name") { Text("Ada Lovelace") }
                                1 -> MetadataListItem(label = "Role") { Text("Engineer") }
                                else -> MetadataListItem(label = "Location") { Text("London") }
                            }
                        }
                    }
                }
            }
        }

        PageSection(title = "Table") {
            CatalogSection(title = "Table") {
                CatalogCardRow {
                    ComponentCard(annotation = "Table · striped + hover rows + footer") {
                        val people = listOf(
                            "Ada Lovelace" to "Engineer",
                            "Alan Turing" to "Researcher",
                            "Grace Hopper" to "Admiral",
                        )
                        Table(isStriped = true, hasHover = true) {
                            TableHeader {
                                TableRow {
                                    TableHeaderCell("Name")
                                    TableHeaderCell("Role")
                                }
                            }
                            TableBody(count = people.size) { index ->
                                TableRow(onClick = {}) {
                                    TableCell(people[index].first)
                                    TableCell(people[index].second)
                                }
                            }
                            TableFooter(count = 1) {
                                TableRow {
                                    TableCell("Total")
                                    TableCell(people.size.toString())
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
