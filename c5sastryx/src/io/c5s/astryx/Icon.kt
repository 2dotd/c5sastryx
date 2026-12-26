package io.c5s.astryx

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Defaults for [Icon], using the Astryx icon size scale (web `rem` values at a 16px root:
 * xsm 12, sm 16, md 20, lg 24).
 */
public object IconDefaults {
    public val SizeXSm: Dp = 12.dp
    public val SizeSm: Dp = 16.dp
    public val SizeMd: Dp = 20.dp
    public val SizeLg: Dp = 24.dp

    /** The default icon size — Astryx `md`, 20.dp. */
    public val Size: Dp = SizeMd
}

/**
 * Draws [imageVector] tinted with [tint], defaulting to [LocalContentColor].
 *
 * The twin of material3's `Icon`: single-color icons follow the ambient content color so they stay
 * legible on any [Surface]. Pass [Color.Unspecified] for [tint] to draw the vector's own colors.
 *
 * @param imageVector vector asset to draw; see [io.c5s.astryx.icons.C5Icons] for the built-in set.
 * @param contentDescription accessible description, or `null` for decorative icons.
 * @param modifier modifier applied to the icon.
 * @param size width and height of the icon.
 * @param tint color filter applied to the icon; [Color.Unspecified] leaves it untinted.
 */
@Composable
public fun Icon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = IconDefaults.Size,
    tint: Color = LocalContentColor.current,
) {
    Icon(
        painter = rememberVectorPainter(imageVector),
        contentDescription = contentDescription,
        modifier = modifier,
        size = size,
        tint = tint,
    )
}

/**
 * Draws [bitmap] tinted with [tint], defaulting to [LocalContentColor].
 *
 * @param bitmap bitmap to draw.
 * @param contentDescription accessible description, or `null` for decorative icons.
 * @param modifier modifier applied to the icon.
 * @param size width and height of the icon.
 * @param tint color filter applied to the icon; [Color.Unspecified] leaves it untinted.
 */
@Composable
public fun Icon(
    bitmap: ImageBitmap,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = IconDefaults.Size,
    tint: Color = LocalContentColor.current,
) {
    val painter = remember(bitmap) { BitmapPainter(bitmap) }
    Icon(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier,
        size = size,
        tint = tint,
    )
}

/**
 * Draws [painter] tinted with [tint], defaulting to [LocalContentColor].
 *
 * @param painter painter to draw.
 * @param contentDescription accessible description, or `null` for decorative icons.
 * @param modifier modifier applied to the icon.
 * @param size width and height of the icon.
 * @param tint color filter applied to the icon; [Color.Unspecified] leaves it untinted.
 */
@Composable
public fun Icon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = IconDefaults.Size,
    tint: Color = LocalContentColor.current,
) {
    val colorFilter =
        remember(tint) { if (tint == Color.Unspecified) null else ColorFilter.tint(tint) }
    Image(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        colorFilter = colorFilter,
    )
}

/**
 * Draws [painter] with a dynamic [tint] producer; re-draws when the produced color changes.
 *
 * @param painter painter to draw.
 * @param tint supplies the tint color per draw; `null` leaves the painter untinted.
 * @param contentDescription accessible description, or `null` for decorative icons.
 * @param modifier modifier applied to the icon.
 * @param size width and height of the icon.
 */
@Composable
public fun Icon(
    painter: Painter,
    tint: ColorProducer?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = IconDefaults.Size,
) {
    Icon(
        painter = painter,
        contentDescription = contentDescription,
        modifier =
            modifier.size(size).drawWithCache {
                val layer = obtainGraphicsLayer()
                layer.apply {
                    record { drawContent() }
                    tint?.let { this@apply.colorFilter = ColorFilter.tint(it()) }
                }
                onDrawWithContent { drawLayer(graphicsLayer = layer) }
            },
        tint = Color.Unspecified,
    )
}
