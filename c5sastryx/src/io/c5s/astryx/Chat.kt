package io.c5s.astryx

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.internal.rememberSyncedTextFieldState
import io.c5s.astryx.tokens.ChatTokens

/** Spacing density shared by the Chat family (`compact`, `balanced`, `spacious`). */
public enum class ChatDensity {
    Compact,
    Balanced,
    Spacious,
}

/** Author role for a [ChatMessage] and its [ChatMessageBubble]. */
public enum class ChatSender {
    User,
    Assistant,
    System,
}

/** Visual treatment for [ChatMessageBubble]. */
public enum class ChatMessageBubbleVariant {
    Filled,
    Ghost,
}

/** Position of a bubble within a consecutive message group; inner corners use the 4dp radius. */
public enum class ChatMessageGroup {
    None,
    First,
    Middle,
    Last,
}

/** Delivery state shown by [ChatMessageMetadata]. */
public enum class ChatMessageStatus {
    Sending,
    Sent,
    Delivered,
    Read,
    Error,
}

/** Variant of [ChatSystemMessage]: plain centered text or text flanked by full-width rules. */
public enum class ChatSystemVariant {
    Default,
    Divider,
}

/** Elevation style for [ChatComposer]: floating shadow or flat bordered. */
public enum class ChatComposerElevation {
    Low,
    None,
}

/** Size of [ChatSendButton]: sm 28dp, md 32dp. */
public enum class ChatSendButtonSize {
    Sm,
    Md,
}

internal data class ChatMessageContext(
    val sender: ChatSender,
    val density: ChatDensity,
)

internal val LocalChatMessageContext = compositionLocalOf {
    ChatMessageContext(ChatSender.Assistant, ChatDensity.Balanced)
}

private fun ChatDensity.messageGap(): Dp = when (this) {
    ChatDensity.Compact -> ChatTokens.MessageGapCompact
    ChatDensity.Balanced -> ChatTokens.MessageGapBalanced
    ChatDensity.Spacious -> ChatTokens.MessageGapSpacious
}

private fun ChatDensity.childrenGap(): Dp = when (this) {
    ChatDensity.Compact -> ChatTokens.ChildrenGapCompact
    ChatDensity.Balanced -> ChatTokens.ChildrenGapBalanced
    ChatDensity.Spacious -> ChatTokens.ChildrenGapSpacious
}

private fun ChatDensity.bubblePaddingVertical(): Dp = when (this) {
    ChatDensity.Spacious -> 16.dp
    else -> 12.dp
}

private fun ChatDensity.bubblePaddingHorizontal(): Dp = when (this) {
    ChatDensity.Spacious -> 20.dp
    else -> 16.dp
}

private fun ChatDensity.listGap(): Dp = when (this) {
    ChatDensity.Compact -> ChatTokens.ListGapCompact
    ChatDensity.Balanced -> ChatTokens.ListGapBalanced
    ChatDensity.Spacious -> ChatTokens.ListGapSpacious
}

/**
 * Chat screen scaffold: a flexible message area (max 800dp wide in spacious density) above an
 * optional docked [composer]. With [isEmpty] the [emptyState] is centered in the message area.
 */
@Composable
public fun ChatLayout(
    modifier: Modifier = Modifier,
    density: ChatDensity = ChatDensity.Balanced,
    isEmpty: Boolean = false,
    emptyState: (@Composable () -> Unit)? = null,
    composer: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .semantics { if (density == ChatDensity.Spacious) contentDescription = "Chat" },
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(bottom = ChatTokens.MessageAreaPaddingBottom),
            contentAlignment = Alignment.Center,
        ) {
            if (isEmpty && emptyState != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = ChatTokens.EmptyStateMinHeight),
                    contentAlignment = Alignment.Center,
                ) { emptyState() }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (density == ChatDensity.Spacious) {
                                Modifier.padding(horizontal = ChatTokens.MessageAreaSpaciousPaddingInline)
                            } else {
                                Modifier
                            },
                        ),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(
                                max = if (density == ChatDensity.Spacious) {
                                    ChatTokens.MessageAreaSpaciousMaxWidth
                                } else {
                                    10_000.dp
                                },
                            ),
                    ) { content() }
                }
            }
        }
        if (composer != null) {
            val (block, inline) = when (density) {
                ChatDensity.Compact -> ChatTokens.ComposerPaddingCompact to ChatTokens.ComposerPaddingCompact
                ChatDensity.Balanced -> ChatTokens.ComposerPadding to ChatTokens.ComposerPadding
                ChatDensity.Spacious -> ChatTokens.ComposerPadding to ChatTokens.ComposerPadding
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = inline, vertical = block),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(
                            max = if (density == ChatDensity.Spacious) {
                                ChatTokens.DockInnerMaxWidth
                            } else {
                                10_000.dp
                            },
                        ),
                ) { composer() }
            }
        }
    }
}

