package io.c5s.astryx

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.c5s.astryx.tokens.AvatarTokens
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale

/** Named avatar sizes: `xsm` 20dp, `sm` 24dp, `md` 36dp, `lg` 48dp, `xl` 128dp. */
public enum class AvatarSize {
    XSm,
    Sm,
    Md,
    Lg,
    Xl,
}

/** Avatar shape variants: `circle` (full), `rounded` (element radius), `square` (none). */
public enum class AvatarShape {
    Circle,
    Rounded,
    Square,
}

/** Resolved colors of an [Avatar] fallback. */
@Immutable
public data class AvatarColors(
    val containerColor: Color,
    val contentColor: Color,
)

/** Defaults for [Avatar]. */
public object AvatarDefaults {
    @Composable
    public fun size(size: AvatarSize): Dp = when (size) {
        AvatarSize.XSm -> AvatarTokens.SizeXSm
        AvatarSize.Sm -> AvatarTokens.SizeSm
        AvatarSize.Md -> AvatarTokens.SizeMd
        AvatarSize.Lg -> AvatarTokens.SizeLg
        AvatarSize.Xl -> AvatarTokens.SizeXl
    }

    @Composable
    public fun shape(shape: AvatarShape): Shape = when (shape) {
        AvatarShape.Circle -> C5Theme.shapes.fromToken(io.c5s.astryx.tokens.ShapeKeyTokens.Full)
        AvatarShape.Rounded -> C5Theme.shapes.fromToken(io.c5s.astryx.tokens.ShapeKeyTokens.Element)
        AvatarShape.Square -> C5Theme.shapes.fromToken(io.c5s.astryx.tokens.ShapeKeyTokens.None)
    }

    @Composable
    public fun colors(): AvatarColors = AvatarColors(
        containerColor = C5Theme.colorScheme.fromToken(AvatarTokens.Background),
        contentColor = C5Theme.colorScheme.fromToken(AvatarTokens.Content),
    )
}

/** The avatar size at the call site's position; used by [AvatarStatusDot] to pick its tier. */
internal val LocalAvatarSize: ProvidableCompositionLocal<Dp> =
    staticCompositionLocalOf { AvatarTokens.SizeMd }

/** Whether the avatar sits inside an [AvatarGroup] and therefore draws the surface ring. */
internal val LocalAvatarGroup: ProvidableCompositionLocal<Boolean> =
    staticCompositionLocalOf { false }

/**
 * Person or team avatar: photo ([painter]) when available, otherwise initials from [name], or a
 * default person silhouette. [status] sits in the bottom inline-end corner (typically an
 * [AvatarStatusDot]); [onClick] makes the avatar an interactive button.
 */
@Composable
public fun Avatar(
    modifier: Modifier = Modifier,
    name: String? = null,
    alt: String? = null,
    size: AvatarSize = AvatarSize.Md,
    shape: AvatarShape = AvatarShape.Circle,
    painter: Painter? = null,
    colors: AvatarColors = AvatarDefaults.colors(),
    onClick: (() -> Unit)? = null,
    status: (@Composable BoxScope.() -> Unit)? = null,
) {
    val sizeDp = AvatarDefaults.size(size)
    val avatarShape = AvatarDefaults.shape(shape)
    val inGroup = LocalAvatarGroup.current
    val label = alt ?: name
    val initials = initialsOf(name)
    val fontSize = (sizeDp.value * AvatarTokens.InitialsFontRatio).sp
    val baseModifier = modifier
        .size(sizeDp)
        .clip(avatarShape)
        .background(colors.containerColor)
        .then(
            if (inGroup) {
                Modifier.border(AvatarTokens.RingWidth, C5Theme.colorScheme.fromToken(AvatarTokens.RingColor), avatarShape)
            } else {
                Modifier
            },
        )
        .then(
            if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier,
        )
        .semantics { if (label != null) contentDescription = label }
    Box(modifier = baseModifier, contentAlignment = Alignment.Center) {
        when {
            painter != null -> Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )

            initials != null -> Text(
                text = initials,
                style = C5Theme.typography.body.copy(
                    fontSize = fontSize,
                    lineHeight = fontSize,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                ),
                color = colors.contentColor,
                maxLines = 1,
            )

            else -> PersonSilhouette(
                modifier = Modifier.size(sizeDp * AvatarTokens.DefaultIconRatio),
                color = colors.contentColor,
            )
        }
        if (status != null) {
            CompositionLocalProvider(LocalAvatarSize provides sizeDp) {
                Box(modifier = Modifier.align(Alignment.BottomEnd)) { status() }
            }
        }
    }
}

