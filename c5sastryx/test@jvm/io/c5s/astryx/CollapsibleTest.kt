package io.c5s.astryx

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class CollapsibleTest {

    @Test
    fun rendersTriggerAndOpenContentInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Collapsible(trigger = { Text("Details") }) {
                            Text("Collapsible body")
                        }
                    }
                }
                onNodeWithText("Details").assertExists()
                onNodeWithText("Collapsible body").assertExists()
            }
        }
    }

    @Test
    fun triggerTogglesContentVisibility() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Collapsible(trigger = { Text("Details") }) {
                        Text("Collapsible body")
                    }
                }
            }
            onNodeWithText("Collapsible body").assertExists()
            onNodeWithText("Details").performClick()
            waitForIdle()
            onNodeWithText("Collapsible body").assertDoesNotExist()
            onNodeWithText("Details").performClick()
            waitForIdle()
            onNodeWithText("Collapsible body").assertExists()
        }
    }

    @Test
    fun defaultClosedStartsCollapsedAndReportsChanges() {
        val changes = mutableListOf<Boolean>()
        runComposeUiTest {
            setContent {
                C5Theme {
                    Collapsible(
                        trigger = { Text("Details") },
                        defaultIsOpen = false,
                        onOpenChange = { changes += it },
                    ) {
                        Text("Collapsible body")
                    }
                }
            }
            onNodeWithText("Collapsible body").assertDoesNotExist()
            onNodeWithText("Details").performClick()
            waitForIdle()
            onNodeWithText("Collapsible body").assertExists()
            onNodeWithText("Details").performClick()
            waitForIdle()
            onNodeWithText("Collapsible body").assertDoesNotExist()
        }
        assertEquals(listOf(true, false), changes)
    }

    @Test
    fun controlledIsOpenFollowsParentState() {
        val open = mutableStateOf(false)
        runComposeUiTest {
            setContent {
                C5Theme {
                    Collapsible(
                        trigger = { Text("Details") },
                        isOpen = open.value,
                        onOpenChange = { open.value = it },
                    ) {
                        Text("Controlled body")
                    }
                }
            }
            onNodeWithText("Controlled body").assertDoesNotExist()
            onNodeWithText("Details").performClick()
            waitForIdle()
            assertTrue(open.value)
            onNodeWithText("Controlled body").assertExists()
        }
    }

    @Test
    fun disabledTriggerIsNotEnabledAndKeepsOpenContent() {
        var changes = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    Collapsible(
                        trigger = { Text("Locked") },
                        isDisabled = true,
                        onOpenChange = { changes++ },
                    ) {
                        Text("Still open")
                    }
                }
            }
            onNodeWithText("Locked").assertIsNotEnabled()
            onNodeWithText("Still open").assertExists()
            onNodeWithText("Locked").performClick()
            waitForIdle()
            onNodeWithText("Still open").assertExists()
        }
        assertEquals(0, changes)
    }

    @Test
    fun groupSingleModeClosesOtherItems() {
        val changes = mutableListOf<List<String>>()
        runComposeUiTest {
            setContent {
                C5Theme {
                    CollapsibleGroup(
                        type = CollapsibleGroupType.Single,
                        defaultValue = listOf("a"),
                        onChange = { changes += it },
                    ) {
                        Column {
                            Collapsible(trigger = { Text("A") }, value = "a") {
                                Text("A body")
                            }
                            Collapsible(trigger = { Text("B") }, value = "b") {
                                Text("B body")
                            }
                        }
                    }
                }
            }
            onNodeWithText("A body").assertExists()
            onNodeWithText("B body").assertDoesNotExist()
            onNodeWithText("B").performClick()
            waitForIdle()
            onNodeWithText("A body").assertDoesNotExist()
            onNodeWithText("B body").assertExists()
            onNodeWithText("B").performClick()
            waitForIdle()
            onNodeWithText("B body").assertDoesNotExist()
        }
        assertEquals(listOf("b"), changes[0])
        assertTrue(changes[1].isEmpty())
    }

    @Test
    fun groupMultipleModeTogglesIndependently() {
        val changes = mutableListOf<List<String>>()
        runComposeUiTest {
            setContent {
                C5Theme {
                    CollapsibleGroup(
                        type = CollapsibleGroupType.Multiple,
                        defaultValue = listOf("a"),
                        onChange = { changes += it },
                    ) {
                        Column {
                            Collapsible(trigger = { Text("A") }, value = "a") {
                                Text("A body")
                            }
                            Collapsible(trigger = { Text("B") }, value = "b") {
                                Text("B body")
                            }
                        }
                    }
                }
            }
            onNodeWithText("A body").assertExists()
            onNodeWithText("B body").assertDoesNotExist()
            onNodeWithText("B").performClick()
            waitForIdle()
            onNodeWithText("A body").assertExists()
            onNodeWithText("B body").assertExists()
            onNodeWithText("A").performClick()
            waitForIdle()
            onNodeWithText("A body").assertDoesNotExist()
            onNodeWithText("B body").assertExists()
        }
        assertEquals(listOf("a", "b"), changes[0])
        assertEquals(listOf("b"), changes[1])
    }

    @Test
    fun dividedGroupWithStartChevronsTogglesItems() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    CollapsibleGroup(
                        hasDividers = true,
                        density = CollapsibleDensity.Compact,
                        chevronPosition = CollapsibleChevronPosition.Start,
                        defaultValue = listOf("first"),
                    ) {
                        Collapsible(trigger = { Text("First") }, value = "first") {
                            Text("First body")
                        }
                        Collapsible(trigger = { Text("Second") }, value = "second") {
                            Text("Second body")
                        }
                    }
                }
            }
            onNodeWithText("First body").assertExists()
            onNodeWithText("Second body").assertDoesNotExist()
            onNodeWithText("Second").performClick()
            waitForIdle()
            onNodeWithText("First body").assertDoesNotExist()
            onNodeWithText("Second body").assertExists()
        }
    }
}
