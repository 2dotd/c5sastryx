package io.c5s.astryx

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.c5s.astryx.internal.OverlayHeader
import io.c5s.astryx.internal.OverlayTestTags
import io.c5s.astryx.tokens.DialogTokens
import io.c5s.astryx.tokens.ShapeKeyTokens

/** Visual size of a [Dialog]. */
public enum class DialogVariant {
    /** Centered fixed-width dialog ([DialogDefaults.width]), clamped to the viewport and max height. */
    Standard,

    /** Edge-to-edge dialog covering the whole viewport. */
    Fullscreen,
}

/** How a modal overlay allows dismissal (Astryx dialog `purpose`). */
public enum class DialogPurpose {
    /** Mandatory flow: Escape and outside presses do nothing. */
    Required,

    /** Form in progress: Escape dismisses, an outside press does not. */
    Form,

    /** Informational: both Escape and an outside press dismiss. */
    Info,
}

/** Resolved colors for a [Dialog]. */
@Immutable
public data class DialogColors(
    val containerColor: Color,
    val contentColor: Color,
    val scrimColor: Color,
)

/** Defaults for [Dialog] and [DialogHeader]. */
public object DialogDefaults {
    /** Default dialog width (400dp). */
    public val width: Dp = DialogTokens.Width

    /** Default inner padding (spacing step 4 = 16dp). */
    public val padding: Dp = DialogTokens.Padding

    /** Maximum share of the viewport height a standard dialog may take (75%). */
    public const val maxHeightFraction: Float = DialogTokens.MaxHeightFraction

    /** Dialog corner shape: the Astryx container radius (12dp). */
    public val shape: Shape
        @Composable @ReadOnlyComposable get() = ShapeKeyTokens.Container.value

    /** Dialogs sit over the whole UI (Astryx `--shadow-high`). */
    public val elevation: ElevationLevel = ElevationLevel.High

    /** Resolved dialog surface and scrim colors in the current theme. */
    @Composable
    public fun colors(): DialogColors = DialogColors(
        containerColor = C5Theme.colorScheme.fromToken(DialogTokens.ContainerColor),
        contentColor = C5Theme.colorScheme.fromToken(DialogTokens.ContentColor),
        scrimColor = C5Theme.colorScheme.fromToken(DialogTokens.ScrimColor),
    )
}

/**
 * A modal dialog: centers [content] in a container-radius surface over a scrim, with Esc and
 * (for [DialogPurpose.Info]) scrim presses requesting dismissal.
 *
 * Compose the dialog only while open or drive it through [visible]; [purpose] controls whether
 * dismissal is allowed. Enter with a short scale/fade on the medium motion token. The dialog
 * body scrolls vertically when it exceeds [maxHeightFraction] of the viewport.
 *
 * @param onDismissRequest called when the dialog requests dismissal (Esc / scrim press).
 * @param modifier modifier applied to the dialog container.
 * @param visible when `false` nothing is composed; defaults to `true`.
 * @param variant standard centered dialog or full-viewport dialog.
 * @param purpose which dismissals are allowed.
 * @param width width of a standard dialog; clamped to the viewport minus a 16dp gutter on each side.
 * @param padding inner padding of the dialog surface.
 * @param colors resolved surface/scrim colors; defaults to [DialogDefaults.colors].
 * @param content dialog body, arranged in a vertical column.
 */
@Composable
public fun Dialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    variant: DialogVariant = DialogVariant.Standard,
    purpose: DialogPurpose = DialogPurpose.Info,
    width: Dp = DialogDefaults.width,
    padding: Dp = DialogDefaults.padding,
    colors: DialogColors = DialogDefaults.colors(),
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!visible) return
    val shape = DialogDefaults.shape
    val motion = C5Theme.motionScheme
    val scrimInteraction = remember { MutableInteractionSource() }
    Dialog(
        onDismissRequest = {
            if (purpose != DialogPurpose.Required) onDismissRequest()
        },
        properties = DialogProperties(
            dismissOnBackPress = purpose != DialogPurpose.Required,
            dismissOnClickOutside = purpose == DialogPurpose.Info,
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
            label = "DialogEntrance",
        )
        Box(modifier = modifier.fillMaxSize()) {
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
            if (variant == DialogVariant.Fullscreen) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = progress },
                    shape = C5Theme.shapes.none,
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
            } else {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    val maxDialogHeight = maxHeight * DialogDefaults.maxHeightFraction
                    val gutter = DialogTokens.ViewportGutter
                    val resolvedWidth = minOf(width, (maxWidth - gutter * 2).coerceAtLeast(0.dp))
                    Surface(
                        modifier = Modifier
                            .width(resolvedWidth)
                            .testTag(OverlayTestTags.DialogSurface)
                            .heightIn(max = maxDialogHeight)
                            .graphicsLayer {
                                alpha = progress
                                val scale = 0.96f + 0.04f * progress
                                scaleX = scale
                                scaleY = scale
                            }
                            .then(
                                if (purpose == DialogPurpose.Info) {
                                    Modifier.pointerInput(Unit) { detectTapGestures {} }
                                } else {
                                    Modifier
                                },
                            )
                            .c5Elevation(DialogDefaults.elevation, shape),
                        shape = shape,
                        color = colors.containerColor,
                        contentColor = colors.contentColor,
                    ) {
                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(padding),
                            content = content,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Header for a [Dialog] (or any overlay surface): a heading-2 [title], optional secondary
 * [subtitle], optional leading/trailing content and a close button when [onClose] is provided.
 *
 * @param title dialog title.
 * @param modifier modifier applied to the header.
 * @param subtitle optional supporting text under the title.
 * @param onClose called by the close button; when `null` no close button is rendered.
 * @param closeContentDescription accessible label for the close button.
 * @param startContent optional content before the title (e.g. a back button).
 * @param endContent optional content after the title, before the close button.
 * @param hasDivider draws a bottom border under the header.
 */
@Composable
public fun DialogHeader(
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
        titleStyle = typography.fromToken(DialogTokens.HeaderTitleStyle),
        subtitleStyle = typography.fromToken(DialogTokens.HeaderSubtitleStyle),
        titleColor = scheme.fromToken(DialogTokens.HeaderTitleColor),
        subtitleColor = scheme.fromToken(DialogTokens.HeaderSubtitleColor),
        dividerColor = scheme.fromToken(DialogTokens.DividerColor),
        dividerHeight = DialogTokens.DividerHeight,
        gap = DialogTokens.HeaderGap,
        rowOffset = DialogTokens.HeaderRowOffset,
        titlePaddingBlock = DialogTokens.HeaderTitlePaddingBlock,
        startPaddingBlock = DialogTokens.HeaderStartPaddingBlock,
        endOffset = DialogTokens.HeaderEndOffset,
        closeBleedInline = DialogTokens.HeaderCloseBleedInline,
        endGap = DialogTokens.HeaderEndGap,
        closeSize = DialogTokens.HeaderCloseSize,
        closeIconSize = DialogTokens.HeaderCloseIconSize,
        modifier = modifier,
    )
}
