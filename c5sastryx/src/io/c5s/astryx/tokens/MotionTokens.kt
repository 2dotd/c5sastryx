package io.c5s.astryx.tokens

/**
 * Astryx motion tokens (`--duration-*`), in milliseconds.
 *
 * Three bands: fast (micro-interactions), medium (entrance/exit), slow (continuous). Min/max
 * variants derive from base × ratio. [durationExit] follows [durationFast] — the standard
 * dismissal duration.
 */
internal object MotionTokens {
    internal const val durationFastMin: Int = 130
    internal const val durationFast: Int = 175
    internal const val durationFastMax: Int = 230

    internal const val durationMediumMin: Int = 310
    internal const val durationMedium: Int = 410
    internal const val durationMediumMax: Int = 550

    internal const val durationSlowMin: Int = 730
    internal const val durationSlow: Int = 975
    internal const val durationSlowMax: Int = 1300

    /** `--duration-exit` = `--duration-fast`. */
    internal const val durationExit: Int = durationFast
}
