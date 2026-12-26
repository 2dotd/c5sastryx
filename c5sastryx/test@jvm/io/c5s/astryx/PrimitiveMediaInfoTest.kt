package io.c5s.astryx

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class PrimitiveMediaInfoTest {

    @Test
    fun thumbnailPlaceholderLoadingAndActions() {
        var clicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    Row {
                        Thumbnail(label = "Photo")
                        Thumbnail(label = "Loading", isLoading = true)
                        Thumbnail(label = "Clickable", onClick = { clicks++ })
                        Thumbnail(label = "Removable", onRemove = {})
                        Thumbnail(label = "Disabled", enabled = false, onClick = {})
                    }
                }
            }
            onNodeWithContentDescription("Photo").assertExists()
            onNodeWithContentDescription("Loading").assertExists()
            onNodeWithContentDescription("Clickable").performClick()
            onNodeWithContentDescription("Remove Removable").assertExists()
        }
        kotlin.test.assertEquals(1, clicks)
    }

    @Test
    fun timestampFormatsRender() {
        val instant = 1_740_000_000_000L
        runComposeUiTest {
            setContent {
                C5Theme {
                    Column {
                        Timestamp(value = instant, format = TimestampFormat.Date)
                        Timestamp(value = instant, format = TimestampFormat.DateLong)
                        Timestamp(value = instant, format = TimestampFormat.DateWeekday)
                        Timestamp(value = instant, format = TimestampFormat.DateTime)
                        Timestamp(value = instant, format = TimestampFormat.Time)
                        Timestamp(value = instant, format = TimestampFormat.Date, type = TextType.Code)
                        Timestamp(value = instant, format = TimestampFormat.UnixSeconds)
                    }
                }
            }
            onNodeWithText("1740000000").assertExists()
            onAllNodesWithText("2025", substring = true).assertCountEquals(5)
            onNodeWithText("February 19, 2025, 9:20 PM").assertExists()
            onNodeWithText("Wednesday, February 19, 2025").assertExists()
        }
    }

    @Test
    fun timestampRelativeAndAutoRender() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Column {
                        Timestamp(value = 0L, format = TimestampFormat.Relative)
                        Timestamp(value = 0L, format = TimestampFormat.RelativeShort)
                        Timestamp(value = 0L, format = TimestampFormat.Auto, autoThresholdSeconds = 0)
                    }
                }
            }
            waitForIdle()
        }
    }

    @Test
    fun infoTipOpensBubbleOnClick() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    InfoTip(content = "Helpful detail", label = "About this field")
                }
            }
            onNodeWithContentDescription("About this field").performClick()
            onNodeWithText("Helpful detail").assertExists()
        }
    }
}
