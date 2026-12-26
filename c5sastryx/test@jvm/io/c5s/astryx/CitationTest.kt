package io.c5s.astryx

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class CitationTest {

    private class FakeUriHandler : UriHandler {
        val opened = mutableListOf<String>()
        override fun openUri(uri: String) {
            opened += uri
        }
    }

    @Test
    fun rendersLabelAndNumberVariantsWithAccessibleNames() {
        for (scheme in listOf(lightColorScheme(), darkColorScheme())) {
            runComposeUiTest {
                setContent {
                    C5Theme(colorScheme = scheme) {
                        Citation(
                            source = CitationSource(title = "Design tokens"),
                            number = 1,
                        )
                        Citation(
                            source = CitationSource(title = null, url = "https://example.com"),
                            number = 2,
                            variant = CitationVariant.Number,
                        )
                    }
                }
                onNodeWithContentDescription("Citation 1: Design tokens").assertExists()
                onNodeWithContentDescription("Citation 2: 2").assertExists()
            }
        }
    }

    @Test
    fun safeUrlOpensThroughUriHandler() {
        val fake = FakeUriHandler()
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalUriHandler provides fake) {
                    C5Theme {
                        Citation(
                            source = CitationSource(title = "Upstream", url = "https://example.com/spec"),
                            number = 3,
                        )
                    }
                }
            }
            onNodeWithContentDescription("Citation 3: Upstream")
                .assertHasClickAction()
                .performClick()
            waitForIdle()
        }
        assertEquals(listOf("https://example.com/spec"), fake.opened)
    }

    @Test
    fun unsafeAndBlankUrlsStayInert() {
        val fake = FakeUriHandler()
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalUriHandler provides fake) {
                    C5Theme {
                        Citation(
                            source = CitationSource(title = "Bad", url = "JaVaScRiPt:alert(1)"),
                            number = 4,
                        )
                        Citation(
                            source = CitationSource(title = "Data", url = "data:text/html,<script>"),
                            number = 5,
                            variant = CitationVariant.Number,
                        )
                        Citation(
                            source = CitationSource(title = "Blank", url = "   "),
                            number = 6,
                        )
                    }
                }
            }
            onNodeWithContentDescription("Citation 4: Bad").assertHasNoClickAction().performClick()
            onNodeWithContentDescription("Citation 5: Data").assertHasNoClickAction()
            onNodeWithContentDescription("Citation 6: Blank").assertHasNoClickAction()
            waitForIdle()
        }
        assertTrue(fake.opened.isEmpty())
    }

    @Test
    fun urlSafetyStripsControlCharactersAndSchemeSpaces() {
        assertTrue(isSafeCitationUrl("https://example.com"))
        assertTrue(isSafeCitationUrl("mailto:someone@example.com"))
        assertFalse(isSafeCitationUrl("javascript:alert(1)"))
        assertFalse(isSafeCitationUrl(" \u0001java\nscript:alert(1)"))
        assertFalse(isSafeCitationUrl("vbscript:msgbox(1)"))
        assertFalse(isSafeCitationUrl("data:text/html,<h1>x</h1>"))
        assertFalse(isSafeCitationUrl("DATA:TEXT/HTML,<h1>x</h1>"))
    }
}
