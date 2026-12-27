package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Astryx `statusVariant` geometry (astryx.css FieldStatus):
 * attached box = overlap 6 + padding 8 + line 20 + padding 8 = 42dp, tucked 6dp under the control;
 * detached box = 8 + 20 + 8 = 36dp, 4dp below; tooltip adds nothing below the control.
 */
@OptIn(ExperimentalTestApi::class)
class FieldStatusVariantTest {

    @Composable
    private fun field(status: FieldStatus?, variant: FieldStatusVariant) {
        C5Theme(colorScheme = lightColorScheme()) {
            Box(Modifier.size(width = 240.dp, height = 400.dp)) {
                TextInput(
                    label = "Email",
                    value = "bad@",
                    onValueChange = {},
                    isLabelHidden = true,
                    status = status,
                    statusVariant = variant,
                    modifier = Modifier.testTag("field"),
                )
            }
        }
    }

    @Test
    fun attachedBoxTucksSixDpUnderTheControl() = runComposeUiTest {
        setContent { field(FieldStatus("Email is not valid", FieldStatusType.Error), FieldStatusVariant.Attached) }
        val field = onNodeWithTag("field").getBoundsInRoot()
        val control = onNodeWithContentDescription("Email").getBoundsInRoot()
        val message = onNodeWithText("Email is not valid").getBoundsInRoot()
        assertEquals(32f, (control.bottom - control.top).value, 0.5f)
        // 32 + 42 - 6
        assertEquals(68f, (field.bottom - field.top).value, 0.5f)
        // The tinted box starts 6dp above the control's bottom edge (32 - 6) and is 42dp tall.
        assertEquals(26f, (message.top - field.top).value, 0.5f)
        assertEquals(42f, (message.bottom - message.top).value, 0.5f)
    }

    @Test
    fun detachedBoxSitsFourDpBelowTheControl() = runComposeUiTest {
        setContent { field(FieldStatus("Email is not valid", FieldStatusType.Error), FieldStatusVariant.Detached) }
        val field = onNodeWithTag("field").getBoundsInRoot()
        // 32 + 4 + 36
        assertEquals(72f, (field.bottom - field.top).value, 0.5f)
        onNodeWithText("Email is not valid").assertIsDisplayed()
    }

    @Test
    fun tooltipVariantShowsOnlyTheIcon() = runComposeUiTest {
        setContent { field(FieldStatus("Email is not valid", FieldStatusType.Error), FieldStatusVariant.Tooltip) }
        val field = onNodeWithTag("field").getBoundsInRoot()
        assertEquals(32f, (field.bottom - field.top).value, 0.5f)
        onNodeWithText("Email is not valid").assertDoesNotExist()
        onNodeWithContentDescription("Error: Email is not valid").assertIsDisplayed()
    }

    @Test
    fun tooltipVariantRevealsMessageOnClick() = runComposeUiTest {
        setContent { field(FieldStatus("Email is not valid", FieldStatusType.Error), FieldStatusVariant.Tooltip) }
        onNodeWithContentDescription("Error: Email is not valid").performClick()
        waitForIdle()
        onNodeWithText("Email is not valid").assertIsDisplayed()
    }

