package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class CarouselTest {

    @Test
    fun rendersLabelAndSlideGroupsWithoutOverflow() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Carousel(
                            itemCount = 3,
                            modifier = Modifier.width(800.dp),
                            label = "Featured",
                        ) { index ->
                            Box(Modifier.size(100.dp, 60.dp)) {
                                Text("Item ${index + 1}")
                            }
                        }
                    }
                }
                onNodeWithContentDescription("Featured").assertExists()
                onNodeWithContentDescription("Slide 1 of 3").assertExists()
                onNodeWithContentDescription("Slide 2 of 3").assertExists()
                onNodeWithContentDescription("Slide 3 of 3").assertExists()
                onNodeWithContentDescription("Scroll right").assertDoesNotExist()
                onNodeWithContentDescription("Scroll left").assertDoesNotExist()
            }
        }
    }

    @Test
    fun overflowShowsNextButtonAndHidesPrevUntilScrolled() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Carousel(
                        itemCount = 4,
                        modifier = Modifier.width(240.dp),
                    ) { index ->
                        Box(Modifier.size(120.dp, 60.dp)) {
                            Text("Item ${index + 1}")
                        }
                    }
                }
            }
            waitForIdle()
            onNodeWithContentDescription("Scroll left").assertDoesNotExist()
            onNodeWithContentDescription("Scroll right").assertExists().performClick()
            waitForIdle()
            onNodeWithContentDescription("Scroll left").assertExists()
        }
    }

    @Test
    fun hasButtonsFalseHidesOverlayButtons() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Carousel(
                        itemCount = 4,
                        modifier = Modifier.width(240.dp),
                        hasButtons = false,
                    ) { index ->
                        Box(Modifier.size(120.dp, 60.dp)) {
                            Text("Item ${index + 1}")
                        }
                    }
                }
            }
            waitForIdle()
            onNodeWithContentDescription("Scroll right").assertDoesNotExist()
            onNodeWithContentDescription("Scroll left").assertDoesNotExist()
        }
    }

    @Test
    fun loopShowsBothButtonsAtStartAndWrapsToEnd() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Carousel(
                        itemCount = 4,
                        modifier = Modifier.width(240.dp),
                        hasLoop = true,
                    ) { index ->
                        Box(Modifier.size(120.dp, 60.dp)) {
                            Text("Item ${index + 1}")
                        }
                    }
                }
            }
            waitForIdle()
            onNodeWithContentDescription("Scroll left").assertExists()
            onNodeWithContentDescription("Scroll right").assertExists()
            onNodeWithContentDescription("Scroll left").performClick()
            waitForIdle()
            onNodeWithContentDescription("Scroll left").assertExists()
            onNodeWithContentDescription("Scroll right").assertExists()
        }
    }

    @Test
    fun stateHandleExposesScrollToAndCanScrollQueries() {
        lateinit var state: CarouselState
        runComposeUiTest {
            setContent {
                C5Theme {
                    val remembered = rememberCarouselState()
                    state = remembered
                    Carousel(
                        itemCount = 4,
                        state = remembered,
                        modifier = Modifier.width(240.dp),
                    ) { index ->
                        Box(Modifier.size(120.dp, 60.dp)) {
                            Text("Item ${index + 1}")
                        }
                    }
                }
            }
            waitForIdle()
            assertTrue(state.canScrollNext)
            assertFalse(state.canScrollPrev)
            assertTrue(state.canScrollNext)
            state.scrollTo(3)
            waitForIdle()
            assertTrue(state.canScrollPrev)
        }
    }

    @Test
    fun hasSnapRendersWithSnapFlingBehavior() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Carousel(
                        itemCount = 3,
                        modifier = Modifier.width(240.dp),
                        hasSnap = true,
                        hasEdgeFade = true,
                    ) { index ->
                        Box(Modifier.size(120.dp, 60.dp)) {
                            Text("Item ${index + 1}")
                        }
                    }
                }
            }
            waitForIdle()
            onNodeWithContentDescription("Slide 1 of 3").assertExists()
            onNodeWithContentDescription("Scroll right").assertExists()
        }
    }

    @Test
    fun zeroItemsRendersEmptyWithoutButtons() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Carousel(
                        itemCount = 0,
                        modifier = Modifier.width(240.dp),
                    ) { }
                }
            }
            waitForIdle()
            onNodeWithContentDescription("Carousel").assertExists()
            onNodeWithContentDescription("Scroll right").assertDoesNotExist()
            onNodeWithContentDescription("Scroll left").assertDoesNotExist()
        }
    }
}
