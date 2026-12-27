package io.c5s.astryx.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.c5s.astryx.Button
import io.c5s.astryx.ButtonGroup
import io.c5s.astryx.ButtonOrientation
import io.c5s.astryx.ButtonSize
import io.c5s.astryx.ButtonVariant
import io.c5s.astryx.C5Theme
import io.c5s.astryx.CheckboxInput
import io.c5s.astryx.CheckboxList
import io.c5s.astryx.CheckboxListItem
import io.c5s.astryx.CheckboxValue
import io.c5s.astryx.ChoiceSize
import io.c5s.astryx.ComplexSelector
import io.c5s.astryx.DateInput
import io.c5s.astryx.DateInputFormat
import io.c5s.astryx.DateTimeInput
import io.c5s.astryx.Field
import io.c5s.astryx.FieldStatus
import io.c5s.astryx.FieldStatusType
import io.c5s.astryx.FieldStatusVariant
import io.c5s.astryx.FileInput
import io.c5s.astryx.FormLayout
import io.c5s.astryx.IconButton
import io.c5s.astryx.InputGroup
import io.c5s.astryx.InputGroupText
import io.c5s.astryx.ListInput
import io.c5s.astryx.MultiSelector
import io.c5s.astryx.NumberInput
import io.c5s.astryx.PowerSearch
import io.c5s.astryx.Selector
import io.c5s.astryx.SelectorOption
import io.c5s.astryx.TransferListSelector
import io.c5s.astryx.Typeahead
import io.c5s.astryx.TypeaheadItem
import io.c5s.astryx.Tokenizer
import io.c5s.astryx.SelectableCardGroup
import io.c5s.astryx.Stepper
import io.c5s.astryx.TextArea
import io.c5s.astryx.TextInput
import io.c5s.astryx.TimeInput
import io.c5s.astryx.TimeInputHourFormat
import io.c5s.astryx.RadioList
import io.c5s.astryx.RadioListItem
import io.c5s.astryx.SegmentedControl
import io.c5s.astryx.Slider
import io.c5s.astryx.Switch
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

        PageSection(title = "Selection") {
            CatalogSection(title = "Checkbox") {
                CatalogCardRow {
                    ComponentCard(annotation = "CheckboxInput · states") {
                        var checked by remember { mutableStateOf(true) }
                        Row(horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing4)) {
                            Column(verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2)) {
                                CheckboxInput("Unchecked", false, {})
                                CheckboxInput("Checked", checked, { checked = it })
                                CheckboxInput("Indeterminate", CheckboxValue.Indeterminate, {})
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2)) {
                                CheckboxInput("Small", true, {}, size = ChoiceSize.Sm)
                                CheckboxInput("Disabled", false, {}, enabled = false)
                                CheckboxInput("Loading", true, {}, isLoading = true)
                            }
                        }
                    }
                    ComponentCard(annotation = "CheckboxList") {
                        var selected by remember { mutableStateOf(setOf("email")) }
                        CheckboxList(
                            label = "Notifications",
                            value = selected,
                            onValueChange = { selected = it },
                            description = "Choose how we reach you",
                        ) {
                            item("email", "Email")
                            item("sms", "SMS")
                            item("push", "Push", description = "Mobile only")
                        }
                    }
                    ComponentCard(annotation = "CheckboxListItem") {
                        var checked by remember { mutableStateOf(false) }
                        CheckboxListItem(
                            label = "Save password",
                            checked = checked,
                            onCheckedChange = { checked = it },
                            description = "Autofill next time",
                            endContent = { Text("Recommended") },
                        )
                    }
                }
            }
            CatalogSection(title = "Radio") {
                CatalogCardRow {
                    ComponentCard(annotation = "RadioList") {
                        var value by remember { mutableStateOf<String?>("pro") }
                        Row(horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing6)) {
                            RadioList(
                                label = "Plan",
                                value = value,
                                onValueChange = { value = it },
                            ) {
                                item("free", "Free")
                                item("pro", "Pro")
                                item("team", "Team")
                            }
                            RadioList(
                                label = "Billing",
                                value = value,
                                onValueChange = { value = it },
                                orientation = ButtonOrientation.Horizontal,
                                size = ChoiceSize.Sm,
                            ) {
                                item("free", "Monthly")
                                item("pro", "Yearly")
                            }
                        }
                    }
                    ComponentCard(annotation = "RadioListItem") {
                        var selected by remember { mutableStateOf("a") }
                        RadioListItem(
                            label = "Starter",
                            selected = selected == "a",
                            onClick = { selected = "a" },
                            description = "For individuals",
                        )
                        RadioListItem(
                            label = "Business",
                            selected = selected == "b",
                            onClick = { selected = "b" },
                            description = "For teams",
                        )
                        RadioListItem(
                            label = "Enterprise",
                            selected = true,
                            onClick = {},
                            enabled = false,
                        )
                    }
                }
            }
            CatalogSection(title = "Switch") {
                CatalogCardRow {
                    ComponentCard(annotation = "Switch") {
                        Column(verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2)) {
                            var on by remember { mutableStateOf(true) }
                            var off by remember { mutableStateOf(false) }
                            Switch("Notifications", on, { on = it }, description = "Push alerts")
                            Switch("Auto-save", off, { off = it }, size = ChoiceSize.Sm)
                            Switch("Dark mode", true, {}, enabled = false)
                            Switch("Syncing", true, {}, isLoading = true)
                        }
                    }
                }
            }
            CatalogSection(title = "Slider") {
                CatalogCardRow {
                    ComponentCard(annotation = "Slider") {
                        var volume by remember { mutableStateOf(40f) }
                        var opacity by remember { mutableStateOf(75f) }
                        Slider(
                            label = "Volume",
                            value = volume,
                            onValueChange = { volume = it },
                        )
                        Slider(
                            label = "Opacity",
                            value = opacity,
                            onValueChange = { opacity = it },
                            step = 5f,
                            description = "$opacity%",
                        )
                        Slider(
                            label = "Disabled",
                            value = 60f,
                            onValueChange = {},
                            enabled = false,
                        )
                    }
                }
            }
        }

        PageSection(title = "Field") {
            CatalogSection(title = "TextInput") {
                CatalogCardRow {
                    ComponentCard(annotation = "TextInput · sizes & states") {
                        var name by remember { mutableStateOf("") }
                        var email by remember { mutableStateOf("not-an-email") }
                        TextInput(
                            label = "Full name",
                            value = name,
                            onValueChange = { name = it },
                            placeholder = "Ada Lovelace",
                            description = "Shown on your profile",
                            isRequired = true,
                        )
                        TextInput(
                            label = "Email",
                            value = email,
                            onValueChange = { email = it },
                            status = FieldStatus("Enter a valid email address", FieldStatusType.Error),
                            leadingIcon = C5Icons.Search,
                            size = ButtonSize.Sm,
                        )
                        TextInput(
                            label = "Company",
                            value = "C5S",
                            onValueChange = {},
                            size = ButtonSize.Lg,
                        )
                        TextInput(
                            label = "Disabled",
                            value = "Locked",
                            onValueChange = {},
                            enabled = false,
                            isOptional = true,
                        )
                    }
                    ComponentCard(annotation = "Status variants · attached · detached · tooltip") {
                        TextInput(
                            label = "Attached (default)",
                            value = "bad@",
                            onValueChange = {},
                            status = FieldStatus("Enter a valid email address", FieldStatusType.Error),
                        )
                        TextInput(
                            label = "Detached",
                            value = "short",
                            onValueChange = {},
                            status = FieldStatus("Use at least 8 characters", FieldStatusType.Warning),
                            statusVariant = FieldStatusVariant.Detached,
                        )
                        TextInput(
                            label = "Tooltip",
                            value = "ada",
                            onValueChange = {},
                            status = FieldStatus("Username is available", FieldStatusType.Success),
                            statusVariant = FieldStatusVariant.Tooltip,
                        )
                        TextArea(
                            label = "Bio",
                            value = "",
                            onValueChange = {},
                            status = FieldStatus("Bio is required", FieldStatusType.Error),
                        )
                    }
                    ComponentCard(annotation = "TextInput · success status") {
                        var handle by remember { mutableStateOf("ada") }
                        TextInput(
                            label = "Username",
                            value = handle,
                            onValueChange = { handle = it },
                            status = FieldStatus("Available", FieldStatusType.Success),
                        )
                        TextInput(
                            label = "Website",
                            value = "",
                            onValueChange = {},
                            placeholder = "https://example.com",
                            isReadOnly = true,
                        )
                    }
                }
            }
            CatalogSection(title = "Field & groups") {
                CatalogCardRow {
                    ComponentCard(annotation = "TextArea") {
                        var notes by remember { mutableStateOf("") }
                        TextArea(
                            label = "Notes",
                            value = notes,
                            onValueChange = { notes = it },
                            placeholder = "Add a note…",
                            description = "Optional internal note",
                        )
                    }
                    ComponentCard(annotation = "NumberInput") {
                        var seats by remember { mutableStateOf("2") }
                        NumberInput(
                            label = "Seats",
                            value = seats,
                            onValueChange = { seats = it },
                            min = 1f,
                            max = 10f,
                        )
                        NumberInput(
                            label = "Discount",
                            value = "10",
                            onValueChange = {},
                            isOptional = true,
                        )
                    }
                    ComponentCard(annotation = "FormLayout · Field · InputGroup") {
                        var price by remember { mutableStateOf("") }
                        FormLayout {
                            Field(
                                label = "Price",
                                description = "Monthly price in USD",
                                status = FieldStatus("Must be a positive number", FieldStatusType.Warning),
                                isRequired = true,
                            ) {
                                InputGroup {
                                    InputGroupText("$")
                                    TextInput(
                                        label = "Amount",
                                        value = price,
                                        onValueChange = { price = it },
                                        isLabelHidden = true,
                                        placeholder = "0",
                                        modifier = Modifier.weight(1f),
                                    )
                                    InputGroupText("/ mo")
                                }
                            }
                            InputGroup(size = ButtonSize.Sm) {
                                InputGroupText("https://")
                                TextInput(
                                    label = "Website",
                                    value = "",
                                    onValueChange = {},
                                    isLabelHidden = true,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }

        PageSection(title = "Stepper, File & List") {
            CatalogSection(title = "Stepper") {
                CatalogCardRow {
                    ComponentCard(annotation = "Stepper") {
                        var quantity by remember { mutableStateOf(2) }
                        Stepper(
                            label = "Quantity",
                            value = quantity,
                            onValueChange = { quantity = it },
                            min = 1,
                            max = 5,
                            description = "Max 5 per order",
                        )
                        Stepper(
                            label = "Small",
                            value = 1,
                            onValueChange = {},
                            size = ButtonSize.Sm,
                            isOptional = true,
                        )
                        Stepper(
                            label = "Disabled",
                            value = 3,
                            onValueChange = {},
                            enabled = false,
                        )
                    }
                    ComponentCard(annotation = "FileInput") {
                        var files by remember { mutableStateOf(listOf("brand-guide.pdf")) }
                        FileInput(
                            label = "Attachments",
                            onBrowse = { files = files + "new-file.png" },
                            accept = ".png, .pdf",
                            multiple = true,
                            files = files,
                            onRemoveFile = { file -> files = files - file },
                            description = "Max 10MB per file",
                        )
                        FileInput(
                            label = "Disabled",
                            onBrowse = {},
                            enabled = false,
                            status = FieldStatus("Uploads are paused", FieldStatusType.Warning),
                        )
                    }
                    ComponentCard(annotation = "ListInput") {
                        var tags by remember { mutableStateOf(listOf("design", "mobile")) }
                        ListInput(
                            label = "Tags",
                            values = tags,
                            onValuesChange = { tags = it },
                            placeholder = "Tag name",
                            minItems = 1,
                            description = "At least one tag",
                        )
                    }
                }
            }
            CatalogSection(title = "SelectableCardGroup") {
                CatalogCardRow {
                    ComponentCard(annotation = "SelectableCardGroup · single") {
                        var plan by remember { mutableStateOf<String?>("pro") }
                        SelectableCardGroup(
                            label = "Plan",
                            value = plan,
                            onValueChange = { plan = it },
                        ) {
                            item("free") {
                                Column {
                                    Text("Free")
                                    Text("For individuals")
                                }
                            }
                            item("pro") {
                                Column {
                                    Text("Pro")
                                    Text("For power users")
                                }
                            }
                            item("team") {
                                Column {
                                    Text("Team")
                                    Text("For organizations")
                                }
                            }
                        }
                    }
                    ComponentCard(annotation = "SelectableCardGroup · multiple") {
                        var addons by remember { mutableStateOf(setOf("backup")) }
                        SelectableCardGroup(
                            label = "Add-ons",
                            value = addons,
                            onValueChange = { addons = it },
                            orientation = ButtonOrientation.Vertical,
                        ) {
                            item("backup") { Text("Backup") }
                            item("analytics") { Text("Analytics") }
                        }
                    }
                }
            }
        }


        PageSection(title = "Selector & Search") {
            CatalogSection(title = "Selector") {
                val fruitOptions = listOf(
                    SelectorOption("apple", "Apple"),
                    SelectorOption("banana", "Banana"),
                    SelectorOption("cherry", "Cherry"),
                )
                CatalogCardRow {
                    ComponentCard(annotation = "Selector · single") {
                        var fruit by remember { mutableStateOf<String?>("apple") }
                        var tags by remember { mutableStateOf(setOf("apple")) }
                        Column(
                            verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing4),
                        ) {
                            Selector(
                                label = "Fruit",
                                options = fruitOptions,
                                value = fruit,
                                onValueChange = { fruit = it },
                            )
                            Selector(
                                label = "Fruit · disabled",
                                options = fruitOptions,
                                value = fruit,
                                onValueChange = { fruit = it },
                                enabled = false,
                                isOptional = true,
                            )
                            MultiSelector(
                                label = "Tags",
                                options = fruitOptions,
                                value = tags,
                                onValueChange = { tags = it },
                                searchable = false,
                            )
                        }
                    }
                    ComponentCard(annotation = "ComplexSelector · grouped + search") {
                        var food by remember { mutableStateOf(setOf("apple")) }
                        ComplexSelector(
                            label = "Food",
                            options = listOf(
                                SelectorOption("apple", "Apple", group = "Fruits"),
                                SelectorOption("banana", "Banana", group = "Fruits"),
                                SelectorOption("carrot", "Carrot", group = "Vegetables"),
                                SelectorOption("pea", "Pea", group = "Vegetables"),
                            ),
                            value = food,
                            onValueChange = { food = it },
                        )
                    }
                    ComponentCard(annotation = "TransferListSelector") {
                        var members by remember { mutableStateOf(setOf("ada")) }
                        TransferListSelector(
                            label = "Team members",
                            options = listOf(
                                SelectorOption("ada", "Ada Lovelace"),
                                SelectorOption("alan", "Alan Turing"),
                                SelectorOption("grace", "Grace Hopper"),
                            ),
                            value = members,
                            onValueChange = { members = it },
                        )
                    }
                }
            }
            CatalogSection(title = "Typeahead, Tokenizer & PowerSearch") {
                CatalogCardRow {
                    ComponentCard(annotation = "Typeahead") {
                        var city by remember { mutableStateOf("") }
                        Typeahead(
                            label = "City",
                            value = city,
                            onValueChange = { city = it },
                            options = listOf(
                                TypeaheadItem("paris", "Paris", "France"),
                                TypeaheadItem("parma", "Parma", "Italy"),
                                TypeaheadItem("rome", "Rome", "Italy"),
                                TypeaheadItem("tokyo", "Tokyo", "Japan"),
                            ),
                            placeholder = "Start typing…",
                        )
                    }
                    ComponentCard(annotation = "Tokenizer") {
                        var topics by remember { mutableStateOf(listOf("kotlin")) }
                        Tokenizer(
                            label = "Topics",
                            tokens = topics,
                            onTokensChange = { topics = it },
                            suggestions = listOf("compose", "multiplatform", "android"),
                        )
                    }
                    ComponentCard(annotation = "PowerSearch") {
                        var query by remember { mutableStateOf("") }
                        PowerSearch(
                            label = "Search components",
                            value = query,
                            onValueChange = { query = it },
                        )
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
        PageSection(title = "Date & Time") {
            CatalogSection(title = "DateInput & TimeInput") {
                CatalogCardRow {
                    ComponentCard(annotation = "DateInput · sizes, clear, min/max") {
                        var date by remember { mutableStateOf("2026-12-15") }
                        DateInput(
                            label = "Start date",
                            value = date,
                            onValueChange = { date = it },
                            hasClear = true,
                            min = "2026-12-01",
                            max = "2027-01-31",
                        )
                        DateInput(
                            label = "Start date small",
                            value = date,
                            onValueChange = { date = it },
                            size = ButtonSize.Sm,
                            description = "Typing accepts DD/MM/YYYY",
                        )
                        DateInput(
                            label = "End date large",
                            value = "2026-12-20",
                            onValueChange = {},
                            size = ButtonSize.Lg,
                            format = DateInputFormat.DateWeekday,
                            status = FieldStatus("End date must follow start date", FieldStatusType.Warning),
                        )
                    }
                    ComponentCard(annotation = "TimeInput · 12h/24h, seconds, clear") {
                        var time by remember { mutableStateOf("14:30") }
                        TimeInput(
                            label = "Start time",
                            value = time,
                            onValueChange = { time = it },
                            hasClear = true,
                            increment = 15,
                        )
                        TimeInput(
                            label = "12-hour time",
                            value = time,
                            onValueChange = { time = it },
                            hourFormat = TimeInputHourFormat.Hour12,
                            size = ButtonSize.Sm,
                        )
                        TimeInput(
                            label = "With seconds",
                            value = "14:30:05",
                            onValueChange = {},
                            hasSeconds = true,
                            status = FieldStatus("Check timezone", FieldStatusType.Warning),
                        )
                    }
                }
            }
            CatalogSection(title = "DateTimeInput") {
                CatalogCardRow {
                    ComponentCard(annotation = "DateTimeInput · sizes, clear, min/max") {
                        var dateTime by remember { mutableStateOf("2026-12-15T14:30") }
                        DateTimeInput(
                            label = "Start date & time",
                            value = dateTime,
                            onValueChange = { dateTime = it },
                            hasClear = true,
                            min = "2026-12-01T09:00",
                            max = "2027-01-31T17:00",
                        )
                        DateTimeInput(
                            label = "Start date & time small",
                            value = dateTime,
                            onValueChange = { dateTime = it },
                            size = ButtonSize.Sm,
                            description = "Typing accepts DD/MM/YYYY and HH:MM",
                        )
                        DateTimeInput(
                            label = "End date & time large",
                            value = "2026-12-20T16:45",
                            onValueChange = {},
                            size = ButtonSize.Lg,
                            status = FieldStatus("End must follow start", FieldStatusType.Warning),
                        )
                    }
                    ComponentCard(annotation = "DateTimeInput · 12h, seconds, loading") {
                        var twelveHour by remember { mutableStateOf("2026-12-20T14:30") }
                        DateTimeInput(
                            label = "12-hour date & time",
                            value = twelveHour,
                            onValueChange = { twelveHour = it },
                            hourFormat = TimeInputHourFormat.Hour12,
                            size = ButtonSize.Sm,
                            increment = 15,
                        )
                        DateTimeInput(
                            label = "With seconds",
                            value = "2026-12-20T14:30:05",
                            onValueChange = {},
                            hasSeconds = true,
                            hourFormat = TimeInputHourFormat.Hour12,
                        )
                        DateTimeInput(
                            label = "Loading date & time",
                            value = twelveHour,
                            onValueChange = {},
                            isLoading = true,
                        )
                    }
                }
            }
        }

    }
}
