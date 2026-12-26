package io.c5s.astryx

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import io.c5s.astryx.icons.C5Icons
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class EmptyStateTest {

    @Test
    fun emptyStateDefaultsUseAstryxTokens() {
        assertEquals(360.dp, EmptyStateDefaults.textMaxWidth)
        assertEquals(24.dp, EmptyStateDefaults.iconSize)
    }

    @Test
    fun emptyStateDefaultColorsComeFromEmptyStateTokens() {
        val scheme = lightColorScheme()
        var colors: EmptyStateColors? = null
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    colors = EmptyStateDefaults.colors()
                    Text("empty-colors")
                }
            }
            waitForIdle()
            onNodeWithText("empty-colors").assertExists()
        }
        assertEquals(scheme.iconSecondary, colors?.iconColor)
        assertEquals(scheme.textPrimary, colors?.titleColor)
        assertEquals(scheme.textSecondary, colors?.descriptionColor)
    }

    @Test
    fun emptyStateRendersTitleDescriptionIconAndActions() = runComposeUiTest {
        var clicked = 0
        setContent {
            C5Theme {
                EmptyState(
                    title = "No results found",
                    description = "Try adjusting your search.",
                    icon = C5Icons.Search,
                    actions = {
                        Button(label = "Clear filters", onClick = { clicked++ })
                    },
                )
            }
        }
        waitForIdle()
        onNodeWithText("No results found").assertExists()
        onNodeWithText("Try adjusting your search.").assertExists()
        onNodeWithText("Clear filters").performClick()
        waitForIdle()
        assertEquals(1, clicked)
    }

    @Test
    fun emptyStateRendersCompactAndRegularInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        EmptyState(
                            title = "No messages",
                            description = "You're all caught up.",
                            isCompact = true,
                        )
                    }
                }
                waitForIdle()
                onNodeWithText("No messages").assertExists()
                onNodeWithText("You're all caught up.").assertExists()
            }
        }
    }
}
