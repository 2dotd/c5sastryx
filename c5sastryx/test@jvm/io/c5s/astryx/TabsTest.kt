package io.c5s.astryx

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.runtime.mutableStateOf
import io.c5s.astryx.icons.C5Icons
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class TabsTest {

    @Test
    fun tabListSelectsTabAndRendersIconsAndEndContent() {
        val selected = mutableStateOf("overview")
        runComposeUiTest {
            setContent {
                C5Theme {
                    TabList(
                        value = selected.value,
                        onChange = { selected.value = it },
                        hasDivider = true,
                    ) {
                        Tab(value = "overview", label = "Overview", icon = C5Icons.Info)
                        Tab(
                            value = "activity",
                            label = "Activity",
                            endContent = { Badge("3") },
                        )
                        Tab(value = "disabled", label = "Disabled", enabled = false)
                    }
                }
            }
            onNodeWithText("Overview").assertIsSelected()
            onNodeWithText("Activity").performClick()
            onNodeWithText("Activity").assertIsSelected()
            onNodeWithText("Disabled").assertIsNotEnabled()
        }
        assertEquals("activity", selected.value)
    }

    @Test
    fun tabListFillLayoutSupportsWeightedTabs() {
        val selected = mutableStateOf("one")
        runComposeUiTest {
            setContent {
                C5Theme {
                    TabList(
                        value = selected.value,
                        onChange = { selected.value = it },
                        size = TabListSize.Sm,
                        layout = TabListLayout.Fill,
                    ) {
                        Tab(value = "one", label = "One", modifier = androidx.compose.ui.Modifier.weight(1f))
                        Tab(value = "two", label = "Two", modifier = androidx.compose.ui.Modifier.weight(1f))
                    }
                }
            }
            onNodeWithText("Two").performClick()
        }
        assertEquals("two", selected.value)
    }

    @Test
    fun tabMenuOpensDropdownAndSelectsOption() {
        var chosen: String? = null
        runComposeUiTest {
            setContent {
                C5Theme {
                    TabMenu(
                        label = "Sort",
                        options = listOf(
                            TabMenuOption("newest", "Newest"),
                            TabMenuOption("oldest", "Oldest", icon = C5Icons.Clock),
                        ),
                        selectedValue = "newest",
                        onSelect = { chosen = it },
                    )
                }
            }
            onNodeWithText("Newest").assertDoesNotExist()
            onNodeWithText("Sort").performClick()
            onNodeWithText("Newest").assertExists()
            onNodeWithText("Oldest").performClick()
            onNodeWithText("Newest").assertDoesNotExist()
        }
        assertEquals("oldest", chosen)
    }
}
