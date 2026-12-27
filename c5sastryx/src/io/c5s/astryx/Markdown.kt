package io.c5s.astryx

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.LinkInteractionListener
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.MarkdownTokens

/** Display mode of [Markdown]: a full block document or inline prose embedded in surrounding text. */
public enum class MarkdownDisplay {
    Block,
    Inline,
}

/** Vertical spacing between block-level Markdown elements. */
public enum class MarkdownDensity {
    Default,
    Compact,
}

/** How inline citations render: as a source title label chip or a compact superscript number. */
public enum class MarkdownCitationStyle {
    Label,
    Number,
}

/** Horizontal alignment of prose content inside the available width. */
public enum class MarkdownContentAlign {
    Start,
    Center,
}

/** Opt-in bare URL and email autolinking. */
public enum class MarkdownAutolink {
    None,
    Gfm,
}

/** Citation source data keyed by ID in [Markdown]'s `sources` map. */
public data class MarkdownSource(
    val title: String? = null,
    val url: String? = null,
    val src: String? = null,
)

private const val MARKDOWN_MAX_EMPHASIS_DEPTH = 100
private const val MARKDOWN_ESCAPABLE = "\\`*_{}[]()#+-.!~|<>"

private val MD_FENCE_RE = Regex("^(`{3,}|~{3,})(.*)$")
private val MD_ATX_HEADING_RE = Regex("^(#{1,6})(?:[ \\t]+(.*?))?[ \\t]*$")
private val MD_HR_RE = Regex("^([-*_])(?:[ \\t]*\\1){2,}[ \\t]*$")
private val MD_LIST_MARKER_RE = Regex("^([-*+]|\\d{1,9}[.)])\\s+(.*)$")
private val MD_TASK_RE = Regex("^\\[([ xX])\\]\\s+(.*)$")
private val MD_SETEXT_RE = Regex("^ {0,3}(=+|-+)[ \\t]*$")
private val MD_TABLE_DELIM_RE = Regex("^:?-+:?$")
private val MD_BLOCK_IMAGE_RE = Regex("^!\\[([^\\]]*)\\]\\(\\s*(<[^>]*>|[^)\\s]*)(?:\\s+[\"'][^\"']*[\"'])?\\s*\\)$")
private val MD_CLOSING_HASHES_RE = Regex("[ \\t]+#+[ \\t]*$")
private val MD_URI_SCHEME_RE = Regex("^[A-Za-z][A-Za-z0-9+.-]{1,31}:")
private val MD_EMAIL_RE = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
private val MD_BARE_URL_RE = Regex("^https?://[^\\s<>]+")
private val MD_BARE_EMAIL_RE = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
private val MD_CONTROL_CHARS_RE = Regex("[\\u0000-\\u001F\\u007F]")
private val MD_SCHEME_SPACES_RE = Regex("^([a-z][a-z0-9+.-]*:) +")

/**
 * Renders a Markdown document using Astryx-styled components: headings, paragraphs, lists and task
 * lists, fenced code blocks, blockquotes, tables, dividers, images, inline emphasis/links/code and
 * citation markers (`[id]` / `【id】` matching [sources]).
 *
 * [headingLevelStart] shifts `#` headings into the surrounding page hierarchy (clamped at 6).
 * [contentWidth] caps the prose column and [contentAlign] positions it when narrower than the
 * container. Fenced code blocks wrap long lines instead of scrolling sideways.
 */
@Composable
public fun Markdown(
    markdown: String,
    modifier: Modifier = Modifier,
    display: MarkdownDisplay = MarkdownDisplay.Block,
    density: MarkdownDensity = MarkdownDensity.Default,
    headingLevelStart: Int = 1,
    isStreaming: Boolean = false,
    onLinkClick: ((String) -> Unit)? = null,
    sources: Map<String, MarkdownSource> = emptyMap(),
    citationStyle: MarkdownCitationStyle = MarkdownCitationStyle.Label,
    contentWidth: Dp = 680.dp,
    contentAlign: MarkdownContentAlign = MarkdownContentAlign.Start,
    autolink: MarkdownAutolink = MarkdownAutolink.None,
) {
    val compact = density == MarkdownDensity.Compact
    val startLevel = headingLevelStart.coerceIn(1, 6)

    if (display == MarkdownDisplay.Inline) {
        val inlineText = remember(markdown) {
            markdown.trim().replace(Regex("\\s*\\n\\s*"), " ")
        }
        MarkdownInlineText(
            text = inlineText,
            modifier = modifier,
            sources = sources,
            citationNumbers = remember(inlineText, sources) {
                citationNumbersFor(emptyList(), sources, autolink)
            },
            citationStyle = citationStyle,
            autolink = autolink,
            onLinkClick = onLinkClick,
        )
        return
    }

    val blocks = remember(markdown) { parseMarkdownBlocks(markdown) }
    val citationNumbers = remember(blocks, sources, autolink) {
        citationNumbersFor(blocks, sources, autolink)
    }
    val config = MarkdownInlineConfig(
        sources = sources,
        citationNumbers = citationNumbers,
        citationStyle = citationStyle,
        autolink = autolink,
        onLinkClick = onLinkClick,
    )
    val gap = if (compact) MarkdownTokens.CompactBlockGap else MarkdownTokens.BlockGap
    val streamDuration = C5Theme.motionScheme.durationFast
    val streamingAlpha = remember { Animatable(1f) }
    LaunchedEffect(markdown, isStreaming) {
        if (isStreaming) {
            streamingAlpha.snapTo(0.4f)
            streamingAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = streamDuration),
            )
        } else {
            streamingAlpha.snapTo(1f)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = streamingAlpha.value },
        contentAlignment = if (contentAlign == MarkdownContentAlign.Center) {
            Alignment.TopCenter
        } else {
            Alignment.TopStart
        },
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = contentWidth)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            MarkdownBlocks(
                blocks = blocks,
                config = config,
                compact = compact,
                headingLevelStart = startLevel,
            )
        }
    }
}

private data class MarkdownInlineConfig(
    val sources: Map<String, MarkdownSource>,
    val citationNumbers: Map<String, Int>,
    val citationStyle: MarkdownCitationStyle,
    val autolink: MarkdownAutolink,
    val onLinkClick: ((String) -> Unit)?,
)

