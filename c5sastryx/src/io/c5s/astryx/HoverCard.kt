package io.c5s.astryx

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import io.c5s.astryx.internal.OverlayTestTags
import io.c5s.astryx.internal.rememberAnchorPositionProvider
import io.c5s.astryx.tokens.HoverCardTokens
import io.c5s.astryx.tokens.ShapeKeyTokens
import kotlinx.coroutines.delay

/** Resolved colors for a [HoverCard] surface. */
@Immutable
public data class HoverCardColors(
    val containerColor: Color,
    val contentColor: Color,
)

/** Defaults for [HoverCard]. */
public object HoverCardDefaults {
    /** Inner padding on all sides (spacing step 3 = 12dp). */
    public val padding: Dp = HoverCardTokens.Padding

    /** Gap between the trigger and the card (spacing step 1 = 4dp). */
    public val gap: Dp = HoverCardTokens.Gap

    /** Optional maximum card width; `null` by default so the card wraps content without a cap. */
    public val maxWidth: Dp? = null

    /** Show delay after hover or focus arrives, in milliseconds (300ms). */
    public const val delayMillis: Int = HoverCardTokens.DelayMillis

    /** Hide delay after hover or focus leaves, in milliseconds (200ms). */
    public const val hideDelayMillis: Int = HoverCardTokens.HideDelayMillis

    /** Card corner shape: the Astryx container radius (12dp). */
    public val shape: Shape
        @Composable @ReadOnlyComposable get() = ShapeKeyTokens.Container.value

    /** Hover cards float one step off the page (Astryx `--shadow-med`). */
    public val elevation: ElevationLevel = ElevationLevel.Med

    /** Resolved hover-card surface colors in the current theme. */
    @Composable
    public fun colors(): HoverCardColors = HoverCardColors(
        containerColor = C5Theme.colorScheme.fromToken(HoverCardTokens.ContainerColor),
        contentColor = C5Theme.colorScheme.fromToken(HoverCardTokens.ContentColor),
    )
}

/**
 * A rich preview card that opens beside [trigger] on hover or keyboard focus, and stays open
 * while the pointer moves from the trigger onto the card (the hide delay bridges the gap).
 *
 * Use HoverCard for read-only previews (profile summaries, link previews, item details); use
 * [Tooltip] for short text hints and [Popover] for interactive content.
 *
 * @param modifier modifier applied to the trigger container.
 * @param expanded explicit visibility, or `null` to follow hover/focus.
 * @param enabled when `false`, hover and focus do not open the card.
 * @param placement which side of the trigger the card opens on.
 * @param alignment alignment along the placement side.
 * @param delayMillis show delay in milliseconds.
 * @param hideDelayMillis hide delay in milliseconds.
 * @param colors resolved card colors; defaults to [HoverCardDefaults.colors].
 * @param maxWidth optional maximum card width; `null` wraps content without a cap.
 * @param trigger the trigger content.
 * @param content the card content.
 */
@Composable
public fun HoverCard(
    modifier: Modifier = Modifier,
    expanded: Boolean? = null,
    enabled: Boolean = true,
    placement: PopupPlacement = PopupPlacement.Above,
    alignment: PopupAlignment = PopupAlignment.Center,
    delayMillis: Int = HoverCardDefaults.delayMillis,
    hideDelayMillis: Int = HoverCardDefaults.hideDelayMillis,
    colors: HoverCardColors = HoverCardDefaults.colors(),
    maxWidth: Dp? = HoverCardDefaults.maxWidth,
    trigger: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val triggerSource = remember { MutableInteractionSource() }
    val cardSource = remember { MutableInteractionSource() }
    val triggerHovered by triggerSource.collectIsHoveredAsState()
    val triggerFocused by triggerSource.collectIsFocusedAsState()
    val cardHovered by cardSource.collectIsHoveredAsState()
    var hoverVisible by remember { mutableStateOf(false) }
    val active = enabled && (triggerHovered || triggerFocused || cardHovered)
    LaunchedEffect(active, expanded, delayMillis, hideDelayMillis, enabled) {
        if (expanded != null) return@LaunchedEffect
        if (active) {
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
    val positionProvider = rememberAnchorPositionProvider(placement, alignment, HoverCardDefaults.gap)

    Box(
        modifier = modifier
            .hoverable(interactionSource = triggerSource)
            .focusable(interactionSource = triggerSource),
    ) {
        trigger()
        if (visible) {
            Popup(
                popupPositionProvider = positionProvider,
                properties = PopupProperties(
                    focusable = false,
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false,
                ),
            ) {
                val shape = HoverCardDefaults.shape
                val widthModifier = if (maxWidth != null) {
                    Modifier.widthIn(max = maxWidth)
                } else {
                    Modifier
                }
                Surface(
                    modifier = widthModifier
                        .testTag(OverlayTestTags.HoverCardSurface)
                        .c5Elevation(HoverCardDefaults.elevation, shape)
                        .hoverable(interactionSource = cardSource),
                    shape = shape,
                    color = colors.containerColor,
                    contentColor = colors.contentColor,
                ) {
                    Box(modifier = Modifier.padding(HoverCardDefaults.padding)) {
                        content()
                    }
                }
            }
        }
    }
}
