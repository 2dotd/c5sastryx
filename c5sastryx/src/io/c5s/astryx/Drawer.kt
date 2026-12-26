package io.c5s.astryx

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.c5s.astryx.internal.OverlayHeader
import io.c5s.astryx.internal.OverlayTestTags
import io.c5s.astryx.tokens.DrawerTokens

/** Which logical edge a [Drawer] slides in from. */
public enum class DrawerSide {
    /** Leading edge (left in LTR, right in RTL). */
    Start,

    /** Trailing edge (right in LTR, left in RTL). */
    End,
}

/** Resolved colors for a [Drawer]. */
@Immutable
public data class DrawerColors(
    val containerColor: Color,
    val contentColor: Color,
    val scrimColor: Color,
    val borderColor: Color,
)

/** Defaults for [Drawer] and [DrawerHeader]. */
public object DrawerDefaults {
    /** Default drawer width (400dp). */
    public val width: Dp = DrawerTokens.Width

    /** Default inner padding (spacing step 4 = 16dp). */
    public val padding: Dp = DrawerTokens.Padding

    /** Drawers are flush to the viewport edge (no corner radius). */
    public val shape: Shape
        @Composable @ReadOnlyComposable get() = C5Theme.shapes.none

    /** Drawers sit over the whole UI (Astryx `--shadow-high`). */
    public val elevation: ElevationLevel = ElevationLevel.High

    /** Resolved drawer surface, scrim and edge-border colors in the current theme. */
    @Composable
    public fun colors(): DrawerColors = DrawerColors(
        containerColor = C5Theme.colorScheme.fromToken(DrawerTokens.ContainerColor),
        contentColor = C5Theme.colorScheme.fromToken(DrawerTokens.ContentColor),
        scrimColor = C5Theme.colorScheme.fromToken(DrawerTokens.ScrimColor),
        borderColor = C5Theme.colorScheme.fromToken(DrawerTokens.BorderColor),
    )
}

/**
 * A panel that slides in from a screen edge over a scrim.
 *
 * Uses the same dismissal contract as [Dialog]: [purpose] decides whether Escape or an outside
 * press dismisses. The panel is full height, [width] wide, has a hairline border on its inner
 * edge and scrolls vertically when content overflows.
 *
 * @param onDismissRequest called when the drawer requests dismissal.
 * @param modifier modifier applied to the drawer container.
 * @param visible when `false` nothing is composed; defaults to `true`.
 * @param side logical edge the drawer enters from.
 * @param purpose which dismissals are allowed.
 * @param width panel width.
 * @param padding inner padding of the panel.
 * @param hasScrim draws the dimming scrim behind the panel (and enables outside-press dismissal for [DialogPurpose.Info]).
 * @param label optional accessibility pane title.
 * @param colors resolved panel/scrim/border colors; defaults to [DrawerDefaults.colors].
 * @param content drawer body, arranged in a vertical column.
 */
