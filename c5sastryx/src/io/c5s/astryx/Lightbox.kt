package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.internal.OverlayTestTags
import io.c5s.astryx.tokens.LightboxTokens
import io.c5s.astryx.tokens.ShapeKeyTokens

/** Resolved colors for a [Lightbox]. */
@Immutable
public data class LightboxColors(
    val scrimColor: Color,
    val controlBackingColor: Color,
    val controlContentColor: Color,
    val counterBackingColor: Color,
    val counterContentColor: Color,
    val captionBackingColor: Color,
    val captionContentColor: Color,
)

/** Defaults for [Lightbox]. */
public object LightboxDefaults {
    /** Insets from the viewport edges for controls and counter (spacing step 3 = 12dp). */
    public val inset: Dp = LightboxTokens.Inset

    /** Diameter of the circular close/prev/next controls (32dp). */
    public val controlSize: Dp = LightboxTokens.ControlSize

    /** Maximum caption width (600dp). */
    public val captionMaxWidth: Dp = LightboxTokens.CaptionMaxWidth

    /** Resolved lightbox colors in the current theme. */
    @Composable
    public fun colors(): LightboxColors {
        val scheme = C5Theme.colorScheme
        return LightboxColors(
            scrimColor = scheme.fromToken(LightboxTokens.ScrimColor),
            controlBackingColor = scheme.fromToken(LightboxTokens.ControlBackingColor)
                .copy(alpha = LightboxTokens.ControlBackingAlpha),
            controlContentColor = scheme.fromToken(LightboxTokens.ContentColor),
            counterBackingColor = scheme.fromToken(LightboxTokens.CounterBackingColor)
                .copy(alpha = LightboxTokens.CounterBackingAlpha),
            counterContentColor = scheme.fromToken(LightboxTokens.CounterTextColor),
            captionBackingColor = scheme.fromToken(LightboxTokens.CaptionBackingColor)
                .copy(alpha = LightboxTokens.CaptionBackingAlpha),
            captionContentColor = scheme.fromToken(LightboxTokens.CaptionTextColor),
        )
    }
}

/**
 * Full-screen media viewer: [media] painted over the overlay scrim, with a page counter,
 * close/previous/next controls and an optional caption band.
 *
 * Page state is controlled through [index] or uncontrolled through [defaultIndex]; both modes
 * notify [onIndexChange]. Controls and caption sit on translucent neutral backing with on-dark
 * content so they stay legible over any media. When [hasZoom] is enabled the media supports
 * pinch/scroll zoom (1x–4x) with double-tap toggle; zoom resets on page change.
 *
 * @param onDismissRequest called on close, scrim tap or Escape.
 * @param modifier modifier applied to the lightbox root.
 * @param visible when `false` nothing is composed; defaults to `true`.
 * @param pageCount total number of media pages; controls appear when more than one.
 * @param index controlled current page (0-based); when non-null overrides internal state.
 * @param defaultIndex initial page for uncontrolled usage.
 * @param onIndexChange called with the new page index when navigating.
 * @param caption optional caption shown in a band at the bottom.
 * @param hasZoom enables pinch/double-tap zoom on the media.
 * @param colors resolved colors; defaults to [LightboxDefaults.colors].
 * @param media renders the media for the given 0-based page index.
 */
