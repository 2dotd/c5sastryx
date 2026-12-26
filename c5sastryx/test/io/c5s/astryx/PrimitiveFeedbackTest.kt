package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class PrimitiveFeedbackTest {

    @Test
    fun spinnerSizesShadesAndLabelRender() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Column {
                        Spinner(contentDescription = "Loading sm", size = SpinnerSize.Sm)
                        Spinner(size = SpinnerSize.Lg, shade = SpinnerShade.Subtle, label = "Fetching")
                        Spinner(size = SpinnerSize.Xl, shade = SpinnerShade.OnMedia)
                        Spinner(size = SpinnerSize.Md, shade = SpinnerShade.Inherit)
                    }
                }
            }
            onNodeWithContentDescription("Loading sm").assertExists()
            onNodeWithText("Fetching").assertExists()
        }
    }

    @Test
    fun skeletonRendersFixedAndFillSizes() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Column {
                        Skeleton(width = 240.dp, height = 12.dp, radius = SkeletonRadius.Inner)
                        Skeleton(height = 12.dp, radius = SkeletonRadius.Full)
                        Skeleton(
                            width = 40.dp,
                            height = 40.dp,
                            radius = SkeletonRadius.Full,
                            isAnimated = true,
                            index = 1,
                        )
                    }
                }
            }
            waitForIdle()
        }
    }

    @Test
    fun progressBarExposesRangeAndVariants() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Column {
                        ProgressBar(label = "Upload", value = 60f, hasValueLabel = true)
                        ProgressBar(label = "Sync", value = 25f, variant = ProgressBarVariant.Success)
                        ProgressBar(label = "Retry", value = 50f, variant = ProgressBarVariant.Error, isDisabled = true)
                        ProgressBar(label = "Busy", value = 0f, isIndeterminate = true)
                    }
                }
            }
            onNodeWithText("Upload").assertExists()
            onNodeWithText("60%").assertExists()
            onNodeWithContentDescription("Upload")
                .assertRangeInfoEquals(ProgressBarRangeInfo(60f, 0f..100f))
            onNodeWithContentDescription("Busy").assertExists()
        }
    }

    @Test
    fun aspectRatioEllipseAndCenterFitRender() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Column {
                        AspectRatio(ratio = 16f / 9f) {
                            Box(Modifier.size(32.dp))
                        }
                        AspectRatio(ratio = 1f, shape = AspectRatioShape.Ellipse, fit = AspectRatioFit.Center) {
                            Text("child")
                        }
                    }
                }
            }
            onNodeWithText("child").assertExists()
        }
    }

    @Test
    fun visuallyHiddenKeepsContentInSemantics() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    VisuallyHidden {
                        Text("Screen reader text")
                    }
                }
            }
            onNodeWithText("Screen reader text").assertExists()
        }
    }

    @Test
    fun scrollableAreaScrollsOnAllAxes() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    ScrollableArea(
                        modifier = Modifier.size(120.dp),
                        label = "List viewport",
                        axis = ScrollableAxis.Both,
                    ) {
                        Text("scrolling content")
                    }
                }
            }
            onNodeWithContentDescription("List viewport").assertExists()
            onNodeWithText("scrolling content").assertExists()
        }
    }
}
