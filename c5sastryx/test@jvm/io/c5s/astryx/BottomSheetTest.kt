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
class BottomSheetTest {

    @Test
    fun bottomSheetDefaultsUseAstryxTokens() {
        assertEquals(640.dp, BottomSheetDefaults.width)
        assertEquals(16.dp, BottomSheetDefaults.padding)
        assertEquals(0.62f, BottomSheetDefaults.maxHeightFraction)
        assertEquals(ElevationLevel.High, BottomSheetDefaults.elevation)
    }

    @Test
    fun bottomSheetDefaultColorsComeFromBottomSheetTokens() {
        val scheme = lightColorScheme()
        var colors: BottomSheetColors? = null
        runComposeUiTest {
            setContent {
                C5Theme(colorScheme = scheme) {
                    colors = BottomSheetDefaults.colors()
                    Text("sheet-colors")
                }
            }
            waitForIdle()
            onNodeWithText("sheet-colors").assertExists()
        }
        assertEquals(scheme.backgroundSurface, colors?.containerColor)
        assertEquals(scheme.textPrimary, colors?.contentColor)
        assertEquals(scheme.overlay, colors?.scrimColor)
        assertEquals(scheme.border, colors?.borderColor)
    }

    @Test
    fun bottomSheetShowsAndHidesContent() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setContent {
            C5Theme {
                BottomSheet(onDismissRequest = {}, visible = visible) {
                    Text("Sheet body")
                }
            }
        }
        onNodeWithText("Sheet body").assertDoesNotExist()
        visible = true
        waitForIdle()
        onNodeWithText("Sheet body").assertExists()
    }

    @Test
    fun bottomSheetRendersWithAndWithoutHandleInLightAndDark() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            for (hasHandle in listOf(true, false)) {
                runComposeUiTest {
                    setContent {
                        C5Theme(colorScheme = scheme) {
                            BottomSheet(
                                onDismissRequest = {},
                                hasHandle = hasHandle,
                                hasScrim = false,
                            ) {
                                Text("Sheet-$hasHandle")
                            }
                        }
                    }
                    waitForIdle()
                    onNodeWithText("Sheet-$hasHandle").assertExists()
                }
            }
        }
    }
}
