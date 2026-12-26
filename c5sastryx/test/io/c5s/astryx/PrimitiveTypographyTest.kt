package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class PrimitiveTypographyTest {

    @Test
    fun textTypesRenderInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Column {
                            Text("body", TextType.Body, color = TextColor.Primary)
                            Text("supporting", TextType.Supporting, color = TextColor.Secondary)
                            Text("label", TextType.Label, color = TextColor.Accent)
                            Text("disabled", TextType.Body, color = TextColor.Disabled)
                            Text("placeholder", TextType.Body, color = TextColor.Placeholder)
                            Text("inherit", TextType.Inherit, color = TextColor.Inherit)
                        }
                    }
                }
                onNodeWithText("body").assertExists()
                onNodeWithText("supporting").assertExists()
                onNodeWithText("inherit").assertExists()
            }
        }
    }

    @Test
    fun headingLevelsAndDisplayRender() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Column {
                        for (level in 1..6) Heading("h$level", level)
                        Heading("display", 1, display = HeadingDisplay.Display1)
                    }
                }
            }
            onNodeWithText("h1").assertExists()
            onNodeWithText("h6").assertExists()
            onNodeWithText("display").assertExists()
        }
    }

    @Test
    fun linkClicksWhenEnabledAndNotWhenDisabled() {
        var clicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    Column {
                        Link("click me", onClick = { clicks++ })
                        Link("disabled link", onClick = { clicks++ }, enabled = false)
                        Link("external", onClick = {}, isExternal = true, hasUnderline = true)
                    }
                }
            }
            onNodeWithText("click me").performClick()
            onNodeWithText("disabled link").performClick()
            onNodeWithText("external").assertExists()
        }
        assertEquals(1, clicks)
    }

    @Test
    fun codeRenders() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Code("val x = 1")
                    Code("secondary", color = CodeColor.Secondary)
                }
            }
            onNodeWithText("val x = 1").assertExists()
            onNodeWithText("secondary").assertExists()
        }
    }

    @Test
    fun kbdSplitsKeysAndExposesSpokenShortcut() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Kbd("mod+k")
                    Kbd("shift+esc")
                }
            }
            onNodeWithContentDescription("Command + K").assertExists()
            onNodeWithContentDescription("Shift + Escape").assertExists()
            onNodeWithText("\u2318", useUnmergedTree = true).assertExists()
            onNodeWithText("K", useUnmergedTree = true).assertExists()
        }
    }

    @Test
    fun blockquoteRendersQuoteAndCite() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Blockquote(text = "Stay hungry", cite = "Steve Jobs")
                }
            }
            onNodeWithText("Stay hungry").assertExists()
            onNodeWithText("Steve Jobs").assertExists()
        }
    }

    @Test
    fun dividerRendersOrientationsAndVariants() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Column {
                        Divider(variant = DividerVariant.Subtle)
                        Divider(variant = DividerVariant.Strong, label = "OR")
                        Box(Modifier.height(24.dp)) {
                            Divider(
                                modifier = Modifier.height(24.dp).width(1.dp),
                                orientation = DividerOrientation.Vertical,
                            )
                        }
                    }
                }
            }
            onNodeWithText("OR").assertExists()
        }
    }
}
