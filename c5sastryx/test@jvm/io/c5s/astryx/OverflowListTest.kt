package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class OverflowListTest {

    @Test
    fun rendersAllItemsWhenTheyFit() {
        var callbackCalls = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    Box(modifier = Modifier.width(400.dp)) {
                        OverflowList(
                            count = 3,
                            gap = 8.dp,
                            overflowRenderer = { hidden -> Text("+${hidden.size}") },
                            onOverflowChange = { callbackCalls++ },
                        ) { index ->
                            Box(modifier = Modifier.width(40.dp)) {
                                Text("Item $index")
                            }
                        }
                    }
                }
            }
            onNodeWithText("Item 0").assertExists()
            onNodeWithText("Item 1").assertExists()
            onNodeWithText("Item 2").assertExists()
            onNodeWithText("+0").assertDoesNotExist()
            waitForIdle()
        }
        assertEquals(0, callbackCalls)
    }

    @Test
    fun hidesOverflowingItemsAndRendersIndicator() {
        var reported by mutableStateOf(emptyList<Int>())
        runComposeUiTest {
            setContent {
                C5Theme {
                    Box(modifier = Modifier.width(100.dp)) {
                        OverflowList(
                            count = 3,
                            gap = 8.dp,
                            overflowRenderer = { hidden -> Text("+${hidden.size}") },
                            onOverflowChange = { reported = it },
                        ) { index ->
                            Box(modifier = Modifier.width(40.dp)) {
                                Text("Item $index")
                            }
                        }
                    }
                }
            }
            onNodeWithText("Item 0").assertExists()
            onNodeWithText("Item 1").assertDoesNotExist()
            onNodeWithText("Item 2").assertDoesNotExist()
            onNodeWithText("+2").assertExists()
            waitForIdle()
            assertEquals(listOf(1, 2), reported)
        }
    }

    @Test
    fun collapseFromStartKeepsTrailingItems() {
        var reported by mutableStateOf(emptyList<Int>())
        runComposeUiTest {
            setContent {
                C5Theme {
                    Box(modifier = Modifier.width(100.dp)) {
                        OverflowList(
                            count = 3,
                            gap = 8.dp,
                            collapseFrom = OverflowListCollapseFrom.Start,
                            overflowRenderer = { hidden -> Text("+${hidden.size}") },
                            onOverflowChange = { reported = it },
                        ) { index ->
                            Box(modifier = Modifier.width(40.dp)) {
                                Text("Item $index")
                            }
                        }
                    }
                }
            }
            waitForIdle()
            onNodeWithText("Item 0").assertDoesNotExist()
            onNodeWithText("Item 1").assertDoesNotExist()
            onNodeWithText("Item 2").assertExists()
            onNodeWithText("+2").assertExists()
            assertEquals(listOf(0, 1), reported)
        }
    }

    @Test
    fun maxVisibleItemsCapsRowEvenWhenAllItemsFit() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Box(modifier = Modifier.width(400.dp)) {
                        OverflowList(
                            count = 4,
                            gap = 8.dp,
                            maxVisibleItems = 2,
                            overflowRenderer = { hidden -> Text("+${hidden.size}") },
                        ) { index ->
                            Box(modifier = Modifier.width(40.dp)) {
                                Text("Item $index")
                            }
                        }
                    }
                }
            }
            onNodeWithText("Item 0").assertExists()
            onNodeWithText("Item 1").assertExists()
            onNodeWithText("Item 2").assertDoesNotExist()
            onNodeWithText("Item 3").assertDoesNotExist()
            onNodeWithText("+2").assertExists()
        }
    }

    @Test
    fun minVisibleItemsKeepsFloorWhenNarrow() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Box(modifier = Modifier.width(100.dp)) {
                        OverflowList(
                            count = 3,
                            gap = 8.dp,
                            minVisibleItems = 2,
                            overflowRenderer = { hidden -> Text("+${hidden.size}") },
                        ) { index ->
                            Box(modifier = Modifier.width(40.dp)) {
                                Text("Item $index")
                            }
                        }
                    }
                }
            }
            onNodeWithText("Item 0").assertExists()
            onNodeWithText("Item 1").assertExists()
            onNodeWithText("Item 2").assertDoesNotExist()
            onNodeWithText("+1").assertExists()
        }
    }

    @Test
    fun maxRowsWrapsItemsBeforeCollapsing() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Box(modifier = Modifier.width(100.dp).size(100.dp, 200.dp)) {
                        OverflowList(
                            count = 5,
                            gap = 8.dp,
                            maxRows = 2,
                            overflowRenderer = { hidden -> Text("+${hidden.size}") },
                        ) { index ->
                            Box(modifier = Modifier.width(40.dp)) {
                                Text("Item $index")
                            }
                        }
                    }
                }
            }
            onNodeWithText("Item 0").assertExists()
            onNodeWithText("Item 1").assertExists()
            onNodeWithText("Item 2").assertExists()
            onNodeWithText("Item 3").assertDoesNotExist()
            onNodeWithText("Item 4").assertDoesNotExist()
            onNodeWithText("+2").assertExists()
        }
    }
}