/** Scrollable message stack with density spacing, optional loading spinner and empty state. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
public fun ChatMessageList(
    modifier: Modifier = Modifier,
    density: ChatDensity = ChatDensity.Balanced,
    isLoading: Boolean = false,
    isEmpty: Boolean = false,
    emptyState: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val (block, inline) = when (density) {
        ChatDensity.Compact -> ChatTokens.ListPaddingCompactBlock to ChatTokens.ListPaddingCompactInline
        ChatDensity.Balanced -> ChatTokens.ListPaddingBalanced to ChatTokens.ListPaddingBalanced
        ChatDensity.Spacious -> ChatTokens.ListPaddingSpacious to ChatTokens.ListPaddingSpacious
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = inline, vertical = block),
        verticalArrangement = Arrangement.spacedBy(density.listGap()),
    ) {
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = ChatTokens.LoadingPaddingBlock),
                contentAlignment = Alignment.Center,
            ) { Spinner(size = SpinnerSize.Sm) }
        }
        if (isEmpty && emptyState != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = ChatTokens.EmptyStateMinHeight),
                contentAlignment = Alignment.Center,
            ) { emptyState() }
        } else {
            content()
        }
    }
}

/**
 * Chat message row: aligned by [sender] (assistant start, user end, system center), with optional
 * avatar, name, meta slot and content column. Provides sender/density to nested
 * [ChatMessageBubble], [ChatMessageMetadata] and [ChatSystemMessage] children.
 */
