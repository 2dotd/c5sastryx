package io.c5s.astryx

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.c5s.astryx.tokens.StatusDotTokens

/** StatusDot variants (`success | warning | error | accent | neutral`). */
public enum class StatusDotVariant {
    Success,
    Warning,
    Error,
    Accent,
    Neutral,
}

/** Defaults for [StatusDot]. */
public object StatusDotDefaults {
    @Composable
    public fun color(variant: StatusDotVariant): Color = when (variant) {
        StatusDotVariant.Success -> C5Theme.colorScheme.fromToken(StatusDotTokens.Success)
        StatusDotVariant.Warning -> C5Theme.colorScheme.fromToken(StatusDotTokens.Warning)
        StatusDotVariant.Error -> C5Theme.colorScheme.fromToken(StatusDotTokens.Error)
        StatusDotVariant.Accent -> C5Theme.colorScheme.fromToken(StatusDotTokens.Accent)
        StatusDotVariant.Neutral -> C5Theme.colorScheme.fromToken(StatusDotTokens.Neutral)
    }
}

/** 8dp semantic status dot; [label] is exposed as its accessible description. */
@Composable
public fun StatusDot(
    variant: StatusDotVariant,
    label: String,
    modifier: Modifier = Modifier,
    isPulsing: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
) {
    val alpha = if (isPulsing) {
        val transition = rememberInfiniteTransition(label = "StatusDotPulse")
        val animated by transition.animateFloat(
            initialValue = 1f,
            targetValue = StatusDotTokens.PulseMinAlpha,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = StatusDotTokens.PulseDurationMillis),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "StatusDotPulseAlpha",
        )
        animated
    } else {
        1f
    }
    Box(
        modifier = modifier
            .size(StatusDotTokens.Size)
            .alpha(alpha)
            .clip(CircleShape)
            .background(StatusDotDefaults.color(variant))
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) icon()
    }
}
