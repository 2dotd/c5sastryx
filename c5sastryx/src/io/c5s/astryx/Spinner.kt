package io.c5s.astryx

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.tokens.SpinnerTokens

/** Spinner ring sizes (`sm` 10px, `md` 14px, `lg` 18px, `xl` 28px diameter). */
public enum class SpinnerSize {
    Sm,
    Md,
    Lg,
    Xl,
}

/** Spinner shade for the surface it sits on (`default | subtle | onMedia | inherit`). */
public enum class SpinnerShade {
    Default,
    Subtle,
    OnMedia,
    Inherit,
}

/** Defaults for [Spinner]. */
public object SpinnerDefaults {
    public val Diameter: Dp
        @Composable get() = SpinnerTokens.mdDiameter

    public val StrokeWidth: Dp
        @Composable get() = SpinnerTokens.mdBorder

    /** Total box size: ring diameter plus the stroke on both sides. */
    @Composable
    public fun boxSize(size: SpinnerSize): Dp {
        val (diameter, border) = when (size) {
            SpinnerSize.Sm -> SpinnerTokens.smDiameter to SpinnerTokens.smBorder
            SpinnerSize.Md -> SpinnerTokens.mdDiameter to SpinnerTokens.mdBorder
            SpinnerSize.Lg -> SpinnerTokens.lgDiameter to SpinnerTokens.lgBorder
            SpinnerSize.Xl -> SpinnerTokens.xlDiameter to SpinnerTokens.xlBorder
        }
        return diameter + border * 2
    }
}

/**
 * Animated loading ring: 37.5% accent arc on a track, rotating continuously. [shade] picks the
 * arc/track pair for the surface; `onMedia` and `inherit` dim the track via its opacity.
 */
@Composable
public fun Spinner(
    modifier: Modifier = Modifier,
    size: SpinnerSize = SpinnerSize.Md,
    shade: SpinnerShade = SpinnerShade.Default,
    label: String? = null,
    contentDescription: String = label ?: "Loading",
) {
    val (diameter, border) = when (size) {
        SpinnerSize.Sm -> SpinnerTokens.smDiameter to SpinnerTokens.smBorder
        SpinnerSize.Md -> SpinnerTokens.mdDiameter to SpinnerTokens.mdBorder
        SpinnerSize.Lg -> SpinnerTokens.lgDiameter to SpinnerTokens.lgBorder
        SpinnerSize.Xl -> SpinnerTokens.xlDiameter to SpinnerTokens.xlBorder
    }
    val accent = C5Theme.colorScheme.fromToken(SpinnerTokens.ArcColor)
    val subtle = C5Theme.colorScheme.fromToken(SpinnerTokens.SubtleArcColor)
    val onMedia = C5Theme.colorScheme.fromToken(SpinnerTokens.OnMediaColor)
    val track = C5Theme.colorScheme.fromToken(SpinnerTokens.TrackColor)
    val content = LocalContentColor.current
    val arcColor: Color
    val trackColor: Color
    when (shade) {
        SpinnerShade.Default -> {
            arcColor = accent
            trackColor = track
        }
        SpinnerShade.Subtle -> {
            arcColor = subtle
            trackColor = track
        }
        SpinnerShade.OnMedia -> {
            arcColor = onMedia
            trackColor = onMedia.copy(alpha = SpinnerTokens.TrackOpacityOnMedia)
        }
        SpinnerShade.Inherit -> {
            arcColor = content
            trackColor = content.copy(alpha = SpinnerTokens.TrackOpacityInherit)
        }
    }
    val transition = rememberInfiniteTransition(label = "Spinner")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = SpinnerTokens.RotationDurationMillis,
                easing = LinearEasing,
            ),
        ),
        label = "SpinnerRotation",
    )
    Column(
        modifier = modifier.semantics { this.contentDescription = contentDescription },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2),
    ) {
        Canvas(modifier = Modifier.size(diameter + border * 2)) {
            val stroke = border.toPx()
            val inset = stroke / 2f
            val ringSize = Size(this.size.width - stroke, this.size.height - stroke)
            val topLeft = Offset(inset, inset)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = ringSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            rotate(degrees = rotation) {
                drawArc(
                    color = arcColor,
                    startAngle = -90f,
                    sweepAngle = 360f * SpinnerTokens.ArcFraction,
                    useCenter = false,
                    topLeft = topLeft,
                    size = ringSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        if (label != null) {
            Text(
                text = label,
                style = C5Theme.typography.fromToken(SpinnerTokens.LabelStyle),
                color = C5Theme.colorScheme.fromToken(SpinnerTokens.LabelColor),
            )
        }
    }
}
