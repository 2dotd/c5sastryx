package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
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
}
