package io.c5s.astryx

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * The preferred content color for a position in the hierarchy — the c5sastryx twin of
 * material3's `LocalContentColor`.
 *
 * Typically the `on` color for the surface behind the content: text and icons read this so they
 * stay legible when the background changes. [C5Theme] provides `colorScheme.textPrimary`;
 * [Surface] overrides it for its subtree.
 */
public val LocalContentColor: ProvidableCompositionLocal<Color> =
    staticCompositionLocalOf { Color.Black }
