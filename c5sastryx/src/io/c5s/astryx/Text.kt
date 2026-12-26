package io.c5s.astryx

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit

/**
 * The default [TextStyle] for [Text] at a position in the hierarchy — the c5sastryx twin of
 * material3's `LocalTextStyle`.
 *
 * [C5Theme] provides `typography.body`; [ProvideTextStyle] overrides it for a subtree. [Text]
 * merges this style with its own arguments, so arguments win.
 */
public val LocalTextStyle: ProvidableCompositionLocal<TextStyle> =
    staticCompositionLocalOf { TextStyle() }

/** Provides [value] as the default text style for [content], merged with the enclosing style. */
@Composable
public fun ProvideTextStyle(
    value: TextStyle,
    content: @Composable () -> Unit,
) {
    val mergedStyle = LocalTextStyle.current.merge(value)
    CompositionLocalProvider(LocalTextStyle provides mergedStyle, content = content)
}

/**
 * The c5sastryx text component — the twin of material3's `Text`, on top of `BasicText`.
 *
 * Style resolution mirrors material3: the enclosing [LocalTextStyle] (provided by [C5Theme] as
 * `typography.body`) is merged with the arguments and [color], so arguments always win and an
 * unset color falls back to [LocalContentColor].
 */
@Composable
public fun Text(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = LocalContentColor.current,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    onTextLayout: (TextLayoutResult) -> Unit = {},
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = style.merge(
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            fontFamily = fontFamily,
            letterSpacing = letterSpacing,
            textAlign = textAlign ?: TextAlign.Unspecified,
            lineHeight = lineHeight,
        ),
        maxLines = maxLines,
        overflow = overflow,
        softWrap = softWrap,
        onTextLayout = onTextLayout,
    )
}