private data class MarkdownInlineColors(
    val link: Color,
    val inlineCodeBackground: Color,
    val inlineCodeColor: Color,
    val inlineCodeFontFamily: FontFamily?,
    val citationLabel: Color,
    val citationLabelBackground: Color,
    val citationNumber: Color,
    val citationNumberBackground: Color,
    val citationFontSize: TextUnit,
)

// ---------------------------------------------------------------------------
// Block AST
// ---------------------------------------------------------------------------

private sealed interface MdBlock {
    data class Heading(val level: Int, val text: String) : MdBlock
    data class Paragraph(val text: String) : MdBlock
    data class Code(val language: String?, val meta: String?, val code: String) : MdBlock
    data class ListBlock(
        val ordered: Boolean,
        val startNumber: Int,
        val items: List<MdBlock.ListItem>,
    ) : MdBlock

    data class ListItem(val content: String, val checked: Boolean?, val blocks: List<MdBlock>)
    data class Quote(val blocks: List<MdBlock>) : MdBlock
    data class Table(val headers: List<String>, val rows: List<List<String>>) : MdBlock
    data class Image(val alt: String, val url: String, val raw: String) : MdBlock
    data object Hr : MdBlock
}

private sealed interface MdInline {
    data class Text(val text: String) : MdInline
    data class Code(val text: String) : MdInline
    data class Link(val href: String, val children: List<MdInline>) : MdInline
    data class Citation(val id: String) : MdInline
    data class Image(val alt: String, val url: String, val raw: String) : MdInline
    data class Styled(
        val strong: Boolean,
        val emphasis: Boolean,
        val strike: Boolean,
        val children: List<MdInline>,
    ) : MdInline

    data object Break : MdInline
}

// ---------------------------------------------------------------------------
// Public rendering
// ---------------------------------------------------------------------------

@Composable
private fun MarkdownBlocks(
    blocks: List<MdBlock>,
    config: MarkdownInlineConfig,
    compact: Boolean,
    headingLevelStart: Int,
) {
    for (block in blocks) {
        MarkdownBlockView(
            block = block,
            config = config,
            compact = compact,
            headingLevelStart = headingLevelStart,
        )
    }
}

@Composable
private fun MarkdownBlockView(
    block: MdBlock,
    config: MarkdownInlineConfig,
    compact: Boolean,
    headingLevelStart: Int,
) {
    when (block) {
        is MdBlock.Heading -> {
            val level = (headingLevelStart + block.level - 1).coerceIn(1, 6)
            Heading(
                text = inlinePlainText(block.text, config),
                level = level,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        is MdBlock.Paragraph -> {
            MarkdownInlineText(
                text = block.text,
                modifier = Modifier.fillMaxWidth(),
                sources = config.sources,
                citationNumbers = config.citationNumbers,
                citationStyle = config.citationStyle,
                autolink = config.autolink,
                onLinkClick = config.onLinkClick,
            )
        }

        is MdBlock.Code -> {
            val language = block.language?.takeIf { it.isNotBlank() } ?: "plaintext"
            val linesCount = if (block.code.isEmpty()) 0 else block.code.count { it == '\n' } + 1
            val showsLanguage = language != "plaintext"
            CodeBlock(
                code = block.code,
                language = language,
                title = block.meta,
                hasLanguageLabel = true,
                isWrapped = true,
                size = if (compact) CodeBlockSize.Sm else CodeBlockSize.Md,
                isCollapsible = showsLanguage,
                collapsibleThreshold = 10,
            )
        }

        is MdBlock.ListBlock -> {
            MarkdownListView(
                block = block,
                config = config,
                compact = compact,
                headingLevelStart = headingLevelStart,
            )
        }

        is MdBlock.Quote -> {
            val innerGap = if (compact) MarkdownTokens.CompactBlockGap else MarkdownTokens.NestedGap
            Blockquote(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(innerGap)) {
                    MarkdownBlocks(
                        blocks = block.blocks,
                        config = config,
                        compact = compact,
                        headingLevelStart = headingLevelStart,
                    )
                }
            }
        }

        is MdBlock.Table -> {
            MarkdownTableView(
                block = block,
                config = config,
            )
        }

        is MdBlock.Image -> {
            MarkdownImageView(block = block)
        }

        MdBlock.Hr -> {
            Divider()
        }
    }
}

@Composable
private fun MarkdownInlineText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = C5Theme.typography.fromToken(MarkdownTokens.BodyStyle),
    color: Color = C5Theme.colorScheme.fromToken(MarkdownTokens.BodyColor),
    sources: Map<String, MarkdownSource> = emptyMap(),
    citationNumbers: Map<String, Int> = emptyMap(),
    citationStyle: MarkdownCitationStyle = MarkdownCitationStyle.Label,
    autolink: MarkdownAutolink = MarkdownAutolink.None,
    onLinkClick: ((String) -> Unit)? = null,
) {
    val uriHandler = LocalUriHandler.current
    val colors = MarkdownInlineColors(
        link = C5Theme.colorScheme.fromToken(MarkdownTokens.LinkColor),
        inlineCodeBackground = C5Theme.colorScheme.fromToken(MarkdownTokens.InlineCodeBackground),
        inlineCodeColor = C5Theme.colorScheme.fromToken(MarkdownTokens.InlineCodeColor),
        inlineCodeFontFamily = C5Theme.typography.code.fontFamily,
        citationLabel = C5Theme.colorScheme.fromToken(MarkdownTokens.CitationLabelColor),
        citationLabelBackground = C5Theme.colorScheme.fromToken(MarkdownTokens.CitationLabelBackground),
        citationNumber = C5Theme.colorScheme.fromToken(MarkdownTokens.CitationNumberColor),
        citationNumberBackground = C5Theme.colorScheme.fromToken(MarkdownTokens.CitationNumberBackground),
        citationFontSize = C5Theme.typography.fromToken(MarkdownTokens.CitationStyle).fontSize,
    )
    val annotated = remember(text, sources, citationNumbers, citationStyle, autolink, colors, onLinkClick, uriHandler) {
        buildInlineAnnotated(
            nodes = parseInline(text, sources, autolink),
            sources = sources,
            citationNumbers = citationNumbers,
            citationStyle = citationStyle,
            colors = colors,
            openUrl = { href ->
                if (onLinkClick != null) {
                    onLinkClick(href)
                } else if (isSafeMarkdownUrl(href)) {
                    try {
                        uriHandler.openUri(href)
                    } catch (_: Throwable) {
                    }
                }
            },
        )
    }
    BasicText(
        text = annotated,
        modifier = modifier,
        style = style.copy(color = color),
    )
}

