package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Popup
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.InfoTipTokens

/** Info icon sizes (`xsm` 12, `sm` 16, `md` 20, `lg` 24). */
public enum class InfoTipSize {
    XSm,
    Sm,
    Md,
    Lg,
}

/** Defaults for [InfoTip]. */
public object InfoTipDefaults {
    @Composable
    public fun iconSize(size: InfoTipSize): Dp = when (size) {
        InfoTipSize.XSm -> InfoTipTokens.SizeXSm
        InfoTipSize.Sm -> InfoTipTokens.SizeSm
        InfoTipSize.Md -> InfoTipTokens.SizeMd
        InfoTipSize.Lg -> InfoTipTokens.SizeLg
    }
}

/**
 * Info affordance: a secondary-colored info icon button (full-radius 2dp padding) that toggles a
 * tooltip bubble on click or keyboard activation. [label] is its accessible name.
 */
@Composable
public fun InfoTip(
    content: String,
    modifier: Modifier = Modifier,
    label: String = "More information",
    size: InfoTipSize = InfoTipSize.Sm,
) {
    var expanded by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val iconColor: Color = if (hovered) {
        C5Theme.colorScheme.fromToken(InfoTipTokens.IconHoverColor)
    } else {
        C5Theme.colorScheme.fromToken(InfoTipTokens.IconColor)
    }
    val triggerShape = C5Theme.shapes.fromToken(InfoTipTokens.TriggerShape)
    Box {
        Box(
            modifier = modifier
                .clip(triggerShape)
                .hoverable(interactionSource = interactionSource)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = { expanded = !expanded },
                )
                .padding(InfoTipTokens.TriggerPadding)
                .semantics { contentDescription = label },
        ) {
            Icon(
                imageVector = C5Icons.Info,
                contentDescription = null,
                size = InfoTipDefaults.iconSize(size),
                tint = iconColor,
            )
        }
        if (expanded) {
            Popup(onDismissRequest = { expanded = false }) {
                val bubbleShape = C5Theme.shapes.fromToken(InfoTipTokens.BubbleRadius)
                Box(
                    modifier = Modifier
                        .padding(InfoTipTokens.BubbleGap)
                        .clip(bubbleShape)
                        .background(C5Theme.colorScheme.fromToken(InfoTipTokens.BubbleBackground))
                        .padding(InfoTipTokens.BubblePadding),
                ) {
                    Text(
                        text = content,
                        style = C5Theme.typography.fromToken(InfoTipTokens.BubbleTextStyle),
                        color = C5Theme.colorScheme.fromToken(InfoTipTokens.BubbleText),
                    )
                }
            }
        }
    }
}
