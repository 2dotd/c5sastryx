package io.c5s.astryx

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.CodeDiffTokens

/** Layout of [CodeDiff] hunks. */
public enum class CodeDiffViewMode {
    Unified,
    Split,
}

/** How changed lines are marked beside their code. */
public enum class CodeDiffChangeIndicator {
    Classic,
    Bars,
    None,
}

/** Inline emphasis applied to the changed part of a replaced line pair. */
public enum class CodeDiffInlineHighlight {
    Word,
    Char,
    None,
}

/** Which file version a [CodeDiffLineRef] points at. */
public enum class CodeDiffSide {
    Old,
    New,
}

/** Identifies one line in a [CodeDiff], stable across unified and split views. */
public data class CodeDiffLineRef(
    val side: CodeDiffSide,
    val lineNumber: Int,
)

/** The file content to diff: two versions, or one file's unified patch. */
public sealed interface CodeDiffSource {
    public data class Versions(
        val before: String?,
        val after: String?,
        val path: String? = null,
        val oldPath: String? = null,
        val contextLines: Int = 3,
    ) : CodeDiffSource

    public data class Patch(
        val patch: String,
        val path: String? = null,
        val oldPath: String? = null,
    ) : CodeDiffSource
}

private enum class DiffKind {
    Context,
    Added,
    Removed,
}

private enum class FileStatus {
    Added,
    Deleted,
    Renamed,
}

private data class DiffLine(
    val kind: DiffKind,
    val oldNumber: Int?,
    val newNumber: Int?,
    val text: String,
)

private data class DiffHunk(
    val header: String,
    val lines: List<DiffLine>,
)

private data class ParsedDiff(
    val path: String?,
    val oldPath: String?,
    val status: FileStatus?,
    val hunks: List<DiffHunk>,
    val isBinary: Boolean,
    val addedCount: Int,
    val removedCount: Int,
)

private data class EditOp(
    val kind: DiffKind,
    val text: String,
)

private data class SplitRow(
    val old: DiffLine?,
    val new: DiffLine?,
)

private val HunkHeaderRegex = Regex("^@@ -(\\d+)(?:,(\\d+))? \\+(\\d+)(?:,(\\d+))? @@.*$")

/**
 * Read-only diff of one file with a file header (path, Added/Deleted/Renamed token, +/− line
 * counts, [endContent]), hunks in unified or split view, optional line-number gutters, change
 * indicators, inline emphasis of replaced line pairs, line annotations and line-number clicks.
 */
