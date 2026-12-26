package io.c5s.astryx

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class PaginationTest {

    @Test
    fun paginationDefaultsUseAstryxTokens() {
        assertEquals(16.dp, PaginationDefaults.rootGap)
        assertEquals(4.dp, PaginationDefaults.controlsGap)
        assertEquals(32.dp, PaginationDefaults.itemSizeMd)
        assertEquals(28.dp, PaginationDefaults.itemSizeSm)
        assertEquals(8.dp, PaginationDefaults.dotSize)
        assertEquals(6.dp, PaginationDefaults.dotSizeSm)
        assertEquals("Pagination", PaginationDefaults.label)
    }

    @Test
    fun paginationDefaultColorsComeFromPaginationTokens() {
        val scheme = lightColorScheme()
        var colors: PaginationColors? = null
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    colors = PaginationDefaults.colors()
                    Text("pagination-colors")
                }
            }
            waitForIdle()
            onNodeWithText("pagination-colors").assertExists()
        }
        assertEquals(scheme.textPrimary, colors?.textColor)
        assertEquals(scheme.textSecondary, colors?.mutedColor)
        assertEquals(scheme.neutral, colors?.activeBackgroundColor)
        assertEquals(scheme.textPrimary, colors?.activeContentColor)
        assertEquals(scheme.neutral, colors?.dotColor)
        assertEquals(scheme.accent, colors?.dotActiveColor)
        assertEquals(scheme.backgroundSurface, colors?.inputBackgroundColor)
        assertEquals(scheme.borderControl, colors?.inputBorderColor)
        assertEquals(scheme.accent, colors?.inputFocusBorderColor)
        assertEquals(scheme.textPrimary, colors?.inputTextColor)
    }

    @Test
    fun pagesVariantNavigatesAndShowsEllipses() = runComposeUiTest {
        var current by mutableStateOf(5)
        setContent {
            C5Theme {
                Pagination(page = current, onChange = { current = it }, totalPages = 10)
            }
        }
        waitForIdle()
        onNodeWithContentDescription("Go to page 4").assertExists()
        onNodeWithContentDescription("Go to page 5").assertExists()
        onNodeWithContentDescription("Go to page 6").performClick()
        waitForIdle()
        assertEquals(6, current)
        onNodeWithContentDescription("Go to page 6").performClick()
        waitForIdle()
        assertEquals(6, current)
        onNodeWithContentDescription("Next page").performClick()
        waitForIdle()
        assertEquals(7, current)
        onNodeWithContentDescription("Previous page").performClick()
        waitForIdle()
        assertEquals(6, current)
    }

    @Test
    fun pagesVariantRangeAtStartMiddleAndEnd() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Pagination(page = 1, onChange = {}, totalPages = 10)
                }
            }
            waitForIdle()
            onNodeWithContentDescription("Go to page 1").assertExists()
            onNodeWithContentDescription("Go to page 2").assertExists()
            onNodeWithContentDescription("Go to page 3").assertExists()
            onNodeWithContentDescription("Go to page 4").assertExists()
            onNodeWithContentDescription("Go to page 10").assertExists()
            onNodeWithContentDescription("Go to page 6").assertDoesNotExist()
        }
        runComposeUiTest {
            setContent {
                C5Theme {
                    Pagination(page = 10, onChange = {}, totalPages = 10)
                }
            }
            waitForIdle()
            onNodeWithContentDescription("Go to page 1").assertExists()
            onNodeWithContentDescription("Go to page 8").assertExists()
            onNodeWithContentDescription("Go to page 9").assertExists()
            onNodeWithContentDescription("Go to page 10").assertExists()
            onNodeWithContentDescription("Go to page 5").assertDoesNotExist()
        }
        runComposeUiTest {
            setContent {
                C5Theme {
                    Pagination(page = 1, onChange = {}, totalPages = 5)
                }
            }
            waitForIdle()
            onNodeWithContentDescription("Go to page 5").assertExists()
            onAllNodesWithContentDescription("Go to page").assertCountEquals(0)
        }
    }

    @Test
    fun countVariantShowsItemRange() = runComposeUiTest {
        setContent {
            C5Theme {
                Pagination(
                    page = 3,
                    onChange = {},
                    totalItems = 100,
                    pageSize = 10,
                    variant = PaginationVariant.Count,
                )
            }
        }
        waitForIdle()
        onNodeWithText("21–30 of 100").assertExists()
    }

    @Test
    fun compactVariantShowsPageOfTotalAndOptionalFirstLast() = runComposeUiTest {
        var showFirstLast by mutableStateOf(false)
        setContent {
            C5Theme {
                Pagination(
                    page = 2,
                    onChange = {},
                    totalPages = 8,
                    variant = PaginationVariant.Compact,
                    hasFirstLast = showFirstLast,
                )
            }
        }
        waitForIdle()
        onNodeWithText("Page 2 of 8").assertExists()
        onNodeWithContentDescription("First page").assertDoesNotExist()
        showFirstLast = true
        waitForIdle()
        onNodeWithContentDescription("First page").assertExists()
        onNodeWithContentDescription("Last page").assertExists()
    }

    @Test
    fun dotsVariantSelectsPages() = runComposeUiTest {
        var current by mutableStateOf(1)
        setContent {
            C5Theme {
                Pagination(
                    page = current,
                    onChange = { current = it },
                    totalPages = 4,
                    variant = PaginationVariant.Dots,
                )
            }
        }
        waitForIdle()
        onNodeWithContentDescription("Page 3").performClick()
        waitForIdle()
        assertEquals(3, current)
        onNodeWithContentDescription("Page 3").assertExists()
    }

    @Test
    fun inputVariantShowsLabelTotalAndCommitsTypedPage() = runComposeUiTest {
        var current by mutableStateOf(3)
        setContent {
            C5Theme {
                Pagination(
                    page = current,
                    onChange = { current = it },
                    totalPages = 10,
                    variant = PaginationVariant.Input,
                )
            }
        }
        waitForIdle()
        onNodeWithText("Page").assertExists()
        onNodeWithText("/ 10").assertExists()
        onNodeWithContentDescription("First page").assertExists()
        onNodeWithContentDescription("Last page").assertExists()
        onNode(hasSetTextAction()).performTextReplacement("7")
        onNode(hasSetTextAction()).performImeAction()
        waitForIdle()
        assertEquals(7, current)
    }

    @Test
    fun stepClampsToPageBoundsAndDisabledIgnoresClicks() = runComposeUiTest {
        var current by mutableStateOf(9)
        var enabled by mutableStateOf(true)
        setContent {
            C5Theme {
                Pagination(
                    page = current,
                    onChange = { current = it },
                    totalPages = 10,
                    step = 3,
                    enabled = enabled,
                )
            }
        }
        waitForIdle()
        onNodeWithContentDescription("Next page").performClick()
        waitForIdle()
        assertEquals(10, current)
        enabled = false
        waitForIdle()
        onNodeWithContentDescription("Previous page").performClick()
        waitForIdle()
        assertEquals(10, current)
    }

    @Test
    fun paginationRendersPageSizeSlotAndLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Pagination(
                            page = 1,
                            onChange = {},
                            totalItems = 40,
                            variant = PaginationVariant.None,
                            pageSizeContent = { Text("10 / page") },
                        )
                    }
                }
                waitForIdle()
                onNodeWithText("10 / page").assertExists()
                onNodeWithContentDescription("Next page").assertExists()
            }
        }
    }
}
