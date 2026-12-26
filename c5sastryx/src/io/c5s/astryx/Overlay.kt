package io.c5s.astryx

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.tokens.OverlayTokens

/** When an [Overlay]'s scrim content is revealed. */
public enum class OverlayShowOn {
    /** Show while the pointer hovers the [Overlay]. */
    Hover,

    /** Always show the scrim content. */
    Always,

    /** Show while the [Overlay] (or something inside it) holds keyboard focus. */
    Focus,

    /** Show while hovered or focused. */
    HoverOrFocus,
}

/** Scrim treatment of an [Overlay]. */
public enum class OverlayScrimMode {
    /** Dark scrim (`colorScheme.overlay`), light content. */
    Dark,

    /** Light scrim (60% white), dark content. */
    Light,

    /** No scrim; content sits directly on the base media. */
    None,
}

/** Where the [Overlay] scrim sits over its base content. */
public enum class OverlayPosition {
    /** Cover the whole base. */
    Fill,

    /** A strip along the bottom edge. */
    Bottom,

    /** A strip along the top edge. */
    Top,
}

/** Alignment of the overlay content inside the scrim. */
public enum class OverlayAlign {
    Start,
    Center,
    End,
}

/** Resolved colors for an [Overlay] scrim and its content. */
@Immutable
public data class OverlayColors(
    val scrimColor: Color,
    val contentColor: Color,
)

/** Defaults for [Overlay]. */
public object OverlayDefaults {
    /** Inner padding of the scrim content (spacing step 3 = 12dp). */
    public val padding: Dp = OverlayTokens.Padding

    /** Gap between scrim content items (spacing step 2 = 8dp). */
    public val gap: Dp = OverlayTokens.Gap

    /** Resolves scrim and content colors for [scrim] in the current theme. */
    @Composable
    public fun colors(scrim: OverlayScrimMode = OverlayScrimMode.Dark): OverlayColors {
        val scheme = C5Theme.colorScheme
        val scrimColor = when (scrim) {
            OverlayScrimMode.Dark -> scheme.fromToken(OverlayTokens.ScrimDark)
            OverlayScrimMode.Light ->
                scheme.fromToken(OverlayTokens.ScrimLight).copy(alpha = OverlayTokens.LightScrimAlpha)

            OverlayScrimMode.None -> Color.Transparent
        }
        val contentColor = when (scrim) {
            OverlayScrimMode.Dark -> scheme.fromToken(OverlayTokens.ContentColorDark)
            OverlayScrimMode.Light -> scheme.fromToken(OverlayTokens.ContentColorLight)
            OverlayScrimMode.None -> LocalContentColor.current
        }
        return OverlayColors(scrimColor = scrimColor, contentColor = contentColor)
    }
}

/**
 * Renders [content] over [base] (an image, card, video, ...) behind a scrim — the Astryx
 * media-overlay component for quick-view actions, captions and play controls.
 *
 * Visibility follows [showOn] (hover/focus/always) unless [visible] is passed, which overrides
 * the interaction state (`true` open, `false` closed). The scrim fades in with the fast motion
 * token; [OverlayPosition.Bottom] and [OverlayPosition.Top] slide a strip in from their edge.
 * Content color is provided as [LocalContentColor] so [Text] and [Icon] stay legible on the scrim.
 *
 * @param modifier modifier applied to the container.
 * @param showOn interaction that reveals the scrim content when [visible] is null.
 * @param visible explicit visibility override, or `null` to follow [showOn].
 * @param scrim scrim treatment.
 * @param position where the scrim sits over the base.
 * @param align alignment of the content inside the scrim.
 * @param colors resolved scrim and content colors; defaults to [OverlayDefaults.colors].
 * @param base the base content (image, video, card, ...).
 * @param content the content rendered on top of the scrim.
 */
@Composable
public fun Overlay(
    modifier: Modifier = Modifier,
    showOn: OverlayShowOn = OverlayShowOn.Always,
    visible: Boolean? = null,
    scrim: OverlayScrimMode = OverlayScrimMode.Dark,
    position: OverlayPosition = OverlayPosition.Fill,
    align: OverlayAlign = OverlayAlign.End,
    colors: OverlayColors = OverlayDefaults.colors(scrim),
    base: @Composable BoxScope.() -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val revealed = visible ?: when (showOn) {
        OverlayShowOn.Always -> true
        OverlayShowOn.Hover -> hovered
        OverlayShowOn.Focus -> focused
        OverlayShowOn.HoverOrFocus -> hovered || focused
    }
    val alpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(
            durationMillis = C5Theme.motionScheme.durationFast,
            easing = C5Theme.motionScheme.easeStandard,
        ),
        label = "OverlayAlpha",
    )
    val contentAlignment = when (position) {
        OverlayPosition.Fill -> when (align) {
            OverlayAlign.Start -> Alignment.TopStart
            OverlayAlign.Center -> Alignment.Center
            OverlayAlign.End -> Alignment.TopEnd
        }

        OverlayPosition.Bottom -> when (align) {
            OverlayAlign.Start -> Alignment.BottomStart
            OverlayAlign.Center -> Alignment.BottomCenter
            OverlayAlign.End -> Alignment.BottomEnd
        }

        OverlayPosition.Top -> when (align) {
            OverlayAlign.Start -> Alignment.TopStart
            OverlayAlign.Center -> Alignment.TopCenter
            OverlayAlign.End -> Alignment.TopEnd
        }
    }
    Box(
        modifier = modifier
            .hoverable(interactionSource = interactionSource)
            .focusable(interactionSource = interactionSource),
    ) {
        base()
        if (revealed) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        this.alpha = alpha
                        val progress = 1f - alpha
                        translationY = when (position) {
                            OverlayPosition.Bottom -> progress * size.height
                            OverlayPosition.Top -> -progress * size.height
                            OverlayPosition.Fill -> 0f
                        }
                    },
                contentAlignment = contentAlignment,
            ) {
                if (colors.scrimColor != Color.Transparent) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(colors.scrimColor),
                    )
                }
                Box(
                    modifier = Modifier.padding(OverlayDefaults.padding),
                    contentAlignment = contentAlignment,
                ) {
                    val scope = this
                    CompositionLocalProvider(LocalContentColor provides colors.contentColor) {
                        scope.content()
                    }
                }
            }
        }
    }
}
