package io.c5s.astryx

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class BannerTest {

    @Test
    fun bannerColorsPairMutedStatusTokens() {
        val scheme = lightColorScheme()
        val resolved = mutableMapOf<BannerStatus, BannerColors>()
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    BannerStatus.entries.forEach { resolved[it] = BannerDefaults.colors(it) }
                    Text("banner-colors")
                }
            }
            waitForIdle()
            onNodeWithText("banner-colors").assertExists()
        }
        assertEquals(scheme.infoMuted, resolved[BannerStatus.Info]?.containerColor)
        assertEquals(scheme.onInfoMuted, resolved[BannerStatus.Info]?.contentColor)
        assertEquals(scheme.warningMuted, resolved[BannerStatus.Warning]?.containerColor)
        assertEquals(scheme.onWarningMuted, resolved[BannerStatus.Warning]?.contentColor)
        assertEquals(scheme.errorMuted, resolved[BannerStatus.Error]?.containerColor)
        assertEquals(scheme.onErrorMuted, resolved[BannerStatus.Error]?.contentColor)
        assertEquals(scheme.successMuted, resolved[BannerStatus.Success]?.containerColor)
        assertEquals(scheme.onSuccessMuted, resolved[BannerStatus.Success]?.contentColor)
        assertEquals(scheme.textSecondary, resolved[BannerStatus.Info]?.descriptionColor)
        assertEquals(scheme.backgroundCard, resolved[BannerStatus.Info]?.cardColor)
        assertEquals(scheme.border, resolved[BannerStatus.Info]?.contentBorderColor)
    }

    @Test
    fun bannerRendersTitleDescriptionIconAndEndContent() = runComposeUiTest {
        var clicked = 0
        setContent {
            C5Theme {
                Banner(
                    status = BannerStatus.Warning,
                    title = "Storage almost full",
                    description = "Upgrade to keep uploading files.",
                    endContent = {
                        Button(label = "Upgrade", onClick = { clicked++ })
                    },
                )
            }
        }
        waitForIdle()
        onNodeWithText("Storage almost full").assertExists()
        onNodeWithText("Upgrade to keep uploading files.").assertExists()
        onNodeWithText("Upgrade").performClick()
        waitForIdle()
        assertEquals(1, clicked)
    }

    @Test
    fun bannerDismissHidesBannerAndInvokesCallback() = runComposeUiTest {
        var dismissed = 0
        setContent {
            C5Theme {
                Banner(
                    status = BannerStatus.Info,
                    title = "Maintenance tonight",
                    isDismissable = true,
                    onDismiss = { dismissed++ },
                )
            }
        }
        waitForIdle()
        onNodeWithText("Maintenance tonight").assertExists()
        onNodeWithContentDescription("Dismiss Maintenance tonight").performClick()
        waitForIdle()
        assertEquals(1, dismissed)
        onNodeWithText("Maintenance tonight").assertDoesNotExist()
    }

    @Test
    fun bannerContentCollapsesBehindToggleByDefault() = runComposeUiTest {
        var openChanges = 0
        setContent {
            C5Theme {
                Banner(
                    status = BannerStatus.Error,
                    title = "Payment failed",
                    description = "Check your card details.",
                    onOpenChange = { openChanges++ },
                ) {
                    Text("Detailed error list")
                }
            }
        }
        waitForIdle()
        onNodeWithText("Detailed error list").assertDoesNotExist()
        onNodeWithContentDescription("Expand").performClick()
        waitForIdle()
        onNodeWithText("Detailed error list").assertExists()
        onNodeWithContentDescription("Collapse").performClick()
        waitForIdle()
        onNodeWithText("Detailed error list").assertDoesNotExist()
        assertEquals(2, openChanges)
    }

    @Test
    fun bannerSupportsNonCollapsibleControlledAndDefaultOpenContent() = runComposeUiTest {
        setContent {
            C5Theme {
                Banner(
                    status = BannerStatus.Success,
                    title = "Saved",
                    collapsible = false,
                    container = BannerContainer.Section,
                ) {
                    Text("Always visible details")
                }
                Banner(
                    status = BannerStatus.Info,
                    title = "Starts open",
                    defaultIsOpen = true,
                ) {
                    Text("Open by default contents")
                }
            }
        }
        waitForIdle()
        onNodeWithText("Always visible details").assertExists()
        onNodeWithText("Open by default contents").assertExists()
        onNodeWithContentDescription("Collapse").assertExists()
    }

    @Test
    fun bannerControlledCollapsibleStateReflectsCaller() = runComposeUiTest {
        var isOpen by mutableStateOf(false)
        setContent {
            C5Theme {
                Banner(
                    status = BannerStatus.Info,
                    title = "Controlled",
                    isOpen = isOpen,
                    onOpenChange = { isOpen = it },
                    elevation = ElevationLevel.Med,
                ) {
                    Text("Controlled contents")
                }
            }
        }
        waitForIdle()
        onNodeWithText("Controlled contents").assertDoesNotExist()
        onNodeWithContentDescription("Expand").performClick()
        waitForIdle()
        onNodeWithText("Controlled contents").assertExists()
        isOpen = false
        waitForIdle()
        onNodeWithText("Controlled contents").assertDoesNotExist()
    }

    @Test
    fun bannerRendersInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Banner(status = BannerStatus.Success, title = "All systems normal")
                    }
                }
                waitForIdle()
                onNodeWithText("All systems normal").assertExists()
            }
        }
    }
}
