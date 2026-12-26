package io.c5s.astryx.internal

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.C5OverlayIndication
import io.c5s.astryx.C5Theme
import io.c5s.astryx.Icon
import io.c5s.astryx.IconDefaults
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.ShapeKeyTokens
import io.c5s.astryx.tokens.SizeTokens
import io.c5s.astryx.value

/** Shared ghost close button for overlay headers (dialog, drawer, sheet, lightbox). */
@Composable
internal fun CloseIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Close",
    size: Dp = SizeTokens.elementMd,
    iconSize: Dp = IconDefaults.SizeSm,
) {
    val scheme = C5Theme.colorScheme
    val sizes = C5Theme.sizes
    val shape = ShapeKeyTokens.Element.value
    val indication = remember(shape, scheme.overlayHover, scheme.overlayPressed, scheme.accent) {
        C5OverlayIndication(
            hoverColor = scheme.overlayHover,
            pressedColor = scheme.overlayPressed,
            focusColor = scheme.accent,
            focusWidth = sizes.focusWidth,
            focusOffset = sizes.focusOffset,
            shape = shape,
        )
    }
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(size)
            .testTag(OverlayTestTags.HeaderClose)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = indication,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = C5Icons.Close,
            contentDescription = contentDescription,
            size = iconSize,
            tint = scheme.iconSecondary,
        )
    }
}
