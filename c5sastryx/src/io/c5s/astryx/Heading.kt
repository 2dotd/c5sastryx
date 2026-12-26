package io.c5s.astryx

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import io.c5s.astryx.tokens.HeadingTokens

/** Display heading variants on top of levels 1–6 (`display-1..3` in Astryx). */
public enum class HeadingDisplay {
    Display1,
    Display2,
    Display3,
}

/** Defaults for [Heading]. */
public object HeadingDefaults {
    public val Color: Color
        @Composable get() = C5Theme.colorScheme.fromToken(HeadingTokens.TextColor)

    @Composable
    public fun style(level: Int, display: HeadingDisplay? = null): TextStyle = when (display) {
        HeadingDisplay.Display1 -> C5Theme.typography.fromToken(HeadingTokens.Display1)
        HeadingDisplay.Display2 -> C5Theme.typography.fromToken(HeadingTokens.Display2)
        HeadingDisplay.Display3 -> C5Theme.typography.fromToken(HeadingTokens.Display3)
        null -> C5Theme.typography.fromToken(
            when (level.coerceIn(1, 6)) {
                1 -> HeadingTokens.Level1
                2 -> HeadingTokens.Level2
                3 -> HeadingTokens.Level3
                4 -> HeadingTokens.Level4
                5 -> HeadingTokens.Level5
                else -> HeadingTokens.Level6
            },
        )
    }
}

/**
 * Semantic heading. [level] 1–6 picks the Astryx heading style and marks the node as a heading for
 * accessibility; [display] switches to the larger display styles.
 */
@Composable
public fun Heading(
    text: String,
    level: Int,
    modifier: Modifier = Modifier,
    display: HeadingDisplay? = null,
    color: Color = HeadingDefaults.Color,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    softWrap: Boolean = true,
    textAlign: TextAlign? = null,
) {
    Text(
        text = text,
        modifier = modifier.semantics { heading() },
        style = HeadingDefaults.style(level, display),
        color = color,
        maxLines = maxLines,
        overflow = overflow,
        softWrap = softWrap,
        textAlign = textAlign,
    )
}
