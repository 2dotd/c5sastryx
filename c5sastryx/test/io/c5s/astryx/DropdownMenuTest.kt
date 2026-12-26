package io.c5s.astryx

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import io.c5s.astryx.icons.C5Icons
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DropdownMenuTest {

    @Test
    fun menuDefaultsUseAstryxTokens() {
        assertEquals(4.dp, MenuDefaults.padding)
        assertEquals(2.dp, MenuDefaults.gap)
        assertEquals(300.dp, MenuDefaults.maxHeight)
        assertEquals(8.dp, MenuDefaults.itemPaddingInline)
        assertEquals(8.dp, MenuDefaults.itemGap)
        assertEquals(16.dp, MenuDefaults.itemIconSize)
        assertEquals(4.dp, MenuDefaults.itemPaddingBlock(MenuSize.Sm))
        assertEquals(6.dp, MenuDefaults.itemPaddingBlock(MenuSize.Md))
        assertEquals(8.dp, MenuDefaults.itemPaddingBlock(MenuSize.Lg))
        assertEquals(160.dp, MenuDefaults.contextMinWidth)
        assertEquals(ElevationLevel.Low, MenuDefaults.elevation)
    }

    @Test
    fun menuDefaultColorsComeFromMenuTokens() {
        val scheme = lightColorScheme()
        var colors: MenuColors? = null
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    colors = MenuDefaults.colors()
                    Text("menu-colors")
                }
            }
            waitForIdle()
            onNodeWithText("menu-colors").assertExists()
        }
        assertEquals(scheme.backgroundPopover, colors?.containerColor)
        assertEquals(scheme.textPrimary, colors?.contentColor)
        assertEquals(scheme.overlayHover, colors?.itemHoverColor)
        assertEquals(scheme.overlayPressed, colors?.itemPressedColor)
        assertEquals(scheme.iconSecondary, colors?.itemIconColor)
        assertEquals(scheme.textSecondary, colors?.itemDescriptionColor)
        assertEquals(scheme.textError, colors?.destructiveColor)
        assertEquals(scheme.border, colors?.dividerColor)
        assertEquals(scheme.textSecondary, colors?.groupHeadingColor)
    }

    @Test
    fun dropdownMenuShowsContentOnlyWhenExpanded() = runComposeUiTest {
        var expanded by mutableStateOf(false)
        setContent {
            C5Theme {
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    trigger = { Text("Actions") },
                ) {
                    DropdownMenuItem(label = "Edit", onClick = {})
                }
            }
        }
        onNodeWithText("Actions").assertExists()
        onNodeWithText("Edit").assertDoesNotExist()
        expanded = true
        waitForIdle()
        onNodeWithText("Edit").assertExists()
    }

    @Test
    fun dropdownMenuItemClickInvokesCallbackAndClosesMenu() = runComposeUiTest {
        var expanded by mutableStateOf(true)
        var clicked = false
        setContent {
            C5Theme {
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    trigger = { Text("Actions") },
                ) {
                    DropdownMenuItem(
                        label = "Edit",
                        icon = C5Icons.Check,
                        description = "Rename this item",
                        onClick = { clicked = true },
                    )
                    DropdownMenuDivider()
                    DropdownMenuGroup(title = "Danger zone") {
                        DropdownMenuItem(
                            label = "Delete",
                            variant = MenuItemVariant.Destructive,
                            enabled = false,
                            onClick = {},
                        )
                    }
                }
            }
        }
        waitForIdle()
        onNodeWithText("Edit").assertExists()
        onNodeWithText("Rename this item").assertExists()
        onNodeWithText("Danger zone").assertExists()
        onNodeWithText("Delete").assertExists()
        onNodeWithText("Edit").performClick()
        waitForIdle()
        assertTrue(clicked)
        assertFalse(expanded)
        onNodeWithText("Edit").assertDoesNotExist()
    }

    @Test
    fun dropdownMenuRendersInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        DropdownMenu(
                            expanded = true,
                            onDismissRequest = {},
                            width = 220.dp,
                            size = MenuSize.Lg,
                            placement = PopupPlacement.Above,
                            alignment = PopupAlignment.End,
                            trigger = { Text("Trigger-$scheme") },
                        ) {
                            DropdownMenuItem(label = "Open", onClick = {})
                        }
                    }
                }
                waitForIdle()
                onNodeWithText("Open").assertExists()
            }
        }
    }
}
