package io.c5s.astryx

import androidx.compose.foundation.layout.Row
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class PrimitiveAvatarTest {

    @Test
    fun avatarsRenderInitialsPhotosAndSilhouette() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Row {
                        Avatar(name = "Ada Lovelace")
                        Avatar(name = "Grace Hopper", size = AvatarSize.Sm)
                        Avatar(name = "Linus Torvalds", size = AvatarSize.Lg, shape = AvatarShape.Rounded)
                        Avatar(name = "Ken Thompson", size = AvatarSize.Xl, shape = AvatarShape.Square)
                        Avatar()
                    }
                }
            }
            onNodeWithContentDescription("Ada Lovelace").assertExists()
            onNodeWithText("AL").assertExists()
            onNodeWithText("GH").assertExists()
            onNodeWithText("LT").assertExists()
            onNodeWithText("KT").assertExists()
        }
    }

    @Test
    fun avatarClickInvokes() {
        var clicks = 0
        runComposeUiTest {
            setContent {
                C5Theme {
                    Avatar(name = "Clickable Person", onClick = { clicks++ })
                }
            }
            onNodeWithContentDescription("Clickable Person").performClick()
        }
        assertEquals(1, clicks)
    }

    @Test
    fun avatarStatusDotsFollowTiersAndVariants() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Row {
                        Avatar(name = "Small", size = AvatarSize.Sm) {
                            AvatarStatusDot(variant = AvatarStatusVariant.Success, label = "Online")
                        }
                        Avatar(name = "Medium", size = AvatarSize.Lg) {
                            AvatarStatusDot(variant = AvatarStatusVariant.Neutral, label = "Away")
                        }
                        Avatar(name = "Large", size = AvatarSize.Xl) {
                            AvatarStatusDot(variant = AvatarStatusVariant.Error, label = "Busy")
                        }
                    }
                }
            }
            onNodeWithContentDescription("Online").assertExists()
            onNodeWithContentDescription("Away").assertExists()
            onNodeWithContentDescription("Busy").assertExists()
        }
    }

    @Test
    fun avatarGroupOverlapsAndShowsOverflow() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    AvatarGroup(overflowCount = 2) {
                        Avatar(name = "Ada Lovelace")
                        Avatar(name = "Grace Hopper")
                        Avatar(name = "Linus Torvalds")
                    }
                }
            }
            onNodeWithContentDescription("Ada Lovelace").assertExists()
            onNodeWithContentDescription("Linus Torvalds").assertExists()
            onNodeWithText("+2").assertExists()
        }
    }
}
