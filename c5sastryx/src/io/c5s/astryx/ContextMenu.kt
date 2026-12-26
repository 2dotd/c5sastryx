package io.c5s.astryx

import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import io.c5s.astryx.internal.LocalMenuColors
import io.c5s.astryx.internal.LocalMenuDismiss
import io.c5s.astryx.internal.LocalMenuSize
import io.c5s.astryx.internal.MenuSurface
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt

/**
 * A context menu opened at the pointer on a secondary (right) mouse click or after a long press.
 *
 * Wraps arbitrary [content]; the popup opens at the press position (clamped to the window),
 * renders its rows with [DropdownMenuItem]/[DropdownMenuDivider]/[DropdownMenuGroup], and
 * dismisses on Escape, an outside press, or row activation. Open state can be left uncontrolled
 * or hoisted through [expanded]/[onExpandedChange].
 *
 * @param modifier modifier applied to the wrapper box.
 * @param expanded controlled open state; `null` lets the menu manage its own state.
 * @param onExpandedChange called with the requested open state whenever the menu opens or closes.
 * @param enabled when `false` right clicks and long presses no longer open the menu.
 * @param size row density inherited by menu rows.
 * @param width explicit fixed menu width; when `null` the menu is at least [MenuDefaults.contextMinWidth] wide.
 * @param colors colors inherited by the surface and rows; defaults to [MenuDefaults.colors].
 * @param label optional accessibility pane title for the menu popup.
 * @param content the target area that responds to right click / long press.
 * @param menuContent rows of the context menu.
 */
@Composable
public fun ContextMenu(
    modifier: Modifier = Modifier,
    expanded: Boolean? = null,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    enabled: Boolean = true,
    size: MenuSize = MenuSize.Md,
    width: Dp? = null,
    colors: MenuColors = MenuDefaults.colors(),
    label: String? = null,
    content: @Composable () -> Unit,
    menuContent: @Composable ColumnScope.() -> Unit,
) {
    var internalExpanded by remember { mutableStateOf(false) }
    val isOpen = expanded ?: internalExpanded
    val setOpen: (Boolean) -> Unit = { open ->
        if (expanded == null) internalExpanded = open
        onExpandedChange?.invoke(open)
    }
    var pressOffset by remember { mutableStateOf(IntOffset.Zero) }
    val positionProvider = remember { PointerPopupPositionProvider { pressOffset } }
    Box(modifier = modifier) {
        Box(
            modifier = Modifier.contextMenuGestures(enabled = enabled) { position ->
                pressOffset = IntOffset(position.x.roundToInt(), position.y.roundToInt())
                setOpen(true)
            },
        ) {
            content()
        }
        if (isOpen) {
            Popup(
                popupPositionProvider = positionProvider,
                onDismissRequest = { setOpen(false) },
                properties = PopupProperties(
                    focusable = true,
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true,
                ),
            ) {
                MenuSurface(
                    modifier = if (label != null) {
                        Modifier.semantics { paneTitle = label }
                    } else {
                        Modifier
                    },
                    width = width,
                    minWidth = MenuDefaults.contextMinWidth,
                    colors = colors,
                ) {
                    val scope = this
                    CompositionLocalProvider(
                        LocalMenuSize provides size,
                        LocalMenuColors provides colors,
                        LocalMenuDismiss provides { setOpen(false) },
                    ) {
                        scope.menuContent()
                    }
                }
            }
        }
    }
}

/** Opens a menu at the press point inside the anchor bounds, flipping into the window when needed. */
private class PointerPopupPositionProvider(
    private val pointerOffset: () -> IntOffset,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val offset = pointerOffset()
        val desiredX = anchorBounds.left + offset.x
        val desiredY = anchorBounds.top + offset.y
        val maxX = (windowSize.width - popupContentSize.width).coerceAtLeast(0)
        val maxY = (windowSize.height - popupContentSize.height).coerceAtLeast(0)
        return IntOffset(
            x = desiredX.coerceIn(0, maxX),
            y = desiredY.coerceIn(0, maxY),
        )
    }
}

/** Opens on secondary-button press or long press without consuming plain taps. */
@OptIn(ExperimentalComposeUiApi::class)
private fun Modifier.contextMenuGestures(
    enabled: Boolean,
    onOpen: (Offset) -> Unit,
): Modifier = if (!enabled) {
    this
} else {
    pointerInput(enabled) {
        awaitPointerEventScope {
            while (true) {
                val down = awaitFirstDown(requireUnconsumed = false)
                if (currentEvent.buttons.isSecondaryPressed) {
                    down.consume()
                    onOpen(down.position)
                    continue
                }
                val releasedEarly = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        if (event.changes.none { it.pressed }) break
                    }
                    true
                }
                if (releasedEarly == null) {
                    onOpen(down.position)
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        if (event.changes.none { it.pressed }) break
                    }
                }
            }
        }
    }
}
