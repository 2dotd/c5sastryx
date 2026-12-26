package io.c5s.astryx

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SelectionTest {

    @Test
    fun checkboxInputRendersAndToggles() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var checked by remember { mutableStateOf(false) }
                CheckboxInput(
                    label = "Accept terms",
                    checked = checked,
                    onCheckedChange = { checked = it },
                )
            }
        }
        onNodeWithText("Accept terms").assertIsOff()
        onNodeWithText("Accept terms").performClick()
        onNodeWithText("Accept terms").assertIsOn()
        onNodeWithText("Accept terms").performClick()
        onNodeWithText("Accept terms").assertIsOff()
    }

    @Test
    fun checkboxInputIndeterminateState() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = darkColorScheme()) {
                CheckboxInput(label = "Select all", value = CheckboxValue.Indeterminate, onValueChange = {})
            }
        }
        onNodeWithText("Select all").assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.ToggleableState,
                ToggleableState.Indeterminate,
            ),
        )
    }

    @Test
    fun checkboxInputDisabledAndLoadingBlockToggle() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var disabledChecked by remember { mutableStateOf(false) }
                var loadingChecked by remember { mutableStateOf(false) }
                CheckboxInput(
                    label = "Disabled",
                    checked = disabledChecked,
                    onCheckedChange = { disabledChecked = it },
                    enabled = false,
                )
                CheckboxInput(
                    label = "Loading",
                    checked = loadingChecked,
                    onCheckedChange = { loadingChecked = it },
                    isLoading = true,
                )
            }
        }
        onNodeWithText("Disabled").assertIsNotEnabled()
        onNodeWithText("Disabled").performClick()
        onNodeWithText("Disabled").assertIsOff()
        onNodeWithText("Loading").performClick()
        onNodeWithText("Loading").assertIsOff()
    }

    @Test
    fun checkboxListTogglesMultipleValues() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var value by remember { mutableStateOf(setOf("a")) }
                CheckboxList(
                    label = "Notifications",
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.testTag("list"),
                ) {
                    item("a", "Email")
                    item("b", "SMS")
                    item("c", "Push", description = "Mobile only")
                }
            }
        }
        onNodeWithText("Email").assertIsOn()
        onNodeWithText("SMS").assertIsOff()
        onNodeWithText("SMS").performClick()
        onNodeWithText("SMS").assertIsOn()
        onNodeWithText("Email").performClick()
        onNodeWithText("Email").assertIsOff()
        onNodeWithText("Mobile only").assertExists()
    }

    @Test
    fun checkboxInputHiddenLabelExposesContentDescription() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var checked by remember { mutableStateOf(false) }
                CheckboxInput(
                    label = "Remember me",
                    checked = checked,
                    onCheckedChange = { checked = it },
                    isLabelHidden = true,
                )
            }
        }
        onNodeWithContentDescription("Remember me").assertIsOff()
        onNodeWithContentDescription("Remember me").performClick()
        onNodeWithContentDescription("Remember me").assertIsOn()
    }

    @Test
    fun radioListSelectsOneValue() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var value by remember { mutableStateOf<String?>("a") }
                RadioList(
                    label = "Plan",
                    value = value,
                    onValueChange = { value = it },
                ) {
                    item("a", "Free")
                    item("b", "Pro")
                    item("c", "Team")
                }
            }
        }
        onNodeWithText("Free").assertIsSelected()
        onNodeWithText("Pro").performClick()
        onNodeWithText("Pro").assertIsSelected()
        onNodeWithText("Free").performClick()
        onNodeWithText("Free").assertIsSelected()
    }

    @Test
    fun radioListClearableClearsSelection() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var value by remember { mutableStateOf<String?>("a") }
                RadioList(
                    label = "Plan",
                    value = value,
                    onValueChange = { value = it },
                    isClearable = true,
                ) {
                    item("a", "Free")
                    item("b", "Pro")
                }
            }
        }
        onNodeWithText("Free").performClick()
        onNodeWithText("Free").assertIsNotSelected()
        onNodeWithText("Pro").performClick()
        onNodeWithText("Pro").assertIsSelected()
    }

    @Test
    fun radioListDisabledBlocksSelection() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var value by remember { mutableStateOf<String?>("a") }
                RadioList(
                    label = "Plan",
                    value = value,
                    onValueChange = { value = it },
                    enabled = false,
                ) {
                    item("a", "Free")
                    item("b", "Pro")
                }
            }
        }
        onNodeWithText("Pro").assertIsNotEnabled()
        onNodeWithText("Pro").performClick()
        onNodeWithText("Free").assertIsSelected()
        onNodeWithText("Pro").assertIsNotSelected()
    }

    @Test
    fun radioListItemStandalone() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = darkColorScheme()) {
                RadioListItem(
                    label = "Starter",
                    selected = true,
                    onClick = {},
                    description = "For individuals",
                    modifier = Modifier.testTag("radio"),
                )
            }
        }
        onNodeWithText("Starter").assertIsSelected()
        onNodeWithText("For individuals").assertExists()
        onNodeWithText("Starter").assert(
            SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton),
        )
    }

    @Test
    fun switchTogglesAndExposesRole() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var checked by remember { mutableStateOf(false) }
                Switch(
                    label = "Notifications",
                    checked = checked,
                    onCheckedChange = { checked = it },
                    description = "Get push alerts",
                )
            }
        }
        onNodeWithText("Notifications").assert(
            SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch),
        )
        onNodeWithText("Notifications").assertIsOff()
        onNodeWithText("Notifications").performClick()
        onNodeWithText("Notifications").assertIsOn()
        // Toggling off goes through the track.
        onNodeWithText("Get push alerts").performClick()
        onNodeWithText("Notifications").assertIsOff()
    }

    @Test
    fun switchSizesMatchTrackDimensions() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                Switch(
                    label = "Small",
                    checked = false,
                    onCheckedChange = {},
                    size = ChoiceSize.Sm,
                    isLabelHidden = true,
                )
                Switch(
                    label = "Medium",
                    checked = true,
                    onCheckedChange = {},
                    size = ChoiceSize.Md,
                    isLabelHidden = true,
                )
            }
        }
        onNodeWithContentDescription("Small").assertWidthIsEqualTo(32.dp).assertHeightIsEqualTo(20.dp)
        onNodeWithContentDescription("Medium").assertWidthIsEqualTo(40.dp).assertHeightIsEqualTo(24.dp)
    }

    @Test
    fun switchDisabledAndLoadingBlockToggle() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var a by remember { mutableStateOf(false) }
                var b by remember { mutableStateOf(false) }
                Switch(label = "Disabled", checked = a, onCheckedChange = { a = it }, enabled = false)
                Switch(label = "Loading", checked = b, onCheckedChange = { b = it }, isLoading = true)
            }
        }
        onNodeWithText("Disabled").assertIsNotEnabled()
        onNodeWithText("Disabled").performClick()
        onNodeWithText("Disabled").assertIsOff()
        onNodeWithText("Loading").performClick()
        onNodeWithText("Loading").assertIsOff()
    }

    @Test
    fun sliderReportsProgressAndAcceptsSetProgress() = runComposeUiTest {
        var captured = 0f
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                var value by remember { mutableStateOf(40f) }
                Slider(
                    label = "Volume",
                    value = value,
                    onValueChange = {
                        value = it
                        captured = it
                    },
                    step = 5f,
                )
            }
        }
        val expectedSteps = ((100f - 0f) / 5f).toInt() - 1
        onNodeWithContentDescription("Volume").assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.ProgressBarRangeInfo,
                ProgressBarRangeInfo(40f, 0f..100f, expectedSteps),
            ),
        )
        onNodeWithContentDescription("Volume").performSemanticsAction(SemanticsActions.SetProgress) {
            it(63f)
        }
        assertEquals(65f, captured)
    }

    @Test
    fun sliderDisabledDisablesProgressAction() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = darkColorScheme()) {
                Slider(
                    label = "Volume",
                    value = 50f,
                    onValueChange = {},
                    enabled = false,
                )
            }
        }
        onNodeWithContentDescription("Volume").assertIsNotEnabled()
    }

    @Test
    fun sliderLabelHiddenStillExposesName() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                Slider(
                    label = "Opacity",
                    value = 25f,
                    onValueChange = {},
                    isLabelHidden = true,
                    description = "Adjusts overlay opacity",
                )
            }
        }
        onNodeWithContentDescription("Opacity").assertExists()
        onNodeWithText("Opacity").assertDoesNotExist()
        onNodeWithText("Adjusts overlay opacity").assertExists()
    }
}
