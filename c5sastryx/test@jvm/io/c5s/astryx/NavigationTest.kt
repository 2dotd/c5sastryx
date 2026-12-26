package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import io.c5s.astryx.icons.C5Icons
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class NavigationTest {

    @Test
    fun sideNavRendersHeaderSectionsItemsAndFooter() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    SideNav(
                        header = { SideNavHeading(heading = "Acme", icon = C5Icons.Menu) },
                        footerIcons = { SideNavItem(label = "Help", size = NavItemSize.Sm) },
                        onCollapsedChange = {},
                    ) {
                        SideNavSection(title = "Overview") {
                            SideNavItem(label = "Dashboard", icon = C5Icons.Search, isSelected = true)
                            SideNavItem(label = "Reports", isDisabled = true)
                        }
                    }
                }
            }
            onNodeWithText("Acme").assertExists()
            onNodeWithText("Overview").assertExists()
            onNodeWithText("Dashboard").assertIsSelected()
            onNodeWithText("Reports").assertExists()
            onNodeWithText("Help").assertExists()
            onNodeWithContentDescription("Collapse navigation").assertExists()
        }
    }

    @Test
    fun sideNavItemClickAndCollapsedMode() {
        var clicked = false
        runComposeUiTest {
            setContent {
                C5Theme {
                    SideNav(isCollapsed = true, onCollapsedChange = {}) {
                        SideNavItem(
                            label = "Dashboard",
                            icon = C5Icons.Menu,
                            onClick = { clicked = true },
                        )
                    }
                }
            }
            onNodeWithText("Dashboard").assertDoesNotExist()
            onNodeWithContentDescription("Expand navigation").assertExists()
            onNodeWithText("Dashboard").assertDoesNotExist()
        }
        assertTrue(!clicked)
    }

    @Test
    fun sideNavItemInvokesOnClick() {
        var clicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    SideNav {
                        SideNavItem(label = "Inbox", onClick = { clicks++ })
                    }
                }
            }
            onNodeWithText("Inbox").performClick()
            assertEquals(1, clicks)
        }
    }

    @Test
    fun topNavRendersHeadingItemsAndMenu() {
        var navClicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    TopNav(
                        heading = { TopNavHeading(heading = "Console", icon = C5Icons.Menu) },
                        startContent = {
                            TopNavItem(label = "Home", isSelected = true, onClick = { navClicks++ })
                            TopNavItem(label = "Docs", onClick = { navClicks++ })
                        },
                        centerContent = { TopNavItem(label = "Center") },
                        endContent = {
                            TopNavMenu(label = "More") {
                                TopNavMenuItem(
                                    title = "Settings",
                                    description = "Manage workspace",
                                    icon = C5Icons.Search,
                                )
                            }
                        },
                    )
                }
            }
            onNodeWithText("Console").assertExists()
            onNodeWithText("Home").assertIsSelected()
            onNodeWithText("Center").assertIsDisplayed()
            onNodeWithText("Home").performClick()
            assertEquals(1, navClicks)
            onNodeWithText("More").performClick()
            onNodeWithText("Settings").assertExists()
            onNodeWithText("Manage workspace").assertExists()
        }
    }

    @Test
    fun megaMenuShowsPanelAndFeaturedCard() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    TopNav(
                        startContent = {
                            TopNavMegaMenu(label = "Products") {
                                Box(Modifier.size(200.dp)) {
                                    TopNavMegaMenuItem(
                                        title = "Analytics",
                                        description = "Track metrics",
                                        icon = C5Icons.Info,
                                    )
                                    TopNavMegaMenuFeaturedCard(
                                        title = "Featured",
                                        description = "New release",
                                        linkLabel = "Learn more",
                                    )
                                }
                            }
                        },
                    )
                }
            }
            onNodeWithText("Products").performClick()
            onNodeWithText("Analytics").assertExists()
            onNodeWithText("Track metrics").assertExists()
            onNodeWithText("Featured").assertExists()
        }
    }
}
