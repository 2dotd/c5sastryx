package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import io.c5s.astryx.tokens.BadgeTokens
import io.c5s.astryx.tokens.ColorSchemeKeyTokens

/** Badge visual variants (`neutral | info | success | warning | error` + 9 palette colors). */
public enum class BadgeVariant {
    Neutral,
    Info,
    Success,
    Warning,
    Error,
    Blue,
    Cyan,
    Green,
    Orange,
    Pink,
    Purple,
    Red,
    Teal,
    Yellow,
}

/** Resolved colors of a [Badge]. */
@Immutable
public data class BadgeColors(
    val containerColor: Color,
    val contentColor: Color,
)

/** Defaults for [Badge]. */
public object BadgeDefaults {
    @Composable
    public fun colors(variant: BadgeVariant = BadgeVariant.Neutral): BadgeColors {
        val (container, content) = when (variant) {
            BadgeVariant.Neutral -> BadgeTokens.NeutralBackground to BadgeTokens.NeutralText
            BadgeVariant.Info -> BadgeTokens.InfoBackground to BadgeTokens.InfoText
            BadgeVariant.Success -> BadgeTokens.SuccessBackground to BadgeTokens.SuccessText
            BadgeVariant.Warning -> BadgeTokens.WarningBackground to BadgeTokens.WarningText
            BadgeVariant.Error -> BadgeTokens.ErrorBackground to BadgeTokens.ErrorText
            BadgeVariant.Blue -> BadgeTokens.BlueBackground to BadgeTokens.BlueText
            BadgeVariant.Cyan -> BadgeTokens.CyanBackground to BadgeTokens.CyanText
            BadgeVariant.Green -> BadgeTokens.GreenBackground to BadgeTokens.GreenText
            BadgeVariant.Orange -> BadgeTokens.OrangeBackground to BadgeTokens.OrangeText
            BadgeVariant.Pink -> BadgeTokens.PinkBackground to BadgeTokens.PinkText
            BadgeVariant.Purple -> BadgeTokens.PurpleBackground to BadgeTokens.PurpleText
            BadgeVariant.Red -> BadgeTokens.RedBackground to BadgeTokens.RedText
            BadgeVariant.Teal -> BadgeTokens.TealBackground to BadgeTokens.TealText
            BadgeVariant.Yellow -> BadgeTokens.YellowBackground to BadgeTokens.YellowText
        }
        return BadgeColors(
            containerColor = C5Theme.colorScheme.fromToken(container),
            contentColor = C5Theme.colorScheme.fromToken(content),
        )
    }
}

/**
 * Status or category pill: 20dp tall, full radius, 8dp inline padding, 12/500 supporting text.
 * Semantic variants (info/success/warning/error) use solid fills; palette variants use tinted
 * backgrounds with coloured text.
 */
@Composable
public fun Badge(
    label: String,
    modifier: Modifier = Modifier,
    variant: BadgeVariant = BadgeVariant.Neutral,
    colors: BadgeColors = BadgeDefaults.colors(variant),
    icon: (@Composable () -> Unit)? = null,
) {
    val shape = C5Theme.shapes.fromToken(BadgeTokens.Radius)
    Row(
        modifier = modifier
            .height(BadgeTokens.Height)
            .clip(shape)
            .background(colors.containerColor)
            .padding(horizontal = C5Theme.spacing.spacing2),
        horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) icon()
        Text(
            text = label,
            style = C5Theme.typography.fromToken(BadgeTokens.Style).copy(fontWeight = FontWeight.Medium),
            color = colors.contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
