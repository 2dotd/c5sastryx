package io.c5s.astryx

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.tokens.EmptyStateTokens

/** Resolved colors for [EmptyState]. */
@Immutable
public data class EmptyStateColors(
    val iconColor: Color,
    val titleColor: Color,
    val descriptionColor: Color,
)

/** Defaults for [EmptyState]. */
public object EmptyStateDefaults {
    /** Maximum width of the centered title + description group (360dp). */
    public val textMaxWidth: Dp = EmptyStateTokens.TextGroupMaxWidth

    /** Default decorative icon size above the title (24dp). */
    public val iconSize: Dp = EmptyStateTokens.IconSize

    /** Resolved empty-state colors in the current theme. */
    @Composable
    public fun colors(): EmptyStateColors = EmptyStateColors(
        iconColor = C5Theme.colorScheme.fromToken(EmptyStateTokens.IconColor),
        titleColor = C5Theme.colorScheme.fromToken(EmptyStateTokens.TitleColor),
        descriptionColor = C5Theme.colorScheme.fromToken(EmptyStateTokens.DescriptionColor),
    )
}

/**
 * Centered placeholder for content areas with no data: an optional decorative icon, a title, an
 * optional description, and optional actions.
 *
 * Regular spacing is 16dp gaps with 32/24dp padding; [isCompact] tightens gaps to 8dp and padding
 * to 16dp, swaps the type to label/supporting, and stacks [actions] vertically.
 *
 * @param title the primary message.
 * @param modifier modifier applied to the root column.
 * @param description optional secondary text below the title.
 * @param icon optional decorative icon displayed above the title.
 * @param iconSize size of [icon]; defaults to [EmptyStateDefaults.iconSize].
 * @param actions optional action content below the description.
 * @param isCompact compact variant for constrained spaces.
 * @param colors resolved colors; defaults to [EmptyStateDefaults.colors].
 */
@Composable
public fun EmptyState(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: ImageVector? = null,
    iconSize: Dp = EmptyStateDefaults.iconSize,
    actions: (@Composable () -> Unit)? = null,
    isCompact: Boolean = false,
    colors: EmptyStateColors = EmptyStateDefaults.colors(),
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = if (isCompact) EmptyStateTokens.CompactPaddingInline else EmptyStateTokens.PaddingInline,
                vertical = if (isCompact) EmptyStateTokens.CompactPaddingBlock else EmptyStateTokens.PaddingBlock,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            if (isCompact) EmptyStateTokens.CompactGap else EmptyStateTokens.ContainerGap,
        ),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                size = iconSize,
                tint = colors.iconColor,
            )
        }
        Column(
            modifier = Modifier.widthIn(max = EmptyStateDefaults.textMaxWidth),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = if (isCompact) EmptyStateTokens.TitleCompactStyle.value else EmptyStateTokens.TitleStyle.value,
                color = colors.titleColor,
                textAlign = TextAlign.Center,
            )
            if (description != null) {
                Text(
                    text = description,
                    style = if (isCompact) {
                        EmptyStateTokens.DescriptionCompactStyle.value
                    } else {
                        EmptyStateTokens.DescriptionStyle.value
                    },
                    color = colors.descriptionColor,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (actions != null) {
            val actionsModifier = Modifier.padding(top = EmptyStateTokens.ActionsMarginTop)
            if (isCompact) {
                Column(
                    modifier = actionsModifier,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(EmptyStateTokens.ActionsGap),
                ) {
                    actions()
                }
            } else {
                Row(
                    modifier = actionsModifier,
                    horizontalArrangement = Arrangement.spacedBy(EmptyStateTokens.ActionsGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    actions()
                }
            }
        }
    }
}
