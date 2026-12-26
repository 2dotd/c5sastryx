package io.c5s.astryx

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.CommentPinTokens

/** Pin height tier of a [CommentPin]: `Sm` 28dp, `Md` 32dp, `Lg` 36dp. */
public enum class CommentPinSize {
    Sm,
    Md,
    Lg,
}

/** Kind of a [CommentUser]; avatars draw the same way for pins, kept for shared comment data. */
public enum class CommentUserKind {
    Person,
    Agent,
}

/** A person or agent who writes comments; shared by [CommentPin] participants. */
public data class CommentUser(
    val id: String,
    val name: String,
    val kind: CommentUserKind = CommentUserKind.Person,
    val href: String? = null,
    val painter: Painter? = null,
)

private const val MAX_GROUP_CIRCLES = 3

/**
 * Avatar-first annotation anchor for a single thread or a caller-defined group.
 *
 * The pin is a compact button with a speech-bubble silhouette (2dp bottom-start anchor corner) on
 * the popover surface with medium elevation. A single marker shows the lead participant; a grouped
 * marker ([threadCount] above 1) shows distinct participants as overlapping circles capped at
 * three, using a trailing ellipsis overflow circle once more than three distinct participants exist,
 * followed by the thread total. When [unreadCount] is above zero an accent status dot trails the
 * content. [isHighlighted] draws a 2dp accent ring outside the pin without shifting layout.
 *
 * [label] is the accessible action name and the hover/focus tooltip above the pin. When
 * [isDisabled], the pin dims to 50% opacity, stays focusable, is announced as disabled, and blocks
 * activation (no tooltip). [onClick] opens the area the annotation anchors.
 */
