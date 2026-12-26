package io.c5s.astryx

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.tokens.ShapeToken
import io.c5s.astryx.tokens.ShapeKeyTokens
import io.c5s.astryx.tokens.SkeletonTokens

/** Skeleton corner radius scale (`none`, `inner`, `element`, `container`, `full`). */
public enum class SkeletonRadius {
    None,
    Inner,
    Element,
    Container,
    Full,
}

/** Defaults for [Skeleton]. */
public object SkeletonDefaults {
    @Composable
    public fun shape(radius: SkeletonRadius = SkeletonRadius.Container): Shape {
        val token: ShapeToken = when (radius) {
            SkeletonRadius.None -> ShapeKeyTokens.None
            SkeletonRadius.Inner -> ShapeKeyTokens.Inner
            SkeletonRadius.Element -> ShapeKeyTokens.Element
            SkeletonRadius.Container -> ShapeKeyTokens.Container
            SkeletonRadius.Full -> ShapeKeyTokens.Full
        }
        return C5Theme.shapes.fromToken(token)
    }

    @Composable
    public fun color() = C5Theme.colorScheme.fromToken(SkeletonTokens.Color)
}

/**
 * Loading placeholder block: skeleton color at 25% opacity, `container` radius by default, full
 * width at 12dp tall unless [width]/[height] are given. [isAnimated] pulses with a staggered delay
 * from [index].
 */
@Composable
public fun Skeleton(
    modifier: Modifier = Modifier,
    width: Dp? = null,
    height: Dp = SkeletonTokens.DefaultHeight,
    radius: SkeletonRadius = SkeletonRadius.Container,
    isAnimated: Boolean = false,
    index: Int = 0,
) {
    val pulseAlpha = if (isAnimated) {
        val transition = rememberInfiniteTransition(label = "Skeleton")
        val animated by transition.animateFloat(
            initialValue = SkeletonTokens.BaseAlpha,
            targetValue = SkeletonTokens.PulseAlpha,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = C5Theme.motionScheme.durationMediumMax,
                    delayMillis = SkeletonTokens.DelayTimeMillis + SkeletonTokens.StaggerTimeMillis * index,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "SkeletonPulse",
        )
        animated
    } else {
        SkeletonTokens.BaseAlpha
    }
    val shape = SkeletonDefaults.shape(radius)
    val sizeModifier = if (width != null) {
        Modifier.width(width).height(height)
    } else {
        Modifier.fillMaxWidth().height(height)
    }
    Box(
        modifier = modifier
            .then(sizeModifier)
            .clip(shape)
            .alpha(pulseAlpha)
            .background(SkeletonDefaults.color()),
    )
}
