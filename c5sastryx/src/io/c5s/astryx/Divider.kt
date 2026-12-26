package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.c5s.astryx.tokens.DividerTokens

/** Divider orientation. */
public enum class DividerOrientation {
    Horizontal,
    Vertical,
}

/** Divider visual weight: `subtle` (border) or `strong` (border-emphasized). */
public enum class DividerVariant {
    Subtle,
    Strong,
}

/** Defaults for [Divider]. */
public object DividerDefaults {
    @Composable
    public fun color(variant: DividerVariant) = when (variant) {
        DividerVariant.Subtle -> C5Theme.colorScheme.fromToken(DividerTokens.SubtleColor)
        DividerVariant.Strong -> C5Theme.colorScheme.fromToken(DividerTokens.StrongColor)
    }
}

/** Horizontal or vertical 1dp rule with an optional centered label. */
@Composable
public fun Divider(
    modifier: Modifier = Modifier,
    orientation: DividerOrientation = DividerOrientation.Horizontal,
    variant: DividerVariant = DividerVariant.Subtle,
    label: String? = null,
) {
    val color = DividerDefaults.color(variant)
    val thickness = C5Theme.sizes.borderWidth
    when (orientation) {
        DividerOrientation.Horizontal -> Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(thickness)
                    .background(color),
            )
            if (label != null) {
                Text(
                    text = label,
                    modifier = Modifier.padding(horizontal = C5Theme.spacing.spacing3),
                    style = C5Theme.typography.fromToken(DividerTokens.LabelStyle),
                    color = C5Theme.colorScheme.fromToken(DividerTokens.LabelColor),
                )
            }
        }

        DividerOrientation.Vertical -> Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .width(thickness)
                    .background(color),
            )
            if (label != null) {
                Text(
                    text = label,
                    modifier = Modifier.padding(vertical = C5Theme.spacing.spacing3),
                    style = C5Theme.typography.fromToken(DividerTokens.LabelStyle),
                    color = C5Theme.colorScheme.fromToken(DividerTokens.LabelColor),
                )
            }
        }
    }
}
