package io.c5s.astryx

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import io.c5s.astryx.tokens.ColorSchemeKeyTokens
import io.c5s.astryx.tokens.TextTokens

/** Semantic text type for [Text] extensions, mirroring Astryx `Text` \`type\`. */
public enum class TextType {
    Body,
    Large,
    Label,
    Supporting,
    Code,
    Display1,
    Display2,
    Display3,
    Inherit,
}

/** Semantic text color for [Text] extensions, mirroring Astryx `Text` \`color\`. */
public enum class TextColor {
    Primary,
    Secondary,
    Disabled,
    Placeholder,
    Accent,
    Inherit,
}

/** Defaults for the [Text] type/color extensions. */
public object TextDefaults {
    @Composable
    public fun style(type: TextType) = when (type) {
        TextType.Body -> C5Theme.typography.fromToken(TextTokens.Body)
        TextType.Large -> C5Theme.typography.fromToken(TextTokens.Large)
        TextType.Label -> C5Theme.typography.fromToken(TextTokens.Label)
        TextType.Supporting -> C5Theme.typography.fromToken(TextTokens.Supporting)
        TextType.Code -> C5Theme.typography.fromToken(TextTokens.Code)
        TextType.Display1 -> C5Theme.typography.fromToken(TextTokens.Display1)
        TextType.Display2 -> C5Theme.typography.fromToken(TextTokens.Display2)
        TextType.Display3 -> C5Theme.typography.fromToken(TextTokens.Display3)
        TextType.Inherit -> LocalTextStyle.current
    }

    @Composable
    public fun color(color: TextColor): Color = when (color) {
        TextColor.Primary -> CoreColor(TextTokens.ColorPrimary)
        TextColor.Secondary -> CoreColor(TextTokens.ColorSecondary)
        TextColor.Disabled -> CoreColor(TextTokens.ColorDisabled)
        TextColor.Placeholder -> CoreColor(TextTokens.ColorPlaceholder)
        TextColor.Accent -> CoreColor(TextTokens.ColorAccent)
        TextColor.Inherit -> LocalContentColor.current
    }
}

@Composable
private fun CoreColor(token: io.c5s.astryx.tokens.ColorToken): Color =
    C5Theme.colorScheme.fromToken(token)

/**
 * Renders [text] with an explicit Astryx [TextType] and [TextColor] — the typed-text extension of
 * [Text]. [TextType.Inherit] keeps the surrounding [LocalTextStyle].
 */
@Composable
public fun Text(
    text: String,
    type: TextType,
    modifier: Modifier = Modifier,
    color: TextColor = TextColor.Inherit,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    textAlign: TextAlign? = null,
) {
    val base = if (type == TextType.Inherit) LocalTextStyle.current else TextDefaults.style(type)
    Text(
        text = text,
        modifier = modifier,
        style = base,
        color = TextDefaults.color(color),
        maxLines = maxLines,
        overflow = overflow,
        softWrap = softWrap,
        textAlign = textAlign,
    )
}
