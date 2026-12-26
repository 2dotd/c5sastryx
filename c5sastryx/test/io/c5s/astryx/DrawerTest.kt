package io.c5s.astryx

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class DrawerTest {

    @Test
    fun drawerDefaultsUseAstryxTokens() {
        assertEquals(400.dp, DrawerDefaults.width)
        assertEquals(16.dp, DrawerDefaults.padding)
        assertEquals(ElevationLevel.High, DrawerDefaults.elevation)
    }

    @Test
    fun drawerDefaultColorsComeFromDrawerTokens() {
        val scheme = lightColorScheme()
        var colors: DrawerColors? = null
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    colors = DrawerDefaults.colors()
                    Text("drawer-colors")
                }
            }
            waitForIdle()
            onNodeWithText("drawer-colors").assertExists()
        }
        assertEquals(scheme.backgroundSurface, colors?.containerColor)
        assertEquals(scheme.textPrimary, colors?.contentColor)
        assertEquals(scheme.overlay, colors?.scrimColor)
        assertEquals(scheme.border, colors?.borderColor)
    }

    @Test
    fun drawerShowsAndHidesContent() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setContent {
            C5Theme {
                Drawer(onDismissRequest = {}, visible = visible) {
                    Text("Drawer body")
                }
            }
        }
        onNodeWithText("Drawer body").assertDoesNotExist()
        visible = true
        waitForIdle()
        onNodeWithText("Drawer body").assertExists()
    }

    @Test
    fun drawerRendersStartAndEndInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            for (side in DrawerSide.values()) {
                runComposeUiTest {
                    setContent {
                        C5Theme(colorScheme = scheme) {
                            Drawer(
                                onDismissRequest = {},
                                side = side,
                                purpose = DialogPurpose.Form,
                            ) {
                                DrawerHeader(title = "Details", onClose = {})
                                Text("Drawer-$side")
                            }
                        }
                    }
                    waitForIdle()
                    onNodeWithText("Drawer-$side").assertExists()
                }
            }
        }
    }
}