@Composable
private fun PersonSilhouette(modifier: Modifier, color: Color) {
    Canvas(modifier = modifier) {
        val headRadius = size.minDimension * 0.2f
        drawCircle(color = color, radius = headRadius, center = Offset(size.width / 2f, size.height * 0.3f))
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

private fun initialsOf(name: String?): String? {
    if (name.isNullOrBlank()) return null
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    val letters = words.mapNotNull { word ->
        word.firstOrNull { it.isLetterOrDigit() }
    }
    if (letters.isEmpty()) return null
    return buildString {
        append(letters.first().uppercaseChar())
        if (letters.size > 1) append(letters.last().uppercaseChar())
    }
}

/** Variants of [AvatarStatusDot]; each has a distinct shape as well as colour. */
public enum class AvatarStatusVariant {
    Success,
    Neutral,
    Error,
}

/**
 * Presence dot for an [Avatar]'s corner. Its geometry follows the avatar size tier it is composed
 * in: ≤36dp → 10dp dot/1dp border; 40–72dp → 20dp/2dp with 12dp icon; ≥96dp → 32dp/4dp with 18dp
 * icon. Built-in glyphs: `success` plain filled dot, `neutral` ring, `error` minus bar.
 */
@Composable
public fun AvatarStatusDot(
    modifier: Modifier = Modifier,
    variant: AvatarStatusVariant = AvatarStatusVariant.Success,
    label: String? = null,
    icon: (@Composable () -> Unit)? = null,
) {
    val avatarSize = LocalAvatarSize.current
    val small = avatarSize <= AvatarTokens.SizeMd
    val medium = !small && avatarSize <= 72.dp
    val dotSize: Dp
    val borderWidth: Dp
    val field: Dp
    val iconSize: Dp
    val stroke: Float
    when {
        small -> {
            dotSize = AvatarTokens.StatusSmallDot
            borderWidth = AvatarTokens.StatusSmallBorder
            field = AvatarTokens.StatusSmallField
            iconSize = AvatarTokens.StatusSmallIcon
            stroke = AvatarTokens.StatusSmallStroke
        }
        medium -> {
            dotSize = AvatarTokens.StatusMediumDot
            borderWidth = AvatarTokens.StatusMediumBorder
            field = AvatarTokens.StatusMediumField
            iconSize = AvatarTokens.StatusMediumIcon
            stroke = AvatarTokens.StatusMediumStroke
        }
        else -> {
            dotSize = AvatarTokens.StatusLargeDot
            borderWidth = AvatarTokens.StatusLargeBorder
            field = AvatarTokens.StatusLargeField
            iconSize = AvatarTokens.StatusLargeIcon
            stroke = AvatarTokens.StatusLargeStroke
        }
    }
    val plate: Color
    val ink: Color
    when (variant) {
        AvatarStatusVariant.Success -> {
            plate = C5Theme.colorScheme.fromToken(AvatarTokens.StatusSuccessBackground)
            ink = C5Theme.colorScheme.fromToken(AvatarTokens.StatusSuccessInk)
        }
        AvatarStatusVariant.Neutral -> {
            plate = C5Theme.colorScheme.fromToken(AvatarTokens.StatusNeutralBackground)
            ink = C5Theme.colorScheme.fromToken(AvatarTokens.StatusNeutralInk)
        }
        AvatarStatusVariant.Error -> {
            plate = C5Theme.colorScheme.fromToken(AvatarTokens.StatusErrorBackground)
            ink = C5Theme.colorScheme.fromToken(AvatarTokens.StatusErrorInk)
        }
    }
    val showIcon = icon != null && !small
    Box(
        modifier = modifier
            .size(dotSize)
            .clip(CircleShape)
            .background(plate)
            .border(
                width = borderWidth,
                color = C5Theme.colorScheme.fromToken(AvatarTokens.StatusBorder),
                shape = CircleShape,
            )
            .semantics { if (label != null) contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        if (showIcon) {
            Box(modifier = Modifier.size(iconSize), contentAlignment = Alignment.Center) { icon() }
        } else {
            val glyphColor = ink
            Canvas(modifier = Modifier.size(field)) {
                when (variant) {
                    AvatarStatusVariant.Neutral -> drawCircle(
                        color = glyphColor,
                        radius = size.minDimension / 2f - stroke,
                        style = Stroke(width = stroke),
                    )
                    AvatarStatusVariant.Error -> {
                        val half = size.width * AvatarTokens.MinusBarSpan / 2f
                        drawLine(
                            color = glyphColor,
                            start = Offset(size.width / 2f - half, size.height / 2f),
                            end = Offset(size.width / 2f + half, size.height / 2f),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round,
                        )
                    }
                    AvatarStatusVariant.Success -> Unit
                }
            }
        }
    }
}

/**
 * Stacked avatars with a 25% overlap; every face (including the overflow indicator) draws a 2dp
 * surface ring. [overflowCount] appends a "+N" face after [content].
 */
@Composable
public fun AvatarGroup(
    modifier: Modifier = Modifier,
    size: AvatarSize = AvatarSize.Md,
    shape: AvatarShape = AvatarShape.Circle,
    overlap: Dp? = null,
    overflowCount: Int = 0,
    content: @Composable () -> Unit,
) {
    val sizeDp = AvatarDefaults.size(size)
    val overlapDp = overlap ?: (sizeDp * AvatarTokens.OverlapRatio)
    val overlapPx = with(androidx.compose.ui.platform.LocalDensity.current) { overlapDp.roundToPx() }
    Layout(
        modifier = modifier,
        content = {
            CompositionLocalProvider(
                LocalAvatarSize provides sizeDp,
                LocalAvatarGroup provides true,
            ) {
                content()
                if (overflowCount > 0) {
                    AvatarGroupOverflow(count = overflowCount, size = size, shape = shape)
                }
            }
        },
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
        val step = (sizeDp.roundToPx() - overlapPx).coerceAtLeast(1)
        val width = if (placeables.isEmpty()) 0 else step * (placeables.size - 1) + sizeDp.roundToPx()
        val height = placeables.maxOfOrNull { it.height } ?: sizeDp.roundToPx()
        layout(width, height) {
            placeables.forEachIndexed { index, placeable: Placeable ->
                placeable.placeRelative(x = index * step, y = 0)
            }
        }
    }
}

/** "+N" overflow face appended to an [AvatarGroup]. */
@Composable
public fun AvatarGroupOverflow(
    count: Int,
    modifier: Modifier = Modifier,
    size: AvatarSize = AvatarSize.Md,
    shape: AvatarShape = AvatarShape.Circle,
) {
    val sizeDp = AvatarDefaults.size(size)
    val avatarShape = AvatarDefaults.shape(shape)
    val colors = AvatarDefaults.colors()
    val fontSize = (sizeDp.value * AvatarTokens.StatusTextRatio).sp
    Box(
        modifier = modifier
            .size(sizeDp)
            .clip(avatarShape)
            .background(colors.containerColor)
            .border(AvatarTokens.RingWidth, C5Theme.colorScheme.fromToken(AvatarTokens.RingColor), avatarShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "+$count",
            style = C5Theme.typography.body.copy(
                fontSize = fontSize,
                lineHeight = fontSize,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            ),
            color = colors.contentColor,
            maxLines = 1,
        )
    }
}
