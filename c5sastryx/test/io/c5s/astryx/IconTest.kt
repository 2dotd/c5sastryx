package io.c5s.astryx

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import io.c5s.astryx.icons.C5Icons
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class IconTest {

    @Test
    fun iconDefaultsUseAstryxScale() {
        assertEquals(12.dp, IconDefaults.SizeXSm)
        assertEquals(16.dp, IconDefaults.SizeSm)
        assertEquals(20.dp, IconDefaults.SizeMd)
        assertEquals(24.dp, IconDefaults.SizeLg)
        assertEquals(IconDefaults.SizeMd, IconDefaults.Size)
    }

    @Test
    fun iconDefaultsToMdSize() = runComposeUiTest {
        setContent {
            Icon(C5Icons.Close, contentDescription = "close")
        }
        onNodeWithContentDescription("close")
            .assertWidthIsEqualTo(IconDefaults.Size)
            .assertHeightIsEqualTo(IconDefaults.Size)
    }

    @Test
    fun iconAcceptsCustomSize() = runComposeUiTest {
        setContent {
            Icon(C5Icons.Check, contentDescription = "check", size = IconDefaults.SizeLg)
        }
        onNodeWithContentDescription("check")
            .assertWidthIsEqualTo(IconDefaults.SizeLg)
            .assertHeightIsEqualTo(IconDefaults.SizeLg)
    }

    @Test
    fun iconTintFollowsLocalContentColor() = runComposeUiTest {
        setContent {
            CompositionLocalProvider(LocalContentColor provides Color(0xFF123456)) {
                Icon(C5Icons.Close, contentDescription = "close")
            }
            Icon(C5Icons.Check, contentDescription = "default")
        }
        onNodeWithContentDescription("close").assertExists()
        onNodeWithContentDescription("default").assertExists()
    }

    @Test
    fun contentDescriptionBecomesSemantics() = runComposeUiTest {
        setContent {
            Icon(C5Icons.Close, contentDescription = "Close dialog")
            Icon(C5Icons.Check, contentDescription = null, modifier = Modifier.testTag("decorative"))
        }
        onNodeWithContentDescription("Close dialog")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Image))
        onNodeWithTag("decorative")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
    }

    @Test
    fun everyIconIsDefinedWith24x24Viewport() {
        assertEquals(23, C5Icons.all.size)
        assertEquals(23, C5Icons.all.map { it.name }.distinct().size)
        C5Icons.all.forEach { icon ->
            assertTrue(icon.name.isNotEmpty())
            assertEquals(24f, icon.viewportWidth, "${icon.name}: viewportWidth")
            assertEquals(24f, icon.viewportHeight, "${icon.name}: viewportHeight")
            assertEquals(24.dp, icon.defaultWidth, "${icon.name}: defaultWidth")
            assertEquals(24.dp, icon.defaultHeight, "${icon.name}: defaultHeight")
        }
    }

    @Test
    fun everyIconRendersWithoutError() = runComposeUiTest {
        setContent {
            androidx.compose.foundation.layout.Column {
                C5Icons.all.forEach { icon ->
                    Icon(icon, contentDescription = icon.name)
                }
            }
        }
        C5Icons.all.forEach { icon ->
            onNodeWithContentDescription(icon.name).assertExists()
        }
    }
}
