package io.c5s.astryx

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import io.c5s.astryx.icons.C5Icons
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class SegmentedControlTest {

    @Test
    fun segmentedControlRendersInLightAndDarkThemes() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        SegmentedControl(
                            value = "day",
                            onValueChange = {},
                            label = "Range",
                        ) {
                            item("day", "Day")
                            item("week", "Week")
                        }
                    }
                }
                onNodeWithText("Day").assertIsSelected()
                onNodeWithText("Week").assertExists()
            }
        }
    }

    @Test
    fun segmentedControlSelectsValueOnClick() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var value by remember { mutableStateOf("day") }
                SegmentedControl(
                    value = value,
                    onValueChange = { value = it },
                    label = "Range",
                    modifier = Modifier.testTag("segmented"),
                ) {
                    item("day", "Day")
                    item("week", "Week")
                    item("month", "Month")
                }
            }
        }
        onNodeWithContentDescription("Range").assertExists()
        onNodeWithText("Day").assertIsSelected()
        onNodeWithText("Week").performClick()
        onNodeWithText("Week").assertIsSelected()
        onNodeWithText("Day").assertExists()
    }

    @Test
    fun segmentedControlSizesUseElementHeights() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                SegmentedControl("a", {}, "Small", Modifier.testTag("sm"), size = ButtonSize.Sm) {
                    item("a", "A")
                }
                SegmentedControl("a", {}, "Medium", Modifier.testTag("md"), size = ButtonSize.Md) {
                    item("a", "A")
                }
                SegmentedControl("a", {}, "Large", Modifier.testTag("lg"), size = ButtonSize.Lg) {
                    item("a", "A")
                }
            }
        }
        onNodeWithTag("sm").assertHeightIsEqualTo(28.dp)
        onNodeWithTag("md").assertHeightIsEqualTo(32.dp)
        onNodeWithTag("lg").assertHeightIsEqualTo(36.dp)
    }

    @Test
    fun segmentedControlDisabledBlocksSelection() = runComposeUiTest {
        var calls = 0
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                SegmentedControl(
                    value = "day",
                    onValueChange = { calls++ },
                    label = "Range",
                    enabled = false,
                ) {
                    item("day", "Day")
                    item("week", "Week")
                }
            }
        }
        onNodeWithText("Week").assertIsNotEnabled().performClick()
        kotlin.test.assertEquals(0, calls)
    }

    @Test
    fun segmentedControlItemCanBeIndividuallyDisabled() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                SegmentedControl("day", {}, "Range") {
                    item("day", "Day")
                    item("week", "Week", enabled = false)
                }
            }
        }
        onNodeWithText("Week").assertIsNotEnabled()
        onNodeWithText("Day").assertIsSelected()
    }

    @Test
    fun segmentedControlSupportsIconAndHiddenLabel() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                SegmentedControl("grid", {}, "View") {
                    item("grid", "Grid", icon = C5Icons.Menu)
                    item("search", "Search", icon = C5Icons.Search, isLabelHidden = true)
                }
            }
        }
        onNodeWithText("Grid").assertIsSelected()
        onNodeWithContentDescription("Search").assertExists()
        onNodeWithText("Search").assertDoesNotExist()
    }
}
