package io.c5s.astryx.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.c5s.astryx.Button
import io.c5s.astryx.ButtonGroup
import io.c5s.astryx.ButtonOrientation
import io.c5s.astryx.ButtonSize
import io.c5s.astryx.ButtonVariant
import io.c5s.astryx.C5Theme
import io.c5s.astryx.IconButton
import io.c5s.astryx.SegmentedControl
import io.c5s.astryx.Text
import io.c5s.astryx.ToggleButton
import io.c5s.astryx.ToggleButtonGroup
import io.c5s.astryx.icons.C5Icons

/**
 * Inputs page — q2's scope: Button (+IconButton, ButtonGroup, ToggleButton), Checkbox (+List),
 * Radio, Switch, SegmentedControl, SelectableCardGroup, Slider, Stepper, Field (+InputGroup,
 * FormLayout), TextInput, TextArea, NumberInput, DateInput, TimeInput, FileInput, ListInput,
 * Selector (+Multi/Complex), Typeahead, Tokenizer, PowerSearch.
 */
@Composable
public fun InputsPage() {
    PageScaffold(title = "Inputs") {
        PageSection(title = "Button") {
            CatalogSection(title = "Button") {
                CatalogCardRow {
                    ComponentCard(annotation = "Button · variants") {
                        Row(horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2)) {
                            Button(label = "Primary", onClick = {}, variant = ButtonVariant.Primary)
                            Button(label = "Secondary", onClick = {})
                            Button(label = "Ghost", onClick = {}, variant = ButtonVariant.Ghost)
                            Button(label = "Delete", onClick = {}, variant = ButtonVariant.Destructive)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2)) {
                            Button("Sm", {}, size = ButtonSize.Sm, variant = ButtonVariant.Primary)
                            Button("Md", {}, size = ButtonSize.Md, variant = ButtonVariant.Primary)
                            Button("Lg", {}, size = ButtonSize.Lg, variant = ButtonVariant.Primary)
                        }
                    }
                    ComponentCard(annotation = "Button · states") {
                        Row(horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2)) {
                            Button("Disabled", {}, enabled = false)
                            Button("Loading", {}, isLoading = true)
                            Button("Add", {}, icon = C5Icons.Plus, variant = ButtonVariant.Primary)
                            Button(
                                label = "Inbox",
                                onClick = {},
                                icon = C5Icons.Send,
                                endContent = { Text("3") },
                            )
                        }
                    }
                    ComponentCard(annotation = "IconButton") {
                        Row(horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2)) {
                            IconButton("Add", C5Icons.Plus, {}, variant = ButtonVariant.Primary)
                            IconButton("Search", C5Icons.Search, {})
                            IconButton("Menu", C5Icons.Menu, {}, variant = ButtonVariant.Ghost, size = ButtonSize.Sm)
                            IconButton("Close", C5Icons.Close, {}, variant = ButtonVariant.Destructive, size = ButtonSize.Lg)
                            IconButton("Saving", C5Icons.Check, {}, isLoading = true)
                        }
                    }
                    ComponentCard(annotation = "ButtonGroup") {
                        ButtonGroup(label = "History") {
                            button("Undo", {}, icon = C5Icons.ChevronLeft)
                            button("Redo", {}, icon = C5Icons.ChevronRight)
                            button("Copy", {})
                        }
                        ButtonGroup(
                            label = "Vertical actions",
                            orientation = ButtonOrientation.Vertical,
                            size = ButtonSize.Sm,
                        ) {
                            button("Top", {})
                            button("Middle", {})
                            button("Bottom", {})
                        }
                    }
                }
            }
        }

        PageSection(title = "Toggle") {
            CatalogSection(title = "ToggleButton") {
                CatalogCardRow {
                    ComponentCard(annotation = "ToggleButton · standalone") {
                        var bold by remember { mutableStateOf(false) }
                        var favorite by remember { mutableStateOf(true) }
                        Row(horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2)) {
                            ToggleButton(
                                label = "Bold",
                                isPressed = bold,
                                onPressedChange = { bold = it },
                                icon = C5Icons.Check,
                            )
                            ToggleButton(
                                label = "Favorite",
                                isPressed = favorite,
                                onPressedChange = { favorite = it },
                                icon = C5Icons.Check,
                                isIconOnly = true,
                            )
                            ToggleButton("Disabled", false, {}, enabled = false)
                            ToggleButton("Loading", true, {}, isLoading = true)
                        }
                    }
                    ComponentCard(annotation = "ToggleButtonGroup · single") {
                        var value by remember { mutableStateOf<String?>("left") }
                        ToggleButtonGroup(
                            label = "Alignment",
                            value = value,
                            onValueChange = { value = it },
                        ) {
                            toggle("left", "Left")
                            toggle("center", "Center")
                            toggle("right", "Right")
                        }
                        ToggleButtonGroup(
                            label = "Sizes",
                            value = value,
                            onValueChange = { value = it },
                            size = ButtonSize.Sm,
                        ) {
                            toggle("left", "Left")
                            toggle("center", "Center")
                            toggle("right", "Right")
                        }
                    }
                    ComponentCard(annotation = "ToggleButtonGroup · multiple") {
                        var styles by remember { mutableStateOf(setOf("bold")) }
                        ToggleButtonGroup(
                            label = "Text style",
                            value = styles,
                            onValueChange = { styles = it },
                        ) {
                            toggle("bold", "Bold")
                            toggle("italic", "Italic")
                            toggle("underline", "Underline")
                        }
                    }
                }
            }
        }

        PageSection(title = "SegmentedControl") {
            CatalogSection(title = "SegmentedControl") {
                CatalogCardRow {
                    ComponentCard(annotation = "SegmentedControl · sizes") {
                        var range by remember { mutableStateOf("week") }
                        SegmentedControl(
                            value = range,
                            onValueChange = { range = it },
                            label = "Date range",
                        ) {
                            item("day", "Day")
                            item("week", "Week")
                            item("month", "Month")
                        }
                        SegmentedControl(
                            value = range,
                            onValueChange = { range = it },
                            label = "Date range small",
                            size = ButtonSize.Sm,
                        ) {
                            item("day", "Day")
                            item("week", "Week")
                            item("month", "Month")
                        }
                        SegmentedControl(
                            value = range,
                            onValueChange = { range = it },
                            label = "Date range large",
                            size = ButtonSize.Lg,
                        ) {
                            item("day", "Day")
                            item("week", "Week")
                            item("month", "Month")
                        }
                    }
                    ComponentCard(annotation = "SegmentedControl · states") {
                        var view by remember { mutableStateOf("grid") }
                        SegmentedControl(
                            value = view,
                            onValueChange = { view = it },
                            label = "View",
                        ) {
                            item("grid", "Grid", icon = C5Icons.Menu)
                            item("search", "Search", icon = C5Icons.Search)
                        }
                        SegmentedControl(
                            value = view,
                            onValueChange = { view = it },
                            label = "View disabled",
                            enabled = false,
                        ) {
                            item("grid", "Grid")
                            item("search", "Search")
                        }
                        SegmentedControl(
                            value = view,
                            onValueChange = { view = it },
                            label = "View fill",
                            fill = true,
                        ) {
                            item("grid", "Grid")
                            item("search", "Search")
                        }
                    }
                }
            }
        }
    }
}
