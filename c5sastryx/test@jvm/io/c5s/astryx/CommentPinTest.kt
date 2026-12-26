package io.c5s.astryx

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class CommentPinTest {

    private fun users(count: Int): List<CommentUser> = kotlin.collections.List(count) { index ->
        CommentUser(id = "u$index", name = "User $index")
    }

    @Test
    fun rendersSingleParticipantPinAndInvokesClick() {
        var clicks = 0
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        CommentPin(
                            label = "Open comment from Ada",
                            participants = listOf(CommentUser(id = "ada", name = "Ada Lovelace")),
                            onClick = { clicks++ },
                        )
                    }
                }
                onNodeWithContentDescription("Open comment from Ada").assertExists().performClick()
                waitForIdle()
            }
        }
        assertEquals(2, clicks)
    }

    @Test
    fun groupedPinShowsThreadCountAndStaysClickable() {
        var clicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    CommentPin(
                        label = "Open 5 comments",
                        participants = users(5),
                        threadCount = 5,
                        unreadCount = 2,
                        size = CommentPinSize.Md,
                        onClick = { clicks++ },
                    )
                }
            }
            onNodeWithContentDescription("Open 5 comments").assertExists().performClick()
            waitForIdle()
        }
        assertEquals(1, clicks)
    }

    @Test
    fun groupedPinWithoutOverflowAndLargeSizeRenders() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Column {
                        CommentPin(
                            label = "Three threads",
                            participants = users(3),
                            threadCount = 3,
                            size = CommentPinSize.Lg,
                        )
                        CommentPin(
                            label = "Single thread",
                            participants = users(1),
                            size = CommentPinSize.Sm,
                        )
                    }
                }
            }
            onNodeWithContentDescription("Three threads").assertExists()
            onNodeWithContentDescription("Single thread").assertExists()
        }
    }

    @Test
    fun disabledPinIsAnnouncedDisabledAndBlocksActivation() {
        var clicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    CommentPin(
                        label = "Open comment",
                        participants = users(1),
                        isDisabled = true,
                        onClick = { clicks++ },
                    )
                }
            }
            onNodeWithContentDescription("Open comment").assertIsNotEnabled().performClick()
            waitForIdle()
        }
        assertEquals(0, clicks)
    }

    @Test
    fun enabledPinIsEnabled() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    CommentPin(
                        label = "Open comment",
                        participants = users(1),
                    )
                }
            }
            onNodeWithContentDescription("Open comment").assertIsEnabled()
        }
    }

    @Test
    fun highlightRingDoesNotShiftLayout() {
        var widthNormal = 0
        var widthHighlighted = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    CommentPin(
                        label = "Normal pin",
                        participants = users(1),
                    )
                }
            }
            widthNormal = onNodeWithContentDescription("Normal pin").fetchSemanticsNode().size.width
        }
        runComposeUiTest {
            setContent {
                C5Theme {
                    CommentPin(
                        label = "Highlighted pin",
                        participants = users(1),
                        isHighlighted = true,
                    )
                }
            }
            widthHighlighted = onNodeWithContentDescription("Highlighted pin").fetchSemanticsNode().size.width
        }
        assertEquals(widthNormal, widthHighlighted)
    }

    @Test
    fun invalidCountsFallBackSafely() {
        var clicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    CommentPin(
                        label = "Fallback pin",
                        participants = emptyList(),
                        threadCount = 0,
                        unreadCount = -3,
                        onClick = { clicks++ },
                    )
                }
            }
            onNodeWithContentDescription("Fallback pin").assertExists().performClick()
            waitForIdle()
        }
        assertEquals(1, clicks)
    }
}