@Composable
public fun CommentPin(
    label: String,
    participants: List<CommentUser>,
    modifier: Modifier = Modifier,
    size: CommentPinSize = CommentPinSize.Sm,
    threadCount: Int = 1,
    unreadCount: Int = 0,
    isHighlighted: Boolean = false,
    isDisabled: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val resolvedThreadCount = if (threadCount >= 1) threadCount else 1
    val isGrouped = resolvedThreadCount > 1
    val resolvedUnreadCount = if (unreadCount < 0) 0 else unreadCount.coerceAtMost(resolvedThreadCount)
    val hasUnread = resolvedUnreadCount > 0

    val distinctParticipants = takeDistinctParticipants(
        participants = participants,
        limit = if (isGrouped) Int.MAX_VALUE else 1,
    )
    val hasOverflow = isGrouped && distinctParticipants.size > MAX_GROUP_CIRCLES
    val visibleParticipants = if (hasOverflow) {
        distinctParticipants.take(MAX_GROUP_CIRCLES - 1)
    } else {
        distinctParticipants
    }
    val overflowCount = distinctParticipants.size - visibleParticipants.size
    val avatarParticipants = visibleParticipants.ifEmpty {
        listOf(CommentUser(id = "__anonymous__", name = ""))
    }

    val elementSize = size.elementSize()
    val faceSize = size.faceSize()
    val padding = ((elementSize - faceSize) / 2) - CommentPinTokens.BorderWidth
    val corner = elementSize / 2
    val shape: Shape = RoundedCornerShape(
        topStart = corner,
        topEnd = corner,
        bottomEnd = corner,
        bottomStart = CommentPinTokens.AnchorRadius,
    )

    val scheme = C5Theme.colorScheme
    val background = scheme.fromToken(CommentPinTokens.Background)
    val textColor = scheme.fromToken(CommentPinTokens.TextColor)
    val accent = scheme.fromToken(CommentPinTokens.HighlightColor)
    val textStyle = C5Theme.typography.fromToken(CommentPinTokens.TextStyle).copy(
        fontWeight = FontWeight(CommentPinTokens.TextWeight),
        fontFeatureSettings = "tnum",
    )
    val interactionSource = remember { MutableInteractionSource() }
    val withCount = isGrouped || hasUnread

    val rootModifier = modifier
        .height(elementSize)
        .defaultMinSize(minWidth = elementSize)
        .then(
            if (isHighlighted) {
                Modifier.dropShadow(
                    shape = shape,
                    shadow = Shadow(
                        radius = 0.dp,
                        spread = CommentPinTokens.HighlightRingWidth,
                        color = accent,
                    ),
                )
            } else {
                Modifier
            },
        )
        .c5Elevation(ElevationLevel.Med, shape)
        .clip(shape)
        .background(background, shape)
        .border(CommentPinTokens.BorderWidth, Color.Transparent, shape)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            role = Role.Button,
            onClick = { if (!isDisabled) onClick?.invoke() },
        )
        .semantics(mergeDescendants = true) {
            contentDescription = label
            if (isDisabled) disabled()
        }
        .alpha(if (isDisabled) CommentPinTokens.DisabledAlpha else 1f)
        .padding(padding)

    val marker: @Composable () -> Unit = {
        Row(
            modifier = rootModifier,
            horizontalArrangement = if (withCount) {
                Arrangement.spacedBy(CommentPinTokens.Gap)
            } else {
                Arrangement.Center
            },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isGrouped) {
                CommentPinFaceGroup(
                    face = faceSize,
                    hasOverflow = hasOverflow,
                    overflowCount = overflowCount,
                    overflowIconSize = size.overflowIconSize(),
                    modifier = Modifier.layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints)
                        val ringPx = CommentPinTokens.RingWidth.roundToPx()
                        layout(placeable.width - ringPx, placeable.height) {
                            placeable.place(-ringPx, 0)
                        }
                    },
                ) {
                    avatarParticipants.forEach { participant ->
                        CommentPinFace(
                            user = participant,
                            face = faceSize,
                            showRing = true,
                            modifier = Modifier.clearAndSetSemantics {},
                        )
                    }
                }
            } else {
                CommentPinFace(
                    user = avatarParticipants.first(),
                    face = faceSize,
                    showRing = false,
                    modifier = Modifier.clearAndSetSemantics {},
                )
            }
            if (withCount) {
                Row(
                    modifier = Modifier
                        .clearAndSetSemantics {}
                        .padding(end = CommentPinTokens.TrailingPaddingEnd),
                    horizontalArrangement = Arrangement.spacedBy(CommentPinTokens.Gap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isGrouped) {
                        Text(
                            text = resolvedThreadCount.toString(),
                            style = textStyle,
                            color = textColor,
                            maxLines = 1,
                        )
                    }
                    if (hasUnread) {
                        Box(
                            modifier = Modifier
                                .size(CommentPinTokens.UnreadDotSize)
                                .clip(CircleShape)
                                .background(scheme.fromToken(CommentPinTokens.UnreadDotColor)),
                        )
                    }
                }
            }
        }
    }

    val hasTooltip = !isDisabled && label.isNotBlank()
    Tooltip(
        text = label,
        placement = PopupPlacement.Above,
        enabled = hasTooltip,
    ) {
        marker()
    }
}

private fun takeDistinctParticipants(
    participants: List<CommentUser>,
    limit: Int,
): List<CommentUser> {
    val result = ArrayList<CommentUser>(minOf(participants.size, limit))
    val seen = HashSet<String>()
    for (participant in participants) {
        if (!seen.add(participant.id)) continue
        result += participant
        if (result.size == limit) break
    }
    return result
}

private fun CommentPinSize.elementSize(): Dp = when (this) {
    CommentPinSize.Sm -> CommentPinTokens.ElementSm
    CommentPinSize.Md -> CommentPinTokens.ElementMd
    CommentPinSize.Lg -> CommentPinTokens.ElementLg
}

private fun CommentPinSize.faceSize(): Dp = when (this) {
    CommentPinSize.Sm -> CommentPinTokens.FaceSm
    CommentPinSize.Md -> CommentPinTokens.FaceMd
    CommentPinSize.Lg -> CommentPinTokens.FaceLg
}

private fun CommentPinSize.overflowIconSize(): Dp = when (this) {
    CommentPinSize.Sm, CommentPinSize.Md -> CommentPinTokens.IconSizeSm
    CommentPinSize.Lg -> CommentPinTokens.IconSizeLg
}

