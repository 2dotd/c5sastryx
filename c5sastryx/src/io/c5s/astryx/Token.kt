package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.TokenTokens

/** Token height tiers: `sm` 20dp, `md` 24dp, `lg` 28dp. */
public enum class TokenSize {
    Sm,
    Md,
    Lg,
}

/** Token color roles (`default` neutral + 10 palette colors). */
public enum class TokenColor {
    Default,
    Red,
    Orange,
    Yellow,
    Green,
    Teal,
    Cyan,
    Blue,
    Purple,
    Pink,
    Gray,
}

/** Resolved colors of a [Token]. */
@Immutable
public data class TokenColors(
    val containerColor: Color,
    val contentColor: Color,
)

/** Defaults for [Token]. */
public object TokenDefaults {
    @Composable
    public fun colors(color: TokenColor = TokenColor.Default): TokenColors {
        val (container, content) = when (color) {
            TokenColor.Default -> TokenTokens.DefaultBackground to TokenTokens.DefaultText
            TokenColor.Red -> TokenTokens.RedBackground to TokenTokens.RedText
            TokenColor.Orange -> TokenTokens.OrangeBackground to TokenTokens.OrangeText
            TokenColor.Yellow -> TokenTokens.YellowBackground to TokenTokens.YellowText
            TokenColor.Green -> TokenTokens.GreenBackground to TokenTokens.GreenText
            TokenColor.Teal -> TokenTokens.TealBackground to TokenTokens.TealText
            TokenColor.Cyan -> TokenTokens.CyanBackground to TokenTokens.CyanText
            TokenColor.Blue -> TokenTokens.BlueBackground to TokenTokens.BlueText
            TokenColor.Purple -> TokenTokens.PurpleBackground to TokenTokens.PurpleText
            TokenColor.Pink -> TokenTokens.PinkBackground to TokenTokens.PinkText
            TokenColor.Gray -> TokenTokens.GrayBackground to TokenTokens.GrayText
        }
        return TokenColors(
            containerColor = C5Theme.colorScheme.fromToken(container),
            contentColor = C5Theme.colorScheme.fromToken(content),
        )
    }

    @Composable
    public fun height(size: TokenSize): androidx.compose.ui.unit.Dp = when (size) {
        TokenSize.Sm -> C5Theme.sizes.elementSm - TokenTokens.SizeInset
        TokenSize.Md -> C5Theme.sizes.elementMd - TokenTokens.SizeInset
        TokenSize.Lg -> C5Theme.sizes.elementLg - TokenTokens.SizeInset
    }
}

/**
 * Compact entity chip: 4dp inner radius, 8dp inline padding, 12/500 supporting text, optional
 * leading icon, trailing content and remove button. Truncates its label inside the pill.
 */
@Composable
public fun Token(
    label: String,
    modifier: Modifier = Modifier,
    size: TokenSize = TokenSize.Md,
    color: TokenColor = TokenColor.Default,
    colors: TokenColors = TokenDefaults.colors(color),
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    endContent: (@Composable () -> Unit)? = null,
) {
    val shape = C5Theme.shapes.fromToken(TokenTokens.Radius)
    val interactive = onClick != null && enabled
    val rowModifier = modifier
        .height(TokenDefaults.height(size))
        .alpha(if (enabled) 1f else TokenTokens.DisabledAlpha)
        .clip(shape)
        .background(colors.containerColor)
        .then(
            if (onClick != null) {
                Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            } else {
                Modifier
            },
        )
        .padding(horizontal = C5Theme.spacing.spacing2)
    Row(
        modifier = rowModifier,
        horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) icon()
        Text(
            text = label,
            modifier = Modifier.weight(1f, fill = false),
            style = C5Theme.typography.fromToken(TokenTokens.Style).copy(fontWeight = FontWeight.Medium),
            color = colors.contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (endContent != null) endContent()
        if (onRemove != null) {
            Box(
                modifier = Modifier
                    .size(TokenTokens.RemoveButtonSize)
                    .clip(CircleShape)
                    .clickable(enabled = enabled, role = Role.Button, onClick = onRemove),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = C5Icons.Close,
                    contentDescription = "Remove $label",
                    size = IconDefaults.SizeXSm,
                    tint = if (interactive) colors.contentColor else C5Theme.colorScheme.fromToken(TokenTokens.RemoveIcon),
                )
            }
        }
    }
}
