package io.c5s.astryx

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.tokens.SwitchTokens

/** Which side of the track the label sits on (`start | end`, default end). */
public enum class SwitchLabelPosition {
    Start,
    End,
}

/** Colors of a [Switch]. */
@Immutable
public data class SwitchColors(
    val checkedTrackColor: Color,
    val uncheckedTrackColor: Color,
    val thumbColor: Color,
    val labelColor: Color,
    val disabledLabelColor: Color,
    val descriptionColor: Color,
)

/** Defaults for [Switch]. */
public object SwitchDefaults {
    @Composable
    public fun colors(
        checkedTrackColor: Color = SwitchTokens.CheckedTrackColor.value,
        uncheckedTrackColor: Color = SwitchTokens.UncheckedTrackColor.value,
        thumbColor: Color = SwitchTokens.ThumbColor.value,
        labelColor: Color = SwitchTokens.LabelColor.value,
        disabledLabelColor: Color = SwitchTokens.DisabledLabelColor.value,
        descriptionColor: Color = SwitchTokens.DescriptionColor.value,
    ): SwitchColors = SwitchColors(
        checkedTrackColor = checkedTrackColor,
        uncheckedTrackColor = uncheckedTrackColor,
        thumbColor = thumbColor,
        labelColor = labelColor,
        disabledLabelColor = disabledLabelColor,
        descriptionColor = descriptionColor,
    )
}

/**
 * On/off switch: 32×20 (sm) or 40×24 (md) pill track with a sliding white thumb that grows when
 * on (14→16 sm, 16→20 md). On track is accent; off track is the neutral track token.
 * The whole row toggles; when [isLoading] the thumb shows a spinner and toggling is blocked.
 */
@Composable
public fun Switch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    size: ChoiceSize = ChoiceSize.Md,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    isLabelHidden: Boolean = false,
    description: String? = null,
    labelPosition: SwitchLabelPosition = SwitchLabelPosition.End,
    labelIcon: ImageVector? = null,
    colors: SwitchColors = SwitchDefaults.colors(),
) {
    val scheme = C5Theme.colorScheme
    val sizes = C5Theme.sizes
    val motion = C5Theme.motionScheme
    val rowShape = SwitchTokens.TrackShape.value
    val interactionSource = remember { MutableInteractionSource() }
    val indication = remember(scheme.overlayHover, scheme.overlayPressed, scheme.accent, sizes.focusWidth, sizes.focusOffset, rowShape) {
        C5OverlayIndication(
            hoverColor = scheme.overlayHover,
            pressedColor = scheme.overlayPressed,
            focusColor = scheme.accent,
            focusWidth = sizes.focusWidth,
            focusOffset = sizes.focusOffset,
            shape = rowShape,
        )
    }
    val isInteractive = enabled && !isLoading

    Row(
        modifier = modifier
            .clip(rowShape)
            .toggleable(
                value = checked,
                interactionSource = interactionSource,
                indication = indication,
                enabled = isInteractive,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .semantics {
                if (isLabelHidden) contentDescription = label
            },
        horizontalArrangement = Arrangement.spacedBy(SwitchTokens.Gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (labelPosition == SwitchLabelPosition.Start) {
            SwitchLabel(
                label = label,
                description = description,
                enabled = enabled,
                isLabelHidden = isLabelHidden,
                labelIcon = labelIcon,
                colors = colors,
                modifier = Modifier.weight(1f),
            )
        }
        SwitchTrack(
            checked = checked,
            size = size,
            enabled = enabled,
            isLoading = isLoading,
            colors = colors,
            motion = motion,
        )
        if (labelPosition == SwitchLabelPosition.End) {
            SwitchLabel(
                label = label,
                description = description,
                enabled = enabled,
                isLabelHidden = isLabelHidden,
                labelIcon = labelIcon,
                colors = colors,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SwitchLabel(
    label: String,
    description: String?,
    enabled: Boolean,
    isLabelHidden: Boolean,
    labelIcon: ImageVector?,
    colors: SwitchColors,
    modifier: Modifier,
) {
    if (isLabelHidden) return
    val labelColor = if (enabled) colors.labelColor else colors.disabledLabelColor
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SwitchTokens.LabelGap),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(SwitchTokens.LabelGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (labelIcon != null) {
                Icon(
                    imageVector = labelIcon,
                    contentDescription = null,
                    size = SwitchTokens.IconSize,
                    tint = labelColor,
                )
            }
            Text(
                text = label,
                style = SwitchTokens.LabelStyle.value,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (description != null) {
            Text(
                text = description,
                style = SwitchTokens.DescriptionStyle.value,
                color = colors.descriptionColor,
            )
        }
    }
}

@Composable
private fun SwitchTrack(
    checked: Boolean,
    size: ChoiceSize,
    enabled: Boolean,
    isLoading: Boolean,
    colors: SwitchColors,
    motion: MotionScheme,
) {
    val trackWidth = if (size == ChoiceSize.Sm) SwitchTokens.TrackWidthSm else SwitchTokens.TrackWidthMd
    val trackHeight = if (size == ChoiceSize.Sm) SwitchTokens.TrackHeightSm else SwitchTokens.TrackHeightMd
    val thumbOff = if (size == ChoiceSize.Sm) SwitchTokens.ThumbOffSm else SwitchTokens.ThumbOffMd
    val thumbOn = if (size == ChoiceSize.Sm) SwitchTokens.ThumbOnSm else SwitchTokens.ThumbOnMd
    val thumbSize = if (checked) thumbOn else thumbOff
    val offOffset = (trackHeight - thumbOff) / 2
    val onOffset = trackWidth - thumbOn - SwitchTokens.ThumbInset
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) onOffset else offOffset,
        animationSpec = tween(durationMillis = motion.durationFast, easing = motion.easeStandard),
        label = "switchThumbOffset",
    )
    val animatedThumbSize by animateDpAsState(
        targetValue = thumbSize,
        animationSpec = tween(durationMillis = motion.durationFast, easing = motion.easeStandard),
        label = "switchThumbSize",
    )
    val trackColor = if (checked) colors.checkedTrackColor else colors.uncheckedTrackColor
    val trackShape = SwitchTokens.TrackShape.value
    val thumbShape = SwitchTokens.ThumbShape.value

    Box(
        modifier = Modifier
            .size(trackWidth, trackHeight)
            .alpha(if (enabled) 1f else SwitchTokens.DisabledAlpha)
            .clip(trackShape)
            .background(trackColor),
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset, y = (trackHeight - animatedThumbSize) / 2)
                .size(animatedThumbSize)
                .clip(thumbShape)
                .background(colors.thumbColor),
            contentAlignment = Alignment.Center,
        ) {
            if (isLoading) {
                ButtonSpinner(
                    size = if (size == ChoiceSize.Sm) SwitchTokens.SpinnerSizeSm else SwitchTokens.SpinnerSizeMd,
                    strokeWidth = SwitchTokens.SpinnerStroke,
                    color = SwitchTokens.SpinnerColor.value,
                )
            }
        }
    }
}
