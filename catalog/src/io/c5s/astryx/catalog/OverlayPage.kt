package io.c5s.astryx.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import io.c5s.astryx.BottomSheet
import io.c5s.astryx.Button
import io.c5s.astryx.ButtonVariant
import io.c5s.astryx.C5Theme
import io.c5s.astryx.Calendar
import io.c5s.astryx.CalendarDate
import io.c5s.astryx.CommandPalette
import io.c5s.astryx.CommandPaletteEmpty
import io.c5s.astryx.CommandPaletteGroup
import io.c5s.astryx.CommandPaletteItem
import io.c5s.astryx.ContextMenu
import io.c5s.astryx.DateRange
import io.c5s.astryx.DateRangeInput
import io.c5s.astryx.Dialog
import io.c5s.astryx.DialogHeader
import io.c5s.astryx.Drawer
import io.c5s.astryx.DrawerHeader
import io.c5s.astryx.DrawerSide
import io.c5s.astryx.DropdownMenu
import io.c5s.astryx.DropdownMenuDivider
import io.c5s.astryx.DropdownMenuGroup
import io.c5s.astryx.DropdownMenuItem
import io.c5s.astryx.HoverCard
import io.c5s.astryx.Lightbox
import io.c5s.astryx.MenuItemVariant
import io.c5s.astryx.MoreMenu
import io.c5s.astryx.Overlay
import io.c5s.astryx.OverlayAlign
import io.c5s.astryx.OverlayPosition
import io.c5s.astryx.OverlayScrimMode
import io.c5s.astryx.OverlayShowOn
import io.c5s.astryx.Popover
import io.c5s.astryx.PopupPlacement
import io.c5s.astryx.RangeCalendar
import io.c5s.astryx.Surface
import io.c5s.astryx.Text
import io.c5s.astryx.Tooltip
import io.c5s.astryx.icons.C5Icons

/**
 * Overlay page — q4's scope: Overlay, Popover, Tooltip, HoverCard, Dialog, Drawer, BottomSheet,
 * DropdownMenu, ContextMenu, MoreMenu, CommandPalette, Calendar, Lightbox.
 */
