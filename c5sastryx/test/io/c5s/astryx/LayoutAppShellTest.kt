package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class LayoutAppShellTest {

    @Test
    fun layoutRendersHeaderPanelsContentAndFooter() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Layout(
                        header = { Text("Header slot", TextType.Label) },
                        footer = { Text("Footer slot", TextType.Supporting) },
                        start = {
                            LayoutPanel(
                                modifier = Modifier.width(120.dp),
                                hasDivider = true,
                                dividerSide = LayoutPanelDivider.End,
                            ) {
                                Text("Start panel", TextType.Supporting)
                            }
                        },
                        end = {
                            LayoutPanel(
                                modifier = Modifier.width(100.dp),
                                hasDivider = true,
                                dividerSide = LayoutPanelDivider.Start,
                            ) {
                                Text("End panel", TextType.Supporting)
                            }
                        },
                    ) {
                        Text("Main region", TextType.Body)
                    }
                }
            }
            onNodeWithText("Header slot").assertExists()
            onNodeWithText("Footer slot").assertExists()
            onNodeWithText("Start panel").assertExists()
            onNodeWithText("End panel").assertExists()
            onNodeWithText("Main region").assertExists()
        }
    }

    @Test
    fun layoutHeaderFooterDividersAndLabels() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Layout(height = LayoutHeight.Auto) {
                        LayoutHeader(hasDivider = true, label = "Header region", height = 40.dp) {
                            Text("Title", TextType.Label)
                        }
                        LayoutContent(isScrollable = false, label = "Content region") {
                            Text("Body", TextType.Body)
                        }
                        LayoutFooter(hasDivider = true, label = "Footer region") {
                            Text("Status", TextType.Supporting)
                        }
                    }
                }
            }
            onNodeWithContentDescription("Header region").assertExists()
            onNodeWithContentDescription("Content region").assertExists()
            onNodeWithContentDescription("Footer region").assertExists()
        }
    }

    @Test
    fun appShellRendersSlotsAndMainLandmark() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    AppShell(
                        variant = AppShellVariant.Elevated,
                        topNav = { Text("Top bar", TextType.Label) },
                        sideNav = {
                            Box(Modifier.width(200.dp).height(300.dp)) {
                                Text("Side area", TextType.Supporting)
                            }
                        },
                        banner = { Text("Banner notice", TextType.Supporting) },
                        mainLabel = "Dashboard main",
                    ) {
                        Text("Dashboard content", TextType.Body)
                    }
                }
            }
            onNodeWithText("Top bar").assertExists()
            onNodeWithText("Side area").assertExists()
            onNodeWithText("Banner notice").assertExists()
            onNodeWithContentDescription("Dashboard main").assertExists()
            onNodeWithContentDescription("Skip to main content").assertExists()
        }
    }

    @Test
    fun appShellSurfaceVariantWithoutSlots() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    AppShell(
                        variant = AppShellVariant.Surface,
                        height = LayoutHeight.Auto,
                        showSkipLink = false,
                    ) {
                        Text("Only content", TextType.Body)
                    }
                }
            }
            onNodeWithText("Only content").assertExists()
        }
    }
}
