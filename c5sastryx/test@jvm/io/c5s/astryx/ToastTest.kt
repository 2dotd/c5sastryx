package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ToastTest {

    @Test
    fun toastDefaultsUseAstryxTokens() {
        assertEquals(400.dp, ToastDefaults.width)
        assertEquals(5000L, ToastDefaults.autoHideDurationMillis)
        assertEquals(ElevationLevel.Med, ToastDefaults.elevation)
    }

    @Test
    fun toastColorsUseInvertedSurfacesAndReadableContent() {
        val light = lightColorScheme()
        val dark = darkColorScheme()
        var lightInfo: ToastColors? = null
        var lightError: ToastColors? = null
        var darkInfo: ToastColors? = null
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = light) {
                    lightInfo = ToastDefaults.colors(ToastType.Info)
                    lightError = ToastDefaults.colors(ToastType.Error)
                    Text("toast-light")
                }
            }
            waitForIdle()
            onNodeWithText("toast-light").assertExists()
        }
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = dark) {
                    darkInfo = ToastDefaults.colors(ToastType.Info)
                    Text("toast-dark")
                }
            }
            waitForIdle()
            onNodeWithText("toast-dark").assertExists()
        }
        assertEquals(light.backgroundInverted, lightInfo?.containerColor)
        assertEquals(light.onDark, lightInfo?.contentColor)
        assertEquals(light.backgroundErrorInverted, lightError?.containerColor)
        assertEquals(light.onDark, lightError?.contentColor)
        assertEquals(dark.backgroundInverted, darkInfo?.containerColor)
        assertEquals(dark.onLight, darkInfo?.contentColor)
    }

    @Test
    fun toastRendersBodyAndEndContentAndManualDismiss() = runComposeUiTest {
        var reason: ToastDismissReason? = null
        setContent {
            C5Theme {
                Toast(
                    body = "Changes saved",
                    type = ToastType.Info,
                    isAutoHide = false,
                    endContent = { Text("Undo") },
                    onDismiss = { reason = it },
                )
            }
        }
        waitForIdle()
        onNodeWithText("Changes saved").assertExists()
        onNodeWithText("Undo").assertExists()
        onNodeWithContentDescription("Dismiss").performClick()
        waitForIdle()
        assertEquals(ToastDismissReason.Manual, reason)
    }

    @Test
    fun toastAutoHidesAfterDuration() = runComposeUiTest {
        var reason: ToastDismissReason? = null
        setContent {
            C5Theme {
                Toast(
                    body = "Auto hides",
                    type = ToastType.Error,
                    autoHideDurationMillis = 100L,
                    onDismiss = { reason = it },
                )
            }
        }
        waitUntil(timeoutMillis = 3_000L) { reason != null }
        assertEquals(ToastDismissReason.Auto, reason)
    }

    @Test
    fun toastRendersInConstrainedBoxInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Box(modifier = androidx.compose.ui.Modifier.width(320.dp)) {
                            Toast(body = "Saved", isAutoHide = false)
                        }
                    }
                }
                waitForIdle()
                onNodeWithText("Saved").assertExists()
            }
        }
    }
}