@Composable
public fun Drawer(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    side: DrawerSide = DrawerSide.End,
    purpose: DialogPurpose = DialogPurpose.Info,
    width: Dp = DrawerDefaults.width,
    padding: Dp = DrawerDefaults.padding,
    hasScrim: Boolean = true,
    label: String? = null,
    colors: DrawerColors = DrawerDefaults.colors(),
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!visible) return
    val shape = DrawerDefaults.shape
    val sizes = C5Theme.sizes
    val motion = C5Theme.motionScheme
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val onRight = (side == DrawerSide.End) != rtl
    val scrimInteraction = remember { MutableInteractionSource() }
    Dialog(
        onDismissRequest = {
            if (purpose != DialogPurpose.Required) onDismissRequest()
        },
        properties = DialogProperties(
            dismissOnBackPress = purpose != DialogPurpose.Required,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        var appeared by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { appeared = true }
        val progress by animateFloatAsState(
            targetValue = if (appeared) 1f else 0f,
            animationSpec = tween(
                durationMillis = motion.durationMedium,
                easing = motion.easeEntrance,
            ),
            label = "DrawerEntrance",
        )
        Box(modifier = modifier.fillMaxSize()) {
            if (hasScrim) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { alpha = progress }
                        .background(colors.scrimColor)
                        .then(
                            if (purpose == DialogPurpose.Info) {
                                Modifier.clickable(
                                    interactionSource = scrimInteraction,
                                    indication = null,
                                    onClick = onDismissRequest,
                                )
                            } else {
                                Modifier
                            },
                        ),
                )
            }
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = if (onRight) Alignment.CenterEnd else Alignment.CenterStart,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(width)
                        .testTag(OverlayTestTags.DrawerSurface)
                        .semantics { if (label != null) paneTitle = label }
                        .graphicsLayer {
                            translationX = (1f - progress) * size.width * if (onRight) 1f else -1f
                        }
                        .then(
                            if (hasScrim && purpose == DialogPurpose.Info) {
                                Modifier.pointerInput(Unit) { detectTapGestures {} }
                            } else {
                                Modifier
                            },
                        )
                        .c5Elevation(DrawerDefaults.elevation, shape),
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = shape,
                        color = colors.containerColor,
                        contentColor = colors.contentColor,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(padding),
                            content = content,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(if (onRight) Alignment.CenterStart else Alignment.CenterEnd)
                            .fillMaxHeight()
                            .width(sizes.borderWidth)
                            .background(colors.borderColor),
                    )
                }
            }
        }
    }
}

/**
 * Header for a [Drawer]: heading-2 [title], optional [subtitle], optional leading/trailing content
 * and a close button when [onClose] is provided.
 *
 * @param title drawer title.
 * @param modifier modifier applied to the header.
 * @param subtitle optional supporting text under the title.
 * @param onClose called by the close button; when `null` no close button is rendered.
 * @param closeContentDescription accessible label for the close button.
 * @param startContent optional content before the title.
 * @param endContent optional content after the title, before the close button.
 * @param hasDivider draws a bottom border under the header.
 */
@Composable
public fun DrawerHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClose: (() -> Unit)? = null,
    closeContentDescription: String = "Close",
    startContent: (@Composable RowScope.() -> Unit)? = null,
    endContent: (@Composable RowScope.() -> Unit)? = null,
    hasDivider: Boolean = false,
) {
    val scheme = C5Theme.colorScheme
    val typography = C5Theme.typography
    OverlayHeader(
        title = title,
        subtitle = subtitle,
        onClose = onClose,
        closeContentDescription = closeContentDescription,
        startContent = startContent,
        endContent = endContent,
        hasDivider = hasDivider,
        titleStyle = typography.fromToken(DrawerTokens.HeaderTitleStyle),
        subtitleStyle = typography.fromToken(DrawerTokens.HeaderSubtitleStyle),
        titleColor = scheme.fromToken(DrawerTokens.HeaderTitleColor),
        subtitleColor = scheme.fromToken(DrawerTokens.HeaderSubtitleColor),
        dividerColor = scheme.fromToken(DrawerTokens.DividerColor),
        dividerHeight = DrawerTokens.DividerHeight,
        gap = DrawerTokens.HeaderGap,
        rowOffset = DrawerTokens.HeaderRowOffset,
        titlePaddingBlock = DrawerTokens.HeaderTitlePaddingBlock,
        startPaddingBlock = DrawerTokens.HeaderStartPaddingBlock,
        endOffset = DrawerTokens.HeaderEndOffset,
        closeBleedInline = DrawerTokens.HeaderCloseBleedInline,
        endGap = DrawerTokens.HeaderEndGap,
        closeSize = DrawerTokens.HeaderCloseSize,
        closeIconSize = DrawerTokens.HeaderCloseIconSize,
        modifier = modifier,
    )
}