@Composable
public fun Lightbox(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    pageCount: Int = 1,
    index: Int? = null,
    defaultIndex: Int = 0,
    onIndexChange: ((Int) -> Unit)? = null,
    caption: String? = null,
    hasZoom: Boolean = false,
    colors: LightboxColors = LightboxDefaults.colors(),
    media: @Composable (Int) -> Unit,
) {
    if (!visible) return
    val pages = pageCount.coerceAtLeast(0)
    var internalIndex by remember { mutableIntStateOf(defaultIndex) }
    val current = if (pages == 0) 0 else (index ?: internalIndex).coerceIn(0, pages - 1)
    val scheme = C5Theme.colorScheme
    val sizes = C5Theme.sizes
    val shape: Shape = ShapeKeyTokens.Full.value
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val transformableState = rememberTransformableState { _, zoomChange, offsetChange, _ ->
        val newScale = (scale * zoomChange).coerceIn(1f, LightboxTokens.MaxZoom)
        scale = newScale
        offset = if (newScale > 1f) offset + offsetChange else Offset.Zero
    }
    LaunchedEffect(current) {
        scale = 1f
        offset = Offset.Zero
    }
    val scrimInteraction = remember { MutableInteractionSource() }
    val controlInteraction = remember { MutableInteractionSource() }
    val controlIndication = C5OverlayIndication(
        hoverColor = scheme.overlayHover,
        pressedColor = scheme.overlayPressed,
        focusColor = scheme.accent,
        focusWidth = sizes.focusWidth,
        focusOffset = sizes.focusOffset,
        shape = shape,
    )
    fun navigate(delta: Int) {
        val target = current + delta
        if (target !in 0 until pages) return
        if (index == null) internalIndex = target
        onIndexChange?.invoke(target)
    }
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.scrimColor)
                .semantics { paneTitle = "Lightbox" }
                .clickable(
                    interactionSource = scrimInteraction,
                    indication = null,
                    onClick = onDismissRequest,
                ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(hasZoom) {
                        detectTapGestures(
                            onDoubleTap = if (hasZoom) {
                                { scale = if (scale > 1f) 1f else 2f; if (scale == 1f) offset = Offset.Zero }
                            } else {
                                null
                            },
                            onTap = { onDismissRequest() },
                        )
                    }
                    .then(if (hasZoom) Modifier.transformable(transformableState) else Modifier),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (pages > 0) media(current)
                }
            }
            if (pages > 1) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(LightboxDefaults.inset)
                        .pointerInput(Unit) { detectTapGestures {} },
                ) {
                    Surface(
                        modifier = Modifier.testTag(OverlayTestTags.LightboxCounter),
                        shape = LightboxTokens.CounterShape.value,
                        color = colors.counterBackingColor,
                        contentColor = colors.counterContentColor,
                    ) {
                        Box(
                            modifier = Modifier.padding(
                                horizontal = LightboxTokens.CounterPaddingInline,
                                vertical = LightboxTokens.CounterPaddingBlock,
                            ),
                        ) {
                            Text(
                                text = "${current + 1} / $pages",
                                style = LightboxTokens.CounterTextStyle.value,
                                color = colors.counterContentColor,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            LightboxControl(
                icon = C5Icons.Close,
                label = "Close",
                tag = OverlayTestTags.LightboxClose,
                onClick = onDismissRequest,
                enabled = true,
                colors = colors,
                interactionSource = controlInteraction,
                indication = controlIndication,
                modifier = Modifier.align(Alignment.TopEnd),
            )
            if (pages > 1) {
                LightboxControl(
                    icon = C5Icons.ChevronLeft,
                    label = "Previous",
                    tag = OverlayTestTags.LightboxPrev,
                    onClick = { navigate(-1) },
                    enabled = current > 0,
                    colors = colors,
                    interactionSource = controlInteraction,
                    indication = controlIndication,
                    modifier = Modifier.align(Alignment.CenterStart),
                )
                LightboxControl(
                    icon = C5Icons.ChevronRight,
                    label = "Next",
                    tag = OverlayTestTags.LightboxNext,
                    onClick = { navigate(1) },
                    enabled = current < pages - 1,
                    colors = colors,
                    interactionSource = controlInteraction,
                    indication = controlIndication,
                    modifier = Modifier.align(Alignment.CenterEnd),
                )
            }
            if (!caption.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(colors.captionBackingColor)
                        .pointerInput(Unit) { detectTapGestures {} }
                        .testTag(OverlayTestTags.LightboxCaption)
                        .padding(bottom = LightboxTokens.CaptionBandPaddingBottom),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(LightboxTokens.CaptionBandHeight),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Text(
                            text = caption,
                            modifier = Modifier
                                .widthIn(max = LightboxDefaults.captionMaxWidth)
                                .testTag(OverlayTestTags.LightboxCaptionText)
                                .padding(
                                    start = LightboxTokens.CaptionPaddingInline,
                                    end = LightboxTokens.CaptionPaddingInline,
                                    top = LightboxTokens.CaptionPaddingTop,
                                    bottom = LightboxTokens.CaptionPaddingBottom,
                                ),
                            style = LightboxTokens.CaptionTextStyle.value,
                            color = colors.captionContentColor,
                            maxLines = 2,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LightboxControl(
    icon: ImageVector,
    label: String,
    tag: String,
    onClick: () -> Unit,
    enabled: Boolean,
    colors: LightboxColors,
    interactionSource: MutableInteractionSource,
    indication: androidx.compose.foundation.IndicationNodeFactory,
    modifier: Modifier = Modifier,
) {
    val shape = ShapeKeyTokens.Full.value
    Box(modifier = modifier.padding(LightboxDefaults.inset)) {
        Box(
            modifier = Modifier
                .size(LightboxDefaults.controlSize)
                .testTag(tag)
                .alpha(if (enabled) 1f else LightboxTokens.ControlDisabledAlpha)
                .clip(shape)
                .background(colors.controlBackingColor)
                .clickable(
                    interactionSource = interactionSource,
                    indication = indication,
                    enabled = enabled,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                size = LightboxTokens.ControlIconSize,
                tint = colors.controlContentColor,
            )
        }
    }
}