@Composable
private fun MarkdownListView(
    block: MdBlock.ListBlock,
    config: MarkdownInlineConfig,
    compact: Boolean,
    headingLevelStart: Int,
) {
    val itemGap = if (compact) MarkdownTokens.CompactListGap else MarkdownTokens.ListGap
    val nestedGap = if (compact) MarkdownTokens.CompactNestedGap else MarkdownTokens.NestedGap
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(itemGap),
    ) {
        block.items.forEachIndexed { index, item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(min = MarkdownTokens.ListMarkerMinWidth)
                        .padding(
                            top = if (item.checked != null) MarkdownTokens.TaskMarkerTop else 0.dp,
                            end = MarkdownTokens.ListMarkerGap,
                        ),
                ) {
                    when {
                        item.checked != null -> MarkdownTaskMarker(checked = item.checked)
                        else -> Text(
                            text = if (block.ordered) "${block.startNumber + index}." else MarkdownTokens.ListBullet,
                            style = C5Theme.typography.fromToken(MarkdownTokens.BodyStyle),
                            color = C5Theme.colorScheme.fromToken(MarkdownTokens.MutedColor),
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(nestedGap),
                ) {
                    if (item.content.isNotEmpty()) {
                        MarkdownInlineText(
                            text = item.content,
                            modifier = Modifier.fillMaxWidth(),
                            sources = config.sources,
                            citationNumbers = config.citationNumbers,
                            citationStyle = config.citationStyle,
                            autolink = config.autolink,
                            onLinkClick = config.onLinkClick,
                        )
                    }
                    if (item.blocks.isNotEmpty()) {
                        MarkdownBlocks(
                            blocks = item.blocks,
                            config = config,
                            compact = compact,
                            headingLevelStart = headingLevelStart,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MarkdownTaskMarker(checked: Boolean) {
    val shape = C5Theme.shapes.fromToken(MarkdownTokens.TaskMarkerShape)
    val borderColor = C5Theme.colorScheme.fromToken(MarkdownTokens.TaskBorderColor)
    val background = if (checked) {
        C5Theme.colorScheme.fromToken(MarkdownTokens.TaskCheckedBackground)
    } else {
        Color.Transparent
    }
    Box(
        modifier = Modifier
            .size(MarkdownTokens.TaskMarkerSize)
            .clip(shape)
            .background(background, shape)
            .border(MarkdownTokens.TaskBorderWidth, borderColor, shape)
            .semantics {
                contentDescription = if (checked) "Checked" else "Unchecked"
            },
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(
                imageVector = C5Icons.Check,
                contentDescription = null,
                size = MarkdownTokens.TaskCheckIconSize,
                tint = C5Theme.colorScheme.fromToken(MarkdownTokens.TaskCheckColor),
            )
        }
    }
}

@Composable
private fun MarkdownTableView(
    block: MdBlock.Table,
    config: MarkdownInlineConfig,
) {
    val weights = remember(block) {
        val columns = block.headers.size
        val maxLengths = IntArray(columns)
        for (column in 0 until columns) {
            var maxLength = block.headers[column].length
            for (row in block.rows) {
                maxLength = maxOf(maxLength, row.getOrElse(column) { "" }.length)
            }
            maxLengths[column] = maxLength
                .coerceIn(1, MarkdownTokens.TableMaxColumnWeight.toInt())
        }
        maxLengths.map { it.toFloat() }
    }
    Table(modifier = Modifier.fillMaxWidth()) {
        TableHeader {
            TableRow {
                for (column in block.headers.indices) {
                    TableHeaderCell(
                        text = inlinePlainText(block.headers[column], config),
                        weight = weights.getOrElse(column) { MarkdownTokens.TableMinColumnWeight },
                    )
                }
            }
        }
        TableBody(count = block.rows.size) { rowIndex ->
            val row = block.rows[rowIndex]
            TableRow {
                for (column in block.headers.indices) {
                    TableCell(
                        text = inlinePlainText(row.getOrElse(column) { "" }, config),
                        weight = weights.getOrElse(column) { MarkdownTokens.TableMinColumnWeight },
                    )
                }
            }
        }
    }
}

@Composable
private fun MarkdownImageView(block: MdBlock.Image) {
    when {
        block.url.isBlank() -> {
            Text(
                text = "[${block.alt}]",
                modifier = Modifier.fillMaxWidth(),
                style = C5Theme.typography.fromToken(MarkdownTokens.ImageFallbackStyle),
                color = C5Theme.colorScheme.fromToken(MarkdownTokens.ImageColor),
            )
        }

        !isSafeMarkdownUrl(block.url) -> {
            Text(
                text = block.raw,
                modifier = Modifier.fillMaxWidth(),
                style = C5Theme.typography.fromToken(MarkdownTokens.ImageFallbackStyle),
                color = C5Theme.colorScheme.fromToken(MarkdownTokens.ImageColor),
            )
        }

        else -> {
            val shape = C5Theme.shapes.fromToken(MarkdownTokens.ImageShape)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(C5Theme.colorScheme.fromToken(MarkdownTokens.ImageBackground), shape)
                    .padding(MarkdownTokens.ImagePadding),
            ) {
                Text(
                    text = block.alt.ifBlank { block.url },
                    style = C5Theme.typography.fromToken(MarkdownTokens.ImageTextStyle),
                    color = C5Theme.colorScheme.fromToken(MarkdownTokens.ImageColor),
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Inline rendering
// ---------------------------------------------------------------------------

@OptIn(ExperimentalTextApi::class)
private fun buildInlineAnnotated(
    nodes: List<MdInline>,
    sources: Map<String, MarkdownSource>,
    citationNumbers: Map<String, Int>,
    citationStyle: MarkdownCitationStyle,
    colors: MarkdownInlineColors,
    openUrl: (String) -> Unit,
): AnnotatedString {
    val builder = AnnotatedString.Builder()

    fun appendNodes(list: List<MdInline>, target: AnnotatedString.Builder) {
        for (node in list) {
            when (node) {
                is MdInline.Text -> target.append(node.text)
                is MdInline.Break -> target.append('\n')
                is MdInline.Code -> {
                    target.pushStyle(
                        SpanStyle(
                            fontFamily = colors.inlineCodeFontFamily,
                            color = colors.inlineCodeColor,
                            background = colors.inlineCodeBackground,
                        ),
                    )
                    target.append(node.text)
                    target.pop()
                }

                is MdInline.Image -> {
                    when {
                        node.url.isBlank() -> target.append("[${node.alt}]")
                        !isSafeMarkdownUrl(node.url) -> target.append(node.raw)
                        else -> target.append(node.alt.ifBlank { node.url })
                    }
                }

                is MdInline.Citation -> {
                    val id = node.id
                    val source = sources[id]
                    val label = when (citationStyle) {
                        MarkdownCitationStyle.Number -> {
                            (citationNumbers[id] ?: 1).toString()
                        }

                        MarkdownCitationStyle.Label -> source?.title ?: id
                    }
                    val span = when (citationStyle) {
                        MarkdownCitationStyle.Number -> SpanStyle(
                            color = colors.citationNumber,
                            background = colors.citationNumberBackground,
                            fontWeight = FontWeight(MarkdownTokens.CitationWeight),
                            fontSize = colors.citationFontSize,
                        )

                        MarkdownCitationStyle.Label -> SpanStyle(
                            color = colors.citationLabel,
                            background = colors.citationLabelBackground,
                            fontWeight = FontWeight(MarkdownTokens.CitationWeight),
                            fontSize = colors.citationFontSize,
                        )
                    }
                    val href = source?.url?.takeIf { it.isNotBlank() && isSafeMarkdownUrl(it) }
                    if (href != null) {
                        val link = LinkAnnotation.Clickable(
                            tag = href,
                            styles = TextLinkStyles(style = span),
                            linkInteractionListener = object : LinkInteractionListener {
                                override fun onClick(link: LinkAnnotation) {
                                    openUrl(href)
                                }
                            },
                        )
                        target.withLink(link) { append(label) }
                    } else {
                        target.pushStyle(span)
                        target.append(label)
                        target.pop()
                    }
                }

                is MdInline.Link -> {
                    val href = node.href
                    if (isSafeMarkdownUrl(href)) {
                        val linkStyle = SpanStyle(
                            color = colors.link,
                            textDecoration = TextDecoration.Underline,
                        )
                        val link = LinkAnnotation.Clickable(
                            tag = href,
                            styles = TextLinkStyles(style = linkStyle),
                            linkInteractionListener = object : LinkInteractionListener {
                                override fun onClick(link: LinkAnnotation) {
                                    openUrl(href)
                                }
                            },
                        )
                        target.withLink(link) {
                            appendNodes(node.children, this)
                        }
                    } else {
                        appendNodes(node.children, target)
                    }
                }

                is MdInline.Styled -> {
                    val span = SpanStyle(
                        fontWeight = if (node.strong) FontWeight.Bold else null,
                        fontStyle = if (node.emphasis) FontStyle.Italic else null,
                        textDecoration = if (node.strike) TextDecoration.LineThrough else null,
                    )
                    target.pushStyle(span)
                    appendNodes(node.children, target)
                    target.pop()
                }
            }
        }
    }

    appendNodes(nodes, builder)
    return builder.toAnnotatedString()
}

private fun inlinePlainText(text: String, config: MarkdownInlineConfig): String {
    val nodes = parseInline(text, config.sources, config.autolink)
    return plainTextOf(nodes, config.sources, config.citationNumbers, config.citationStyle)
}

private fun plainTextOf(
    nodes: List<MdInline>,
    sources: Map<String, MarkdownSource>,
    citationNumbers: Map<String, Int>,
    citationStyle: MarkdownCitationStyle,
): String {
    val sb = StringBuilder()

    fun walk(list: List<MdInline>) {
        for (node in list) {
            when (node) {
                is MdInline.Text -> sb.append(node.text)
                is MdInline.Break -> sb.append('\n')
                is MdInline.Code -> sb.append(node.text)
                is MdInline.Image -> {
                    if (node.url.isBlank()) {
                        sb.append("[").append(node.alt).append("]")
                    } else if (!isSafeMarkdownUrl(node.url)) {
                        sb.append(node.raw)
                    } else {
                        sb.append(node.alt.ifBlank { node.url })
                    }
                }

                is MdInline.Citation -> {
                    when (citationStyle) {
                        MarkdownCitationStyle.Number -> sb.append(citationNumbers[node.id] ?: 1)
                        MarkdownCitationStyle.Label -> sb.append(sources[node.id]?.title ?: node.id)
                    }
                }

                is MdInline.Link -> walk(node.children)
                is MdInline.Styled -> walk(node.children)
            }
        }
    }

    walk(nodes)
    return sb.toString()
}

// ---------------------------------------------------------------------------
// Inline parsing
// ---------------------------------------------------------------------------

private data class InlineMatch<T>(val node: T, val end: Int)

private sealed interface MdDestination {
    data class Found(val url: String, val end: Int) : MdDestination
}

private fun parseInline(
    text: String,
    sources: Map<String, MarkdownSource>,
    autolink: MarkdownAutolink,
    depth: Int = 0,
): List<MdInline> {
    if (depth >= MARKDOWN_MAX_EMPHASIS_DEPTH) {
        return listOf(MdInline.Text(text))
    }
    val result = mutableListOf<MdInline>()
    val buffer = StringBuilder()

    fun flush() {
        if (buffer.isNotEmpty()) {
            result.add(MdInline.Text(buffer.toString()))
            buffer.clear()
        }
    }

    var i = 0
    val length = text.length
    while (i < length) {
        val ch = text[i]
        when {
            ch == '\\' && i + 1 < length && text[i + 1] in MARKDOWN_ESCAPABLE -> {
                buffer.append(text[i + 1])
                i += 2
            }

            ch == '\n' -> {
                flush()
                result.add(MdInline.Break)
                i++
            }

            ch == '`' -> {
                var run = 1
                while (i + run < length && text[i + run] == '`') run++
                val close = findClosingBackticks(text, i + run, run)
                if (close >= 0) {
                    flush()
                    var content = text.substring(i + run, close)
                    if (content.length >= 2 && content.startsWith(" ") && content.endsWith(" ") &&
                        content.any { it != ' ' }
                    ) {
                        content = content.substring(1, content.length - 1)
                    }
                    result.add(MdInline.Code(content))
                    i = close + run
                } else {
                    buffer.append(text, i, i + run)
                    i += run
                }
            }

            ch == '!' && i + 1 < length && text[i + 1] == '[' -> {
                val parsed = parseInlineImage(text, i, sources, autolink, depth)
                if (parsed != null) {
                    flush()
                    result.add(parsed.node)
                    i = parsed.end
                } else {
                    buffer.append(ch)
                    i++
                }
            }

            ch == '[' -> {
                val close = text.indexOf(']', i + 1)
                if (close > i + 1 && (close + 1 >= length || text[close + 1] != '(')) {
                    val id = text.substring(i + 1, close)
                    if (sources.containsKey(id)) {
                        flush()
                        result.add(MdInline.Citation(id))
                        i = close + 1
                        continue
                    }
                }
                val parsed = parseInlineLink(text, i, sources, autolink, depth)
                if (parsed != null) {
                    flush()
                    result.add(parsed.node)
                    i = parsed.end
                } else {
                    buffer.append(ch)
                    i++
                }
            }

            ch == '\u3010' -> {
                val close = text.indexOf('\u3011', i + 1)
                if (close > i + 1) {
                    val id = text.substring(i + 1, close)
                    if (sources.containsKey(id)) {
                        flush()
                        result.add(MdInline.Citation(id))
                        i = close + 1
                        continue
                    }
                }
                buffer.append(ch)
                i++
            }

            ch == '<' -> {
                val close = text.indexOf('>', i + 1)
                if (close > i + 1) {
                    val inner = text.substring(i + 1, close).trim()
                    if (inner.isNotEmpty() && isAutolinkTarget(inner)) {
                        val href = autolinkHref(inner)
                        if (isSafeMarkdownUrl(href)) {
                            flush()
                            result.add(
                                MdInline.Link(
                                    href = href,
                                    children = listOf(MdInline.Text(inner.removePrefix("mailto:"))),
                                ),
                            )
                            i = close + 1
                            continue
                        }
                    }
                }
                buffer.append(ch)
                i++
            }

            ch == '~' && i + 1 < length && text[i + 1] == '~' -> {
                val close = text.indexOf("~~", i + 2)
                if (close > i + 2) {
                    flush()
                    result.add(
                        MdInline.Styled(
                            strong = false,
                            emphasis = false,
                            strike = true,
                            children = parseInline(text.substring(i + 2, close), sources, autolink, depth + 1),
                        ),
                    )
                    i = close + 2
                } else {
                    buffer.append(ch)
                    i++
                }
            }

            ch == '*' || ch == '_' -> {
                val prev = if (i > 0) text[i - 1] else ' '
                val next = if (i + 1 < length) text[i + 1] else ' '
                val intraword = ch == '_' && (prev.isLetterOrDigit() || prev == '_')
                if (next.isWhitespace() || intraword) {
                    buffer.append(ch)
                    i++
                    continue
                }
                var run = 1
                while (i + run < length && text[i + run] == ch && run < 3) run++
                var matched = false
                var delimiter = run
                while (delimiter >= 1 && !matched) {
                    val close = findClosingEmphasis(text, i + delimiter, ch, delimiter)
                    if (close >= 0) {
                        val inner = parseInline(
                            text.substring(i + delimiter, close),
                            sources,
                            autolink,
                            depth + 1,
                        )
                        flush()
                        result.add(
                            MdInline.Styled(
                                strong = delimiter >= 2,
                                emphasis = delimiter == 1 || delimiter == 3,
                                strike = false,
                                children = inner,
                            ),
                        )
                        i = close + delimiter
                        matched = true
                    } else {
                        delimiter--
                    }
                }
                if (!matched) {
                    buffer.append(text, i, i + run)
                    i += run
                }
            }

            autolink == MarkdownAutolink.Gfm && isBareAutolinkStart(text, i) -> {
                val parsed = parseBareAutolink(text, i)
                if (parsed != null) {
                    flush()
                    result.add(parsed.node)
                    i = parsed.end
                } else {
                    buffer.append(ch)
                    i++
                }
            }

            else -> {
                buffer.append(ch)
                i++
            }
        }
    }
    flush()
    return result
}

private fun findClosingBackticks(text: String, from: Int, run: Int): Int {
    var j = from
    while (j < text.length) {
        if (text[j] == '`') {
            var r = 1
            while (j + r < text.length && text[j + r] == '`') r++
            if (r == run) return j
            j += r
        } else {
            j++
        }
    }
    return -1
}

private fun findClosingEmphasis(
    text: String,
    from: Int,
    ch: Char,
    needed: Int,
): Int {
    var j = from
    while (j < text.length) {
        val c = text[j]
        if (c == '\\') {
            j += 2
            continue
        }
        if (c == '`') {
            var run = 1
            while (j + run < text.length && text[j + run] == '`') run++
            val close = findClosingBackticks(text, j + run, run)
            j = if (close >= 0) close + run else j + run
            continue
        }
        if (c == ch) {
            var run = 1
            while (j + run < text.length && text[j + run] == ch) run++
            if (needed == 1) {
                if (run == 1 && j > from && !text[j - 1].isWhitespace()) {
                    val closingInWord = ch == '_' && j + 1 < text.length && text[j + 1].isLetterOrDigit()
                    if (!closingInWord) return j
                }
            } else if (run >= needed && j > from && !text[j - 1].isWhitespace()) {
                return j
            }
            j += run
        } else {
            j++
        }
    }
    return -1
}

private fun parseInlineImage(
    text: String,
    start: Int,
    sources: Map<String, MarkdownSource>,
    autolink: MarkdownAutolink,
    depth: Int,
): InlineMatch<MdInline>? {
    val closeBracket = findClosingBracket(text, start + 1)
    if (closeBracket < 0 || closeBracket + 1 >= text.length || text[closeBracket + 1] != '(') return null
    val destination = parseLinkDestination(text, closeBracket + 2) as? MdDestination.Found ?: return null
    val alt = text.substring(start + 2, closeBracket)
    val raw = text.substring(start, destination.end)
    return InlineMatch(MdInline.Image(alt = alt, url = destination.url, raw = raw), destination.end)
}

private fun parseInlineLink(
    text: String,
    start: Int,
    sources: Map<String, MarkdownSource>,
    autolink: MarkdownAutolink,
    depth: Int,
): InlineMatch<MdInline>? {
    val closeBracket = findClosingBracket(text, start)
    if (closeBracket < 0 || closeBracket + 1 >= text.length || text[closeBracket + 1] != '(') return null
    val destination = parseLinkDestination(text, closeBracket + 2) as? MdDestination.Found ?: return null
    val label = text.substring(start + 1, closeBracket)
    val children = parseInline(label, sources, autolink, depth + 1)
    return InlineMatch(MdInline.Link(href = destination.url, children = children), destination.end)
}

private fun findClosingBracket(text: String, start: Int): Int {
    var depth = 0
    var j = start
    while (j < text.length) {
        val c = text[j]
        when {
            c == '\\' -> j += 2
            c == '`' -> {
                var run = 1
                while (j + run < text.length && text[j + run] == '`') run++
                val close = findClosingBackticks(text, j + run, run)
                j = if (close >= 0) close + run else j + run
            }

            c == '[' -> {
                depth++
                j++
            }

            c == ']' -> {
                depth--
                if (depth == 0) return j
                j++
            }

            else -> j++
        }
    }
    return -1
}

private fun parseLinkDestination(text: String, start: Int): MdDestination? {
    var j = start
    while (j < text.length && text[j] == ' ') j++
    if (j < text.length && text[j] == '<') {
        val close = text.indexOf('>', j + 1)
        if (close < 0) return null
        val url = text.substring(j + 1, close)
        val end = findClosingParen(text, close + 1) ?: return null
        return MdDestination.Found(url, end + 1)
    }
    var k = j
    var parens = 0
    while (k < text.length) {
        val c = text[k]
        when {
            c == '\\' && k + 1 < text.length -> k += 2
            c == '(' -> {
                parens++
                k++
            }

            c == ')' -> {
                if (parens == 0) break
                parens--
                k++
            }

            c.isWhitespace() -> break
            else -> k++
        }
    }
    val url = text.substring(j, k).replace("\\(", "(").replace("\\)", ")")
    val end = findClosingParen(text, k) ?: return null
    return MdDestination.Found(url, end + 1)
}

private fun findClosingParen(text: String, from: Int): Int? {
    var depth = 0
    var quote: Char? = null
    var j = from
    while (j < text.length) {
        val c = text[j]
        when {
            c == '\\' && j + 1 < text.length -> {
                j += 2
                continue
            }

            quote != null -> {
                if (c == quote) quote = null
            }

            c == '"' || c == '\'' -> quote = c
            c == '(' -> depth++
            c == ')' -> {
                if (depth == 0) return j
                depth--
            }
        }
        j++
    }
    return null
}

private fun isAutolinkTarget(inner: String): Boolean {
    if (inner.any { it.isWhitespace() || it == '<' }) return false
    if (MD_URI_SCHEME_RE.containsMatchIn(inner)) return true
    return MD_EMAIL_RE.matches(inner)
}

private fun autolinkHref(inner: String): String =
    if (MD_URI_SCHEME_RE.containsMatchIn(inner)) inner else "mailto:$inner"

private fun isBareAutolinkStart(text: String, index: Int): Boolean {
    if (index > 0) {
        val prev = text[index - 1]
        if (prev.isLetterOrDigit() || prev == '_' || prev == '/' || prev == '@') return false
    }
    val remaining = text.substring(index)
    return MD_BARE_URL_RE.containsMatchIn(remaining) || MD_BARE_EMAIL_RE.containsMatchIn(remaining)
}

private fun parseBareAutolink(text: String, index: Int): InlineMatch<MdInline>? {
    val remaining = text.substring(index)
    val urlMatch = MD_BARE_URL_RE.find(remaining)
    if (urlMatch != null && urlMatch.range.first == 0) {
        var url = urlMatch.value
        url = trimTrailingUrlPunctuation(url)
        if (url.length > "https://".length) {
            return InlineMatch(
                MdInline.Link(href = url, children = listOf(MdInline.Text(url))),
                index + url.length,
            )
        }
    }
    val emailMatch = MD_BARE_EMAIL_RE.find(remaining)
    if (emailMatch != null && emailMatch.range.first == 0) {
        val email = emailMatch.value
        return InlineMatch(
            MdInline.Link(href = "mailto:$email", children = listOf(MdInline.Text(email))),
            index + email.length,
        )
    }
    return null
}

private fun trimTrailingUrlPunctuation(url: String): String {
    var end = url.length
    while (end > 0) {
        val c = url[end - 1]
        when {
            c in ".,:;!?'\"" -> end--
            c == ')' -> {
                val opens = url.substring(0, end).count { it == '(' }
                val closes = url.substring(0, end).count { it == ')' }
                if (closes > opens) end-- else break
            }

            else -> break
        }
    }
    return url.substring(0, end)
}

// ---------------------------------------------------------------------------
// URL safety
// ---------------------------------------------------------------------------

private fun isSafeMarkdownUrl(url: String): Boolean {
    val normalized = url.replace(MD_CONTROL_CHARS_RE, "").trim()
    if (normalized.isEmpty()) return false
    val comparable = normalized.lowercase().replace(MD_SCHEME_SPACES_RE, "$1")
    return !(
        comparable.startsWith("javascript:") ||
            comparable.startsWith("vbscript:") ||
            comparable.startsWith("data:text/html") ||
            (comparable.startsWith("data:") && !comparable.startsWith("data:image/"))
        )
}

// ---------------------------------------------------------------------------
// Citation numbering
// ---------------------------------------------------------------------------

private fun citationNumbersFor(
    blocks: List<MdBlock>,
    sources: Map<String, MarkdownSource>,
    autolink: MarkdownAutolink,
): Map<String, Int> {
    if (sources.isEmpty()) return emptyMap()
    val numbers = LinkedHashMap<String, Int>()
    val counter = intArrayOf(1)

    fun visitInline(text: String) {
        collectInlineCitations(parseInline(text, sources, autolink), numbers, counter)
    }

    fun visitBlocks(list: List<MdBlock>) {
        for (block in list) {
            when (block) {
                is MdBlock.Heading -> visitInline(block.text)
                is MdBlock.Paragraph -> visitInline(block.text)
                is MdBlock.Quote -> visitBlocks(block.blocks)
                is MdBlock.ListBlock -> {
                    for (item in block.items) {
                        visitInline(item.content)
                        visitBlocks(item.blocks)
                    }
                }

                is MdBlock.Table -> {
                    for (header in block.headers) visitInline(header)
                    for (row in block.rows) {
                        for (cell in row) visitInline(cell)
                    }
                }

                else -> Unit
            }
        }
    }

    visitBlocks(blocks)
    return numbers
}

private fun collectInlineCitations(
    nodes: List<MdInline>,
    numbers: MutableMap<String, Int>,
    counter: IntArray,
) {
    for (node in nodes) {
        when (node) {
            is MdInline.Citation -> {
                if (!numbers.containsKey(node.id)) {
                    numbers[node.id] = counter[0]
                    counter[0] = counter[0] + 1
                }
            }

            is MdInline.Link -> collectInlineCitations(node.children, numbers, counter)
            is MdInline.Styled -> collectInlineCitations(node.children, numbers, counter)
            else -> Unit
        }
    }
}

// ---------------------------------------------------------------------------
// Block parsing
// ---------------------------------------------------------------------------

private fun parseMarkdownBlocks(markdown: String): List<MdBlock> {
    val normalized = markdown.replace("\r\n", "\n").replace('\r', '\n')
    if (normalized.isBlank()) return emptyList()
    val lines = normalized.split("\n")
    return parseBlocks(lines, 0, lines.size)
}

private fun parseBlocks(lines: List<String>, from: Int, to: Int): List<MdBlock> {
    val blocks = mutableListOf<MdBlock>()
    var i = from
    while (i < to) {
        val line = lines[i]
        if (line.isBlank()) {
            i++
            continue
        }
        val trimmedStart = line.trimStart()
        val indent = line.length - trimmedStart.length

        // Fenced code block
        val fence = if (indent <= 3) MD_FENCE_RE.matchEntire(trimmedStart) else null
        if (fence != null) {
            val fenceRun = fence.groupValues[1]
            val fenceChar = fenceRun[0]
            val fenceLength = fenceRun.length
            val info = fence.groupValues[2].trim()
            var language: String? = null
            var meta: String? = null
            if (info.isNotEmpty()) {
                val parts = info.split(Regex("\\s+"), limit = 2)
                language = parts[0].takeIf { it.isNotBlank() }
                meta = parts.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }
            }
            var j = i + 1
            while (j < to) {
                val candidate = lines[j].trim()
                val isClosing = candidate.length >= fenceLength &&
                    candidate.all { it == fenceChar }
                if (isClosing) break
                j++
            }
            val codeLines = lines.subList(i + 1, minOf(j, to))
            blocks.add(MdBlock.Code(language = language, meta = meta, code = codeLines.joinToString("\n")))
            i = if (j < to) j + 1 else to
            continue
        }

        // ATX heading
        if (indent <= 3) {
            val heading = MD_ATX_HEADING_RE.matchEntire(trimmedStart)
            if (heading != null) {
                val level = heading.groupValues[1].length
                val raw = heading.groupValues[2]
                val text = raw.trimEnd().replace(MD_CLOSING_HASHES_RE, "").trim()
                blocks.add(MdBlock.Heading(level = level, text = text))
                i++
                continue
            }
        }

        // Thematic break
        if (indent <= 3 && MD_HR_RE.matches(trimmedStart)) {
            blocks.add(MdBlock.Hr)
            i++
            continue
        }

        // Blockquote
        if (indent <= 3 && trimmedStart.startsWith(">")) {
            val quoteLines = mutableListOf<String>()
            while (i < to) {
                val quoteLine = lines[i]
                val quoteTrimmed = quoteLine.trimStart()
                if (quoteTrimmed.startsWith(">")) {
                    var content = quoteTrimmed.substring(1)
                    if (content.startsWith(" ")) content = content.substring(1)
                    quoteLines.add(content)
                    i++
                } else if (quoteTrimmed.isBlank() && i + 1 < to &&
                    lines[i + 1].trimStart().startsWith(">")
                ) {
                    quoteLines.add("")
                    i++
                } else {
                    break
                }
            }
            blocks.add(MdBlock.Quote(parseBlocks(quoteLines, 0, quoteLines.size)))
            continue
        }

        // Table
        if (i + 1 < to && looksLikeTableHeader(lines[i], lines[i + 1])) {
            val headers = splitTableRow(lines[i])
            val rows = mutableListOf<List<String>>()
            var j = i + 2
            while (j < to) {
                val rowLine = lines[j]
                if (rowLine.isBlank() || !rowLine.contains('|')) break
                rows.add(splitTableRow(rowLine))
                j++
            }
            blocks.add(MdBlock.Table(headers = headers, rows = rows))
            i = j
            continue
        }

        // List
        if (indent <= 3 && matchListMarker(trimmedStart) != null) {
            val (listBlock, nextIndex) = parseListBlock(lines, i, to, indent)
            blocks.add(listBlock)
            i = if (nextIndex <= i) i + 1 else nextIndex
            continue
        }

        // Standalone image block
        if (indent <= 3) {
            val image = parseBlockImage(trimmedStart)
            if (image != null) {
                blocks.add(image)
                i++
                continue
            }
        }

        // Setext heading
        if (indent <= 3 && i + 1 < to) {
            val underline = MD_SETEXT_RE.matchEntire(lines[i + 1])
            if (underline != null) {
                val level = if (underline.groupValues[1].startsWith("=")) 1 else 2
                blocks.add(MdBlock.Heading(level = level, text = trimmedStart.trim()))
                i += 2
                continue
            }
        }

        // Paragraph
        val paragraphLines = mutableListOf<String>()
        while (i < to) {
            val paragraphLine = lines[i]
            if (paragraphLine.isBlank()) break
            if (paragraphLines.isNotEmpty() && isBlockStartAt(lines, i, to)) break
            paragraphLines.add(paragraphLine)
            i++
        }
        blocks.add(MdBlock.Paragraph(joinParagraphLines(paragraphLines)))
    }
    return blocks
}

private fun joinParagraphLines(rawLines: List<String>): String {
    val sb = StringBuilder()
    for (index in rawLines.indices) {
        val raw = rawLines[index]
        val trimmed = raw.trim()
        val hardBreak = raw.endsWith("  ", ignoreCase = false) || trimmed.endsWith("\\")
        val text = if (hardBreak) trimmed.removeSuffix("\\").trimEnd() else trimmed
        sb.append(text)
        if (index != rawLines.lastIndex) {
            sb.append(if (hardBreak) '\n' else ' ')
        }
    }
    return sb.toString()
}

private data class ListMarker(val marker: String, val rest: String)

private fun matchListMarker(trimmed: String): ListMarker? {
    val match = MD_LIST_MARKER_RE.matchEntire(trimmed) ?: return null
    return ListMarker(marker = match.groupValues[1], rest = match.groupValues[2])
}

private fun parseListBlock(
    lines: List<String>,
    start: Int,
    end: Int,
    baseIndent: Int,
): Pair<MdBlock.ListBlock, Int> {
    val firstMarker = matchListMarker(lines[start].trimStart()) ?: return MdBlock.ListBlock(
        ordered = false,
        startNumber = 1,
        items = emptyList(),
    ) to start + 1
    val ordered = firstMarker.marker.first().isDigit()
    val startNumber = if (ordered) {
        firstMarker.marker.dropLast(1).toIntOrNull() ?: 1
    } else {
        1
    }
    val items = mutableListOf<MdBlock.ListItem>()
    var i = start
    while (i < end) {
        val raw = lines[i]
        val trimmed = raw.trimStart()
        val indent = raw.length - trimmed.length
        if (trimmed.isBlank() || indent != baseIndent) break
        val marker = matchListMarker(trimmed) ?: break
        if (marker.marker.first().isDigit() != ordered) break

        val task = MD_TASK_RE.matchEntire(marker.rest)
        val checked = when {
            task == null -> null
            task.groupValues[1].equals("x", ignoreCase = true) -> true
            else -> false
        }
        val firstText = if (task != null) task.groupValues[2] else marker.rest
        val itemText = mutableListOf(firstText)
        val childLines = mutableListOf<String>()

        var j = i + 1
        while (j < end) {
            val lineRaw = lines[j]
            val lineTrimmed = lineRaw.trimStart()
            val lineIndent = lineRaw.length - lineTrimmed.length
            if (lineTrimmed.isBlank()) {
                var k = j + 1
                while (k < end && lines[k].isBlank()) k++
                if (k < end && (lines[k].length - lines[k].trimStart().length) > baseIndent) {
                    j = k
                    continue
                }
                break
            }
            if (lineIndent > baseIndent) {
                val nested = matchListMarker(lineTrimmed)
                if (nested != null) {
                    childLines.add(lineTrimmed)
                } else if (childLines.isEmpty()) {
                    itemText.add(lineTrimmed)
                } else {
                    childLines.add(lineTrimmed)
                }
                j++
                continue
            }
            val nextMarker = matchListMarker(lineTrimmed)
            if (nextMarker != null) break
            if (isBlockStartAt(lines, j, end)) break
            itemText.add(lineTrimmed)
            j++
        }

        val content = itemText.joinToString(" ").trim()
        val children = if (childLines.isEmpty()) {
            emptyList()
        } else {
            parseBlocks(childLines, 0, childLines.size)
        }
        items.add(MdBlock.ListItem(content = content, checked = checked, blocks = children))
        i = j

        if (i < end && lines[i].isBlank()) {
            var k = i
            while (k < end && lines[k].isBlank()) k++
            if (k < end) {
                val nextTrimmed = lines[k].trimStart()
                val nextIndent = lines[k].length - nextTrimmed.length
                val nextMarker = matchListMarker(nextTrimmed)
                if (nextIndent == baseIndent && nextMarker != null &&
                    nextMarker.marker.first().isDigit() == ordered
                ) {
                    i = k
                    continue
                }
            }
            break
        }
    }
    return MdBlock.ListBlock(ordered = ordered, startNumber = startNumber, items = items) to i
}

private fun isBlockStartAt(lines: List<String>, index: Int, end: Int): Boolean {
    val raw = lines[index]
    val trimmed = raw.trimStart()
    val indent = raw.length - trimmed.length
    if (indent > 3) return false
    if (MD_FENCE_RE.matchEntire(trimmed) != null) return true
    if (MD_ATX_HEADING_RE.matchEntire(trimmed) != null) return true
    if (MD_HR_RE.matches(trimmed)) return true
    if (trimmed.startsWith(">")) return true
    if (matchListMarker(trimmed) != null) return true
    if (parseBlockImage(trimmed) != null) return true
    if (index + 1 < end && looksLikeTableHeader(lines[index], lines[index + 1])) return true
    return false
}

private fun parseBlockImage(trimmed: String): MdBlock.Image? {
    val match = MD_BLOCK_IMAGE_RE.matchEntire(trimmed) ?: return null
    val alt = match.groupValues[1]
    var url = match.groupValues[2]
    if (url.startsWith("<") && url.endsWith(">")) {
        url = url.substring(1, url.length - 1)
    }
    return MdBlock.Image(alt = alt, url = url, raw = trimmed)
}

private fun looksLikeTableHeader(headerLine: String, delimiterLine: String): Boolean {
    if (!headerLine.contains('|')) return false
    val headerCells = splitTableRow(headerLine)
    val delimiterCells = splitTableRow(delimiterLine)
    if (headerCells.isEmpty() || headerCells.size != delimiterCells.size) return false
    return delimiterCells.all { MD_TABLE_DELIM_RE.matches(it) }
}

private fun splitTableRow(line: String): List<String> {
    var text = line.trim()
    if (text.startsWith("|")) text = text.substring(1)
    if (text.endsWith("|") && !text.endsWith("\\|")) text = text.substring(0, text.length - 1)
    val cells = mutableListOf<String>()
    val current = StringBuilder()
    var i = 0
    while (i < text.length) {
        val c = text[i]
        if (c == '\\' && i + 1 < text.length && text[i + 1] == '|') {
            current.append('|')
            i += 2
            continue
        }
        if (c == '|') {
            cells.add(current.toString().trim())
            current.clear()
            i++
            continue
        }
        current.append(c)
        i++
    }
    cells.add(current.toString().trim())
    return cells
}
