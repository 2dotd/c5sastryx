package io.c5s.astryx.tokens

internal object TimestampTokens {
    val Style = TypographyKeyTokens.Supporting
    val Color = ColorSchemeKeyTokens.TextSecondary
    const val DefaultAutoThresholdSeconds = 604800L
    const val LiveIntervalMillis = 30_000L
}