@Composable
public fun ChatMessage(
    sender: ChatSender,
    modifier: Modifier = Modifier,
    density: ChatDensity = ChatDensity.Balanced,
    name: String? = null,
    avatar: (@Composable () -> Unit)? = null,
    metadata: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val context = ChatMessageContext(sender, density)
    val alignment = when (sender) {
        ChatSender.User -> Alignment.End
        ChatSender.Assistant -> Alignment.Start
        ChatSender.System -> Alignment.CenterHorizontally
    }
    val horizontalAlignment = when (sender) {
        ChatSender.User -> Alignment.End
        ChatSender.Assistant -> Alignment.Start
        ChatSender.System -> Alignment.CenterHorizontally
    }
    CompositionLocalProvider(LocalChatMessageContext provides context) {
        when (sender) {
            ChatSender.System -> Column(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(vertical = ChatTokens.SystemPaddingBlock / 2),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                content()
                if (metadata != null) metadata()
            }
            else -> Row(
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = if (sender == ChatSender.User) {
                    Arrangement.spacedBy(density.messageGap(), Alignment.End)
                } else {
                    Arrangement.spacedBy(density.messageGap(), Alignment.Start)
                },
                verticalAlignment = Alignment.Top,
            ) {
                if (sender == ChatSender.User) {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .widthIn(max = ChatTokens.DockInnerMaxWidth),
                        horizontalAlignment = horizontalAlignment,
                    ) {
                        MessageName(name, horizontalAlignment)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(density.childrenGap()),
                            horizontalAlignment = horizontalAlignment,
                            content = content,
                        )
                        if (metadata != null) metadata()
                    }
                    if (avatar != null) avatar()
                } else {
                    if (avatar != null) avatar()
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .widthIn(max = ChatTokens.DockInnerMaxWidth),
                        horizontalAlignment = horizontalAlignment,
                    ) {
                        MessageName(name, horizontalAlignment)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(density.childrenGap()),
                            horizontalAlignment = horizontalAlignment,
                            content = content,
                        )
                        if (metadata != null) metadata()
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageName(name: String?, horizontalAlignment: Alignment.Horizontal) {
    if (name == null) return
    Box(
        modifier = Modifier
            .height(ChatTokens.NameRowHeight)
            .padding(bottom = ChatTokens.NameMarginBottom),
        contentAlignment = when (horizontalAlignment) {
            Alignment.End -> Alignment.CenterEnd
            Alignment.CenterHorizontally -> Alignment.Center
            else -> Alignment.CenterStart
        },
    ) {
        Text(
            text = name,
            style = C5Theme.typography.fromToken(ChatTokens.BubbleNameStyle).copy(
                fontWeight = FontWeight(ChatTokens.NameWeight),
            ),
            color = C5Theme.colorScheme.fromToken(ChatTokens.BubbleNameColor),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Message bubble constrained to max(80%, 280dp). [ChatMessageBubbleVariant.Filled] uses the neutral
 * surface; [ChatMessageBubbleVariant.Ghost] is transparent. [group] rounds the sender-side corners
 * to 4dp for consecutive bubbles from the same sender.
 */
@Composable
public fun ChatMessageBubble(
    modifier: Modifier = Modifier,
    variant: ChatMessageBubbleVariant = ChatMessageBubbleVariant.Filled,
    group: ChatMessageGroup = ChatMessageGroup.None,
    name: String? = null,
    metadata: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val context = LocalChatMessageContext.current
    val sender = context.sender
    val density = context.density
    val background = when (variant) {
        ChatMessageBubbleVariant.Filled -> C5Theme.colorScheme.fromToken(ChatTokens.BubbleBackground)
        ChatMessageBubbleVariant.Ghost -> Color.Transparent
    }
    val contentColor = C5Theme.colorScheme.fromToken(ChatTokens.BubbleText)
    val base = C5Theme.shapes.radii.container.x.dp
    val inner = C5Theme.shapes.radii.inner.x.dp
    val topStart = if (sender == ChatSender.Assistant && (group == ChatMessageGroup.Middle || group == ChatMessageGroup.Last)) inner else base
    val bottomStart = if (sender == ChatSender.Assistant && (group == ChatMessageGroup.First || group == ChatMessageGroup.Middle)) inner else base
    val topEnd = if (sender == ChatSender.User && (group == ChatMessageGroup.Middle || group == ChatMessageGroup.Last)) inner else base
    val bottomEnd = if (sender == ChatSender.User && (group == ChatMessageGroup.First || group == ChatMessageGroup.Middle)) inner else base
    val shape = RoundedCornerShape(
        topStart = topStart,
        topEnd = topEnd,
        bottomStart = bottomStart,
        bottomEnd = bottomEnd,
    )
    val paddingV = density.bubblePaddingVertical()
    val paddingH = density.bubblePaddingHorizontal()
    val align = when (sender) {
        ChatSender.User -> Alignment.End
        ChatSender.Assistant -> Alignment.Start
        ChatSender.System -> Alignment.CenterHorizontally
    }
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = if (sender == ChatSender.User) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        val maxBubbleWidth = maxOf(maxWidth * ChatTokens.MaxWidthFraction, ChatTokens.MinBubbleWidthDp)
            .coerceAtMost(maxWidth)
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Column(
                modifier = Modifier
                    .widthIn(max = maxBubbleWidth)
                    .clip(shape)
                    .background(background)
                    .padding(horizontal = paddingH, vertical = paddingV),
                horizontalAlignment = align,
                verticalArrangement = Arrangement.spacedBy(density.childrenGap()),
            ) {
                if (name != null) {
                    Box(
                        modifier = Modifier
                            .height(ChatTokens.NameRowHeight)
                            .padding(bottom = ChatTokens.NameMarginBottom),
                    ) {
                        Text(
                            text = name,
                            style = C5Theme.typography.fromToken(ChatTokens.BubbleNameStyle).copy(
                                fontWeight = FontWeight(ChatTokens.NameWeight),
                            ),
                            color = C5Theme.colorScheme.fromToken(ChatTokens.BubbleNameColor),
                            maxLines = 1,
                        )
                    }
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(density.childrenGap()),
                    horizontalAlignment = align,
                    content = content,
                )
                if (metadata != null) {
                    metadata()
                }
            }
        }
    }
}

/**
 * Metadata row under a message: timestamp/content plus optional delivery [status] icon and label.
 * Order follows the sender (reversed for user messages); error status uses the error color.
 */
@Composable
public fun ChatMessageMetadata(
    modifier: Modifier = Modifier,
    status: ChatMessageStatus? = null,
    sender: ChatSender? = null,
    timestamp: (@Composable () -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) {
    val context = LocalChatMessageContext.current
    val resolvedSender = sender ?: context.sender
    val textColor = C5Theme.colorScheme.fromToken(ChatTokens.MetadataColor)
    val parts = ArrayList<@Composable () -> Unit>()
    if (content != null) parts.add(content)
    else if (timestamp != null) parts.add(timestamp)
    if (status != null) {
        parts.add {
            val isError = status == ChatMessageStatus.Error
            val color = if (isError) {
                C5Theme.colorScheme.fromToken(ChatTokens.MetadataErrorColor)
            } else {
                textColor
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ChatTokens.MetadataGap),
            ) {
                Icon(
                    imageVector = statusIcon(status),
                    contentDescription = null,
                    size = ChatTokens.MetadataIconSize,
                    tint = color,
                )
                Text(
                    text = statusLabel(status),
                    style = C5Theme.typography.fromToken(ChatTokens.MetadataStyle),
                    color = color,
                )
            }
        }
    }
    val ordered = if (resolvedSender == ChatSender.User) parts.reversed() else parts
    Row(
        modifier = modifier.padding(top = ChatTokens.MetadataMarginTop),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ChatTokens.MetadataGap),
    ) {
        ordered.forEach { part -> part() }
    }
}

private fun statusLabel(status: ChatMessageStatus): String = when (status) {
    ChatMessageStatus.Sending -> "Sending"
    ChatMessageStatus.Sent -> "Sent"
    ChatMessageStatus.Delivered -> "Delivered"
    ChatMessageStatus.Read -> "Read"
    ChatMessageStatus.Error -> "Failed"
}

private fun statusIcon(status: ChatMessageStatus): ImageVector = when (status) {
    ChatMessageStatus.Sending -> C5Icons.Clock
    ChatMessageStatus.Sent, ChatMessageStatus.Delivered, ChatMessageStatus.Read -> C5Icons.Check
    ChatMessageStatus.Error -> C5Icons.Error
}

/** Centered system notice: supporting text, optional 16dp icon, or flanked by divider rules. */
@Composable
public fun ChatSystemMessage(
    text: String,
    modifier: Modifier = Modifier,
    variant: ChatSystemVariant = ChatSystemVariant.Default,
    icon: ImageVector? = null,
) {
    val textColor = C5Theme.colorScheme.fromToken(ChatTokens.SystemColor)
    val style = C5Theme.typography.fromToken(ChatTokens.SystemStyle)
    if (variant == ChatSystemVariant.Divider) {
        val dividerColor = C5Theme.colorScheme.fromToken(ChatTokens.SystemDividerColor)
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = ChatTokens.SystemPaddingBlock),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ChatTokens.SystemGap),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(dividerColor),
            )
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    size = ChatTokens.SystemIconSize,
                    tint = textColor,
                )
            }
            Text(text = text, style = style, color = textColor, textAlign = TextAlign.Center)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(dividerColor),
            )
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = ChatTokens.SystemPaddingBlock),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ChatTokens.SystemGap, Alignment.CenterHorizontally),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    size = ChatTokens.SystemIconSize,
                    tint = textColor,
                )
            }
            Text(
                text = text,
                style = style,
                color = textColor,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Multi-line message field used inside [ChatComposer]. 14sp/20sp text, accent caret, max height
 * 176dp, inline 4dp padding, placeholder in secondary text and 0.5 opacity when disabled.
 */
@Composable
public fun ChatComposerInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Type a message…",
    isDisabled: Boolean = false,
    onSend: (() -> Unit)? = null,
    label: String = "Message input",
    maxRows: Int = 8,
) {
    val textStyle = C5Theme.typography.fromToken(ChatTokens.ComposerTextStyle).copy(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = C5Theme.colorScheme.fromToken(ChatTokens.ComposerText),
    )
    val placeholderStyle = C5Theme.typography.fromToken(ChatTokens.ComposerTextStyle).copy(
        fontSize = 14.sp,
        lineHeight = 20.sp,
    )
    val caretColor = C5Theme.colorScheme.fromToken(ChatTokens.ComposerCaret)
    val placeholderColor = C5Theme.colorScheme.fromToken(ChatTokens.ComposerPlaceholder)
    val sync = rememberSyncedTextFieldState(value, onValueChange)
    val state = sync.state
    Box(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isDisabled) ChatTokens.InputDisabledOpacity else 1f),
    ) {
        if (state.text.isEmpty()) {
            Text(
                text = placeholder,
                modifier = Modifier.padding(horizontal = ChatTokens.InputPaddingInline),
                style = placeholderStyle,
                color = placeholderColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        BasicTextField(
            state = state,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ChatTokens.InputMaxHeight / 8)
                .padding(horizontal = ChatTokens.InputPaddingInline)
                .semantics { contentDescription = label }
                .onPreviewKeyEvent { event ->
                    val isEnter = event.key == Key.Enter || event.key == Key.NumPadEnter
                    if (
                        event.type == KeyEventType.KeyDown &&
                        isEnter &&
                        !event.isShiftPressed &&
                        !isDisabled &&
                        onSend != null
                    ) {
                        onSend()
                        true
                    } else {
                        false
                    }
                },
            enabled = !isDisabled,
            inputTransformation = sync.inputTransformation,
            textStyle = textStyle,
            cursorBrush = SolidColor(caretColor),
            lineLimits = TextFieldLineLimits.MultiLine(
                minHeightInLines = 1,
                maxHeightInLines = maxRows,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            onKeyboardAction = KeyboardActionHandler { onSend?.invoke() },
            decorator = TextFieldDecorator { innerTextField -> innerTextField() },
        )
    }
}

/**
 * Message composer: white 12dp-radius body with optional header/footer actions, [ChatComposerInput],
 * dictation and [ChatSendButton]. Uncontrolled by default; pass [value]/[onChange] to control it.
 * [elevation] picks the floating shadow or a 1dp control border.
 */
@Composable
public fun ChatComposer(
    onSubmit: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Type a message…",
    isDisabled: Boolean = false,
    isStopShown: Boolean = false,
    onStop: (() -> Unit)? = null,
    density: ChatDensity = ChatDensity.Balanced,
    elevation: ChatComposerElevation = ChatComposerElevation.Low,
    value: String? = null,
    onChange: ((String) -> Unit)? = null,
    headerActions: (@Composable RowScope.() -> Unit)? = null,
    footerActions: (@Composable RowScope.() -> Unit)? = null,
    sendActions: (@Composable RowScope.() -> Unit)? = null,
) {
    var internalValue by remember { mutableStateOf("") }
    val currentValue = value ?: internalValue
    val update: (String) -> Unit = { next ->
        if (value == null) internalValue = next
        onChange?.invoke(next)
    }
    val send: () -> Unit = {
        if (!isDisabled && currentValue.isNotBlank()) {
            onSubmit(currentValue)
            if (value == null) {
                internalValue = ""
            }
        }
    }
    val shape = C5Theme.shapes.fromToken(ChatTokens.ComposerShape)
    val background = C5Theme.colorScheme.fromToken(ChatTokens.ComposerBackground)
    val borderColor = C5Theme.colorScheme.fromToken(ChatTokens.ComposerBorder)
    val padding = if (density == ChatDensity.Compact) ChatTokens.ComposerPaddingCompact else ChatTokens.ComposerPadding
    val gap = if (density == ChatDensity.Compact) ChatTokens.ComposerGapCompact else ChatTokens.ComposerGap
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isDisabled) ChatTokens.ComposerDisabledOpacity else 1f),
        shape = shape,
        color = background,
        border = if (elevation == ChatComposerElevation.None) {
            BorderStroke(C5Theme.sizes.borderWidth, borderColor)
        } else {
            null
        },
        shadowElevation = if (elevation == ChatComposerElevation.Low) 2.dp else 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            if (headerActions != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = ChatTokens.ComposerFooterMinHeight),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(gap),
                ) {
                    headerActions()
                }
            }
            ChatComposerInput(
                value = currentValue,
                onValueChange = update,
                placeholder = placeholder,
                isDisabled = isDisabled,
                onSend = send,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = ChatTokens.ComposerFooterMinHeight),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ChatTokens.ComposerGap),
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ChatTokens.ComposerGap),
                ) {
                    ChatDictationButton(
                        onClick = {},
                        isActive = false,
                    )
                    if (footerActions != null) footerActions()
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ChatTokens.ComposerGap),
                ) {
                    if (sendActions != null) {
                        sendActions()
                    } else {
                        ChatSendButton(
                            isStopShown = isStopShown,
                            isDisabled = isDisabled || (!isStopShown && currentValue.isBlank()),
                            onSend = send,
                            onStop = onStop,
                        )
                    }
                }
            }
        }
    }
}

