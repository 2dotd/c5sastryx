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
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.internal.plainTextClipEntry
import io.c5s.astryx.tokens.CodeBlockTokens
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

/** Text scale for [CodeBlock] (`Md` uses the Code size, `Sm` the Supporting size). */
public enum class CodeBlockSize {
    Sm,
    Md,
}

/** Container treatment for [CodeBlock]: bordered card or borderless section. */
public enum class CodeBlockContainer {
    Card,
    Section,
}

private enum class CopyState {
    Idle,
    Copied,
    Failed,
}

private enum class DiffLineKind {
    Context,
    Added,
    Removed,
    Header,
}

/**
 * Syntax-styled code block with an optional header (title and language label), line-number
 * gutter, highlighted lines, unified diff rendering, copy-to-clipboard button and collapsible
 * body. [hasLineNumbers] adds the gutter and the header divider; [highlightLines] are 1-indexed
 * file line numbers (matching the gutter, starting at [startLineNumber]).
 */
@Composable
public fun CodeBlock(
    code: String,
    modifier: Modifier = Modifier,
    language: String = "plaintext",
    title: String? = null,
    hasLanguageLabel: Boolean = true,
    hasLineNumbers: Boolean = false,
    startLineNumber: Int = 1,
    highlightLines: List<Int> = emptyList(),
    isDiff: Boolean = false,
    hasCopyButton: Boolean = true,
    onCopy: (() -> Unit)? = null,
    onCopyError: ((Throwable) -> Unit)? = null,
    endContent: (@Composable () -> Unit)? = null,
    isWrapped: Boolean = false,
    maxHeight: Dp? = null,
    size: CodeBlockSize = CodeBlockSize.Md,
    container: CodeBlockContainer = CodeBlockContainer.Card,
    isCollapsible: Boolean = false,
    collapsibleThreshold: Int = 10,
) {
    val lines = remember(code) { code.split("\n") }
    val languageLabel = when {
        !hasLanguageLabel -> null
        isDiff -> if (language == "plaintext") "diff" else "$language diff"
        language != "plaintext" -> language
        else -> null
    }
    val showHeader = title != null || languageLabel != null
    val canCollapse = showHeader && isCollapsible && lines.size >= collapsibleThreshold
    var isCollapsed by remember(canCollapse) { mutableStateOf(false) }

    val background = C5Theme.colorScheme.fromToken(CodeBlockTokens.Background)
    val borderColor = C5Theme.colorScheme.fromToken(CodeBlockTokens.BorderColor)
    val isCard = container == CodeBlockContainer.Card
    val shape = C5Theme.shapes.fromToken(CodeBlockTokens.ContainerShape)

    Surface(
        modifier = modifier,
        shape = if (isCard) shape else androidx.compose.ui.graphics.RectangleShape,
        color = background,
        border = if (isCard) BorderStroke(CodeBlockTokens.BorderWidth, borderColor) else null,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (showHeader) {
                CodeBlockHeader(
                    title = title,
                    languageLabel = languageLabel,
                    hasDivider = hasLineNumbers,
                    canCollapse = canCollapse,
                    isCollapsed = isCollapsed,
                    onToggleCollapse = { isCollapsed = !isCollapsed },
                    hasCopyButton = hasCopyButton,
                    code = code,
                    onCopy = onCopy,
                    onCopyError = onCopyError,
                    endContent = endContent,
                )
            }
            if (!isCollapsed) {
                val body: @Composable () -> Unit = {
                    CodeBlockBody(
                        lines = lines,
                        isDiff = isDiff,
                        hasLineNumbers = hasLineNumbers,
                        startLineNumber = startLineNumber,
                        highlightLines = highlightLines,
                        isWrapped = isWrapped,
                        maxHeight = maxHeight,
                        size = size,
                    )
                }
                if (!showHeader && (hasCopyButton || endContent != null)) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.weight(1f)) { body() }
                        Row(
                            modifier = Modifier.padding(
                                horizontal = CodeBlockTokens.CornerMarginInline,
                                vertical = CodeBlockTokens.CornerMarginBlock,
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(CodeBlockTokens.ControlsGap),
                        ) {
                            endContent?.invoke()
                            if (hasCopyButton) {
                                CopyButton(code = code, onCopy = onCopy, onCopyError = onCopyError)
                            }
                        }
                    }
                } else {
                    body()
                }
            }
        }
    }
}

