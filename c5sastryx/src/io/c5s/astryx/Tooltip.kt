package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import io.c5s.astryx.internal.OverlayTestTags
import io.c5s.astryx.internal.rememberAnchorPositionProvider
import io.c5s.astryx.tokens.ShapeKeyTokens
import io.c5s.astryx.tokens.TooltipTokens
import kotlinx.coroutines.delay

/** Resolved colors for a [Tooltip] bubble. */
@Immutable
public data class TooltipColors(
    val containerColor: Color,
    val contentColor: Color,
)

/** Defaults for [Tooltip]. */
public object TooltipDefaults {
    /** Horizontal inner padding (spacing step 2 = 8dp). */
    public val paddingHorizontal: Dp = TooltipTokens.PaddingHorizontal

    /** Vertical inner padding (spacing step 1 = 4dp). */
    public val paddingVertical: Dp = TooltipTokens.PaddingVertical

    /** Gap between the trigger and the bubble (spacing step 1 = 4dp). */
    public val gap: Dp = TooltipTokens.Gap

    /** Maximum bubble width before its text wraps (300dp). */
    public val maxWidth: Dp = TooltipTokens.MaxWidth

    /** Show delay after hover or focus arrives, in milliseconds (200ms). */
    public const val delayMillis: Int = TooltipTokens.DelayMillis

    /** Hide delay after hover or focus leaves, in milliseconds (0ms). */
    public const val hideDelayMillis: Int = TooltipTokens.HideDelayMillis

    /** Tooltip corner shape: the Astryx container radius (12dp). */
    public val shape: Shape
        @Composable @ReadOnlyComposable get() = ShapeKeyTokens.Container.value

    /** Resolved inverted bubble colors (dark bubble on light themes, light on dark). */
    @Composable
    public fun colors(): TooltipColors = TooltipColors(
        containerColor = C5Theme.colorScheme.fromToken(TooltipTokens.ContainerColor),
        contentColor = C5Theme.colorScheme.fromToken(TooltipTokens.ContentColor),
    )
}

/**
 * A short text hint that appears beside [content] on hover or keyboard focus.
 *
 * Uses inverted colors for contrast, a container-radius bubble and the body text style. Hover
 * and focus open it after [delayMillis] and close it after [hideDelayMillis]; pass [expanded]
 * to control visibility directly (hover/focus are then ignored). Tooltips hold plain,
 * non-interactive text — use [Popover] or [HoverCard] for richer content.
 *
 * @param text the tooltip text.
 * @param modifier modifier applied to the trigger container.
 * @param expanded explicit visibility, or `null` to follow hover/focus.
 * @param placement which side of the trigger the bubble opens on.
 * @param alignment alignment along the placement side.
 * @param delayMillis show delay in milliseconds.
 * @param hideDelayMillis hide delay in milliseconds.
 * @param enabled when `false`, hover and focus do not open the tooltip.
 * @param colors resolved bubble colors; defaults to [TooltipDefaults.colors].
 * @param maxWidth maximum width of the bubble before text wraps.
 * @param content the trigger content.
 */
@Composable
public fun Tooltip(
    text: String,
    modifier: Modifier = Modifier,
    expanded: Boolean? = null,
    placement: PopupPlacement = PopupPlacement.Above,
    alignment: PopupAlignment = PopupAlignment.Center,
    delayMillis: Int = TooltipDefaults.delayMillis,
    hideDelayMillis: Int = TooltipDefaults.hideDelayMillis,
    enabled: Boolean = true,
    colors: TooltipColors = TooltipDefaults.colors(),
    maxWidth: Dp = TooltipDefaults.maxWidth,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    var hoverVisible by remember { mutableStateOf(false) }
    LaunchedEffect(hovered, focused, enabled, expanded, delayMillis, hideDelayMillis) {
        if (expanded != null) return@LaunchedEffect
        if (enabled && (hovered || focused)) {
            if (delayMillis > 0) delay(delayMillis.toLong())
            hoverVisible = true
        } else if (!enabled) {
            hoverVisible = false
        } else {
            if (hideDelayMillis > 0) delay(hideDelayMillis.toLong())
            hoverVisible = false
        }
    }
    val visible = expanded ?: hoverVisible
    val positionProvider = rememberAnchorPositionProvider(placement, alignment, TooltipDefaults.gap)

    Box(
        modifier = modifier
            .hoverable(interactionSource = interactionSource)
            .focusable(interactionSource = interactionSource),
    ) {
        content()
        if (visible) {
            Popup(
                popupPositionProvider = positionProvider,
                properties = PopupProperties(
                    focusable = false,
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false,
                ),
            ) {
                val shape = TooltipDefaults.shape
                Box(
                    modifier = Modifier
                        .widthIn(max = maxWidth)
                        .testTag(OverlayTestTags.TooltipSurface)
                        .clip(shape)
                        .background(colors.containerColor)
                        .padding(
                            horizontal = TooltipDefaults.paddingHorizontal,
                            vertical = TooltipDefaults.paddingVertical,
                        ),
                ) {
                    Text(
                        text = text,
                        style = C5Theme.typography.fromToken(TooltipTokens.TextStyle),
                        color = colors.contentColor,
                    )
                }
            }
        }
    }
}
