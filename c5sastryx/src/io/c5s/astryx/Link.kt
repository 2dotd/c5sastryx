package io.c5s.astryx

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.ColorToken
import io.c5s.astryx.tokens.LinkTokens

/** Link color roles (`primary | secondary | disabled | placeholder | accent | inherit`). */
public enum class LinkColor {
    Primary,
    Secondary,
    Disabled,
    Placeholder,
    Accent,
    Inherit,
}

/** Defaults for [Link]. */
public object LinkDefaults {
    @Composable
    public fun color(color: LinkColor): Color = when (color) {
        LinkColor.Primary -> resolve(LinkTokens.ColorPrimary)
        LinkColor.Secondary -> resolve(LinkTokens.ColorSecondary)
        LinkColor.Disabled -> resolve(LinkTokens.ColorDisabled)
        LinkColor.Placeholder -> resolve(LinkTokens.ColorPlaceholder)
        LinkColor.Accent -> resolve(LinkTokens.ColorAccent)
        LinkColor.Inherit -> LocalContentColor.current
    }

    @Composable
    private fun resolve(token: ColorToken): Color = C5Theme.colorScheme.fromToken(token)
}

/**
 * Inline link. Inherits the surrounding text style unless [standalone], where it takes the Astryx
 * body scale. Hover/pressed/focus come from the theme indication.
 */
@Composable
public fun Link(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: LinkColor = LinkColor.Accent,
    hasUnderline: Boolean = false,
    isExternal: Boolean = false,
    standalone: Boolean = false,
    maxLines: Int = Int.MAX_VALUE,
) {
    val base = if (standalone) {
        LocalTextStyle.current.merge(C5Theme.typography.fromToken(LinkTokens.Body))
    } else {
        LocalTextStyle.current
    }
    val contentColor = if (enabled) LinkDefaults.color(color) else LinkDefaults.color(LinkColor.Disabled)
    val style: TextStyle = base.copy(
        color = contentColor,
        textDecoration = if (hasUnderline) TextDecoration.Underline else TextDecoration.None,
    )
    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else LinkTokens.DisabledAlpha)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing05),
    ) {
        Text(
            text = text,
            style = style,
            color = contentColor,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
        if (isExternal) {
            Icon(
                imageVector = C5Icons.ArrowUp,
                contentDescription = null,
                modifier = Modifier
                    .size(LinkTokens.ExternalIconSize)
                    .rotate(45f),
                size = LinkTokens.ExternalIconSize,
                tint = contentColor,
            )
        }
    }
}
