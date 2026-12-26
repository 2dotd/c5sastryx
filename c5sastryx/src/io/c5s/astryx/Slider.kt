package io.c5s.astryx

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import io.c5s.astryx.tokens.SliderTokens
import kotlin.math.roundToInt

/** Colors of a [Slider]. */
@Immutable
public data class SliderColors(
    val trackColor: Color,
    val activeColor: Color,
    val thumbColor: Color,
    val labelColor: Color,
    val disabledLabelColor: Color,
    val descriptionColor: Color,
)

/** Defaults for [Slider]. */
public object SliderDefaults {
    @Composable
    public fun colors(
        trackColor: Color = SliderTokens.TrackColor.value,
        activeColor: Color = SliderTokens.ActiveColor.value,
        thumbColor: Color = SliderTokens.ThumbColor.value,
        labelColor: Color = SliderTokens.LabelColor.value,
        disabledLabelColor: Color = SliderTokens.DisabledLabelColor.value,
        descriptionColor: Color = SliderTokens.DescriptionColor.value,
    ): SliderColors = SliderColors(
        trackColor = trackColor,
        activeColor = activeColor,
        thumbColor = thumbColor,
        labelColor = labelColor,
        disabledLabelColor = disabledLabelColor,
        descriptionColor = descriptionColor,
    )
}

/**
 * Horizontal slider: a 4dp track filled with accent up to a 20dp accent thumb. Tap or drag
 * anywhere on the control to move the thumb; values snap to [step] within [min]..[max].
 * The control reports accessibility progress info and supports the setProgress action.
 */
@Composable
public fun Slider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    min: Float = 0f,
    max: Float = 100f,
    step: Float = 1f,
    enabled: Boolean = true,
    isLabelHidden: Boolean = false,
    description: String? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    colors: SliderColors = SliderDefaults.colors(),
) {
    val labelColor = if (enabled) colors.labelColor else colors.disabledLabelColor
    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnChangeFinished by rememberUpdatedState(onValueChangeFinished)

    fun snap(raw: Float): Float {
        val clamped = raw.coerceIn(min, max)
        if (step <= 0f) return clamped
        val snapped = min + ((clamped - min) / step).roundToInt() * step
        return snapped.coerceIn(min, max)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SliderTokens.FieldGap),
    ) {
        if (!isLabelHidden) {
            Text(
                text = label,
                style = SliderTokens.FieldLabelStyle.value,
                color = labelColor,
            )
        }
        var trackWidthPx by remember { mutableStateOf(0) }
        val fraction = if (max > min) ((value - min) / (max - min)).coerceIn(0f, 1f) else 0f
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(SliderTokens.MinHeight)
                .alpha(if (enabled) 1f else SliderTokens.DisabledAlpha)
                .onSizeChanged { trackWidthPx = it.width }
                .pointerInput(enabled, min, max, step) {
                    if (!enabled) return@pointerInput
                    val thumbPx = SliderTokens.ThumbSize.toPx()
                    fun valueAt(x: Float): Float {
                        val usable = (trackWidthPx - thumbPx).coerceAtLeast(1f)
                        val f = ((x - thumbPx / 2f) / usable).coerceIn(0f, 1f)
                        val raw = min + f * (max - min)
                        val clamped = raw.coerceIn(min, max)
                        if (step <= 0f) return clamped
                        val snapped = min + ((clamped - min) / step).roundToInt() * step
                        return snapped.coerceIn(min, max)
                    }
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val start = valueAt(down.position.x)
                        if (start != currentValue) currentOnValueChange(start)
                        down.consume()
                        drag(down.id) { change ->
                            val next = valueAt(change.position.x)
                            if (next != currentValue) currentOnValueChange(next)
                            change.consume()
                        }
                        currentOnChangeFinished?.invoke()
                    }
                }
                .semantics {
                    contentDescription = label
                    val stepCount = if (step > 0f && (max - min) / step > 1f) {
                        (((max - min) / step).roundToInt() - 1).coerceAtLeast(0)
                    } else {
                        0
                    }
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        current = value.coerceIn(min, max),
                        range = min..max,
                        steps = stepCount,
                    )
                    if (!enabled) {
                        disabled()
                    } else {
                        setProgress { target ->
                            val next = snap(target)
                            if (next != currentValue) currentOnValueChange(next)
                            true
                        }
                    }
                },
        ) {
            Canvas(modifier = Modifier.fillMaxWidth().height(SliderTokens.MinHeight)) {
                val trackHeightPx = SliderTokens.TrackHeight.toPx()
                val thumbPx = SliderTokens.ThumbSize.toPx()
                val trackTop = (size.height - trackHeightPx) / 2f
                val usable = (size.width - thumbPx).coerceAtLeast(0f)
                val centerX = thumbPx / 2f + fraction * usable
                val radius = CornerRadius(trackHeightPx / 2f, trackHeightPx / 2f)
                drawRoundRect(
                    color = colors.trackColor,
                    topLeft = Offset(0f, trackTop),
                    size = Size(size.width, trackHeightPx),
                    cornerRadius = radius,
                )
                drawRoundRect(
                    color = colors.activeColor,
                    topLeft = Offset(0f, trackTop),
                    size = Size(centerX, trackHeightPx),
                    cornerRadius = radius,
                )
                drawCircle(
                    color = colors.thumbColor,
                    radius = thumbPx / 2f,
                    center = Offset(centerX, size.height / 2f),
                )
            }
        }
        if (description != null) {
            Text(
                text = description,
                style = SliderTokens.DescriptionStyle.value,
                color = colors.descriptionColor,
            )
        }
    }
}
