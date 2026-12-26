package io.c5s.astryx.catalog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.c5s.astryx.C5Theme
import io.c5s.astryx.darkColorScheme
import io.c5s.astryx.lightColorScheme
import kotlin.test.Test

/** Phase-1 gate: the catalog renders its pages under both light and dark [C5Theme]s. */
@OptIn(ExperimentalTestApi::class)
class CatalogSmokeTest {

    @Test
    fun foundationPageRendersInLightTheme() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = lightColorScheme()) {
                FoundationPage()
            }
        }
        onNodeWithText("Foundation").assertExists()
        onNodeWithText("Color scheme").assertExists()
        onNodeWithText("Type scale").assertExists()
        onNodeWithText("Radius").assertExists()
        onNodeWithText("Spacing").assertExists()
        onNodeWithText("Sizes").assertExists()
        onNodeWithText("Elevation").assertExists()
        onNodeWithText("Motion").assertExists()
    }

    @Test
    fun foundationPageRendersInDarkTheme() = runComposeUiTest {
        setContent {
            C5Theme(colorScheme = darkColorScheme()) {
                FoundationPage()
            }
        }
        onNodeWithText("Foundation").assertExists()
        onNodeWithText("Color scheme").assertExists()
        onNodeWithText("Type scale").assertExists()
        onNodeWithText("Radius").assertExists()
        onNodeWithText("Spacing").assertExists()
        onNodeWithText("Sizes").assertExists()
        onNodeWithText("Elevation").assertExists()
        onNodeWithText("Motion").assertExists()
    }

    @Test
    fun shellNavigatesEveryPageInLightAndDarkAndTogglesTheme() = runComposeUiTest {
        setContent {
            var dark by remember { mutableStateOf(false) }
            var page by remember { mutableStateOf(CatalogPage.Foundation) }
            C5Theme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
                CatalogShell(
                    page = page,
                    onPageChange = { page = it },
                    dark = dark,
                    onToggleDark = { dark = !dark },
                )
            }
        }

        onNodeWithText("Color scheme").assertExists()
        onNodeWithText("Dark mode").assertExists()

        CatalogPage.entries.forEach { entry ->
            onNodeWithTag("nav-${entry.name}").performClick()
            onAllNodesWithText(entry.label).assertCountEquals(2)
        }

        onNodeWithTag("theme-toggle").performClick()
        onNodeWithText("Light mode").assertExists()
        onNodeWithTag("nav-Foundation").performClick()
        onNodeWithText("Color scheme").assertExists()

        CatalogPage.entries.forEach { entry ->
            onNodeWithTag("nav-${entry.name}").performClick()
            onAllNodesWithText(entry.label).assertCountEquals(2)
        }

        onNodeWithTag("theme-toggle").performClick()
        onNodeWithText("Dark mode").assertExists()
    }
}
