package io.c5s.astryx.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.c5s.astryx.AppShell
import io.c5s.astryx.AppShellVariant
import io.c5s.astryx.Avatar
import io.c5s.astryx.AvatarSize
import io.c5s.astryx.Badge
import io.c5s.astryx.Breadcrumb
import io.c5s.astryx.BreadcrumbItem
import io.c5s.astryx.Breadcrumbs
import io.c5s.astryx.BreadcrumbsSize
import io.c5s.astryx.Button
import io.c5s.astryx.ButtonSize
import io.c5s.astryx.ButtonVariant
import io.c5s.astryx.C5Theme
import io.c5s.astryx.ChatComposer
import io.c5s.astryx.ChatComposerElevation
import io.c5s.astryx.ChatDensity
import io.c5s.astryx.ChatDictationButton
import io.c5s.astryx.ChatLayout
import io.c5s.astryx.ChatMessage
import io.c5s.astryx.ChatMessageBubble
import io.c5s.astryx.ChatMessageBubbleVariant
import io.c5s.astryx.ChatMessageGroup
import io.c5s.astryx.ChatMessageList
import io.c5s.astryx.ChatMessageMetadata
import io.c5s.astryx.ChatMessageStatus
import io.c5s.astryx.ChatSendButton
import io.c5s.astryx.ChatSender
import io.c5s.astryx.ChatSystemMessage
import io.c5s.astryx.ChatSystemVariant
import io.c5s.astryx.IconButton
import io.c5s.astryx.Layout
import io.c5s.astryx.LayoutContent
import io.c5s.astryx.LayoutFooter
import io.c5s.astryx.LayoutHeader
import io.c5s.astryx.LayoutHeight
import io.c5s.astryx.LayoutPanel
import io.c5s.astryx.LayoutPanelDivider
import io.c5s.astryx.NavIcon
import io.c5s.astryx.NavItemSize
import io.c5s.astryx.SideNav
import io.c5s.astryx.SideNavCollapseButton
import io.c5s.astryx.SideNavHeading
import io.c5s.astryx.SideNavItem
import io.c5s.astryx.SideNavSection
import io.c5s.astryx.Tab
import io.c5s.astryx.TabList
import io.c5s.astryx.TabListLayout
import io.c5s.astryx.TabListSize
import io.c5s.astryx.TabMenu
import io.c5s.astryx.TabMenuOption
import io.c5s.astryx.Text
import io.c5s.astryx.TextType
import io.c5s.astryx.Toolbar
import io.c5s.astryx.ToolbarOrientation
import io.c5s.astryx.ToolbarSize
import io.c5s.astryx.TopNav
import io.c5s.astryx.TopNavHeading
import io.c5s.astryx.TopNavItem
import io.c5s.astryx.TopNavMegaMenu
import io.c5s.astryx.TopNavMegaMenuFeaturedCard
import io.c5s.astryx.TopNavMegaMenuItem
import io.c5s.astryx.TopNavMenu
import io.c5s.astryx.TopNavMenuItem
import io.c5s.astryx.icons.C5Icons

/**
 * Layout page — q1's scope: Layout, AppShell, Navigation (SideNav, TopNav, NavItem), Breadcrumbs,
 * Tabs, Toolbar, Chat.
 */
@Composable
public fun LayoutPage() {
    PageScaffold(title = "Layout") {
        LayoutSection()
        NavigationSection()
        BreadcrumbsSection()
        TabsSection()
        ToolbarSection()
        ChatSection()
    }
}