@Composable
private fun CodeBlockHeader(
    title: String?,
    languageLabel: String?,
    hasDivider: Boolean,
    canCollapse: Boolean,
    isCollapsed: Boolean,
    onToggleCollapse: () -> Unit,
    hasCopyButton: Boolean,
    code: String,
    onCopy: (() -> Unit)?,
    onCopyError: ((Throwable) -> Unit)?,
    endContent: (@Composable () -> Unit)?,
) {
    val background = C5Theme.colorScheme.fromToken(CodeBlockTokens.Background)
    val borderColor = C5Theme.colorScheme.fromToken(CodeBlockTokens.BorderColor)
    val titleColor = C5Theme.colorScheme.fromToken(CodeBlockTokens.HeaderTitleColor)
    val titleStyle = C5Theme.typography.fromToken(CodeBlockTokens.HeaderTitleStyle).copy(
        fontWeight = FontWeight(CodeBlockTokens.HeaderTitleWeight),
        fontFamily = C5Theme.typography.code.fontFamily,
    )
    val label = listOfNotNull(title, languageLabel).joinToString(" — ")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
            .then(
                if (hasDivider) {
                    Modifier.drawBehind {
                        drawRect(
                            color = borderColor,
                            topLeft = androidx.compose.ui.geometry.Offset(0f, size.height - CodeBlockTokens.BorderWidth.toPx()),
                            size = Size(size.width, CodeBlockTokens.BorderWidth.toPx()),
                        )
                    }
                } else {
                    Modifier
                },
            )
            .padding(
                horizontal = CodeBlockTokens.HeaderPaddingInline,
                vertical = CodeBlockTokens.HeaderPaddingBlock,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .then(
                    if (canCollapse) {
                        Modifier
                            .clickable(role = Role.Button, onClick = onToggleCollapse)
                            .semantics {
                                stateDescription = if (isCollapsed) "Collapsed" else "Expanded"
                            }
                    } else {
                        Modifier
                    },
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CodeBlockTokens.ChevronGap),
        ) {
            if (canCollapse) {
                Icon(
                    imageVector = if (isCollapsed) C5Icons.ChevronRight else C5Icons.ChevronDown,
                    contentDescription = null,
                    size = CodeBlockTokens.ChevronSize,
                    tint = titleColor,
                )
            }
            Text(
                text = label,
                style = titleStyle,
                color = titleColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (hasCopyButton || endContent != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CodeBlockTokens.ControlsGap),
            ) {
                endContent?.invoke()
                if (hasCopyButton) {
                    CopyButton(code = code, onCopy = onCopy, onCopyError = onCopyError)
                }
            }
        }
    }
}

@Composable
private fun CopyButton(
    code: String,
    onCopy: (() -> Unit)?,
    onCopyError: ((Throwable) -> Unit)?,
) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var state by remember(code) { mutableStateOf(CopyState.Idle) }
    LaunchedEffect(state) {
        if (state != CopyState.Idle) {
            delay(CodeBlockTokens.CopyResetMillis)
            state = CopyState.Idle
        }
    }
    val label = when (state) {
        CopyState.Idle -> "Copy"
        CopyState.Copied -> "Copied"
        CopyState.Failed -> "Failed to copy value to clipboard."
    }
    val icon = when (state) {
        CopyState.Idle -> CodeBlockCopyIcon
        CopyState.Copied -> C5Icons.Check
        CopyState.Failed -> C5Icons.Close
    }
    IconButton(
        label = label,
        icon = icon,
        onClick = {
            scope.launch {
                val result = runCatching { clipboard.setClipEntry(plainTextClipEntry(code)) }
                if (result.isSuccess) {
                    state = CopyState.Copied
                    onCopy?.invoke()
                } else {
                    state = CopyState.Failed
                    onCopyError?.invoke(
                        result.exceptionOrNull() ?: IllegalStateException("clipboard copy failed"),
                    )
                }
            }
        },
        variant = ButtonVariant.Ghost,
        size = ButtonSize.Sm,
    )
}

