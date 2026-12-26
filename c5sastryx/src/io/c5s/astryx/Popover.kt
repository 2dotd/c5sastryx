package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import io.c5s.astryx.internal.OverlayTestTags
import io.c5s.astryx.internal.rememberAnchorPositionProvider
import io.c5s.astryx.tokens.PopoverTokens
import io.c5s.astryx.tokens.ShapeKeyTokens

/** Which side of its anchor an anchored overlay opens on (Astryx `LayerPlacement`). */
public enum class PopupPlacement {
    Above,
    Below,
    Start,
    End,
}

/** Alignment along the placement axis (Astryx `LayerAlignment`). */
public enum class PopupAlignment {
    Start,
    Center,
    End,
}

/** Resolved colors for a [Popover] surface. */
@Immutable
public data class PopoverColors(
    val containerColor: Color,
    val contentColor: Color,
)

/** Defaults for [Popover]. */
public object PopoverDefaults {
    /** Default inner padding (spacing step 3 = 12dp). */
    public val padding: Dp = PopoverTokens.Padding

    /** Gap between the anchor and the popover surface (spacing step 1 = 4dp). */
    public val gap: Dp = PopoverTokens.Gap

    /** Popover corner shape: the Astryx container radius (12dp). */
    public val shape: Shape
        @Composable @ReadOnlyComposable get() = ShapeKeyTokens.Container.value

    /** Popovers float one step off the page (Astryx `--shadow-low`). */
    public val elevation: ElevationLevel = ElevationLevel.Low

    /** Resolved popover surface colors in the current theme. */
    @Composable
    public fun colors(): PopoverColors = PopoverColors(
        containerColor = C5Theme.colorScheme.fromToken(PopoverTokens.ContainerColor),
        contentColor = C5Theme.colorScheme.fromToken(PopoverTokens.ContentColor),
    )
}

/**
 * An anchored popover panel: [trigger] stays in flow and [content] opens beside it in a floating
 * surface whenever [expanded] is `true`.
 *
 * The caller owns [expanded]; request dismissal through [onDismissRequest] (Escape or a press
 * outside the surface). Use Popover for interactive content (filters, forms, pickers); use
 * [Tooltip] or [HoverCard] for hover-triggered hints, or [DropdownMenu] for action lists.
 *
 * @param expanded whether the popover is open.
 * @param onDismissRequest called when the popover requests to be dismissed.
 * @param modifier modifier applied to the anchor container.
 * @param trigger the anchor content the popover positions against.
 * @param placement which side of the anchor the surface opens on.
 * @param alignment alignment along the placement side.
 * @param padding inner padding of the popover surface.
 * @param width optional fixed surface width; when `null` the surface wraps content but is at
 *   least as wide as [trigger] (Astryx `matchTrigger`).
 * @param colors resolved surface colors; defaults to [PopoverDefaults.colors].
 * @param focusable whether the popup takes focus (keyboard navigation and Escape); defaults true.
 * @param label optional accessible name for the popover pane.
 * @param content the popover surface content.
 */
@Composable
public fun Popover(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    trigger: @Composable () -> Unit,
    placement: PopupPlacement = PopupPlacement.Below,
    alignment: PopupAlignment = PopupAlignment.Start,
    padding: Dp = PopoverDefaults.padding,
    width: Dp? = null,
    colors: PopoverColors = PopoverDefaults.colors(),
    focusable: Boolean = true,
    label: String? = null,
    content: @Composable () -> Unit,
) {
    val positionProvider = rememberAnchorPositionProvider(placement, alignment, PopoverDefaults.gap)
    var triggerWidthPx by remember { mutableIntStateOf(0) }
    val triggerWidth = with(LocalDensity.current) { triggerWidthPx.toDp() }
    Box(modifier = modifier.onGloballyPositioned { triggerWidthPx = it.size.width }) {
        trigger()
        if (expanded) {
            Popup(
                popupPositionProvider = positionProvider,
                onDismissRequest = onDismissRequest,
                properties = PopupProperties(
                    focusable = focusable,
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true,
                ),
            ) {
                val shape = PopoverDefaults.shape
                val widthModifier = if (width != null) {
                    Modifier.width(width)
                } else {
                    Modifier.widthIn(min = triggerWidth)
                }
                Surface(
                    modifier = Modifier
                        .testTag(OverlayTestTags.PopoverSurface)
                        .c5Elevation(PopoverDefaults.elevation, shape)
                        .then(
                            if (label != null) {
                                Modifier.semantics { paneTitle = label }
                            } else {
                                Modifier
                            },
                        ),
                    shape = shape,
                    color = colors.containerColor,
                    contentColor = colors.contentColor,
                ) {
                    Box(modifier = widthModifier.padding(padding), propagateMinConstraints = true) {
                        content()
                    }
                }
            }
        }
    }
}
