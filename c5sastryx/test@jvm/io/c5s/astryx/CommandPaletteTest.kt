package io.c5s.astryx

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class CommandPaletteTest {

    @Test
    fun commandPaletteDefaultsUseAstryxTokens() {
        assertEquals(640.dp, CommandPaletteDefaults.width)
        assertEquals(480.dp, CommandPaletteDefaults.maxHeight)
        assertEquals(ElevationLevel.High, CommandPaletteDefaults.elevation)
        assertEquals("Type a command or search...", CommandPaletteDefaults.placeholder)
        assertEquals("Command palette", CommandPaletteDefaults.label)
        assertEquals("Type to search", CommandPaletteDefaults.emptyBootstrapText)
        assertEquals("No results", CommandPaletteDefaults.emptySearchText)
    }

    @Test
    fun commandPaletteDefaultColorsComeFromCommandPaletteTokens() {
        val scheme = lightColorScheme()
        var colors: CommandPaletteColors? = null
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    colors = CommandPaletteDefaults.colors()
                    Text("palette-colors")
                }
            }
            waitForIdle()
            onNodeWithText("palette-colors").assertExists()
        }
        assertEquals(scheme.backgroundSurface, colors?.containerColor)
        assertEquals(scheme.textPrimary, colors?.contentColor)
        assertEquals(scheme.overlay, colors?.scrimColor)
        assertEquals(scheme.textSecondary, colors?.placeholderColor)
        assertEquals(scheme.textSecondary, colors?.iconColor)
        assertEquals(scheme.border, colors?.dividerColor)
        assertEquals(scheme.overlayHover, colors?.itemHighlightedColor)
        assertEquals(scheme.accentMuted, colors?.itemSelectedColor)
        assertEquals(scheme.iconSecondary, colors?.itemIconColor)
        assertEquals(scheme.textSecondary, colors?.itemDescriptionColor)
        assertEquals(scheme.textSecondary, colors?.headingColor)
        assertEquals(scheme.textSecondary, colors?.emptyColor)
        assertEquals(scheme.textSecondary, colors?.footerColor)
    }

    @Test
    fun commandPaletteShowsAndHidesContent() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setContent {
            C5Theme {
                CommandPalette(
                    onDismissRequest = {},
                    visible = visible,
                    content = {
                        CommandPaletteGroup(heading = "Actions") {
                            CommandPaletteItem(
                                label = "New file",
                                description = "Create a file",
                                onClick = {},
                            )
                        }
                    },
                )
            }
        }
        onNodeWithText("New file").assertDoesNotExist()
        visible = true
        waitForIdle()
        onNodeWithText("New file").assertExists()
        onNodeWithText("Create a file").assertExists()
        onNodeWithText("Actions").assertExists()
        onNodeWithText("Type a command or search...").assertExists()
        onNodeWithText("↑↓ to navigate").assertExists()
        onNodeWithText("Enter to select").assertExists()
        onNodeWithText("Esc to close").assertExists()
    }

    @Test
    fun commandPaletteItemActivatesAndDisabledItemIgnoresClicks() = runComposeUiTest {
        var clicks = 0
        setContent {
            C5Theme {
                CommandPalette(
                    onDismissRequest = {},
                    footer = { Text("Custom footer") },
                    content = {
                        CommandPaletteItem(label = "Open", onClick = { clicks++ })
                        CommandPaletteItem(label = "Locked", onClick = { clicks += 10 }, enabled = false)
                        CommandPaletteEmpty(text = "Nothing else")
                    },
                )
            }
        }
        waitForIdle()
        onNodeWithText("Custom footer").assertExists()
        onNodeWithText("Nothing else").assertExists()
        onNodeWithText("Open").performClick()
        waitForIdle()
        assertEquals(1, clicks)
        onNodeWithText("Locked").performClick()
        waitForIdle()
        assertEquals(1, clicks)
    }

    @Test
    fun commandPaletteHidesPlaceholderWhenQueryIsPresent() = runComposeUiTest {
        setContent {
            C5Theme {
                CommandPalette(
                    onDismissRequest = {},
                    query = "deploy",
                    content = {
                        CommandPaletteEmpty(text = "No results for deploy")
                    },
                )
            }
        }
        waitForIdle()
        onNodeWithText("Type a command or search...").assertDoesNotExist()
        onNodeWithText("No results for deploy").assertExists()
    }

    @Test
    fun commandPaletteSearchTypingUpdatesQueryAndDisplay() = runComposeUiTest {
        val query = mutableStateOf("")
        setContent {
            C5Theme {
                CommandPalette(
                    onDismissRequest = {},
                    query = query.value,
                    onQueryChange = { query.value = it },
                    content = {
                        CommandPaletteEmpty(
                            text = if (query.value.isEmpty()) "Start typing" else "Results for ${query.value}",
                        )
                    },
                )
            }
        }
        waitForIdle()
        onNodeWithText("Type a command or search...").assertExists()
        val field = onNode(hasSetTextAction())
        field.performTextInput("deploy")
        waitForIdle()
        assertEquals("deploy", query.value)
        field.assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.EditableText,
                AnnotatedString("deploy"),
            ),
        )
        onNodeWithText("Type a command or search...").assertDoesNotExist()
        onNodeWithText("Results for deploy").assertExists()
    }

    @Test
    fun commandPaletteRendersSelectedAndHighlightedItemsInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        CommandPalette(
                            onDismissRequest = {},
                            content = {
                                CommandPaletteItem(
                                    label = "Selected",
                                    onClick = {},
                                    selected = true,
                                )
                                CommandPaletteItem(
                                    label = "Highlighted",
                                    onClick = {},
                                    highlighted = true,
                                )
                            },
                        )
                    }
                }
                waitForIdle()
                onNodeWithText("Selected").assertExists()
                onNodeWithText("Highlighted").assertExists()
            }
        }
    }
}