@Composable
public fun CodeDiff(
    source: CodeDiffSource,
    modifier: Modifier = Modifier,
    viewMode: CodeDiffViewMode = CodeDiffViewMode.Unified,
    language: String? = null,
    hasLineNumbers: Boolean = true,
    isWrapped: Boolean = false,
    changeIndicator: CodeDiffChangeIndicator = CodeDiffChangeIndicator.Classic,
    inlineHighlight: CodeDiffInlineHighlight = CodeDiffInlineHighlight.Word,
    hasChangeBackground: Boolean = true,
    collapsible: Boolean = true,
    endContent: (@Composable () -> Unit)? = null,
    renderLineAnnotation: (@Composable (CodeDiffLineRef) -> Unit)? = null,
    onLineNumberClick: ((CodeDiffLineRef) -> Unit)? = null,
    maxHeight: Dp? = null,
) {
    val parsed = remember(source) { parseSource(source) }
    val displayPath = parsed.path ?: parsed.oldPath
    val isRenamed = parsed.status == FileStatus.Renamed &&
        parsed.oldPath != null && parsed.path != null && parsed.oldPath != parsed.path
    val pathText = if (isRenamed) "${parsed.oldPath} → ${parsed.path}" else displayPath
    val canCollapse = collapsible && pathText != null
    var isOpen by remember(pathText) { mutableStateOf(true) }

    val background = C5Theme.colorScheme.fromToken(CodeDiffTokens.Background)
    val borderColor = C5Theme.colorScheme.fromToken(CodeDiffTokens.BorderColor)
    val shape = C5Theme.shapes.fromToken(CodeDiffTokens.ContainerShape)

    Surface(
        modifier = modifier,
        shape = shape,
        color = background,
        border = BorderStroke(CodeDiffTokens.BorderWidth, borderColor),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (pathText != null || endContent != null) {
                CodeDiffHeader(
                    pathText = pathText,
                    status = parsed.status,
                    addedCount = parsed.addedCount,
                    removedCount = parsed.removedCount,
                    canCollapse = canCollapse,
                    isOpen = isOpen,
                    onToggle = { isOpen = !isOpen },
                    hasDivider = isOpen,
                    endContent = endContent,
                )
            }
            if (isOpen) {
                when {
                    parsed.isBinary -> CodeDiffMessage("Binary file not shown")
                    parsed.hunks.isEmpty() -> CodeDiffMessage("No changes")
                    else -> {
                        val highlightRanges = remember(parsed, inlineHighlight) {
                            parsed.hunks.map { hunk -> inlineRanges(hunk, inlineHighlight) }
                        }
                        val maxDigits = remember(parsed) {
                            parsed.hunks.flatMap { it.lines }
                                .flatMap { listOfNotNull(it.oldNumber, it.newNumber) }
                                .maxOrNull()
                                ?.toString()
                                ?.length
                                ?: 1
                        }
                        val gutterWidth = CodeDiffTokens.GutterCharWidth * maxDigits.coerceAtLeast(1)
                        if (viewMode == CodeDiffViewMode.Split) {
                            CodeDiffSplitBody(
                                hunks = parsed.hunks,
                                highlightRanges = highlightRanges,
                                hasLineNumbers = hasLineNumbers,
                                isWrapped = isWrapped,
                                changeIndicator = changeIndicator,
                                hasChangeBackground = hasChangeBackground,
                                inlineHighlight = inlineHighlight,
                                gutterWidth = gutterWidth,
                                maxHeight = maxHeight,
                                renderLineAnnotation = renderLineAnnotation,
                                onLineNumberClick = onLineNumberClick,
                            )
                        } else {
                            CodeDiffUnifiedBody(
                                hunks = parsed.hunks,
                                highlightRanges = highlightRanges,
                                hasLineNumbers = hasLineNumbers,
                                isWrapped = isWrapped,
                                changeIndicator = changeIndicator,
                                hasChangeBackground = hasChangeBackground,
                                gutterWidth = gutterWidth,
                                maxHeight = maxHeight,
                                renderLineAnnotation = renderLineAnnotation,
                                onLineNumberClick = onLineNumberClick,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CodeDiffHeader(
    pathText: String?,
    status: FileStatus?,
    addedCount: Int,
    removedCount: Int,
    canCollapse: Boolean,
    isOpen: Boolean,
    onToggle: () -> Unit,
    hasDivider: Boolean,
    endContent: (@Composable () -> Unit)?,
) {
    val borderColor = C5Theme.colorScheme.fromToken(CodeDiffTokens.BorderColor)
    val pathColor = C5Theme.colorScheme.fromToken(CodeDiffTokens.PathColor)
    val pathStyle = C5Theme.typography.fromToken(CodeDiffTokens.PathStyle).copy(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight(CodeDiffTokens.PathWeight),
    )
    val statusColor = when (status) {
        FileStatus.Added -> C5Theme.colorScheme.fromToken(CodeDiffTokens.StatusAddedColor)
        FileStatus.Deleted -> C5Theme.colorScheme.fromToken(CodeDiffTokens.StatusDeletedColor)
        FileStatus.Renamed -> C5Theme.colorScheme.fromToken(CodeDiffTokens.StatusRenamedColor)
        null -> pathColor
    }
    val statusLabel = when (status) {
        FileStatus.Added -> "Added"
        FileStatus.Deleted -> "Deleted"
        FileStatus.Renamed -> "Renamed"
        null -> null
    }
    val statusStyle = C5Theme.typography.fromToken(CodeDiffTokens.StatusStyle).copy(
        fontWeight = FontWeight(CodeDiffTokens.StatusWeight),
    )
    val addedColor = C5Theme.colorScheme.fromToken(CodeDiffTokens.AddedStatColor)
    val removedColor = C5Theme.colorScheme.fromToken(CodeDiffTokens.RemovedStatColor)
    val chevronTint = C5Theme.colorScheme.fromToken(CodeDiffTokens.LineNumberColor)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (hasDivider) {
                    Modifier.drawBehind {
                        drawRect(
                            color = borderColor,
                            topLeft = Offset(0f, size.height - CodeDiffTokens.BorderWidth.toPx()),
                            size = Size(size.width, CodeDiffTokens.BorderWidth.toPx()),
                        )
                    }
                } else {
                    Modifier
                },
            )
            .padding(
                horizontal = CodeDiffTokens.HeaderPaddingInline,
                vertical = CodeDiffTokens.HeaderPaddingBlock,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CodeDiffTokens.HeaderGap),
    ) {
        Row(
            modifier = Modifier
                .weight(1f, fill = false)
                .then(
                    if (canCollapse) {
                        Modifier
                            .clickable(role = Role.Button, onClick = onToggle)
                            .semantics {
                                stateDescription = if (isOpen) "Expanded" else "Collapsed"
                            }
                    } else {
                        Modifier
                    },
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CodeDiffTokens.HeaderGap),
        ) {
            if (canCollapse) {
                Icon(
                    imageVector = if (isOpen) C5Icons.ChevronDown else C5Icons.ChevronRight,
                    contentDescription = null,
                    size = CodeDiffTokens.ChevronSize,
                    tint = chevronTint,
                )
            }
            if (pathText != null) {
                Text(
                    text = pathText,
                    style = pathStyle,
                    color = pathColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (statusLabel != null) {
            Text(text = statusLabel, style = statusStyle, color = statusColor, maxLines = 1)
        }
        if (addedCount > 0 || removedCount > 0) {
            val addedStyle = C5Theme.typography.fromToken(CodeDiffTokens.StatusStyle).copy(
                fontFamily = FontFamily.Monospace,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(CodeDiffTokens.HeaderGap)) {
                Text(
                    text = "+$addedCount",
                    style = addedStyle,
                    color = addedColor,
                    maxLines = 1,
                )
                Text(
                    text = "−$removedCount",
                    style = addedStyle,
                    color = removedColor,
                    maxLines = 1,
                )
            }
            VisuallyHidden {
                Text("$addedCount lines added, $removedCount lines removed")
            }
        }
        endContent?.invoke()
    }
}

@Composable
private fun CodeDiffMessage(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(
            horizontal = CodeDiffTokens.MessagePaddingInline,
            vertical = CodeDiffTokens.MessagePaddingBlock,
        ),
        style = C5Theme.typography.fromToken(CodeDiffTokens.MessageStyle),
        color = C5Theme.colorScheme.fromToken(CodeDiffTokens.MessageColor),
    )
}

@Composable
private fun CodeDiffUnifiedBody(
    hunks: List<DiffHunk>,
    highlightRanges: List<Map<Int, IntRange>>,
    hasLineNumbers: Boolean,
    isWrapped: Boolean,
    changeIndicator: CodeDiffChangeIndicator,
    hasChangeBackground: Boolean,
    gutterWidth: Dp,
    maxHeight: Dp?,
    renderLineAnnotation: (@Composable (CodeDiffLineRef) -> Unit)?,
    onLineNumberClick: ((CodeDiffLineRef) -> Unit)?,
) {
    val scrollModifier = if (maxHeight != null) {
        Modifier.heightIn(max = maxHeight).verticalScroll(rememberScrollState())
    } else {
        Modifier
    }
    Box(modifier = scrollModifier) {
        Box(modifier = if (isWrapped) Modifier.fillMaxWidth() else Modifier.horizontalScroll(rememberScrollState())) {
            Column(
                modifier = Modifier
                    .then(if (isWrapped) Modifier.fillMaxWidth() else Modifier.width(IntrinsicSize.Max)),
            ) {
                hunks.forEachIndexed { hunkIndex, hunk ->
                    CodeDiffHunkHeader(hunk.header)
                    hunk.lines.forEachIndexed { lineIndex, line ->
                        val emphasis = highlightRanges[hunkIndex][lineIndex]
                        CodeDiffLineRow(
                            line = line,
                            emphasis = emphasis,
                            hasLineNumbers = hasLineNumbers,
                            isWrapped = isWrapped,
                            changeIndicator = changeIndicator,
                            hasChangeBackground = hasChangeBackground,
                            gutterWidth = gutterWidth,
                            onLineNumberClick = onLineNumberClick,
                        )
                        val ref = lineRef(line)
                        if (ref != null && renderLineAnnotation != null) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                renderLineAnnotation(ref)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CodeDiffSplitBody(
    hunks: List<DiffHunk>,
    highlightRanges: List<Map<Int, IntRange>>,
    hasLineNumbers: Boolean,
    isWrapped: Boolean,
    changeIndicator: CodeDiffChangeIndicator,
    hasChangeBackground: Boolean,
    inlineHighlight: CodeDiffInlineHighlight,
    gutterWidth: Dp,
    maxHeight: Dp?,
    renderLineAnnotation: (@Composable (CodeDiffLineRef) -> Unit)?,
    onLineNumberClick: ((CodeDiffLineRef) -> Unit)?,
) {
    val scrollModifier = if (maxHeight != null) {
        Modifier.heightIn(max = maxHeight).verticalScroll(rememberScrollState())
    } else {
        Modifier
    }
    val dividerColor = C5Theme.colorScheme.fromToken(CodeDiffTokens.SplitDividerColor)
    val inlineBg = C5Theme.colorScheme.fromToken(CodeDiffTokens.InlineHighlightBackground)
    Box(modifier = scrollModifier) {
        Box(modifier = if (isWrapped) Modifier.fillMaxWidth() else Modifier.horizontalScroll(rememberScrollState())) {
            Column(modifier = Modifier.fillMaxWidth()) {
                hunks.forEachIndexed { hunkIndex, hunk ->
                    CodeDiffHunkHeader(hunk.header)
                    splitRowsFor(hunk.lines).forEach { row ->
                        val oldEmphasis = if (row.old != null && row.new != null && row.old.kind == DiffKind.Removed) {
                            changedRanges(row.old.text, row.new.text, inlineHighlight, inlineBg).first
                        } else {
                            null
                        }
                        val newEmphasis = if (row.old != null && row.new != null && row.old.kind == DiffKind.Removed) {
                            changedRanges(row.old.text, row.new.text, inlineHighlight, inlineBg).second
                        } else {
                            null
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                if (row.old != null) {
                                    CodeDiffLineRow(
                                        line = row.old,
                                        emphasis = oldEmphasis,
                                        hasLineNumbers = hasLineNumbers,
                                        isWrapped = isWrapped,
                                        changeIndicator = changeIndicator,
                                        hasChangeBackground = hasChangeBackground,
                                        gutterWidth = gutterWidth,
                                        onLineNumberClick = onLineNumberClick,
                                        emphasizedRangeOverride = oldEmphasis,
                                    )
                                } else {
                                    Spacer(modifier = Modifier.fillMaxWidth())
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .width(CodeDiffTokens.BorderWidth)
                                    .fillMaxHeight()
                                    .background(dividerColor),
                            )
                            Box(modifier = Modifier.weight(1f)) {
                                if (row.new != null) {
                                    CodeDiffLineRow(
                                        line = row.new,
                                        emphasis = newEmphasis,
                                        hasLineNumbers = hasLineNumbers,
                                        isWrapped = isWrapped,
                                        changeIndicator = changeIndicator,
                                        hasChangeBackground = hasChangeBackground,
                                        gutterWidth = gutterWidth,
                                        onLineNumberClick = onLineNumberClick,
                                        emphasizedRangeOverride = newEmphasis,
                                    )
                                } else {
                                    Spacer(modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }
                        val oldRef = row.old?.let { lineRef(it) }
                        val newRef = row.new?.let { lineRef(it) }
                        if (renderLineAnnotation != null) {
                            if (oldRef != null) {
                                Box(modifier = Modifier.fillMaxWidth()) { renderLineAnnotation(oldRef) }
                            }
                            if (newRef != null && newRef != oldRef) {
                                Box(modifier = Modifier.fillMaxWidth()) { renderLineAnnotation(newRef) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CodeDiffHunkHeader(header: String) {
    val background = C5Theme.colorScheme.fromToken(CodeDiffTokens.HunkBackground)
    val textColor = C5Theme.colorScheme.fromToken(CodeDiffTokens.HunkTextColor)
    val style = C5Theme.typography.fromToken(CodeDiffTokens.BodyStyle)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
            .padding(
                horizontal = CodeDiffTokens.HunkPaddingInline,
                vertical = CodeDiffTokens.HunkPaddingBlock,
            ),
    ) {
        Text(
            text = header,
            style = style,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            softWrap = false,
        )
    }
}

@Composable
private fun CodeDiffLineRow(
    line: DiffLine,
    emphasis: IntRange?,
    hasLineNumbers: Boolean,
    isWrapped: Boolean,
    changeIndicator: CodeDiffChangeIndicator,
    hasChangeBackground: Boolean,
    gutterWidth: Dp,
    onLineNumberClick: ((CodeDiffLineRef) -> Unit)?,
    emphasizedRangeOverride: IntRange? = null,
) {
    val bodyColor = C5Theme.colorScheme.fromToken(CodeDiffTokens.BodyColor)
    val lineNumberColor = C5Theme.colorScheme.fromToken(CodeDiffTokens.LineNumberColor)
    val addedBg = C5Theme.colorScheme.fromToken(CodeDiffTokens.AddedBackground)
        .copy(alpha = CodeDiffTokens.ChangeTintAlpha)
    val removedBg = C5Theme.colorScheme.fromToken(CodeDiffTokens.RemovedBackground)
        .copy(alpha = CodeDiffTokens.ChangeTintAlpha)
    val addedMarker = C5Theme.colorScheme.fromToken(CodeDiffTokens.AddedMarkerColor)
    val removedMarker = C5Theme.colorScheme.fromToken(CodeDiffTokens.RemovedMarkerColor)
    val contextMarker = C5Theme.colorScheme.fromToken(CodeDiffTokens.ContextMarkerColor)
    val barAdded = C5Theme.colorScheme.fromToken(CodeDiffTokens.BarAddedColor)
    val barRemoved = C5Theme.colorScheme.fromToken(CodeDiffTokens.BarRemovedColor)
    val inlineBg = C5Theme.colorScheme.fromToken(CodeDiffTokens.InlineHighlightBackground)
    val style = C5Theme.typography.fromToken(CodeDiffTokens.BodyStyle)
    val effectiveEmphasis = emphasizedRangeOverride ?: emphasis
    val rowBackground = when {
        !hasChangeBackground -> Color.Transparent
        line.kind == DiffKind.Added -> addedBg
        line.kind == DiffKind.Removed -> removedBg
        else -> Color.Transparent
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBackground)
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.Top,
    ) {
        if (hasLineNumbers) {
            LineNumberCell(
                lineNumber = line.oldNumber,
                side = CodeDiffSide.Old,
                width = gutterWidth,
                color = lineNumberColor,
                style = style,
                kind = line.kind,
                onLineNumberClick = onLineNumberClick,
            )
            LineNumberCell(
                lineNumber = line.newNumber,
                side = CodeDiffSide.New,
                width = gutterWidth,
                color = lineNumberColor,
                style = style,
                kind = line.kind,
                onLineNumberClick = onLineNumberClick,
            )
        }
        Box(
            modifier = Modifier
                .width(CodeDiffTokens.MarkerWidth)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center,
        ) {
            when {
                line.kind == DiffKind.Added && changeIndicator == CodeDiffChangeIndicator.Classic ->
                    Text("+", style = style, color = addedMarker, softWrap = false)
                line.kind == DiffKind.Removed && changeIndicator == CodeDiffChangeIndicator.Classic ->
                    Text("-", style = style, color = removedMarker, softWrap = false)
                line.kind == DiffKind.Context && changeIndicator == CodeDiffChangeIndicator.Classic ->
                    Text(" ", style = style, color = contextMarker, softWrap = false)
                changeIndicator == CodeDiffChangeIndicator.Bars && line.kind != DiffKind.Context ->
                    Box(
                        modifier = Modifier
                            .width(CodeDiffTokens.BarWidth)
                            .fillMaxHeight()
                            .drawBehind {
                                val color = if (line.kind == DiffKind.Added) barAdded else barRemoved
                                if (line.kind == DiffKind.Added) {
                                    drawRect(color = color, size = size)
                                } else {
                                    val dash = 4.dp.toPx()
                                    var y = 0f
                                    while (y < size.height) {
                                        drawRect(
                                            color = color,
                                            topLeft = Offset(0f, y),
                                            size = Size(size.width, minOf(dash, size.height - y)),
                                        )
                                        y += dash * 2f
                                    }
                                }
                            },
                    )
            }
        }
        if (line.kind == DiffKind.Added) {
            VisuallyHidden { Text("Added") }
        } else if (line.kind == DiffKind.Removed) {
            VisuallyHidden { Text("Removed") }
        }
        val annotated = annotatedLineText(line.text, effectiveEmphasis, inlineBg)
        BasicText(
            text = annotated,
            modifier = Modifier.weight(1f).padding(end = CodeDiffTokens.CodePaddingInlineEnd),
            style = style.copy(color = bodyColor),
            softWrap = isWrapped,
            maxLines = if (isWrapped) Int.MAX_VALUE else 1,
            overflow = TextOverflow.Clip,
        )
    }
}

@Composable
private fun LineNumberCell(
    lineNumber: Int?,
    side: CodeDiffSide,
    width: Dp,
    color: Color,
    style: androidx.compose.ui.text.TextStyle,
    kind: DiffKind,
    onLineNumberClick: ((CodeDiffLineRef) -> Unit)?,
) {
    Box(
        modifier = Modifier
            .width(width)
            .padding(horizontal = CodeDiffTokens.GutterPaddingInline)
            .then(
                if (onLineNumberClick != null && lineNumber != null) {
                    Modifier.clickable(role = Role.Button) {
                        onLineNumberClick(CodeDiffLineRef(side, lineNumber))
                    }
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Text(
            text = lineNumber?.toString() ?: "",
            style = style,
            color = color,
            textAlign = TextAlign.End,
            softWrap = false,
        )
    }
}

@Composable
private fun annotatedLineText(
    text: String,
    emphasis: IntRange?,
    highlightColor: Color,
): AnnotatedString = remember(text, emphasis, highlightColor) {
    buildAnnotatedString {
        append(text)
        if (emphasis != null && text.isNotEmpty()) {
            val start = emphasis.first.coerceIn(0, text.length)
            val end = (emphasis.last + 1).coerceIn(start, text.length)
            if (end > start) {
                addStyle(SpanStyle(background = highlightColor), start, end)
            }
        }
    }
}

private fun lineRef(line: DiffLine): CodeDiffLineRef? {
    return if (line.kind == DiffKind.Removed) {
        line.oldNumber?.let { CodeDiffLineRef(CodeDiffSide.Old, it) }
    } else {
        line.newNumber?.let { CodeDiffLineRef(CodeDiffSide.New, it) }
    }
}

private fun splitRowsFor(lines: List<DiffLine>): List<SplitRow> {
    val rows = mutableListOf<SplitRow>()
    var i = 0
    while (i < lines.size) {
        if (lines[i].kind == DiffKind.Context) {
            rows.add(SplitRow(old = lines[i], new = lines[i]))
            i++
            continue
        }
        val removed = mutableListOf<DiffLine>()
        while (i < lines.size && lines[i].kind == DiffKind.Removed) removed.add(lines[i++])
        val added = mutableListOf<DiffLine>()
        while (i < lines.size && lines[i].kind == DiffKind.Added) added.add(lines[i++])
        val count = maxOf(removed.size, added.size)
        for (k in 0 until count) {
            rows.add(SplitRow(old = removed.getOrNull(k), new = added.getOrNull(k)))
        }
    }
    return rows
}

private fun inlineRanges(
    hunk: DiffHunk,
    mode: CodeDiffInlineHighlight,
): Map<Int, IntRange> {
    if (mode == CodeDiffInlineHighlight.None) return emptyMap()
    val result = mutableMapOf<Int, IntRange>()
    var i = 0
    while (i < hunk.lines.size) {
        if (hunk.lines[i].kind != DiffKind.Removed) {
            i++
            continue
        }
        val removedStart = i
        while (i < hunk.lines.size && hunk.lines[i].kind == DiffKind.Removed) i++
        val removedEnd = i
        val addedStart = i
        while (i < hunk.lines.size && hunk.lines[i].kind == DiffKind.Added) i++
        val addedEnd = i
        val count = minOf(removedEnd - removedStart, addedEnd - addedStart)
        for (k in 0 until count) {
            val oldLine = hunk.lines[removedStart + k]
            val newLine = hunk.lines[addedStart + k]
            val (oldRange, newRange) = changedRanges(oldLine.text, newLine.text, mode, Color.Transparent)
            if (oldRange != null) result[removedStart + k] = oldRange
            if (newRange != null) result[addedStart + k] = newRange
        }
    }
    return result
}

private fun changedRanges(
    oldText: String,
    newText: String,
    mode: CodeDiffInlineHighlight,
    @Suppress("UNUSED_PARAMETER") highlightColor: Color,
): Pair<IntRange?, IntRange?> {
    if (mode == CodeDiffInlineHighlight.None || oldText == newText) return null to null
    val minLength = minOf(oldText.length, newText.length)
    var prefix = 0
    while (prefix < minLength && oldText[prefix] == newText[prefix]) prefix++
    var suffix = 0
    while (suffix < minLength - prefix &&
        oldText[oldText.length - 1 - suffix] == newText[newText.length - 1 - suffix]
    ) {
        suffix++
    }
    if (oldText.isEmpty() && newText.isEmpty()) return null to null
    val oldStart = if (oldText.isEmpty()) 0 else prefix
    val oldEnd = if (oldText.isEmpty()) -1 else oldText.length - suffix - 1
    val newStart = if (newText.isEmpty()) 0 else prefix
    val newEnd = if (newText.isEmpty()) -1 else newText.length - suffix - 1
    var oldRange: IntRange? = if (oldText.isNotEmpty()) oldStart..oldEnd else null
    var newRange: IntRange? = if (newText.isNotEmpty()) newStart..newEnd else null
    if (mode == CodeDiffInlineHighlight.Word) {
        oldRange = snapToWord(oldText, oldRange)
        newRange = snapToWord(newText, newRange)
    }
    return oldRange to newRange
}

private fun snapToWord(text: String, range: IntRange?): IntRange? {
    if (range == null || text.isEmpty()) return range
    var start = range.first.coerceIn(0, text.length - 1)
    var end = range.last.coerceIn(start, text.length - 1)
    while (start > 0 && !text[start - 1].isWhitespace()) start--
    while (end < text.length - 1 && !text[end + 1].isWhitespace()) end++
    return start..end
}

private fun parseSource(source: CodeDiffSource): ParsedDiff = when (source) {
    is CodeDiffSource.Versions -> parseVersions(source)
    is CodeDiffSource.Patch -> parsePatch(source)
}

private fun parseVersions(source: CodeDiffSource.Versions): ParsedDiff {
    val before = source.before
    val after = source.after
    val ops = when {
        before == null && after == null -> emptyList()
        before == null -> splitLines(after!!).map { EditOp(DiffKind.Added, it) }
        after == null -> splitLines(before).map { EditOp(DiffKind.Removed, it) }
        else -> diffOps(splitLines(before), splitLines(after))
    }
    val hunks = buildHunks(ops, source.contextLines)
    val status = when {
        before == null && after != null -> FileStatus.Added
        after == null && before != null -> FileStatus.Deleted
        source.oldPath != null && source.path != null && source.oldPath != source.path -> FileStatus.Renamed
        else -> null
    }
    val allLines = hunks.flatMap { it.lines }
    return ParsedDiff(
        path = source.path,
        oldPath = source.oldPath,
        status = status,
        hunks = hunks,
        isBinary = false,
        addedCount = allLines.count { it.kind == DiffKind.Added },
        removedCount = allLines.count { it.kind == DiffKind.Removed },
    )
}

private fun splitLines(text: String): List<String> =
    if (text.isEmpty()) emptyList() else text.split("\n")

private fun diffOps(before: List<String>, after: List<String>): List<EditOp> {
    val n = before.size
    val m = after.size
    if (n.toLong() * m.toLong() > 4_000_000L) {
        return before.map { EditOp(DiffKind.Removed, it) } + after.map { EditOp(DiffKind.Added, it) }
    }
    val dp = Array(n + 1) { IntArray(m + 1) }
    for (i in n - 1 downTo 0) {
        for (j in m - 1 downTo 0) {
            dp[i][j] = if (before[i] == after[j]) {
                dp[i + 1][j + 1] + 1
            } else {
                maxOf(dp[i + 1][j], dp[i][j + 1])
            }
        }
    }
    val ops = mutableListOf<EditOp>()
    var i = 0
    var j = 0
    while (i < n && j < m) {
        if (before[i] == after[j]) {
            ops.add(EditOp(DiffKind.Context, before[i]))
            i++
            j++
        } else if (dp[i + 1][j] >= dp[i][j + 1]) {
            ops.add(EditOp(DiffKind.Removed, before[i]))
            i++
        } else {
            ops.add(EditOp(DiffKind.Added, after[j]))
            j++
        }
    }
    while (i < n) ops.add(EditOp(DiffKind.Removed, before[i++]))
    while (j < m) ops.add(EditOp(DiffKind.Added, after[j++]))
    return ops
}

private fun buildHunks(ops: List<EditOp>, contextLines: Int): List<DiffHunk> {
    val changeIndices = ops.indices.filter { ops[it].kind != DiffKind.Context }
    if (changeIndices.isEmpty()) return emptyList()
    val ranges = mutableListOf<IntRange>()
    for (idx in changeIndices) {
        val start = (idx - contextLines).coerceAtLeast(0)
        val end = (idx + contextLines).coerceAtMost(ops.lastIndex)
        if (ranges.isNotEmpty() && start <= ranges.last().last + 1) {
            ranges[ranges.lastIndex] = ranges.last().first..maxOf(ranges.last().last, end)
        } else {
            ranges.add(start..end)
        }
    }
    var oldNumber = 1
    var newNumber = 1
    val numbered = ops.map { op ->
        when (op.kind) {
            DiffKind.Context -> DiffLine(DiffKind.Context, oldNumber++, newNumber++, op.text)
            DiffKind.Removed -> DiffLine(DiffKind.Removed, oldNumber++, null, op.text)
            DiffKind.Added -> DiffLine(DiffKind.Added, null, newNumber++, op.text)
        }
    }
    return ranges.map { range ->
        val lines = numbered.subList(range.first, range.last + 1)
        val oldCount = lines.count { it.oldNumber != null }
        val newCount = lines.count { it.newNumber != null }
        val oldStart = if (oldCount == 0) {
            numbered.getOrNull(range.first - 1)?.oldNumber ?: 0
        } else {
            lines.first { it.oldNumber != null }.oldNumber!!
        }
        val newStart = if (newCount == 0) {
            numbered.getOrNull(range.first - 1)?.newNumber ?: 0
        } else {
            lines.first { it.newNumber != null }.newNumber!!
        }
        DiffHunk(
            header = "@@ -$oldStart,$oldCount +$newStart,$newCount @@",
            lines = lines,
        )
    }
}

private fun stripPatchPath(raw: String): String =
    raw.substringBefore("\t").trim().removePrefix("a/").removePrefix("b/")

private fun parsePatch(source: CodeDiffSource.Patch): ParsedDiff {
    val rawLines = source.patch.split("\n")
    var oldHeader: String? = null
    var newHeader: String? = null
    var oldIsNull = false
    var newIsNull = false
    var addedFlag = false
    var deletedFlag = false
    var renameFrom: String? = null
    var renameTo: String? = null
    var gitOld: String? = null
    var gitNew: String? = null
    var isBinary = false
    val hunks = mutableListOf<DiffHunk>()
    var i = 0
    while (i < rawLines.size) {
        val line = rawLines[i]
        when {
            line.startsWith("diff --git ") -> {
                val tokens = line.removePrefix("diff --git ").split(" ")
                if (tokens.size >= 2) {
                    gitOld = tokens[0].removePrefix("a/")
                    gitNew = tokens[1].removePrefix("b/")
                }
                i++
            }
            line.startsWith("--- ") -> {
                val raw = line.removePrefix("--- ")
                val cleaned = raw.substringBefore("\t").trim()
                if (cleaned == "/dev/null") {
                    oldIsNull = true
                    oldHeader = null
                } else {
                    oldHeader = cleaned.removePrefix("a/")
                }
                i++
            }
            line.startsWith("+++ ") -> {
                val raw = line.removePrefix("+++ ")
                val cleaned = raw.substringBefore("\t").trim()
                if (cleaned == "/dev/null") {
                    newIsNull = true
                    newHeader = null
                } else {
                    newHeader = cleaned.removePrefix("b/")
                }
                i++
            }
            line.startsWith("new file mode") || line.startsWith("new file mode ") -> {
                addedFlag = true
                i++
            }
            line.startsWith("deleted file mode") -> {
                deletedFlag = true
                i++
            }
            line.startsWith("rename from ") -> {
                renameFrom = line.removePrefix("rename from ").trim()
                i++
            }
            line.startsWith("rename to ") -> {
                renameTo = line.removePrefix("rename to ").trim()
                i++
            }
            line.startsWith("Binary files ") || line == "GIT binary patch" -> {
                isBinary = true
                i++
            }
            line.startsWith("@@") -> {
                val match = HunkHeaderRegex.matchEntire(line)
                if (match == null) {
                    i++
                    continue
                }
                var oldCur = match.groupValues[1].toInt()
                var newCur = match.groupValues[3].toInt()
                val hunkLines = mutableListOf<DiffLine>()
                i++
                while (i < rawLines.size) {
                    val l = rawLines[i]
                    if (l.startsWith("@@") || l.startsWith("diff --git ")) break
                    if (l.startsWith("\\")) {
                        i++
                        continue
                    }
                    when {
                        l.startsWith("+") -> {
                            hunkLines.add(DiffLine(DiffKind.Added, null, newCur++, l.substring(1)))
                            i++
                        }
                        l.startsWith("-") -> {
                            hunkLines.add(DiffLine(DiffKind.Removed, oldCur++, null, l.substring(1)))
                            i++
                        }
                        else -> {
                            val content = if (l.startsWith(" ")) l.substring(1) else l
                            hunkLines.add(DiffLine(DiffKind.Context, oldCur++, newCur++, content))
                            i++
                        }
                    }
                }
                hunks.add(DiffHunk(line, hunkLines))
            }
            else -> i++
        }
    }
    val oldPathCandidate = oldHeader ?: gitOld
    val newPathCandidate = newHeader ?: gitNew
    val path = source.path ?: renameTo ?: newPathCandidate ?: oldPathCandidate
    val oldPath = source.oldPath ?: renameFrom ?: oldPathCandidate
    val status = when {
        addedFlag || oldIsNull -> FileStatus.Added
        deletedFlag || newIsNull -> FileStatus.Deleted
        renameFrom != null || renameTo != null -> FileStatus.Renamed
        oldHeader != null && newHeader != null && oldHeader != newHeader -> FileStatus.Renamed
        else -> null
    }
    val allLines = hunks.flatMap { it.lines }
    return ParsedDiff(
        path = path,
        oldPath = oldPath,
        status = status,
        hunks = hunks,
        isBinary = isBinary,
        addedCount = allLines.count { it.kind == DiffKind.Added },
        removedCount = allLines.count { it.kind == DiffKind.Removed },
    )
}
