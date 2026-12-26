package io.c5s.astryx

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class PrimitiveBadgeTokenTest {

    @Test
    fun badgeVariantsRenderInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Column {
                            Badge("Neutral")
                            Badge("Info", variant = BadgeVariant.Info)
                            Badge("Success", variant = BadgeVariant.Success)
                            Badge("Warning", variant = BadgeVariant.Warning)
                            Badge("Error", variant = BadgeVariant.Error)
                            Badge("Blue", variant = BadgeVariant.Blue)
                            Badge("Green", variant = BadgeVariant.Green)
                        }
                    }
                }
                onNodeWithText("Neutral").assertExists()
                onNodeWithText("Error").assertExists()
            }
        }
    }

    @Test
    fun badgeColorsMatchTokens() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    val info = BadgeDefaults.colors(BadgeVariant.Info)
                    val neutral = BadgeDefaults.colors()
                    kotlin.test.assertEquals(C5Theme.colorScheme.info, info.containerColor)
                    kotlin.test.assertEquals(C5Theme.colorScheme.onInfo, info.contentColor)
                    kotlin.test.assertEquals(C5Theme.colorScheme.neutral, neutral.containerColor)
                    kotlin.test.assertEquals(C5Theme.colorScheme.textPrimary, neutral.contentColor)
                }
            }
            waitForIdle()
        }
    }

    @Test
    fun tokenSizesColorsAndActions() {
        var clicks = 0
        var removes = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    Column {
                        Token("Tag")
                        Token("Small", size = TokenSize.Sm, color = TokenColor.Green)
                        Token("Large", size = TokenSize.Lg, color = TokenColor.Purple)
                        Token("Clickable", onClick = { clicks++ })
                        Token("Removable", onRemove = { removes++ })
                        Token("Disabled", enabled = false, onClick = { clicks++ })
                    }
                }
            }
            onNodeWithText("Clickable").performClick()
            onNodeWithText("Disabled").performClick()
            onNodeWithContentDescription("Remove Removable").performClick()
            onNodeWithText("Tag").assertExists()
            onNodeWithText("Small").assertExists()
        }
        assertEquals(1, clicks)
        assertEquals(1, removes)
    }

    @Test
    fun statusDotsExposeLabelAndRenderVariants() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Column {
                        StatusDot(StatusDotVariant.Success, "Online")
                        StatusDot(StatusDotVariant.Warning, "Away")
                        StatusDot(StatusDotVariant.Error, "Busy")
                        StatusDot(StatusDotVariant.Accent, "Active")
                        StatusDot(StatusDotVariant.Neutral, "Idle")
                        StatusDot(StatusDotVariant.Success, "Live", isPulsing = true)
                    }
                }
            }
            onNodeWithContentDescription("Online").assertExists()
            onNodeWithContentDescription("Busy").assertExists()
            onNodeWithContentDescription("Live").assertExists()
        }
    }
}