/** Round send/stop button for [ChatComposer]; accent fill, disabled in muted background. */
@Composable
public fun ChatSendButton(
    isStopShown: Boolean = false,
    isDisabled: Boolean = false,
    onSend: () -> Unit = {},
    onStop: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    size: ChatSendButtonSize = ChatSendButtonSize.Md,
    label: String = if (isStopShown) "Stop generating" else "Send message",
) {
    val buttonSize = if (size == ChatSendButtonSize.Sm) ChatTokens.SendButtonSizeSm else ChatTokens.SendButtonSizeMd
    val background = if (isDisabled) {
        C5Theme.colorScheme.fromToken(ChatTokens.SendButtonDisabledBackground)
    } else {
        C5Theme.colorScheme.fromToken(ChatTokens.SendButtonBackground)
    }
    val content = if (isDisabled) {
        C5Theme.colorScheme.fromToken(ChatTokens.SendButtonDisabledContent)
    } else {
        C5Theme.colorScheme.fromToken(ChatTokens.SendButtonContent)
    }
    Box(
        modifier = modifier
            .size(buttonSize)
            .clip(CircleShape)
            .background(background)
            .clickable(enabled = !isDisabled, role = Role.Button) {
                if (isStopShown) onStop?.invoke() else onSend()
            }
            .semantics(mergeDescendants = true) { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        if (isStopShown) {
            Box(
                modifier = Modifier
                    .size(ChatTokens.StopSquareSize)
                    .clip(RoundedCornerShape(2.dp))
                    .background(content),
            )
        } else {
            Icon(
                imageVector = C5Icons.Send,
                contentDescription = null,
                size = ChatTokens.SendButtonIconSize,
                tint = content,
            )
        }
    }
}

/** Round dictation toggle with a mic glyph; active state uses accent muted fill and accent glyph. */
@Composable
public fun ChatDictationButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    isDisabled: Boolean = false,
    label: String = if (isActive) "Stop dictation" else "Start dictation",
) {
    val background = C5Theme.colorScheme.fromToken(
        if (isActive) ChatTokens.DictationActiveBackground else ChatTokens.DictationBackground,
    )
    val content = C5Theme.colorScheme.fromToken(
        if (isActive) ChatTokens.DictationActiveContent else ChatTokens.DictationContent,
    )
    Box(
        modifier = modifier
            .size(ChatTokens.DictationButtonSize)
            .clip(CircleShape)
            .background(background)
            .clickable(enabled = !isDisabled, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(ChatTokens.DictationIconSize)) {
            val w = size.width
            val h = size.height
            val stroke = w * 0.1f
            drawRoundRect(
                color = content,
                topLeft = Offset(w * 0.36f, h * 0.08f),
                size = Size(w * 0.28f, h * 0.46f),
                cornerRadius = CornerRadius(w * 0.14f),
            )
            drawArc(
                color = content,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.22f, h * 0.24f),
                size = Size(w * 0.56f, h * 0.46f),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawLine(
                color = content,
                start = Offset(w * 0.5f, h * 0.7f),
                end = Offset(w * 0.5f, h * 0.9f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
    }
}
