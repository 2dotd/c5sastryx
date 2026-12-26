package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import io.c5s.astryx.tokens.KbdTokens

/**
 * Keyboard shortcut rendered as keycaps. Keys are joined by `+` (Astryx `keys` prop, e.g.
 * `"mod+k"`); modifiers map to their Apple glyphs. The group exposes a spoken shortcut as its
 * accessible description.
 */
@Composable
public fun Kbd(
    keys: String,
    modifier: Modifier = Modifier,
) {
    val parts = keys.split("+").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
    val spoken = parts.joinToString(" + ") { spokenKey(it) }
    val radius = C5Theme.shapes.fromToken(KbdTokens.KeyRadius)
    val background = C5Theme.colorScheme.fromToken(KbdTokens.KeyBackground)
    val borderColor = C5Theme.colorScheme.fromToken(KbdTokens.KeyBorder)
    val textColor = C5Theme.colorScheme.fromToken(KbdTokens.KeyTextColor)
    val style = C5Theme.typography.fromToken(KbdTokens.KeyStyle).copy(fontWeight = FontWeight.Medium)
    val borderPx = KbdTokens.KeyBorderBottomWidth
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        parts.forEach { key ->
            Box(
                modifier = Modifier
                    .height(KbdTokens.KeyHeight)
                    .defaultMinSize(minWidth = KbdTokens.KeyMinWidth)
                    .clip(radius)
                    .background(background)
                    .drawBehind {
                        val h = borderPx.toPx()
                        drawRect(
                            color = borderColor,
                            topLeft = Offset(0f, size.height - h),
                            size = Size(size.width, h),
                        )
                    }
                    .padding(horizontal = KbdTokens.KeyPaddingInline),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = displayKey(key),
                    style = style,
                    color = textColor,
                    maxLines = 1,
                )
            }
        }
    }
}

private fun displayKey(key: String): String = when (key) {
    "mod" -> "\u2318"
    "ctrl" -> "\u2303"
    "alt" -> "\u2325"
    "shift" -> "\u21E7"
    "esc", "escape" -> "Esc"
    "return", "enter" -> "\u21B5"
    "backspace" -> "\u232B"
    "delete" -> "\u2326"
    "tab" -> "\u21E5"
    "space" -> "Space"
    "up" -> "\u2191"
    "down" -> "\u2193"
    "left" -> "\u2190"
    "right" -> "\u2192"
    else -> key.uppercase()
}

private fun spokenKey(key: String): String = when (key) {
    "mod" -> "Command"
    "ctrl" -> "Control"
    "alt" -> "Option"
    "shift" -> "Shift"
    "esc", "escape" -> "Escape"
    "return", "enter" -> "Enter"
    else -> key.replaceFirstChar { it.uppercase() }
}