@Composable
private fun CommentPinFace(
    user: CommentUser,
    face: Dp,
    showRing: Boolean,
    modifier: Modifier = Modifier,
) {
    val scheme = C5Theme.colorScheme
    val background = scheme.fromToken(CommentPinTokens.FaceBackground)
    val content = scheme.fromToken(CommentPinTokens.FaceContent)
    val ringColor = scheme.fromToken(CommentPinTokens.RingColor)
    val shape = CircleShape
    Box(
        modifier = modifier
            .size(face)
            .clip(shape)
            .background(background)
            .then(
                if (showRing) {
                    Modifier.border(CommentPinTokens.RingWidth, ringColor, shape)
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        val painter = user.painter
        val initials = commentPinInitialsOf(user.name)
        when {
            painter != null -> Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier.size(face),
                contentScale = ContentScale.Crop,
            )

            initials != null -> {
                val fontSize = (face.value * CommentPinTokens.FaceInitialsRatio).sp
                Text(
                    text = initials,
                    style = C5Theme.typography.body.copy(
                        fontSize = fontSize,
                        lineHeight = fontSize,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    ),
                    color = content,
                    maxLines = 1,
                )
            }

            else -> PersonSilhouette(
                modifier = Modifier.size(face * CommentPinTokens.FaceIconRatio),
                color = content,
            )
        }
    }
}

@Composable
private fun CommentPinFaceGroup(
    face: Dp,
    hasOverflow: Boolean,
    overflowCount: Int,
    overflowIconSize: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(
        modifier = modifier,
        content = {
            content()
            if (hasOverflow) {
                CommentPinOverflowCircle(
                    face = face,
                    iconSize = overflowIconSize,
                    modifier = Modifier.clearAndSetSemantics {},
                )
            }
        },
    ) { measurables, constraints ->
        val facePx = face.roundToPx()
        val overlapPx = (face * CommentPinTokens.FaceOverlapRatio).roundToPx()
        val step = (facePx - overlapPx).coerceAtLeast(1)
        val placeables = measurables.map { it.measure(Constraints.fixed(facePx, facePx)) }
        val width = if (placeables.isEmpty()) 0 else step * (placeables.size - 1) + facePx
        layout(width, facePx) {
            placeables.forEachIndexed { index, placeable ->
                placeable.placeRelative(x = index * step, y = 0)
            }
        }
    }
}

@Composable
private fun CommentPinOverflowCircle(
    face: Dp,
    iconSize: Dp,
    modifier: Modifier = Modifier,
) {
    val scheme = C5Theme.colorScheme
    val shape = CircleShape
    Box(
        modifier = modifier
            .size(face)
            .clip(shape)
            .background(scheme.fromToken(CommentPinTokens.OverflowBackground))
            .background(scheme.fromToken(CommentPinTokens.OverflowTint))
            .border(
                CommentPinTokens.RingWidth,
                scheme.fromToken(CommentPinTokens.RingColor),
                shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = C5Icons.More,
            contentDescription = null,
            size = iconSize,
            tint = scheme.fromToken(CommentPinTokens.OverflowContent),
        )
    }
}

private fun commentPinInitialsOf(name: String): String? {
    if (name.isBlank()) return null
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    val letters = words.mapNotNull { word -> word.firstOrNull { it.isLetterOrDigit() } }
    if (letters.isEmpty()) return null
    return buildString {
        append(letters.first().uppercaseChar())
        if (letters.size > 1) append(letters.last().uppercaseChar())
    }
}

@Composable
private fun PersonSilhouette(modifier: Modifier, color: Color) {
    Canvas(modifier = modifier) {
        val headRadius = size.minDimension * 0.2f
        drawCircle(
            color = color,
            radius = headRadius,
            center = Offset(size.width / 2f, size.height * 0.3f),
        )
        val bodyWidth = size.width * 0.7f
        val bodyTop = size.height * 0.56f
        drawArc(
            color = color,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset((size.width - bodyWidth) / 2f, bodyTop),
            size = Size(bodyWidth, size.height * 0.5f),
        )
    }
}
