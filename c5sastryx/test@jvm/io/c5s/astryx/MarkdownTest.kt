package io.c5s.astryx

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class MarkdownTest {

    @Test
    fun markdownRendersHeadingsParagraphsListsAndTasks() {
        val source = """
            # Release notes

            Intro with **bold**, *italic*, `inline` and [docs](https://example.com).

            - alpha
            - beta

            1. first
            2. second

            - [x] shipped
            - [ ] pending

            ---
        """.trimIndent()
        runComposeUiTest {
            setContent {
                C5Theme {
                    Markdown(markdown = source)
                }
            }
            onNodeWithText("Release notes").assertExists()
            onNodeWithText("Intro with bold, italic, inline and docs.").assertExists()
            onNodeWithText("alpha").assertExists()
            onNodeWithText("beta").assertExists()
            onNodeWithText("1.").assertExists()
            onNodeWithText("first").assertExists()
            onNodeWithText("2.").assertExists()
            onNodeWithText("second").assertExists()
            onNodeWithText("shipped").assertExists()
            onNodeWithText("pending").assertExists()
            onNodeWithContentDescription("Checked").assertExists()
            onNodeWithContentDescription("Unchecked").assertExists()
        }
    }

    @Test
    fun markdownCodeBlockWrapsAndCollapsesLongLabeledFence() {
        val code = (1..10).joinToString("\n") { "line $it" }
        val source = "```kotlin\n$code\n```"
        runComposeUiTest {
            setContent {
                C5Theme {
                    Markdown(markdown = source)
                }
            }
            onNodeWithText("kotlin").assertExists()
            onNodeWithText("line 1").assertExists()
            onNodeWithContentDescription("Copy").assertExists()
            onNodeWithText("kotlin").performClick()
            waitForIdle()
            onNodeWithText("line 1").assertDoesNotExist()
            onNodeWithText("kotlin").performClick()
            waitForIdle()
            onNodeWithText("line 1").assertExists()
        }
    }

    @Test
    fun markdownRendersTableBlockquoteAndImageFallbacks() {
        val source = """
            > Quoted line

            | Name | Role |
            | --- | --- |
            | Ada | Engineer |
            | Bob | Designer |

            ![Diagram]()

            ![Bad](javascript:alert(1))

            ![Safe](https://example.com/a.png)
        """.trimIndent()
        runComposeUiTest {
            setContent {
                C5Theme {
                    Markdown(markdown = source, contentWidth = 480.dp)
                }
            }
            onNodeWithText("Quoted line").assertExists()
            onNodeWithText("Name").assertExists()
            onNodeWithText("Role").assertExists()
            onNodeWithText("Ada").assertExists()
            onNodeWithText("Engineer").assertExists()
            onNodeWithText("Bob").assertExists()
            onNodeWithText("Designer").assertExists()
            onNodeWithText("[Diagram]").assertExists()
            onNodeWithText("![Bad](javascript:alert(1))").assertExists()
            onNodeWithText("Safe").assertExists()
        }
    }

    @Test
    fun markdownRendersLabelCitations() {
        val source = "Claim [src] and [other]."
        runComposeUiTest {
            setContent {
                C5Theme {
                    Markdown(
                        markdown = source,
                        sources = mapOf(
                            "src" to MarkdownSource(title = "Astryx Docs", url = "https://example.com"),
                            "other" to MarkdownSource(title = "Second"),
                        ),
                    )
                }
            }
            onNodeWithText("Claim Astryx Docs and Second.").assertExists()
        }
    }

    @Test
    fun markdownRendersNumberCitationsAndFullwidthMarkers() {
        val source = "Fact \u3010src\u3011 and [other]."
        runComposeUiTest {
            setContent {
                C5Theme {
                    Markdown(
                        markdown = source,
                        sources = mapOf(
                            "src" to MarkdownSource(title = "Astryx Docs"),
                            "other" to MarkdownSource(title = "Second"),
                        ),
                        citationStyle = MarkdownCitationStyle.Number,
                    )
                }
            }
            onNodeWithText("Fact 1 and 2.").assertExists()
        }
    }

    @Test
    fun markdownInlineDisplayHeadingStartAndStreamingRender() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Markdown(
                        markdown = "Use **bold** and `code`",
                        display = MarkdownDisplay.Inline,
                    )
                }
            }
            onNodeWithText("Use bold and code").assertExists()
        }
        runComposeUiTest {
            setContent {
                C5Theme {
                    Markdown(
                        markdown = "# Deep\n\nChunk",
                        headingLevelStart = 3,
                        isStreaming = true,
                    )
                }
            }
            waitForIdle()
            onNodeWithText("Deep").assertExists()
            onNodeWithText("Chunk").assertExists()
        }
    }
}
