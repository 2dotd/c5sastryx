package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import io.c5s.astryx.tokens.AspectRatioTokens

/** Container shape of [AspectRatio]. */
public enum class AspectRatioShape {
    Rectangle,
    Ellipse,
}

/** How the child is fitted inside the ratio box. */
public enum class AspectRatioFit {
    Fill,
    Cover,
    Contain,
    Center,
}

/**
 * Locks its [content] to [ratio] (width / height). `Ellipse` clips to a 50% radius (circle at 1:1,
 * oval otherwise); `fit = Center` centers the child rather than filling.
 */
@Composable
public fun AspectRatio(
    ratio: Float,
    modifier: Modifier = Modifier,
    shape: AspectRatioShape = AspectRatioShape.Rectangle,
    fit: AspectRatioFit = AspectRatioFit.Cover,
    content: @Composable () -> Unit,
) {
    val clipShape = if (shape == AspectRatioShape.Ellipse) {
        C5Theme.shapes.fromToken(AspectRatioTokens.EllipseShape)
    } else {
        RectangleShape
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(ratio)
            .clip(clipShape),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
