package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.CarouselTokens
import kotlinx.coroutines.launch

/** Defaults for [Carousel]. */
public object CarouselDefaults {
    /** Gap between slides (spacing step 1 = 4dp). */
    public val Gap: Dp = CarouselTokens.Gap

    /** No inline padding. */
    public val Padding: Dp = CarouselTokens.PaddingNone

    /** Edge fade gradient width (spacing step 1 = 4dp). */
    public val EdgeFadeWidth: Dp = CarouselTokens.FadeWidth
}

/**
 * State and imperative controls for a [Carousel], created with [rememberCarouselState].
 *
 * [scrollNext]/[scrollPrev] move about one view ([hasLoop] wraps at the edges when the content
 * overflows); [scrollTo] brings the 0-based slide to the start edge; [canScrollNext]/[canScrollPrev]
 * read the live reachable edges.
 */
public class CarouselState internal constructor(
    internal val listState: LazyListState,
) {
    internal var nextAction: (() -> Unit)? = null
    internal var prevAction: (() -> Unit)? = null
    internal var toAction: ((Int) -> Unit)? = null
    internal var nextQuery: (() -> Boolean)? = null
    internal var prevQuery: (() -> Boolean)? = null

    public fun scrollNext() {
        nextAction?.invoke()
    }

    public fun scrollPrev() {
        prevAction?.invoke()
    }

    public fun scrollTo(index: Int) {
        toAction?.invoke(index)
    }

    public val canScrollNext: Boolean
        get() = nextQuery?.invoke() ?: false

    public val canScrollPrev: Boolean
        get() = prevQuery?.invoke() ?: false
}

/** Remembers a [CarouselState] for [Carousel]. */
@Composable
public fun rememberCarouselState(): CarouselState = remember { CarouselState(LazyListState()) }

private enum class CarouselEdgeFade {
    None,
    Start,
    End,
    Both,
}

/**
 * Horizontal scroll container for slides with fade-edge overflow hints, optional circular prev/next
 * buttons overlaid on the edge midpoints, optional wrap-around looping ([hasLoop]), optional
 * start-edge snapping ([hasSnap]) and optional inline scroll [padding].
 *
 * The root is a labelled region ([label], default "Carousel"); every slide wrapper is an accessible
 * group named "Slide N of M". Buttons are hidden (not focusable, not in the semantics tree) at an
 * edge that cannot scroll; with [hasLoop] and overflowing content both stay visible and wrap. A
 * gradient mask fades whichever edges hide more content when [hasEdgeFade] is on.
 */
