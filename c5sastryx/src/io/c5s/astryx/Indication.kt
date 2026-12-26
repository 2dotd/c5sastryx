package io.c5s.astryx

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.launch

/**
 * The Astryx interaction indication: a flat hover/pressed overlay tint plus the keyboard focus
 * ring — the c5sastryx replacement for material3's ripple.
 *
 * Provided as the default [androidx.compose.foundation.LocalIndication] by
 * [C5Theme], so every `clickable`/`Surface(onClick)` in the subtree shows:
 * - hover → `colorScheme.overlayHover`
 * - pressed → `colorScheme.overlayPressed` (wins over hover)
 * - keyboard focus → a `FocusTokens.width` ring in `colorScheme.accent`, offset
 *   `FocusTokens.offset` off the element edge (drawn inside the bounds so parents never clip it).
 *
 * Create one per (colors, shape) pair and remember it; components with a non-default shape
 * (pills, circles) should build their own with that shape.
 */
public class C5OverlayIndication(
    internal val hoverColor: Color,
    internal val pressedColor: Color,
    internal val focusColor: Color,
    internal val focusWidth: Dp,
    internal val focusOffset: Dp,
    internal val shape: Shape,
) : IndicationNodeFactory {

    override fun create(interactionSource: InteractionSource): DelegatableNode =
        C5OverlayNode(this, interactionSource)

    override fun hashCode(): Int {
        var result = hoverColor.hashCode()
        result = 31 * result + pressedColor.hashCode()
        result = 31 * result + focusColor.hashCode()
        result = 31 * result + focusWidth.hashCode()
        result = 31 * result + focusOffset.hashCode()
        result = 31 * result + shape.hashCode()
        return result
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false
        other as C5OverlayIndication
        if (hoverColor != other.hoverColor) return false
        if (pressedColor != other.pressedColor) return false
        if (focusColor != other.focusColor) return false
        if (focusWidth != other.focusWidth) return false
        if (focusOffset != other.focusOffset) return false
        if (shape != other.shape) return false
        return true
    }
}

private class C5OverlayNode(
    private val factory: C5OverlayIndication,
    private val interactionSource: InteractionSource,
) : Modifier.Node(), DrawModifierNode {

    private var isHovered by mutableStateOf(false)
    private var isPressed by mutableStateOf(false)
    private var isFocused by mutableStateOf(false)

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is HoverInteraction.Enter -> isHovered = true
                    is HoverInteraction.Exit -> isHovered = false
                    is PressInteraction.Press -> isPressed = true
                    is PressInteraction.Release -> isPressed = false
                    is PressInteraction.Cancel -> isPressed = false
                    is FocusInteraction.Focus -> isFocused = true
                    is FocusInteraction.Unfocus -> isFocused = false
                    else -> Unit
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val overlayColor = when {
            isPressed -> factory.pressedColor
            isHovered -> factory.hoverColor
            else -> null
        }
        if (overlayColor != null) {
            drawRect(color = overlayColor)
        }
        if (isFocused) {
            drawFocusRing()
        }
    }

    private fun ContentDrawScope.drawFocusRing() {
        val width = factory.focusWidth.toPx()
        // CSS outline-offset semantics: a gap between the element edge and the ring. Drawn
        // inside the bounds (inset by gap + half the stroke) so parent clipping never cuts it.
        val inset = factory.focusOffset.toPx() + width / 2f
        val ringSize = Size(
            (size.width - inset * 2).coerceAtLeast(1f),
            (size.height - inset * 2).coerceAtLeast(1f),
        )
        val outline = factory.shape.createOutline(
            size = ringSize,
            layoutDirection = layoutDirection,
            density = this,
        )
        translate(left = inset, top = inset) {
            drawOutline(outline, color = factory.focusColor, style = Stroke(width = width))
        }
    }
}
