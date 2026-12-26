package io.c5s.astryx

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import io.c5s.astryx.tokens.MotionTokens

/**
 * The c5sastryx motion system: `--duration-*` bands and `--ease-*` curves.
 *
 * Durations in milliseconds. Easing: [MotionScheme.easeStandard] decelerates (state changes),
 * [MotionScheme.easeEntrance] and [MotionScheme.easeMove] serve arrivals and movement (equal to
 * standard at the default `character`), [MotionScheme.easeExit] accelerates (dismissals). Never
 * animate finger-tracking or high-frequency row hover.
 */
@Immutable
public data class MotionScheme(
    val durationFastMin: Int = MotionTokens.durationFastMin,
    val durationFast: Int = MotionTokens.durationFast,
    val durationFastMax: Int = MotionTokens.durationFastMax,
    val durationMediumMin: Int = MotionTokens.durationMediumMin,
    val durationMedium: Int = MotionTokens.durationMedium,
    val durationMediumMax: Int = MotionTokens.durationMediumMax,
    val durationSlowMin: Int = MotionTokens.durationSlowMin,
    val durationSlow: Int = MotionTokens.durationSlow,
    val durationSlowMax: Int = MotionTokens.durationSlowMax,
    val durationExit: Int = MotionTokens.durationExit,
    val easeStandard: Easing = StandardEase,
    val easeEntrance: Easing = StandardEase,
    val easeMove: Easing = StandardEase,
    val easeExit: Easing = ExitEase,
)

/** The motion system at the call site's position — provided by [C5Theme]. */
internal val LocalMotionScheme: ProvidableCompositionLocal<MotionScheme> =
    staticCompositionLocalOf { MotionScheme() }

/** `--ease-standard` / `--ease-entrance` / `--ease-move`: cubic-bezier(0.24, 1, 0.4, 1). */
public val StandardEase: Easing = CubicBezierEasing(0.24f, 1f, 0.4f, 1f)

/** `--ease-exit`: cubic-bezier(0.3, 0, 0.6, 0.6) — same at every theme character. */
public val ExitEase: Easing = CubicBezierEasing(0.3f, 0f, 0.6f, 0.6f)
