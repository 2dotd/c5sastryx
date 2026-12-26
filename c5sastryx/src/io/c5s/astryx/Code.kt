package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.c5s.astryx.tokens.CodeTokens
import io.c5s.astryx.tokens.ColorToken

/** Inline code color roles (`primary | secondary | inherit`). */
public enum class CodeColor {
    Primary,
    Secondary,
    Inherit,
}

/** Defaults for [Code]. */
public object CodeDefaults {
    @Composable
    public fun color(color: CodeColor): Color = when (color) {
        CodeColor.Primary -> resolve(CodeTokens.ColorPrimary)
        CodeColor.Secondary -> resolve(CodeTokens.ColorSecondary)
        CodeColor.Inherit -> LocalContentColor.current
    }

    @Composable
    public fun backgroundColor(): Color = resolve(CodeTokens.Background)

    @Composable
    private fun resolve(token: ColorToken): Color = C5Theme.colorScheme.fromToken(token)
}

/** Inline code pill: mono code style, muted background, inner radius, 4dp inline padding. */
@Composable
public fun Code(
    text: String,
    modifier: Modifier = Modifier,
    color: CodeColor = CodeColor.Primary,
) {
    val radius = C5Theme.shapes.fromToken(CodeTokens.Radius)
    Text(
        text = text,
        modifier = modifier
            .background(color = CodeDefaults.backgroundColor(), shape = radius)
            .padding(horizontal = C5Theme.spacing.spacing1),
        style = C5Theme.typography.fromToken(CodeTokens.Style),
        color = CodeDefaults.color(color),
    )
}