@Composable
public fun Carousel(
    itemCount: Int,
    modifier: Modifier = Modifier,
    state: CarouselState = rememberCarouselState(),
    gap: Dp = CarouselDefaults.Gap,
    hasButtons: Boolean = true,
    hasEdgeFade: Boolean = true,
    hasLoop: Boolean = false,
    hasSnap: Boolean = false,
    padding: Dp = CarouselDefaults.Padding,
    label: String = CarouselTokens.DefaultLabel,
    itemContent: @Composable (index: Int) -> Unit,
) {
    val listState = state.listState
    val count = itemCount.coerceAtLeast(0)
    val canScrollPrev by remember { derivedStateOf { listState.canScrollBackward } }
    val canScrollNext by remember { derivedStateOf { listState.canScrollForward } }
    val hasOverflow = canScrollPrev || canScrollNext
    val loopActive = hasLoop && hasOverflow
    val canScrollStart = loopActive || canScrollPrev
    val canScrollEnd = loopActive || canScrollNext

    val scope = rememberCoroutineScope()
    val scrollBy: (Int) -> Unit = { direction ->
        scope.launch {
            if (count <= 0) return@launch
            if (loopActive) {
                if (direction > 0 && !listState.canScrollForward) {
                    listState.animateScrollToItem(0)
                    return@launch
                }
                if (direction < 0 && !listState.canScrollBackward) {
                    listState.animateScrollToItem((count - 1).coerceAtLeast(0))
                    return@launch
                }
            }
            val info = listState.layoutInfo
            val viewport = info.viewportSize.width
            val itemWidth = info.visibleItemsInfo.firstOrNull()?.size ?: viewport
            val amount = viewport - (itemWidth * 0.5f).toInt()
            val delta = maxOf(amount, itemWidth)
            if (delta > 0) {
                listState.animateScrollBy(direction * delta.toFloat())
            }
        }
    }
    val scrollTo: (Int) -> Unit = { index ->
        scope.launch {
            if (count > 0) {
                listState.animateScrollToItem(index.coerceIn(0, count - 1))
            }
        }
    }

    state.nextAction = { scrollBy(1) }
    state.prevAction = { scrollBy(-1) }
    state.toAction = scrollTo
    state.nextQuery = { if (hasLoop) hasOverflow else listState.canScrollForward }
    state.prevQuery = { if (hasLoop) hasOverflow else listState.canScrollBackward }

    val fade = when {
        !hasEdgeFade -> CarouselEdgeFade.None
        loopActive || (canScrollPrev && canScrollNext) -> CarouselEdgeFade.Both
        canScrollPrev -> CarouselEdgeFade.Start
        canScrollNext -> CarouselEdgeFade.End
        else -> CarouselEdgeFade.None
    }

    val density = LocalDensity.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val fadeWidthPx = with(density) { CarouselDefaults.EdgeFadeWidth.toPx() }
    val fadeMidPx = with(density) { CarouselTokens.FadeMidWidth.toPx() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = label },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (fade != CarouselEdgeFade.None) {
                        Modifier
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            .drawWithContent {
                                drawContent()
                                if (size.width > 0f) {
                                    drawRect(
                                        brush = edgeFadeBrush(
                                            fade = fade,
                                            width = size.width,
                                            fadeWidth = fadeWidthPx,
                                            midWidth = fadeMidPx,
                                            rtl = rtl,
                                        ),
                                        blendMode = BlendMode.DstIn,
                                    )
                                }
                            }
                    } else {
                        Modifier
                    },
                ),
        ) {
            val flingBehavior = if (hasSnap) {
                rememberSnapFlingBehavior(listState)
            } else {
                ScrollableDefaults.flingBehavior()
            }
            LazyRow(
                state = listState,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = padding),
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalAlignment = Alignment.CenterVertically,
                flingBehavior = flingBehavior,
            ) {
                items(count = count) { index ->
                    Box(
                        modifier = Modifier.semantics {
                            contentDescription = CarouselTokens.slideLabel(index + 1, count)
                        },
                        contentAlignment = Alignment.Center,
                    ) {
                        itemContent(index)
                    }
                }
            }
        }

        if (hasButtons && hasOverflow) {
            Box(modifier = Modifier.matchParentSize()) {
                if (canScrollStart) {
                    CarouselPillButton(
                        label = CarouselTokens.ScrollPrevLabel,
                        icon = C5Icons.ChevronLeft,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = CarouselTokens.PillInset),
                        onClick = { scrollBy(-1) },
                    )
                }
                if (canScrollEnd) {
                    CarouselPillButton(
                        label = CarouselTokens.ScrollNextLabel,
                        icon = C5Icons.ChevronRight,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = CarouselTokens.PillInset),
                        onClick = { scrollBy(1) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CarouselPillButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = CircleShape
    val background = C5Theme.colorScheme.fromToken(CarouselTokens.PillBackground)
    Box(
        modifier = modifier
            .clip(shape)
            .background(background, shape)
            .c5Elevation(ElevationLevel.Med, shape),
    ) {
        Button(
            label = label,
            onClick = onClick,
            variant = ButtonVariant.Ghost,
            size = ButtonSize.Sm,
            icon = icon,
            isIconOnly = true,
            shape = shape,
        )
    }
}

private fun edgeFadeBrush(
    fade: CarouselEdgeFade,
    width: Float,
    fadeWidth: Float,
    midWidth: Float,
    rtl: Boolean,
): Brush {
    val transparent = Color.Black.copy(alpha = 0f)
    val mid = Color.Black.copy(alpha = CarouselTokens.FadeMidAlpha)
    val opaque = Color.Black
    fun f(px: Float): Float = (px / width).coerceIn(0f, 1f)
    fun startFadeLeft(): Array<Pair<Float, Color>> = arrayOf(
        0f to transparent,
        f(midWidth) to mid,
        f(fadeWidth) to opaque,
        1f to opaque,
    )
    fun endFadeLeft(): Array<Pair<Float, Color>> = arrayOf(
        0f to opaque,
        f(width - fadeWidth) to opaque,
        f(width - midWidth) to mid,
        1f to transparent,
    )
    fun startFadeRight(): Array<Pair<Float, Color>> = arrayOf(
        0f to opaque,
        f(width - fadeWidth) to opaque,
        f(width - midWidth) to mid,
        1f to transparent,
    )
    fun endFadeRight(): Array<Pair<Float, Color>> = arrayOf(
        0f to transparent,
        f(midWidth) to mid,
        f(fadeWidth) to opaque,
        1f to opaque,
    )
    val stops: Array<Pair<Float, Color>> = when (fade) {
        CarouselEdgeFade.None -> arrayOf(
            0f to opaque,
            1f to opaque,
        )
        CarouselEdgeFade.Start -> if (rtl) startFadeRight() else startFadeLeft()
        CarouselEdgeFade.End -> if (rtl) endFadeRight() else endFadeLeft()
        CarouselEdgeFade.Both -> arrayOf(
            0f to transparent,
            f(midWidth) to mid,
            f(fadeWidth) to opaque,
            f(width - fadeWidth) to opaque,
            f(width - midWidth) to mid,
            1f to transparent,
        )
    }
    return Brush.horizontalGradient(colorStops = stops)
}
