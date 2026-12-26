package io.c5s.astryx.internal

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import io.c5s.astryx.C5Theme
import io.c5s.astryx.ElevationLevel
import io.c5s.astryx.Surface
import io.c5s.astryx.c5Elevation
import io.c5s.astryx.tokens.SpacingTokens

private class DropdownPopupPositionProvider(private val gapPx: Int) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val below = anchorBounds.bottom + gapPx
        val above = anchorBounds.top - popupContentSize.height - gapPx
        val y = when {
            below + popupContentSize.height <= windowSize.height -> below
            above >= 0 -> above
            else -> (windowSize.height - popupContentSize.height).coerceAtLeast(0)
        }
        val preferredX = if (layoutDirection == LayoutDirection.Ltr) {
            anchorBounds.left
        } else {
            anchorBounds.right - popupContentSize.width
        }
        val maxX = (windowSize.width - popupContentSize.width).coerceAtLeast(0)
        return IntOffset(preferredX.coerceIn(0, maxX), y.coerceAtLeast(0))
    }
}

/**
 * Shared anchored dropdown for inputs: wraps [anchor], measures its width and opens a popover
 * [Surface] below it (flipping above when there is no room below, clamped to the window).
 *
 * Callers own the content's padding and scrolling. [Surface] provides backgroundPopover,
 * container shape and textPrimary content color; [c5Elevation] adds the low shadow. The popup is
 * focusable and dismisses on outside click or back press through [onDismissRequest].
 *
 * @param expanded whether the popup is shown.
 * @param onDismissRequest invoked when the popup requests dismissal.
 * @param modifier modifier applied to the anchor wrapper box.
 * @param matchAnchorWidth keeps the popup at least as wide as the anchor.
 * @param gap vertical distance between the anchor and the popup.
 * @param anchor content the popup is anchored to.
 * @param content popup body rendered inside the popover surface.
 */
@Composable
internal fun DropdownPopup(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    matchAnchorWidth: Boolean = false,
    gap: Dp = SpacingTokens.spacing1,
    anchor: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    var anchorWidthPx by remember { mutableIntStateOf(0) }
    val anchorWidth = with(LocalDensity.current) { anchorWidthPx.toDp() }
    val gapPx = with(LocalDensity.current) { gap.roundToPx() }
    val positionProvider = remember(gapPx) { DropdownPopupPositionProvider(gapPx) }
    val shape = C5Theme.shapes.container
    val surfaceColor = C5Theme.colorScheme.backgroundPopover
    val contentColor = C5Theme.colorScheme.textPrimary
    Box(modifier = modifier.onGloballyPositioned { anchorWidthPx = it.size.width }) {
        anchor()
        if (expanded) {
            Popup(
                popupPositionProvider = positionProvider,
                onDismissRequest = onDismissRequest,
                properties = PopupProperties(
                    focusable = true,
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true,
                ),
            ) {
                Surface(
                    modifier = Modifier
                        .then(
                            if (matchAnchorWidth) {
                                Modifier.widthIn(min = anchorWidth)
                            } else {
                                Modifier
                            },
                        )
                        .c5Elevation(ElevationLevel.Low, shape),
                    shape = shape,
                    color = surfaceColor,
                    contentColor = contentColor,
                    content = content,
                )
            }
        }
    }
}