@Composable
public fun OverlayPage() {
    PageScaffold(title = "Overlay") {
        PageSection(title = "Surface overlays") {
            CatalogSection(title = "Overlay scrim") {
                CatalogCardRow {
                    ComponentCard(annotation = "Overlay · dark scrim") {
                        Overlay(
                            modifier = Modifier.size(180.dp, 120.dp),
                            base = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(C5Theme.colorScheme.backgroundCard),
                                )
                            },
                            content = {
                                Text(
                                    text = "Always on",
                                    style = C5Theme.typography.label,
                                    color = C5Theme.colorScheme.onDark,
                                )
                            },
                        )
                    }
                    ComponentCard(annotation = "Overlay · light + bottom strip") {
                        Overlay(
                            modifier = Modifier.size(180.dp, 120.dp),
                            scrim = OverlayScrimMode.Light,
                            position = OverlayPosition.Bottom,
                            align = OverlayAlign.Start,
                            base = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(C5Theme.colorScheme.backgroundCard),
                                )
                            },
                            content = {
                                Text(
                                    text = "Caption strip",
                                    style = C5Theme.typography.supporting,
                                    color = C5Theme.colorScheme.onLight,
                                )
                            },
                        )
                    }
                    ComponentCard(annotation = "Overlay · reveal on hover") {
                        Overlay(
                            modifier = Modifier.size(180.dp, 120.dp),
                            showOn = OverlayShowOn.Hover,
                            base = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(C5Theme.colorScheme.backgroundCard),
                                ) {
                                    Text(
                                        text = "Thumbnail",
                                        modifier = Modifier.align(Alignment.Center),
                                        style = C5Theme.typography.body,
                                        color = C5Theme.colorScheme.textSecondary,
                                    )
                                }
                            },
                            content = {
                                Text(
                                    text = "Hover actions",
                                    style = C5Theme.typography.supporting,
                                    color = C5Theme.colorScheme.onDark,
                                )
                            },
                        )
                    }
                }
            }
        }

        PageSection(title = "Popovers") {
            CatalogSection(title = "Popover · Tooltip · HoverCard") {
                CatalogCardRow {
                    ComponentCard(annotation = "Popover") {
                        var open by remember { mutableStateOf(false) }
                        Popover(
                            expanded = open,
                            onDismissRequest = { open = false },
                            trigger = {
                                Button(label = "Show popover", onClick = { open = !open })
                            },
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing1)) {
                                Text("Quick settings", style = C5Theme.typography.label)
                                Text(
                                    text = "Anchored surface with low elevation.",
                                    style = C5Theme.typography.supporting,
                                    color = C5Theme.colorScheme.textSecondary,
                                )
                            }
                        }
                    }
                    ComponentCard(annotation = "Tooltip") {
                        Tooltip(text = "Copies the link to your clipboard") {
                            Button(label = "Hover me", onClick = {})
                        }
                    }
                    ComponentCard(annotation = "HoverCard") {
                        HoverCard(
                            placement = PopupPlacement.Below,
                            trigger = {
                                Button(label = "Hover for profile", onClick = {})
                            },
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing1)) {
                                Text("Ada Lovelace", style = C5Theme.typography.label)
                                Text(
                                    text = "ada@example.com",
                                    style = C5Theme.typography.supporting,
                                    color = C5Theme.colorScheme.textSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        PageSection(title = "Dialogs & sheets") {
            CatalogSection(title = "Dialog · Drawer · BottomSheet") {
                CatalogCardRow {
                    ComponentCard(annotation = "Dialog") {
                        var open by remember { mutableStateOf(false) }
                        Button(label = "Open dialog", onClick = { open = true })
                        if (open) {
                            Dialog(onDismissRequest = { open = false }) {
                                DialogHeader(
                                    title = "Delete project?",
                                    subtitle = "This action cannot be undone.",
                                    onClose = { open = false },
                                    hasDivider = true,
                                )
                                Spacer(Modifier.height(C5Theme.spacing.spacing3))
                                Text("All files, history and deployments will be removed.")
                                Spacer(Modifier.height(C5Theme.spacing.spacing4))
                                Row(horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2)) {
                                    Button(label = "Cancel", onClick = { open = false })
                                    Button(
                                        label = "Delete",
                                        onClick = { open = false },
                                        variant = ButtonVariant.Destructive,
                                    )
                                }
                            }
                        }
                    }
                    ComponentCard(annotation = "Drawer") {
                        var open by remember { mutableStateOf(false) }
                        var side by remember { mutableStateOf(DrawerSide.End) }
                        Row(horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2)) {
                            Button(label = "Open end drawer", onClick = { side = DrawerSide.End; open = true })
                            Button(
                                label = "Start",
                                onClick = { side = DrawerSide.Start; open = true },
                                variant = ButtonVariant.Ghost,
                            )
                        }
                        if (open) {
                            Drawer(
                                onDismissRequest = { open = false },
                                side = side,
                                label = "Filters",
                            ) {
                                DrawerHeader(
                                    title = "Filters",
                                    subtitle = "Refine results",
                                    onClose = { open = false },
                                    hasDivider = true,
                                )
                                Spacer(Modifier.height(C5Theme.spacing.spacing3))
                                Text("Drawer body content.")
                            }
                        }
                    }
                    ComponentCard(annotation = "BottomSheet") {
                        var open by remember { mutableStateOf(false) }
                        Button(label = "Open bottom sheet", onClick = { open = true })
                        if (open) {
                            BottomSheet(onDismissRequest = { open = false }) {
                                Text("Share link", style = C5Theme.typography.heading4)
                                Spacer(Modifier.height(C5Theme.spacing.spacing2))
                                Text(
                                    text = "Anyone with the link can view this page.",
                                    style = C5Theme.typography.supporting,
                                    color = C5Theme.colorScheme.textSecondary,
                                )
                                Spacer(Modifier.height(C5Theme.spacing.spacing4))
                                Row(horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2)) {
                                    Button(label = "Copy link", onClick = { open = false })
                                    Button(label = "Done", onClick = { open = false }, variant = ButtonVariant.Ghost)
                                }
                            }
                        }
                    }
                }
            }
        }

        PageSection(title = "Menus") {
            CatalogSection(title = "DropdownMenu · ContextMenu · MoreMenu") {
                CatalogCardRow {
                    ComponentCard(annotation = "DropdownMenu") {
                        var open by remember { mutableStateOf(false) }
                        DropdownMenu(
                            expanded = open,
                            onDismissRequest = { open = false },
                            trigger = { Button(label = "Actions", onClick = { open = !open }) },
                        ) {
                            DropdownMenuGroup(title = "File") {
                                DropdownMenuItem(label = "New file", onClick = { open = false }, icon = C5Icons.Plus)
                                DropdownMenuItem(
                                    label = "Duplicate",
                                    onClick = { open = false },
                                    description = "Clone this item",
                                )
                            }
                            DropdownMenuDivider()
                            DropdownMenuItem(
                                label = "Delete",
                                onClick = { open = false },
                                icon = C5Icons.Close,
                                variant = MenuItemVariant.Destructive,
                            )
                        }
                    }
                    ComponentCard(annotation = "ContextMenu") {
                        ContextMenu(
                            content = {
                                Surface(
                                    modifier = Modifier.size(200.dp, 100.dp),
                                    shape = C5Theme.shapes.container,
                                    color = C5Theme.colorScheme.backgroundCard,
                                    border = BorderStroke(
                                        C5Theme.sizes.borderWidth,
                                        C5Theme.colorScheme.border,
                                    ),
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "Right-click or long-press",
                                            style = C5Theme.typography.supporting,
                                            color = C5Theme.colorScheme.textSecondary,
                                        )
                                    }
                                }
                            },
                        ) {
                            DropdownMenuItem(label = "Copy", onClick = {})
                            DropdownMenuItem(label = "Paste", onClick = {}, enabled = false)
                            DropdownMenuDivider()
                            DropdownMenuItem(label = "Remove", onClick = {}, variant = MenuItemVariant.Destructive)
                        }
                    }
                    ComponentCard(annotation = "MoreMenu") {
                        MoreMenu(label = "More options") {
                            DropdownMenuItem(label = "Rename", onClick = {})
                            DropdownMenuItem(label = "Share", onClick = {})
                            DropdownMenuDivider()
                            DropdownMenuItem(label = "Delete", onClick = {}, variant = MenuItemVariant.Destructive)
                        }
                    }
                }
            }
        }

        PageSection(title = "CommandPalette") {
            CatalogSection(title = "CommandPalette") {
                CatalogCardRow {
                    ComponentCard(annotation = "CommandPalette") {
                        var open by remember { mutableStateOf(false) }
                        var query by remember { mutableStateOf("") }
                        Button(label = "Open command palette", onClick = { open = true })
                        if (open) {
                            CommandPalette(
                                onDismissRequest = { open = false },
                                query = query,
                                onQueryChange = { query = it },
                            ) {
                                if (query.isEmpty()) {
                                    CommandPaletteGroup(heading = "Suggested") {
                                        CommandPaletteItem(
                                            label = "New project",
                                            onClick = { open = false },
                                            icon = C5Icons.Plus,
                                            description = "Create from scratch",
                                            endContent = { Text("⌘N") },
                                        )
                                        CommandPaletteItem(
                                            label = "Search files",
                                            onClick = { open = false },
                                            icon = C5Icons.Search,
                                            description = "Find anything in the workspace",
                                        )
                                    }
                                } else {
                                    CommandPaletteEmpty(text = "No results for \"$query\"")
                                }
                            }
                        }
                    }
                }
            }
        }

        PageSection(title = "Media") {
            CatalogSection(title = "Calendar · Lightbox") {
                CatalogCardRow {
                    ComponentCard(annotation = "Calendar") {
                        var date by remember { mutableStateOf(CalendarDate(2026, 12, 15)) }
                        Surface(
                            shape = C5Theme.shapes.container,
                            color = C5Theme.colorScheme.backgroundCard,
                            border = BorderStroke(C5Theme.sizes.borderWidth, C5Theme.colorScheme.border),
                        ) {
                            Calendar(value = date, onChange = { date = it })
                        }
                        Text(
                            text = "Selected: ${date.year}-${date.month.toString().padStart(2, '0')}-" +
                                date.day.toString().padStart(2, '0'),
                            style = C5Theme.typography.supporting,
                            color = C5Theme.colorScheme.textSecondary,
                        )
                    }
                    ComponentCard(annotation = "Range calendar") {
                        var range by remember {
                            mutableStateOf<DateRange?>(
                                DateRange(CalendarDate(2026, 12, 10), CalendarDate(2026, 12, 16)),
                            )
                        }
                        Surface(
                            shape = C5Theme.shapes.container,
                            color = C5Theme.colorScheme.backgroundCard,
                            border = BorderStroke(C5Theme.sizes.borderWidth, C5Theme.colorScheme.border),
                        ) {
                            RangeCalendar(
                                value = range,
                                onChange = { range = it },
                                numberOfMonths = 2,
                            )
                        }
                        Text(
                            text = range?.let { selected ->
                                "Range: ${selected.start.year}-" +
                                    "${selected.start.month.toString().padStart(2, '0')}-" +
                                    "${selected.start.day.toString().padStart(2, '0')} → " +
                                    "${selected.end.year}-" +
                                    "${selected.end.month.toString().padStart(2, '0')}-" +
                                    selected.end.day.toString().padStart(2, '0')
                            } ?: "Range: none",
                            style = C5Theme.typography.supporting,
                            color = C5Theme.colorScheme.textSecondary,
                        )
                    }
                    ComponentCard(annotation = "Date range input") {
                        var range by remember { mutableStateOf<DateRange?>(null) }
                        DateRangeInput(
                            label = "Travel dates",
                            value = range,
                            onValueChange = { range = it },
                        )
                        Text(
                            text = range?.let { selected ->
                                "Selected: ${selected.start.year}-" +
                                    "${selected.start.month.toString().padStart(2, '0')}-" +
                                    "${selected.start.day.toString().padStart(2, '0')} → " +
                                    "${selected.end.year}-" +
                                    "${selected.end.month.toString().padStart(2, '0')}-" +
                                    selected.end.day.toString().padStart(2, '0')
                            } ?: "Selected: none",
                            style = C5Theme.typography.supporting,
                            color = C5Theme.colorScheme.textSecondary,
                        )
                    }
                    ComponentCard(annotation = "Lightbox") {
                        var open by remember { mutableStateOf(false) }
                        var index by remember { mutableIntStateOf(0) }
                        Button(label = "Open lightbox", onClick = { open = true })
                        if (open) {
                            Lightbox(
                                onDismissRequest = { open = false },
                                pageCount = 3,
                                index = index,
                                onIndexChange = { index = it },
                                caption = "Slide ${index + 1} of 3",
                                media = { page ->
                                    Box(
                                        modifier = Modifier
                                            .size(360.dp, 220.dp)
                                            .clip(C5Theme.shapes.container)
                                            .background(C5Theme.colorScheme.backgroundCard),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "Media ${page + 1}",
                                            style = C5Theme.typography.heading4,
                                            color = C5Theme.colorScheme.textPrimary,
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
