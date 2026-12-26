package io.c5s.astryx.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import io.c5s.astryx.Carousel
import io.c5s.astryx.Citation
import io.c5s.astryx.CitationSource
import io.c5s.astryx.CitationVariant
import io.c5s.astryx.CodeBlock
import io.c5s.astryx.CodeDiff
import io.c5s.astryx.CodeDiffSource
import io.c5s.astryx.CodeDiffViewMode
import io.c5s.astryx.Collapsible
import io.c5s.astryx.CollapsibleGroup
import io.c5s.astryx.CollapsibleGroupType
import io.c5s.astryx.CommentPin
import io.c5s.astryx.CommentUser
import io.c5s.astryx.Markdown
import io.c5s.astryx.MarkdownSource
import io.c5s.astryx.Outline
import io.c5s.astryx.OutlineItem
import io.c5s.astryx.OverflowList
import io.c5s.astryx.Timer
import io.c5s.astryx.TimerFormat
import io.c5s.astryx.TimerTextType
import io.c5s.astryx.TreeList
import io.c5s.astryx.TreeListItemData
import io.c5s.astryx.Banner
import io.c5s.astryx.BannerContainer
import io.c5s.astryx.BannerStatus
import io.c5s.astryx.Button
import io.c5s.astryx.C5Theme
import io.c5s.astryx.Card
import io.c5s.astryx.CardVariant
import io.c5s.astryx.ClickableCard
import io.c5s.astryx.EmptyState
import io.c5s.astryx.Item
import io.c5s.astryx.List
import io.c5s.astryx.ListItem
import io.c5s.astryx.ListMarkerStyle
import io.c5s.astryx.MetadataList
import io.c5s.astryx.MetadataListItem
import io.c5s.astryx.Pagination
import io.c5s.astryx.PaginationSize
import io.c5s.astryx.PaginationVariant
import io.c5s.astryx.SelectableCard
import io.c5s.astryx.Table
import io.c5s.astryx.TableBody
import io.c5s.astryx.TableCell
import io.c5s.astryx.TableFooter
import io.c5s.astryx.TableHeader
import io.c5s.astryx.TableHeaderCell
import io.c5s.astryx.TableRow
import io.c5s.astryx.Text
import io.c5s.astryx.Toast
import io.c5s.astryx.ToastType
import io.c5s.astryx.icons.C5Icons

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

        PageSection(title = "Feedback") {
            CatalogSection(title = "Banner") {
                CatalogCardRow {
                    ComponentCard(annotation = "Banner · statuses, dismiss, end content") {
                        var dismissed by remember { mutableStateOf(false) }
                        if (!dismissed) {
                            Banner(
                                status = BannerStatus.Info,
                                title = "Scheduled maintenance",
                                description = "Tonight from 02:00 to 03:00 UTC",
                                isDismissable = true,
                                onDismiss = { dismissed = true },
                                endContent = { Text("Details") },
                            )
                        }
                        Banner(
                            status = BannerStatus.Warning,
                            title = "Storage almost full",
                            description = "85% of quota used",
                        )
                        Banner(
                            status = BannerStatus.Error,
                            title = "Deployment failed",
                            description = "Build step exited with code 1",
                        )
                        Banner(status = BannerStatus.Success, title = "Changes saved")
                    }
                    ComponentCard(annotation = "Banner · collapsible content & section container") {
                        Banner(
                            status = BannerStatus.Info,
                            title = "What's new",
                            container = BannerContainer.Section,
                            content = { Text("Inline details expand below the header.") },
                        )
                        Banner(
                            status = BannerStatus.Warning,
                            title = "Expanded by default",
                            defaultIsOpen = true,
                            content = { Text("Content is visible without interaction.") },
                        )
                    }
                }
            }
            CatalogSection(title = "Toast") {
                CatalogCardRow {
                    ComponentCard(annotation = "Toast · info & error") {
                        Toast(body = "Changes saved", type = ToastType.Info, isAutoHide = false)
                        Toast(
                            body = "Could not save changes",
                            type = ToastType.Error,
                            isAutoHide = false,
                            endContent = { Text("Retry") },
                        )
                    }
                    ComponentCard(annotation = "Toast · manual dismiss") {
                        var dismissed by remember { mutableStateOf(false) }
                        if (!dismissed) {
                            Toast(
                                body = "Export started",
                                type = ToastType.Info,
                                isAutoHide = false,
                                onDismiss = { dismissed = true },
                            )
                        } else {
                            Text("Toast dismissed")
                        }
                    }
                }
            }
            CatalogSection(title = "EmptyState") {
                CatalogCardRow {
                    ComponentCard(annotation = "EmptyState · default with action") {
                        EmptyState(
                            title = "No projects yet",
                            description = "Create your first project to get started.",
                            icon = C5Icons.Search,
                            actions = { Button(label = "New project", onClick = {}) },
                        )
                    }
                    ComponentCard(annotation = "EmptyState · compact") {
                        EmptyState(
                            title = "No results",
                            description = "Try another search.",
                            isCompact = true,
                        )
                    }
                }
            }
        }

        PageSection(title = "Pagination") {
            CatalogSection(title = "Pagination") {
                CatalogCardRow {
                    ComponentCard(annotation = "Pages · sizes & ellipses") {
                        var page by remember { mutableStateOf(4) }
                        Pagination(page = page, onChange = { page = it }, totalPages = 10)
                        Pagination(
                            page = page,
                            onChange = { page = it },
                            totalPages = 10,
                            size = PaginationSize.Sm,
                        )
                    }
                    ComponentCard(annotation = "Count · compact · input") {
                        var page by remember { mutableStateOf(3) }
                        Pagination(
                            page = page,
                            onChange = { page = it },
                            totalItems = 100,
                            pageSize = 10,
                            variant = PaginationVariant.Count,
                        )
                        Pagination(
                            page = page,
                            onChange = { page = it },
                            totalPages = 8,
                            variant = PaginationVariant.Compact,
                            hasFirstLast = true,
                        )
                        Pagination(
                            page = page,
                            onChange = { page = it },
                            totalPages = 8,
                            variant = PaginationVariant.Input,
                        )
                    }
                }
            }
        }

        PageSection(title = "Tree & Overflow") {
            CatalogSection(title = "TreeList & OverflowList") {
                CatalogCardRow {
                    ComponentCard(annotation = "TreeList") {
                        TreeList(
                            items = listOf(
                                TreeListItemData(
                                    id = "src",
                                    label = "src",
                                    children = listOf(
                                        TreeListItemData(id = "main", label = "main.kt", onClick = {}),
                                        TreeListItemData(id = "ui", label = "ui.kt", onClick = {}),
                                    ),
                                ),
                                TreeListItemData(id = "docs", label = "docs", onClick = {}),
                            ),
                        )
                    }
                    ComponentCard(annotation = "OverflowList · maxRows = 1") {
                        OverflowList(count = 8, maxRows = 1) { index ->
                            Card { Text("Tag ${index + 1}") }
                        }
                    }
                }
            }
        }

        PageSection(title = "Timer, Collapsible & Carousel") {
            CatalogSection(title = "Timer, Collapsible & Carousel") {
                CatalogCardRow {
                    ComponentCard(annotation = "Timer") {
                        Timer(
                            startTimeMillis = 0L,
                            format = TimerFormat.Elapsed,
                            type = TimerTextType.Body,
                        )
                    }
                    ComponentCard(annotation = "Collapsible · multiple group") {
                        CollapsibleGroup(type = CollapsibleGroupType.Multiple) {
                            Column {
                                Collapsible(
                                    trigger = { Text("Advanced") },
                                    value = "adv",
                                ) {
                                    Text("Body")
                                }
                                Collapsible(
                                    trigger = { Text("Details") },
                                    value = "det",
                                    defaultIsOpen = false,
                                ) {
                                    Text("Body 2")
                                }
                            }
                        }
                    }
                    ComponentCard(annotation = "Carousel") {
                        Carousel(itemCount = 4) { index ->
                            Card { Text("Slide ${index + 1}") }
                        }
                    }
                }
            }
        }

        PageSection(title = "Citation & CommentPin") {
            CatalogSection(title = "Citation & CommentPin") {
                CatalogCardRow {
                    ComponentCard(annotation = "Citation") {
                        Row(horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing3)) {
                            Citation(
                                source = CitationSource(title = "Design tokens", url = "https://example.com"),
                                number = 1,
                            )
                            Citation(
                                source = CitationSource(title = "Spec"),
                                number = 2,
                                variant = CitationVariant.Number,
                            )
                        }
                    }
                    ComponentCard(annotation = "CommentPin") {
                        CommentPin(
                            label = "Review comment",
                            participants = kotlin.collections.List(3) {
                                CommentUser(id = "u$it", name = "User $it")
                            },
                            threadCount = 3,
                            unreadCount = 1,
                            isHighlighted = true,
                            onClick = {},
                        )
                    }
                }
            }
        }

        PageSection(title = "Docs & Code") {
            CatalogSection(title = "Outline") {
                CatalogCardRow {
                    ComponentCard(annotation = "Outline · controlled active item") {
                        var active by remember { mutableStateOf("intro") }
                        Outline(
                            items = listOf(
                                OutlineItem(id = "intro", label = "Introduction", level = 2),
                                OutlineItem(id = "setup", label = "Setup", level = 3),
                                OutlineItem(id = "usage", label = "Usage", level = 3),
                                OutlineItem(id = "api", label = "API reference", level = 2),
                            ),
                            activeId = active,
                            onActiveIdChange = { active = it },
                        )
                    }
                    ComponentCard(annotation = "Outline · compact") {
                        Outline(
                            items = listOf(
                                OutlineItem(id = "overview", label = "Overview", level = 2),
                                OutlineItem(id = "details", label = "Details", level = 3),
                            ),
                            density = io.c5s.astryx.OutlineDensity.Compact,
                        )
                    }
                }
            }
            CatalogSection(title = "Markdown") {
                CatalogCardRow {
                    ComponentCard(annotation = "Markdown · headings, lists, table, quote, code, citation") {
                        Markdown(
                            markdown = """
                                # Release notes

                                Intro with **bold**, *italic*, `inline code` and a citation [docs].

                                - Fast rendering
                                - Accessible semantics

                                1. Draft
                                2. Publish

                                - [x] Tests passing
                                - [ ] Docs updated

                                | Item | Status |
                                | --- | --- |
                                | Markdown | Ready |
                                | CodeDiff | Ready |

                                > Quoted guidance for authors.

                                ```kotlin
                                fun greet() = "hello"
                                ```
                            """.trimIndent(),
                            sources = mapOf(
                                "docs" to MarkdownSource(
                                    title = "Astryx Docs",
                                    url = "https://example.com/docs",
                                ),
                            ),
                            contentWidth = 560.dp,
                        )
                    }
                }
            }
            CatalogSection(title = "CodeBlock") {
                CatalogCardRow {
                    ComponentCard(annotation = "CodeBlock · title, language, line numbers, highlight") {
                        CodeBlock(
                            code = "fun greet(name: String): String {\n    return \"Hello, \$name!\"\n}",
                            title = "Greeting.kt",
                            language = "kotlin",
                            hasLineNumbers = true,
                            highlightLines = listOf(2),
                        )
                    }
                    ComponentCard(annotation = "CodeBlock · collapsed long snippet") {
                        CodeBlock(
                            code = (1..12).joinToString("\n") { "val value$it = $it" },
                            language = "kotlin",
                            isCollapsible = true,
                            collapsibleThreshold = 10,
                        )
                    }
                }
            }
            CatalogSection(title = "CodeDiff") {
                CatalogCardRow {
                    ComponentCard(annotation = "CodeDiff · unified") {
                        CodeDiff(
                            source = CodeDiffSource.Versions(
                                before = "val greeting = \"Hello\"\nval count = 1",
                                after = "val greeting = \"Hello, world\"\nval count = 2\nval active = true",
                                path = "Greeting.kt",
                            ),
                            language = "kotlin",
                        )
                    }
                    ComponentCard(annotation = "CodeDiff · split view") {
                        CodeDiff(
                            source = CodeDiffSource.Versions(
                                before = "old value",
                                after = "new value",
                                path = "Example.txt",
                            ),
                            viewMode = CodeDiffViewMode.Split,
                        )
                    }
                }
            }
        }
    }
}
