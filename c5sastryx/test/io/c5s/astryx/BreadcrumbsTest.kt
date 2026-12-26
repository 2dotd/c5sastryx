package io.c5s.astryx

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.c5s.astryx.icons.C5Icons
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class BreadcrumbsTest {

    @Test
    fun breadcrumbsRenderItemsAsLinksAndCurrentPage() {
        var homeClicks = 0
        var docsClicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    Breadcrumbs(
                        items = listOf(
                            Breadcrumb("Home", onClick = { homeClicks++ }, icon = C5Icons.Menu),
                            Breadcrumb("Docs", onClick = { docsClicks++ }),
                            Breadcrumb("Guides"),
                        ),
                    )
                }
            }
            onNodeWithText("Home").assertExists()
            onNodeWithText("Docs").assertExists()
            onNodeWithText("Guides").assertIsSelected()
            onNodeWithText("Home").performClick()
            onNodeWithText("Docs").performClick()
            onNodeWithText("Guides").performClick()
        }
        assertEquals(1, homeClicks)
        assertEquals(1, docsClicks)
    }

    @Test
    fun breadcrumbsSupportSlotApiAndSupportingSize() {
        var clicked = false
        runComposeUiTest {
            setContent {
                C5Theme {
                    Breadcrumbs(size = BreadcrumbsSize.Supporting) {
                        BreadcrumbItem(
                            label = "Workspace",
                            size = BreadcrumbsSize.Supporting,
                            onClick = { clicked = true },
                        )
                        BreadcrumbItem(
                            label = "Settings",
                            size = BreadcrumbsSize.Supporting,
                            isCurrent = true,
                            showSeparator = true,
                        )
                    }
                }
            }
            onNodeWithText("Workspace").performClick()
            onNodeWithText("Settings").assertIsSelected()
        }
        assertEquals(true, clicked)
    }

    @Test
    fun breadcrumbItemDisabledIsNotClickable() {
        var clicked = false
        runComposeUiTest {
            setContent {
                C5Theme {
                    BreadcrumbItem(
                        label = "Archived",
                        isDisabled = true,
                        onClick = { clicked = true },
                    )
                }
            }
            onNodeWithText("Archived").performClick()
        }
        assertEquals(false, clicked)
    }
}