@Composable
private fun CodeBlockBody(
    lines: List<String>,
    isDiff: Boolean,
    hasLineNumbers: Boolean,
    startLineNumber: Int,
    highlightLines: List<Int>,
    isWrapped: Boolean,
    maxHeight: Dp?,
    size: CodeBlockSize,
) {
    val bodyColor = C5Theme.colorScheme.fromToken(CodeBlockTokens.BodyColor)
    val lineNumberColor = C5Theme.colorScheme.fromToken(CodeBlockTokens.LineNumberColor)
    val borderColor = C5Theme.colorScheme.fromToken(CodeBlockTokens.DividerColor)
    val highlightBackground = C5Theme.colorScheme.fromToken(CodeBlockTokens.HighlightBackground)
    val addedBackground = C5Theme.colorScheme.fromToken(CodeBlockTokens.AddedBackground)
        .copy(alpha = CodeBlockTokens.DiffTintAlpha)
    val removedBackground = C5Theme.colorScheme.fromToken(CodeBlockTokens.RemovedBackground)
        .copy(alpha = CodeBlockTokens.DiffTintAlpha)
    val diffHeaderBackground = C5Theme.colorScheme.fromToken(CodeBlockTokens.DiffHeaderBackground)
    val addedMarker = C5Theme.colorScheme.fromToken(CodeBlockTokens.AddedMarkerColor)
    val removedMarker = C5Theme.colorScheme.fromToken(CodeBlockTokens.RemovedMarkerColor)
    val styleToken = if (size == CodeBlockSize.Sm) {
        CodeBlockTokens.BodyStyleSm
    } else {
        CodeBlockTokens.BodyStyleMd
    }
    val style = C5Theme.typography.fromToken(styleToken)
    val maxDigits = (startLineNumber + lines.size - 1).coerceAtLeast(1).toString().length
    val gutterWidth = CodeBlockTokens.GutterCharWidth * maxDigits
    val kinds = remember(lines, isDiff) {
        if (isDiff) diffKinds(lines) else lines.map { DiffLineKind.Context }
    }

    val verticalModifier = if (maxHeight != null) {
        Modifier
            .heightIn(max = maxHeight)
            .verticalScroll(rememberScrollState())
    } else {
        Modifier
    }
    val horizontalModifier = if (isWrapped) {
        Modifier.fillMaxWidth()
    } else {
        Modifier.horizontalScroll(rememberScrollState())
    }
    Box(modifier = verticalModifier) {
        Box(modifier = horizontalModifier) {
            Column(
                modifier = Modifier
                    .then(if (isWrapped) Modifier.fillMaxWidth() else Modifier.width(IntrinsicSize.Max))
                    .padding(vertical = CodeBlockTokens.BodyPaddingBlock),
            ) {
                lines.forEachIndexed { index, rawLine ->
                    val lineNumber = startLineNumber + index
                    val kind = kinds[index]
                    val content = when {
                        (kind == DiffLineKind.Added || kind == DiffLineKind.Removed) && rawLine.isNotEmpty() ->
                            rawLine.substring(1)
                        kind == DiffLineKind.Context && isDiff && rawLine.startsWith(" ") -> rawLine.substring(1)
                        else -> rawLine
                    }
                    val rowBackground = when {
                        highlightLines.contains(lineNumber) -> highlightBackground
                        kind == DiffLineKind.Added -> addedBackground
                        kind == DiffLineKind.Removed -> removedBackground
                        kind == DiffLineKind.Header -> diffHeaderBackground
                        else -> Color.Transparent
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(rowBackground)
                            .height(IntrinsicSize.Min)
                            .padding(horizontal = CodeBlockTokens.BodyPaddingInline),
                        verticalAlignment = Alignment.Top,
                    ) {
                        if (hasLineNumbers) {
                            Text(
                                text = lineNumber.toString(),
                                modifier = Modifier.width(gutterWidth),
                                style = style,
                                color = lineNumberColor,
                                textAlign = TextAlign.End,
                                softWrap = false,
                            )
                            Spacer(modifier = Modifier.width(CodeBlockTokens.GutterGap))
                            Box(
                                modifier = Modifier
                                    .width(CodeBlockTokens.BorderWidth)
                                    .fillMaxHeight()
                                    .background(borderColor),
                            )
                            Spacer(modifier = Modifier.width(CodeBlockTokens.GutterGap))
                        }
                        if (isDiff) {
                            val marker = when (kind) {
                                DiffLineKind.Added -> "+"
                                DiffLineKind.Removed -> "-"
                                DiffLineKind.Header -> ""
                                DiffLineKind.Context -> " "
                            }
                            Text(
                                text = marker,
                                modifier = Modifier.width(CodeBlockTokens.MarkerWidth),
                                style = style,
                                color = when (kind) {
                                    DiffLineKind.Added -> addedMarker
                                    DiffLineKind.Removed -> removedMarker
                                    else -> lineNumberColor
                                },
                                softWrap = false,
                            )
                            Spacer(modifier = Modifier.width(CodeBlockTokens.MarkerGap))
                        }
                        Text(
                            text = content,
                            style = style,
                            color = bodyColor,
                            softWrap = isWrapped,
                            maxLines = if (isWrapped) Int.MAX_VALUE else 1,
                            overflow = TextOverflow.Clip,
                        )
                    }
                }
            }
        }
    }
}

private val CodeBlockCopyIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "CodeBlock.Copy",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        listOf("M9 9h10v10H9z", "M5 15V5h10").forEach { pathData ->
            addPath(
                pathData = addPathNodes(pathData),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()
}

private fun diffKinds(lines: List<String>): List<DiffLineKind> = lines.map { line ->
    when {
        line.startsWith("--- ") || line.startsWith("+++ ") -> DiffLineKind.Header
        line.startsWith("@@") -> DiffLineKind.Header
        line.startsWith("+") -> DiffLineKind.Added
        line.startsWith("-") -> DiffLineKind.Removed
        else -> DiffLineKind.Context
    }
}