    @Test
    fun tokenizerShowsStatusIconAndMessage() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                Box(Modifier.size(width = 240.dp, height = 400.dp)) {
                    Tokenizer(
                        label = "Topics",
                        tokens = emptyList(),
                        onTokensChange = {},
                        isLabelHidden = true,
                        status = FieldStatus("Add a topic", FieldStatusType.Warning),
                        modifier = Modifier.testTag("tokenizer"),
                    )
                }
            }
        }
        onNodeWithContentDescription("Warning").assertIsDisplayed()
        onNodeWithText("Add a topic").assertIsDisplayed()
    }

    @Test
    fun selectorStatusUsesTooltipVariant() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                Box(Modifier.size(width = 240.dp, height = 400.dp)) {
                    Selector(
                        label = "Fruit",
                        options = listOf(SelectorOption("apple", "Apple")),
                        value = null,
                        onValueChange = {},
                        isLabelHidden = true,
                        status = FieldStatus("Pick one", FieldStatusType.Error),
                        statusVariant = FieldStatusVariant.Tooltip,
                    )
                }
            }
        }
        onNodeWithContentDescription("Error: Pick one").assertIsDisplayed()
        onNodeWithText("Pick one").assertDoesNotExist()
    }

    @Test
    fun blankMessageShowsBorderAndIconOnly() = runComposeUiTest {
        setContent { field(FieldStatus("", FieldStatusType.Warning), FieldStatusVariant.Attached) }
        val field = onNodeWithTag("field").getBoundsInRoot()
        assertEquals(32f, (field.bottom - field.top).value, 0.5f)
        onNodeWithContentDescription("Warning").assertIsDisplayed()
    }

    @Test
    fun statusBorderUsesBorderTokensAndWinsOverFocus() = runComposeUiTest {
        var colors: FieldColors? = null
        var scheme: ColorScheme? = null
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                colors = FieldDefaults.colors()
                scheme = C5Theme.colorScheme
            }
        }
        val c = colors!!
        val s = scheme!!
        assertEquals(s.borderError, c.controlBorderColor(true, FieldStatus("x", FieldStatusType.Error), focused = true))
        assertEquals(s.borderWarning, c.controlBorderColor(true, FieldStatus("x", FieldStatusType.Warning), focused = true))
        assertEquals(s.borderSuccess, c.controlBorderColor(true, FieldStatus("x", FieldStatusType.Success), focused = false))
        assertEquals(c.disabledBorderColor, c.controlBorderColor(false, FieldStatus("x", FieldStatusType.Error), focused = false))
        assertEquals(c.containerBorderColorFocused, c.controlBorderColor(true, null, focused = true))
        assertEquals(s.errorMuted, c.statusContainerColor(FieldStatusType.Error))
        assertEquals(s.onErrorMuted, c.statusContentColor(FieldStatusType.Error))
        assertEquals(s.iconError, c.statusIconColor(FieldStatusType.Error))
    }

    @Test
    fun textAreaAttachedKeepsRowsHeightAndAddsBox() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                Box(Modifier.size(width = 240.dp, height = 400.dp)) {
                    TextArea(
                        label = "Bio",
                        value = "",
                        onValueChange = {},
                        isLabelHidden = true,
                        status = FieldStatus("Too short", FieldStatusType.Warning),
                        modifier = Modifier.testTag("area"),
                    )
                }
            }
        }
        val area = onNodeWithTag("area").getBoundsInRoot()
        // 84 + 42 - 6
        assertEquals(120f, (area.bottom - area.top).value, 0.5f)
    }

    private fun DpRect.height(): Float = (bottom - top).value

    @Test
    fun fileInputDefaultsToDetachedAndAttachedTucksUnderDropzone() = runComposeUiTest {
        val status = mutableStateOf<FieldStatus?>(null)
        val variant = mutableStateOf(FieldStatusVariant.Detached)
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                FileInput(
                    label = "Files",
                    onBrowse = {},
                    isLabelHidden = true,
                    status = status.value,
                    statusVariant = variant.value,
                    modifier = Modifier.testTag("file"),
                )
            }
        }
        val baseHeight = onNodeWithTag("file").getBoundsInRoot().height()
        runOnIdle { status.value = FieldStatus("Upload failed", FieldStatusType.Error) }
        waitForIdle()
        val detachedHeight = onNodeWithTag("file").getBoundsInRoot().height()
        assertEquals(baseHeight + 40f, detachedHeight, 0.5f)
        onNodeWithText("Upload failed").assertIsDisplayed()
        onNodeWithContentDescription("Error").assertDoesNotExist()

        runOnIdle {
            variant.value = FieldStatusVariant.Attached
            status.value = FieldStatus("Upload failed", FieldStatusType.Error)
        }
        waitForIdle()
        val attachedHeight = onNodeWithTag("file").getBoundsInRoot().height()
        assertEquals(baseHeight + 36f, attachedHeight, 0.5f)
    }

    @Test
    fun fileInputTooltipShowsIconAndRevealsMessageOnClick() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                FileInput(
                    label = "Files",
                    onBrowse = {},
                    isLabelHidden = true,
                    status = FieldStatus("Upload failed", FieldStatusType.Error),
                    statusVariant = FieldStatusVariant.Tooltip,
                )
            }
        }
        onNodeWithText("Upload failed").assertDoesNotExist()
        onNodeWithContentDescription("Error: Upload failed").performClick()
        waitForIdle()
        onNodeWithText("Upload failed").assertIsDisplayed()
    }

    @Test
    fun fileInputStatusColorsUseFieldTokensForAllTypes() = runComposeUiTest {
        var colors: FileInputColors? = null
        var scheme: ColorScheme? = null
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                colors = FileInputDefaults.colors()
                scheme = C5Theme.colorScheme
            }
        }
        val c = colors!!
        val s = scheme!!
        assertEquals(s.borderError, c.errorBorderColor)
        assertEquals(s.borderWarning, c.warningBorderColor)
        assertEquals(s.borderSuccess, c.successBorderColor)
        assertEquals(s.iconError, c.errorIconColor)
        assertEquals(s.iconWarning, c.warningIconColor)
        assertEquals(s.iconSuccess, c.successIconColor)
        assertEquals(s.errorMuted, c.errorMutedColor)
        assertEquals(s.warningMuted, c.warningMutedColor)
        assertEquals(s.successMuted, c.successMutedColor)
        assertEquals(s.onErrorMuted, c.onErrorMutedColor)
        assertEquals(s.onWarningMuted, c.onWarningMutedColor)
        assertEquals(s.onSuccessMuted, c.onSuccessMutedColor)
    }

    @Test
    fun stepperStatusDefaultsDetachedAndTooltipShowsIcon() = runComposeUiTest {
        val status = mutableStateOf<FieldStatus?>(null)
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                Stepper(
                    label = "Quantity",
                    value = 1,
                    onValueChange = {},
                    status = status.value,
                    modifier = Modifier.testTag("stepper"),
                )
            }
        }
        val baseHeight = onNodeWithTag("stepper").getBoundsInRoot().height()
        runOnIdle { status.value = FieldStatus("Out of stock", FieldStatusType.Error) }
        waitForIdle()
        val detachedHeight = onNodeWithTag("stepper").getBoundsInRoot().height()
        assertEquals(baseHeight + 40f, detachedHeight, 0.5f)
        onNodeWithText("Out of stock").assertIsDisplayed()
    }

    @Test
    fun stepperTooltipVariantRevealsMessage() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                Stepper(
                    label = "Quantity",
                    value = 1,
                    onValueChange = {},
                    status = FieldStatus("Out of stock", FieldStatusType.Error),
                    statusVariant = FieldStatusVariant.Tooltip,
                )
            }
        }
        onNodeWithText("Out of stock").assertDoesNotExist()
        onNodeWithContentDescription("Error: Out of stock").performClick()
        waitForIdle()
        onNodeWithText("Out of stock").assertIsDisplayed()
    }

    @Test
    fun powerSearchForwardsTooltipVariant() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                PowerSearch(
                    label = "Search",
                    value = "",
                    onValueChange = {},
                    isLabelHidden = true,
                    status = FieldStatus("Bad query", FieldStatusType.Warning),
                    statusVariant = FieldStatusVariant.Tooltip,
                )
            }
        }
        onNodeWithText("Bad query").assertDoesNotExist()
        onNodeWithContentDescription("Warning: Bad query").assertIsDisplayed()
    }

    @Test
    fun listInputShowsDetachedStatusMessage() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                ListInput(
                    label = "Tags",
                    values = listOf("alpha"),
                    onValuesChange = {},
                    isLabelHidden = true,
                    status = FieldStatus("Duplicate tag", FieldStatusType.Error),
                )
            }
        }
        onNodeWithText("Duplicate tag").assertIsDisplayed()
    }
}
