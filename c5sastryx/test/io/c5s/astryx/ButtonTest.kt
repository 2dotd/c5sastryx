package io.c5s.astryx

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.ButtonTokens
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ButtonTest {

    private fun ComposeUiTest.setButtonContent(content: @androidx.compose.runtime.Composable () -> Unit) {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) { content() }
        }
    }

    @Test
    fun buttonRendersInLightAndDarkThemes() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Button(label = "Save", onClick = {})
                    }
                }
                onNodeWithText("Save").assertExists()
            }
        }
    }

    @Test
    fun buttonSizesUseElementHeights() = runComposeUiTest {
        setButtonContent {
            Button("Sm", {}, Modifier.testTag("sm"), size = ButtonSize.Sm)
            Button("Md", {}, Modifier.testTag("md"), size = ButtonSize.Md)
            Button("Lg", {}, Modifier.testTag("lg"), size = ButtonSize.Lg)
        }
        onNodeWithTag("sm").assertHeightIsEqualTo(28.dp)
        onNodeWithTag("md").assertHeightIsEqualTo(32.dp)
        onNodeWithTag("lg").assertHeightIsEqualTo(36.dp)
    }

    @Test
    fun buttonHasButtonRoleAndInvokesOnClick() = runComposeUiTest {
        var clicks = 0
        setButtonContent {
            Button("Click me", { clicks++ }, Modifier.testTag("button"))
        }
        onNodeWithTag("button")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun disabledButtonIsNotClickable() = runComposeUiTest {
        var clicks = 0
        setButtonContent {
            Button("Disabled", { clicks++ }, Modifier.testTag("button"), enabled = false)
        }
        onNodeWithTag("button").assertIsNotEnabled().performClick()
        assertEquals(0, clicks)
    }

    @Test
    fun loadingButtonShowsSpinnerAndBlocksClicks() = runComposeUiTest {
        var clicks = 0
        setButtonContent {
            Button("Save", { clicks++ }, Modifier.testTag("button"), isLoading = true)
        }
        onNodeWithTag("button")
            .assertIsNotEnabled()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, ButtonTokens.LoadingStateDescription))
            .performClick()
        assertEquals(0, clicks)
        onNodeWithText("Save").assertExists()
    }

    @Test
    fun iconOnlyButtonIsSquareWithAccessibleLabel() = runComposeUiTest {
        setButtonContent {
            Button(
                label = "Add item",
                onClick = {},
                modifier = Modifier.testTag("icon-only"),
                icon = C5Icons.Plus,
                isIconOnly = true,
                size = ButtonSize.Md,
            )
        }
        onNodeWithTag("icon-only")
            .assertHeightIsEqualTo(32.dp)
            .assertWidthIsEqualTo(32.dp)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Add item")))
    }

    @Test
    fun buttonEndContentRendersAfterLabel() = runComposeUiTest {
        setButtonContent {
            Button(
                label = "Inbox",
                onClick = {},
                endContent = { Text("3") },
            )
        }
        onNodeWithText("Inbox").assertExists()
        onNodeWithText("3").assertExists()
    }

    @Test
    fun iconButtonIsSquareAndInvokesOnClick() = runComposeUiTest {
        var clicks = 0
        setButtonContent {
            IconButton(
                label = "Close dialog",
                icon = C5Icons.Close,
                onClick = { clicks++ },
                modifier = Modifier.testTag("icon-button"),
            )
        }
        onNodeWithTag("icon-button")
            .assertHeightIsEqualTo(32.dp)
            .assertWidthIsEqualTo(32.dp)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Close dialog")))
            .performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun iconButtonDisabledAndLoading() = runComposeUiTest {
        setButtonContent {
            Column {
                IconButton("Disabled", C5Icons.Close, {}, Modifier.testTag("disabled"), enabled = false)
                IconButton("Loading", C5Icons.Close, {}, Modifier.testTag("loading"), isLoading = true)
            }
        }
        onNodeWithTag("disabled").assertIsNotEnabled().assertWidthIsEqualTo(32.dp)
        onNodeWithTag("loading").assertIsNotEnabled()
    }

    @Test
    fun buttonGroupNamesGroupAndFiresEachItem() = runComposeUiTest {
        var last = ""
        setButtonContent {
            ButtonGroup(
                label = "History",
                modifier = Modifier.testTag("group"),
            ) {
                button("Undo", { last = "undo" })
                button("Redo", { last = "redo" })
                iconButton("Copy", C5Icons.Check, { last = "copy" })
            }
        }
        onNodeWithContentDescription("History").assertExists()
        onNodeWithText("Undo").performClick()
        assertEquals("undo", last)
        onNodeWithText("Redo").performClick()
        assertEquals("redo", last)
    }

    @Test
    fun buttonGroupDisabledDisablesItems() = runComposeUiTest {
        var clicks = 0
        setButtonContent {
            ButtonGroup(label = "History", enabled = false) {
                button("Undo", { clicks++ })
            }
        }
        onNodeWithText("Undo").assertIsNotEnabled().performClick()
        assertEquals(0, clicks)
    }

    @Test
    fun toggleButtonTogglesPressedState() = runComposeUiTest {
        setButtonContent {
            var pressed by remember { mutableStateOf(false) }
            Column {
                ToggleButton(
                    label = "Bold",
                    isPressed = pressed,
                    onPressedChange = { pressed = it },
                    modifier = Modifier.testTag("toggle"),
                )
                Text(if (pressed) "on" else "off")
            }
        }
        onNodeWithTag("toggle").assertIsOff().performClick()
        onNodeWithTag("toggle").assertIsOn()
        onNodeWithText("on").assertExists()
        onNodeWithTag("toggle").performClick()
        onNodeWithTag("toggle").assertIsOff()
    }

    @Test
    fun toggleButtonDisabledDoesNotToggle() = runComposeUiTest {
        var changed = 0
        setButtonContent {
            ToggleButton(
                label = "Bold",
                isPressed = false,
                onPressedChange = { changed++ },
                modifier = Modifier.testTag("toggle"),
                enabled = false,
            )
        }
        onNodeWithTag("toggle").assertIsNotEnabled().performClick()
        assertEquals(0, changed)
    }

    @Test
    fun iconOnlyToggleButtonUsesLabelAsDescription() = runComposeUiTest {
        setButtonContent {
            ToggleButton(
                label = "Favorite",
                isPressed = true,
                onPressedChange = {},
                modifier = Modifier.testTag("toggle"),
                icon = C5Icons.Check,
                isIconOnly = true,
                size = ButtonSize.Lg,
            )
        }
        onNodeWithTag("toggle")
            .assertHeightIsEqualTo(36.dp)
            .assertWidthIsEqualTo(36.dp)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Favorite")))
            .assertIsOn()
    }

    @Test
    fun singleToggleButtonGroupMovesAndClearsSelection() = runComposeUiTest {
        setButtonContent {
            var value by remember { mutableStateOf<String?>("bold") }
            ToggleButtonGroup(
                label = "Formatting",
                value = value,
                onValueChange = { value = it },
            ) {
                toggle("bold", "Bold")
                toggle("italic", "Italic")
            }
            Text(value ?: "none")
        }
        onNodeWithText("Bold").assertIsOn()
        onNodeWithText("Italic").assertIsOff().performClick()
        onNodeWithText("Italic").assertIsOn()
        onNodeWithText("Bold").assertIsOff()
        onNodeWithText("Italic").performClick()
        onNodeWithText("Italic").assertIsOff()
        onNodeWithText("none").assertExists()
    }

    @Test
    fun multiToggleButtonGroupAddsAndRemovesValues() = runComposeUiTest {
        setButtonContent {
            var value by remember { mutableStateOf(setOf("b")) }
            ToggleButtonGroup(
                label = "Formatting",
                value = value,
                onValueChange = { value = it },
            ) {
                toggle("b", "B")
                toggle("i", "I")
            }
            Text(value.sorted().joinToString(","))
        }
        onNodeWithText("B").assertIsOn()
        onNodeWithText("I").assertIsOff().performClick()
        onNodeWithText("b,i").assertExists()
        onNodeWithText("B").performClick()
        onNodeWithText("i").assertExists()
        onNodeWithText("B").assertIsOff()
    }

    @Test
    fun toggleButtonGroupDisabledDisablesAllToggles() = runComposeUiTest {
        setButtonContent {
            ToggleButtonGroup(
                label = "Formatting",
                value = null,
                onValueChange = {},
                enabled = false,
            ) {
                toggle("bold", "Bold")
            }
        }
        onNodeWithContentDescription("Formatting").assertExists()
        onNodeWithText("Bold").assertIsNotEnabled()
    }
}
