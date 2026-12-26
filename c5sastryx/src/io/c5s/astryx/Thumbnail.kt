package io.c5s.astryx

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.ThumbnailTokens

/**
 * 64×64 square media thumbnail: element radius, neutral surface, 1dp inset border and a 24dp
 * placeholder glyph when no [painter] is given. Optional [onClick] and [onRemove] actions.
 */
@Composable
public fun Thumbnail(
    modifier: Modifier = Modifier,
    painter: Painter? = null,
    contentDescription: String? = null,
    label: String? = null,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
) {
    val shape = C5Theme.shapes.fromToken(ThumbnailTokens.Radius)
    val borderColor = C5Theme.colorScheme.fromToken(ThumbnailTokens.Border)
    val background = C5Theme.colorScheme.fromToken(ThumbnailTokens.Background)
    val placeholderColor = C5Theme.colorScheme.fromToken(ThumbnailTokens.PlaceholderColor)
    val description = contentDescription ?: label
    Box(
        modifier = modifier
            .size(ThumbnailTokens.Width)
            .alpha(if (enabled) 1f else ThumbnailTokens.DisabledAlpha)
            .clip(shape)
            .background(background)
            .then(
                if (onClick != null) {
                    Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .border(ThumbnailTokens.BorderWidth, borderColor, shape)
            .semantics { if (description != null) this.contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        when {
            painter != null -> Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )

            isLoading -> Skeleton(
                width = ThumbnailTokens.Width,
                height = ThumbnailTokens.Width,
                radius = SkeletonRadius.Inner,
            )

            else -> ThumbnailPlaceholder(
                modifier = Modifier.size(ThumbnailTokens.PlaceholderIconSize),
                color = placeholderColor,
            )
        }
        if (onRemove != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(C5Theme.spacing.spacing1)
                    .size(ThumbnailTokens.RemoveButtonSize)
                    .clip(CircleShape)
                    .background(C5Theme.colorScheme.fromToken(ThumbnailTokens.RemoveButtonBackground))
                    .clickable(enabled = enabled, role = Role.Button, onClick = onRemove),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = C5Icons.Close,
                    contentDescription = "Remove ${label ?: description ?: "thumbnail"}",
                    size = ThumbnailTokens.RemoveIconSize,
                    tint = C5Theme.colorScheme.fromToken(ThumbnailTokens.RemoveButtonIcon),
                )
            }
        }
    }
}

@Composable
private fun ThumbnailPlaceholder(modifier: Modifier, color: Color) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.08f
        val inset = stroke / 2f
        val frame = Size(size.width - stroke, size.height - stroke)
        drawRoundRect(
            color = color,
            topLeft = Offset(inset, inset),
            size = frame,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.minDimension * 0.12f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke),
        )
        drawCircle(
            color = color,
            radius = size.minDimension * 0.08f,
            center = Offset(size.width * 0.34f, size.height * 0.34f),
        )
        val hills = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.72f)
            lineTo(size.width * 0.42f, size.height * 0.48f)
            lineTo(size.width * 0.58f, size.height * 0.62f)
            lineTo(size.width * 0.7f, size.height * 0.52f)
            lineTo(size.width * 0.84f, size.height * 0.72f)
            close()
        }
        drawPath(hills, color = color)
    }
}
