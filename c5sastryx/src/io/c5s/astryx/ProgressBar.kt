package io.c5s.astryx

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import io.c5s.astryx.tokens.ProgressBarTokens
import kotlin.math.roundToInt

/** ProgressBar fill variants (`accent | success | warning | error | neutral`). */
public enum class ProgressBarVariant {
    Accent,
    Success,
    Warning,
    Error,
    Neutral,
}

/** Defaults for [ProgressBar]. */
public object ProgressBarDefaults {
    @Composable
    public fun color(variant: ProgressBarVariant): androidx.compose.ui.graphics.Color = when (variant) {
        ProgressBarVariant.Accent -> C5Theme.colorScheme.fromToken(ProgressBarTokens.AccentFill)
        ProgressBarVariant.Success -> C5Theme.colorScheme.fromToken(ProgressBarTokens.SuccessFill)
        ProgressBarVariant.Warning -> C5Theme.colorScheme.fromToken(ProgressBarTokens.WarningFill)
        ProgressBarVariant.Error -> C5Theme.colorScheme.fromToken(ProgressBarTokens.ErrorFill)
        ProgressBarVariant.Neutral -> C5Theme.colorScheme.fromToken(ProgressBarTokens.NeutralFill)
    }

    public val defaultFormatValueLabel: (Float, Float) -> String = { value, max ->
        val percent = if (max > 0f) ((value / max) * 100f).roundToInt() else 0
        "$percent%"
    }
}

/**
 * Determinate progress bar: optional header row with label and value, 8dp muted track with a
 * full-radius fill at [value] of [max]. Disabled dims the track and fill to 50%.
 */
@Composable
public fun ProgressBar(
    label: String,
    value: Float,
    modifier: Modifier = Modifier,
    max: Float = 100f,
    variant: ProgressBarVariant = ProgressBarVariant.Accent,
    isDisabled: Boolean = false,
    isIndeterminate: Boolean = false,
    hasValueLabel: Boolean = false,
    formatValueLabel: (Float, Float) -> String = ProgressBarDefaults.defaultFormatValueLabel,
) {
    val safeMax = if (max > 0f) max else 0f
    val clamped = value.coerceIn(0f, safeMax)
    val rawFraction = if (safeMax > 0f) clamped / safeMax else 0f
    val fraction by animateFloatAsState(
        targetValue = if (isIndeterminate) 0.4f else rawFraction,
        animationSpec = androidx.compose.animation.core.tween(
            durationMillis = C5Theme.motionScheme.durationMedium,
            easing = C5Theme.motionScheme.easeStandard,
        ),
        label = "ProgressBarFill",
    )
    val shape = C5Theme.shapes.fromToken(ProgressBarTokens.Radius)
    val fillColor = ProgressBarDefaults.color(variant)
    val trackColor = C5Theme.colorScheme.fromToken(ProgressBarTokens.TrackColor)
    val labelColor = if (isDisabled) {
        C5Theme.colorScheme.fromToken(ProgressBarTokens.DisabledColor)
    } else {
        C5Theme.colorScheme.fromToken(ProgressBarTokens.LabelColor)
    }
    val valueColor = if (isDisabled) {
        C5Theme.colorScheme.fromToken(ProgressBarTokens.DisabledColor)
    } else {
        C5Theme.colorScheme.fromToken(ProgressBarTokens.ValueColor)
    }
    val baseStyle = C5Theme.typography.fromToken(ProgressBarTokens.LabelStyle)
    val layoutDirection = LocalLayoutDirection.current
    Column(
        modifier = modifier
            .widthIn(min = ProgressBarTokens.MinWidth)
            .fillMaxWidth()
            .semantics {
                contentDescription = label
                if (!isIndeterminate) {
                    progressBarRangeInfo = ProgressBarRangeInfo(clamped, 0f..safeMax)
                }
            },
        verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing1),
    ) {
        if (!isIndeterminate) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = label,
                    style = baseStyle.copy(fontWeight = FontWeight.Medium),
                    color = labelColor,
                )
                if (hasValueLabel) {
                    Text(
                        text = formatValueLabel(clamped, safeMax),
                        style = baseStyle,
                        color = valueColor,
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(ProgressBarTokens.TrackHeight)
                .clip(shape)
                .background(trackColor)
                .alpha(if (isDisabled) ProgressBarTokens.DisabledAlpha else 1f),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .align(
                        if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) {
                            Alignment.CenterEnd
                        } else {
                            Alignment.CenterStart
                        },
                    )
                    .clip(shape)
                    .background(fillColor),
            )
        }
    }
}
