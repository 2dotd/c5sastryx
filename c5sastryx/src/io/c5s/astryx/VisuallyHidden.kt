package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import io.c5s.astryx.tokens.VisuallyHiddenTokens

/**
 * Keeps [content] in the semantics tree but out of sight: the content is laid out in a 2dp clipped
 * box, matching Astryx's screen-reader-only clip technique.
 */
@Composable
public fun VisuallyHidden(content: @Composable () -> Unit) {
    Box(modifier = Modifier.size(VisuallyHiddenTokens.Size).clipToBounds()) {
        content()
    }
}
