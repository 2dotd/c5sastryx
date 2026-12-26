package io.c5s.astryx.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.PopupPositionProvider
import io.c5s.astryx.PopupAlignment
import io.c5s.astryx.PopupPlacement

/**
 * Anchored popup positioning for overlay surfaces: places the popup on [placement] side of the
 * anchor, aligned along that side, flipping to the opposite side when it does not fit and
 * clamping to the window edges.
 */
internal class AnchorPopupPositionProvider(
    private val placement: PopupPlacement,
    private val alignment: PopupAlignment,
    private val gapPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val popupWidth = popupContentSize.width
        val popupHeight = popupContentSize.height
        val windowWidth = windowSize.width
        val windowHeight = windowSize.height

        val spaceAbove = anchorBounds.top - gapPx
        val spaceBelow = windowHeight - anchorBounds.bottom - gapPx
        val spaceStart = anchorBounds.left - gapPx
        val spaceEnd = windowWidth - anchorBounds.right - gapPx
        val startIsLeft = layoutDirection == LayoutDirection.Ltr

        val resolved = when (placement) {
            PopupPlacement.Above ->
                if (popupHeight > spaceAbove && spaceBelow > spaceAbove) PopupPlacement.Below
                else PopupPlacement.Above

            PopupPlacement.Below ->
                if (popupHeight > spaceBelow && spaceAbove > spaceBelow) PopupPlacement.Above
                else PopupPlacement.Below

            PopupPlacement.Start -> {
                val preferredSpace = if (startIsLeft) spaceStart else spaceEnd
                val oppositeSpace = if (startIsLeft) spaceEnd else spaceStart
                if (popupWidth > preferredSpace && oppositeSpace > preferredSpace) PopupPlacement.End
                else PopupPlacement.Start
            }

            PopupPlacement.End -> {
                val preferredSpace = if (startIsLeft) spaceEnd else spaceStart
                val oppositeSpace = if (startIsLeft) spaceStart else spaceEnd
                if (popupWidth > preferredSpace && oppositeSpace > preferredSpace) PopupPlacement.Start
                else PopupPlacement.End
            }
        }

        val rawX: Int
        val rawY: Int
        when (resolved) {
            PopupPlacement.Above, PopupPlacement.Below -> {
                rawX = when (alignment) {
                    PopupAlignment.Start -> anchorBounds.left
                    PopupAlignment.Center -> anchorBounds.left + (anchorBounds.width - popupWidth) / 2
                    PopupAlignment.End -> anchorBounds.right - popupWidth
                }
                rawY = if (resolved == PopupPlacement.Above) {
                    anchorBounds.top - popupHeight - gapPx
                } else {
                    anchorBounds.bottom + gapPx
                }
            }

            PopupPlacement.Start, PopupPlacement.End -> {
                val onLeft = if (startIsLeft) resolved == PopupPlacement.Start else resolved == PopupPlacement.End
                rawX = if (onLeft) {
                    anchorBounds.left - popupWidth - gapPx
                } else {
                    anchorBounds.right + gapPx
                }
                rawY = when (alignment) {
                    PopupAlignment.Start -> anchorBounds.top
                    PopupAlignment.Center -> anchorBounds.top + (anchorBounds.height - popupHeight) / 2
                    PopupAlignment.End -> anchorBounds.bottom - popupHeight
                }
            }
        }

        val maxX = (windowWidth - popupWidth).coerceAtLeast(0)
        val maxY = (windowHeight - popupHeight).coerceAtLeast(0)
        return IntOffset(rawX.coerceIn(0, maxX), rawY.coerceIn(0, maxY))
    }
}

/** Remembers an [AnchorPopupPositionProvider] resolving [gap] to pixels for the current density. */
@Composable
internal fun rememberAnchorPositionProvider(
    placement: PopupPlacement,
    alignment: PopupAlignment,
    gap: Dp,
): PopupPositionProvider {
    val gapPx = with(LocalDensity.current) { gap.roundToPx() }
    return remember(placement, alignment, gapPx) {
        AnchorPopupPositionProvider(placement, alignment, gapPx)
    }
}