@Composable
private fun LayoutSection() {
    PageSection(title = "Layout") {
        CatalogSection(title = "Layout & AppShell") {
            CatalogCardRow {
                ComponentCard(annotation = "Layout · header, side panels, footer") {
                    Box(modifier = Modifier.width(520.dp).height(320.dp)) {
                        Layout(
                            height = LayoutHeight.Fill,
                            header = {
                                LayoutHeader(hasDivider = true) {
                                    Text("Workspace", TextType.Label)
                                }
                            },
                            footer = {
                                LayoutFooter(hasDivider = true) {
                                    Text("3 items selected", TextType.Supporting)
                                }
                            },
                            start = {
                                LayoutPanel(width = 136.dp, hasDivider = true, dividerSide = LayoutPanelDivider.End) {
                                    Column(verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2)) {
                                        Text("Filters", TextType.Label)
                                        Text("All files", TextType.Supporting)
                                        Text("Recent", TextType.Supporting)
                                        Text("Shared", TextType.Supporting)
                                    }
                                }
                            },
                            end = {
                                LayoutPanel(width = 120.dp, hasDivider = true, dividerSide = LayoutPanelDivider.Start) {
                                    Column(verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2)) {
                                        Text("Details", TextType.Label)
                                        Text("Updated today", TextType.Supporting)
                                    }
                                }
                            },
                        ) {
                            LayoutContent(isScrollable = false) {
                                Text("Main content", TextType.Body)
                                Text(
                                    "Use Layout for page chrome with optional header, footer and side panels.",
                                    TextType.Supporting,
                                )
                            }
                        }
                    }
                }
                ComponentCard(annotation = "AppShell · elevated variant") {
                    Box(modifier = Modifier.width(620.dp).height(420.dp)) {
                        AppShell(
                            variant = AppShellVariant.Elevated,
                            mainLabel = "Catalog dashboard main",
                            topNav = {
                                TopNav(
                                    heading = { TopNavHeading("Console", icon = C5Icons.Menu) },
                                    startContent = {
                                        TopNavItem("Overview", isSelected = true)
                                        TopNavItem("Activity")
                                    },
                                    endContent = {
                                        TopNavItem("Docs")
                                    },
                                )
                            },
                            sideNav = {
                                SideNav(header = { SideNavHeading("Acme", icon = C5Icons.Menu) }) {
                                    SideNavSection(title = "Workspace") {
                                        SideNavItem("Dashboard", icon = C5Icons.Menu, isSelected = true)
                                        SideNavItem("Search", icon = C5Icons.Search)
                                        SideNavItem("Reports", icon = C5Icons.Info)
                                    }
                                }
                            },
                        ) {
                            Text("Dashboard content", TextType.Body)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavigationSection() {
    PageSection(title = "Navigation") {
        CatalogSection(title = "SideNav") {
            CatalogCardRow {
                ComponentCard(annotation = "SideNav · expanded / collapsed") {
                    var collapsed by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.height(360.dp)) {
                        SideNav(
                            isCollapsed = collapsed,
                            onCollapsedChange = { collapsed = it },
                            header = {
                                SideNavHeading(
                                    heading = "Acme",
                                    superheading = "Workspace",
                                    icon = C5Icons.Menu,
                                )
                            },
                            footerIcons = {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing1),
                                ) {
                                    if (!collapsed) {
                                        Button(
                                            label = "Invite",
                                            onClick = {},
                                            size = ButtonSize.Sm,
                                            variant = ButtonVariant.Secondary,
                                        )
                                    }
                                }
                            },
                        ) {
                            SideNavSection(title = "Overview") {
                                SideNavItem(
                                    label = "Dashboard",
                                    icon = C5Icons.Menu,
                                    selectedIcon = C5Icons.Menu,
                                    isSelected = true,
                                )
                                SideNavItem(label = "Search", icon = C5Icons.Search)
                                SideNavItem(label = "Inbox", icon = C5Icons.Send, endContent = { Badge("3") })
                            }
                            SideNavSection(title = "Workspace", subtitle = "Team tools") {
                                SideNavItem(label = "Reports", icon = C5Icons.Info)
                                SideNavItem(label = "Archived", icon = C5Icons.Clock, isDisabled = true)
                            }
                        }
                    }
                }
                ComponentCard(annotation = "SideNavItem · sizes & states") {
                    Column(
                        modifier = Modifier.width(220.dp),
                        verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing1),
                    ) {
                        SideNavItem("Lg selected", icon = C5Icons.Menu, isSelected = true, size = NavItemSize.Lg)
                        SideNavItem("Lg default", icon = C5Icons.Search, size = NavItemSize.Lg)
                        SideNavItem("Md item", icon = C5Icons.Info, size = NavItemSize.Md)
                        SideNavItem("Sm item", icon = C5Icons.Clock, size = NavItemSize.Sm)
                        SideNavItem("Disabled", icon = C5Icons.Close, isDisabled = true, size = NavItemSize.Lg)
                    }
                    Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2),
                    ) {
                        NavIcon(icon = C5Icons.Menu, contentDescription = "Nav icon")
                        SideNavCollapseButton(isCollapsed = false, onClick = {})
                        SideNavCollapseButton(isCollapsed = true, onClick = {})
                    }
                }
            }
        }

        CatalogSection(title = "TopNav") {
            CatalogCardRow {
                ComponentCard(annotation = "TopNav · heading, items, menu") {
                    Box(modifier = Modifier.width(640.dp)) {
                        TopNav(
                            heading = {
                                TopNavHeading(
                                    heading = "Console",
                                    superheading = "Acme",
                                    icon = C5Icons.Menu,
                                )
                            },
                            startContent = {
                                TopNavItem("Home", isSelected = true)
                                TopNavItem("Docs", icon = C5Icons.Info)
                                TopNavItem("Disabled", isDisabled = true)
                            },
                            centerContent = { TopNavItem("Center") },
                            endContent = {
                                TopNavItem("Sign in")
                                TopNavMenu(label = "More") {
                                    TopNavMenuItem(
                                        title = "Settings",
                                        description = "Manage workspace",
                                        icon = C5Icons.Search,
                                    )
                                    TopNavMenuItem(
                                        title = "Help",
                                        description = "Docs and support",
                                        icon = C5Icons.Info,
                                    )
                                }
                            },
                        )
                    }
                }
                ComponentCard(annotation = "TopNavMegaMenu · panel & featured card") {
                    Box(modifier = Modifier.width(420.dp)) {
                        TopNav(
                            startContent = {
                                TopNavMegaMenu(label = "Products") {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing4),
                                    ) {
                                        Column(modifier = Modifier.width(220.dp)) {
                                            TopNavMegaMenuItem(
                                                title = "Analytics",
                                                description = "Track metrics in real time",
                                                icon = C5Icons.Info,
                                            )
                                            TopNavMegaMenuItem(
                                                title = "Automation",
                                                description = "Streamline workflows",
                                                icon = C5Icons.Send,
                                            )
                                        }
                                        Box(modifier = Modifier.width(200.dp)) {
                                            TopNavMegaMenuFeaturedCard(
                                                title = "What's new",
                                                description = "Release notes for the latest version.",
                                                linkLabel = "Learn more",
                                            )
                                        }
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BreadcrumbsSection() {
    PageSection(title = "Breadcrumbs") {
        CatalogSection(title = "Breadcrumbs") {
            CatalogCardRow {
                ComponentCard(annotation = "Breadcrumbs · default") {
                    Breadcrumbs(
                        items = listOf(
                            Breadcrumb("Home", icon = C5Icons.Menu),
                            Breadcrumb("Projects"),
                            Breadcrumb("Current page"),
                        ),
                    )
                }
                ComponentCard(annotation = "Breadcrumbs · supporting & slot API") {
                    Breadcrumbs(size = BreadcrumbsSize.Supporting) {
                        BreadcrumbItem(
                            label = "Workspace",
                            size = BreadcrumbsSize.Supporting,
                            icon = C5Icons.Menu,
                        )
                        BreadcrumbItem(
                            label = "Settings",
                            size = BreadcrumbsSize.Supporting,
                            showSeparator = true,
                        )
                        BreadcrumbItem(
                            label = "Members",
                            size = BreadcrumbsSize.Supporting,
                            isCurrent = true,
                            showSeparator = true,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabsSection() {
    PageSection(title = "Tabs") {
        CatalogSection(title = "TabList & TabMenu") {
            CatalogCardRow {
                ComponentCard(annotation = "TabList · md with divider") {
                    var selected by remember { mutableStateOf("overview") }
                    TabList(
                        value = selected,
                        onChange = { selected = it },
                        size = TabListSize.Md,
                        hasDivider = true,
                    ) {
                        Tab(value = "overview", label = "Overview", icon = C5Icons.Info)
                        Tab(value = "activity", label = "Activity")
                        Tab(value = "settings", label = "Settings", icon = C5Icons.Menu)
                        Tab(value = "locked", label = "Locked", enabled = false)
                    }
                }
                ComponentCard(annotation = "TabList · sm / lg · fill layout") {
                    var selectedSm by remember { mutableStateOf("one") }
                    var selectedLg by remember { mutableStateOf("alpha") }
                    Column(verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing4)) {
                        TabList(
                            value = selectedSm,
                            onChange = { selectedSm = it },
                            size = TabListSize.Sm,
                            layout = TabListLayout.Fill,
                        ) {
                            Tab("one", "One")
                            Tab("two", "Two")
                            Tab("three", "Three")
                        }
                        TabList(
                            value = selectedLg,
                            onChange = { selectedLg = it },
                            size = TabListSize.Lg,
                        ) {
                            Tab("alpha", "Alpha")
                            Tab("beta", "Beta")
                            Tab("gamma", "Gamma")
                        }
                    }
                }
                ComponentCard(annotation = "TabMenu · dropdown") {
                    var sort by remember { mutableStateOf("newest") }
                    TabMenu(
                        label = "Sort",
                        options = listOf(
                            TabMenuOption("newest", "Newest"),
                            TabMenuOption("oldest", "Oldest", icon = C5Icons.Clock),
                            TabMenuOption("popular", "Most popular"),
                        ),
                        selectedValue = sort,
                        onSelect = { sort = it },
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolbarSection() {
    PageSection(title = "Toolbar") {
        CatalogSection(title = "Toolbar") {
            CatalogCardRow {
                ComponentCard(annotation = "Toolbar · horizontal") {
                    Box(modifier = Modifier.width(520.dp)) {
                        Toolbar(
                            label = "Editor toolbar",
                            size = ToolbarSize.Md,
                            startContent = {
                                Button("Save", {}, size = ButtonSize.Sm, variant = ButtonVariant.Primary)
                                Button("Preview", {}, size = ButtonSize.Sm, variant = ButtonVariant.Ghost)
                            },
                            centerContent = {
                                Text("Document 1 of 3", TextType.Supporting)
                            },
                            endContent = {
                                IconButton("Search", C5Icons.Search, {}, size = ButtonSize.Sm, variant = ButtonVariant.Ghost)
                                IconButton("Share", C5Icons.Send, {}, size = ButtonSize.Sm, variant = ButtonVariant.Ghost)
                            },
                        )
                    }
                }
                ComponentCard(annotation = "Toolbar · vertical") {
                    Toolbar(
                        orientation = ToolbarOrientation.Vertical,
                        size = ToolbarSize.Sm,
                        startContent = {
                            Text("Start lane", TextType.Supporting)
                        },
                        centerContent = {
                            Text("Center lane", TextType.Supporting)
                        },
                        endContent = {
                            Text("End lane", TextType.Supporting)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatSection() {
    PageSection(title = "Chat") {
        CatalogSection(title = "ChatLayout") {
            CatalogCardRow {
                ComponentCard(annotation = "ChatLayout · conversation with composer") {
                    var draft by remember { mutableStateOf("") }
                    Box(modifier = Modifier.width(560.dp).height(480.dp)) {
                        ChatLayout(
                            density = ChatDensity.Balanced,
                            composer = {
                                ChatComposer(
                                    value = draft,
                                    onChange = { draft = it },
                                    onSubmit = { draft = "" },
                                )
                            },
                        ) {
                            ChatMessageList(density = ChatDensity.Balanced) {
                                ChatMessage(sender = ChatSender.System) {
                                    ChatSystemMessage("Today", variant = ChatSystemVariant.Divider, icon = C5Icons.Info)
                                }
                                ChatMessage(
                                    sender = ChatSender.Assistant,
                                    name = "Astryx",
                                    avatar = { Avatar(name = "A", size = AvatarSize.Sm) },
                                    metadata = { ChatMessageMetadata(timestamp = { Text("9:20 AM", TextType.Supporting) }) },
                                ) {
                                    ChatMessageBubble {
                                        Text("Hello! How can I help you today?", TextType.Body)
                                    }
                                }
                                ChatMessage(
                                    sender = ChatSender.User,
                                    name = "You",
                                    avatar = { Avatar(name = "Y", size = AvatarSize.Sm) },
                                    metadata = { ChatMessageMetadata(status = ChatMessageStatus.Read) },
                                ) {
                                    ChatMessageBubble(group = ChatMessageGroup.First) {
                                        Text("Can you summarize the release notes?", TextType.Body)
                                    }
                                    ChatMessageBubble(group = ChatMessageGroup.Last) {
                                        Text("Keep it to three bullets.", TextType.Body)
                                    }
                                }
                            }
                        }
                    }
                }
                ComponentCard(annotation = "ChatLayout · empty state") {
                    Box(modifier = Modifier.width(360.dp).height(420.dp)) {
                        ChatLayout(
                            isEmpty = true,
                            emptyState = {
                                Column(
                                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2),
                                ) {
                                    Text("Start a conversation", TextType.Label)
                                    Text("Ask anything to get started.", TextType.Supporting)
                                }
                            },
                            composer = {
                                ChatComposer(onSubmit = {}, elevation = ChatComposerElevation.None)
                            },
                        ) {
                            Text("unused")
                        }
                    }
                }
            }
        }

        CatalogSection(title = "ChatMessageBubble & metadata") {
            CatalogCardRow {
                ComponentCard(annotation = "ChatMessageBubble · filled, ghost, grouped") {
                    Column(
                        modifier = Modifier.width(440.dp),
                        verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing4),
                    ) {
                        ChatMessage(sender = ChatSender.Assistant, name = "Astryx") {
                            ChatMessageBubble(
                                variant = ChatMessageBubbleVariant.Filled,
                                metadata = { ChatMessageMetadata(status = ChatMessageStatus.Sent) },
                            ) {
                                Text("Filled assistant bubble", TextType.Body)
                            }
                        }
                        ChatMessage(sender = ChatSender.Assistant) {
                            ChatMessageBubble(
                                variant = ChatMessageBubbleVariant.Ghost,
                                group = ChatMessageGroup.First,
                            ) {
                                Text("Ghost bubble (first)", TextType.Body)
                            }
                            ChatMessageBubble(
                                variant = ChatMessageBubbleVariant.Ghost,
                                group = ChatMessageGroup.Middle,
                            ) {
                                Text("Ghost bubble (middle)", TextType.Body)
                            }
                            ChatMessageBubble(
                                variant = ChatMessageBubbleVariant.Ghost,
                                group = ChatMessageGroup.Last,
                            ) {
                                Text("Ghost bubble (last)", TextType.Body)
                            }
                        }
                        ChatMessage(sender = ChatSender.User) {
                            ChatMessageBubble(group = ChatMessageGroup.First) {
                                Text("User bubble, grouped first", TextType.Body)
                            }
                            ChatMessageBubble(group = ChatMessageGroup.Last) {
                                Text("User bubble, grouped last", TextType.Body)
                            }
                        }
                    }
                }
                ComponentCard(annotation = "ChatMessageMetadata · statuses") {
                    Column(
                        modifier = Modifier.width(300.dp),
                        verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing3),
                    ) {
                        ChatMessage(sender = ChatSender.Assistant) {
                            ChatMessageBubble {
                                ChatMessageMetadata(
                                    timestamp = { Text("9:20 AM", TextType.Supporting) },
                                    status = ChatMessageStatus.Sending,
                                )
                            }
                        }
                        ChatMessage(sender = ChatSender.Assistant) {
                            ChatMessageBubble {
                                ChatMessageMetadata(
                                    timestamp = { Text("9:21 AM", TextType.Supporting) },
                                    status = ChatMessageStatus.Delivered,
                                )
                            }
                        }
                        ChatMessage(sender = ChatSender.User) {
                            ChatMessageBubble {
                                ChatMessageMetadata(
                                    timestamp = { Text("9:22 AM", TextType.Supporting) },
                                    status = ChatMessageStatus.Error,
                                )
                            }
                        }
                        ChatSystemMessage("Conversation started")
                    }
                }
            }
        }

        CatalogSection(title = "ChatComposer") {
            CatalogCardRow {
                ComponentCard(annotation = "ChatComposer · low elevation") {
                    Box(modifier = Modifier.width(420.dp)) {
                        ChatComposer(
                            value = "",
                            onChange = {},
                            onSubmit = {},
                            placeholder = "Type a message…",
                        )
                    }
                }
                ComponentCard(annotation = "ChatComposer · flat border, stop & dictation") {
                    Box(modifier = Modifier.width(420.dp)) {
                        ChatComposer(
                            value = "Generating answer…",
                            onChange = {},
                            onSubmit = {},
                            elevation = ChatComposerElevation.None,
                            isStopShown = true,
                            onStop = {},
                            footerActions = {
                                ChatDictationButton(onClick = {}, isActive = true)
                            },
                        )
                    }
                }
                ComponentCard(annotation = "ChatSendButton & ChatDictationButton") {
                    Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing3),
                    ) {
                        ChatSendButton(onSend = {})
                        ChatSendButton(onSend = {}, size = io.c5s.astryx.ChatSendButtonSize.Sm)
                        ChatSendButton(isDisabled = true, onSend = {})
                        ChatSendButton(isStopShown = true, onStop = {})
                        ChatDictationButton(onClick = {})
                        ChatDictationButton(onClick = {}, isActive = true)
                    }
                }
            }
        }
    }
}
