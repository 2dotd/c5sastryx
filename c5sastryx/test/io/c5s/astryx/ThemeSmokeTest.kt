package io.c5s.astryx

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertNotEquals

/** Phase-1 gate: the theme renders real content under both light and dark schemes. */
@OptIn(ExperimentalTestApi::class)
class ThemeSmokeTest {

    @Test
    fun lightAndDarkSchemesDiffer() {
        val light = lightColorScheme()
        val dark = darkColorScheme()
        assertNotEquals(light.backgroundSurface, dark.backgroundSurface)
        assertNotEquals(light.textPrimary, dark.textPrimary)
        assertNotEquals(light.accent, dark.accent)
    }

    @Test
    fun rendersUnderLightTheme() {
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = lightColorScheme()) {
                    Column {
                        Surface { Text("hello light") }
                    }
                }
            }
            onNodeWithText("hello light").assertExists()
        }
    }

    @Test
    fun rendersUnderDarkTheme() {
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = darkColorScheme()) {
                    Column {
                        Surface { Text("hello dark") }
                    }
                }
            }
            onNodeWithText("hello dark").assertExists()
        }
    }
}