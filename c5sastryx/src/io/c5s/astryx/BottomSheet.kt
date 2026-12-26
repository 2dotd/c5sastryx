package io.c5s.astryx

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.c5s.astryx.internal.OverlayTestTags
import io.c5s.astryx.tokens.BottomSheetTokens
import io.c5s.astryx.tokens.RadiusTokens
import io.c5s.astryx.tokens.ShapeKeyTokens

/** Resolved colors for a [BottomSheet]. */
@Immutable
public data class BottomSheetColors(
    val containerColor: Color,
    val contentColor: Color,
    val scrimColor: Color,
    val borderColor: Color,
)

/** Defaults for [BottomSheet]. */
public object BottomSheetDefaults {
    /** Default inner padding (spacing step 4 = 16dp). */
    public val padding: Dp = BottomSheetTokens.Padding

    /** Maximum panel width (640dp); centered on wide viewports. */
    public val width: Dp = BottomSheetTokens.Width

    /** Maximum share of the viewport height the sheet may take (62%, Astryx `capped`). */
    public const val maxHeightFraction: Float = BottomSheetTokens.MaxHeightFraction

    /** Sheet shape: container radius on the top corners only, flush with the bottom edge. */
    public val shape: Shape
        @Composable @ReadOnlyComposable
        get() = RoundedCornerShape(
            topStart = RadiusTokens.container,
            topEnd = RadiusTokens.container,
        )

    /** Sheets sit over the whole UI (Astryx `--shadow-high`). */
    public val elevation: ElevationLevel = ElevationLevel.High

    /** Width of the top drag handle pill (36dp). */
    public val handleWidth: Dp = BottomSheetTokens.HandleWidth

    /** Height of the top drag handle pill (4dp). */
    public val handleHeight: Dp = BottomSheetTokens.HandleHeight

    /** Resolved sheet surface, scrim and hairline border colors in the current theme. */
    @Composable
    public fun colors(): BottomSheetColors = BottomSheetColors(
        containerColor = C5Theme.colorScheme.fromToken(BottomSheetTokens.ContainerColor),
        contentColor = C5Theme.colorScheme.fromToken(BottomSheetTokens.ContentColor),
        scrimColor = C5Theme.colorScheme.fromToken(BottomSheetTokens.ScrimColor),
        borderColor = C5Theme.colorScheme.fromToken(BottomSheetTokens.BorderColor),
    )
}

/**
 * A bottom-anchored sheet: a top-rounded panel that rises from the bottom edge over a scrim.
 *
 * Shares [DialogPurpose] dismissal rules with [Dialog]: Escape dismisses unless
 * [DialogPurpose.Required]; an outside press dismisses only for [DialogPurpose.Info]. The panel
 * is capped at [BottomSheetDefaults.maxHeightFraction] of the viewport, centered up to
 * [BottomSheetDefaults.width] on wide screens, and its body scrolls.
 *
 * @param onDismissRequest called when the sheet requests dismissal.
 * @param modifier modifier applied to the sheet container.
 * @param visible when `false` nothing is composed; defaults to `true`.
 * @param purpose which dismissals are allowed.
 * @param hasScrim draws the dimming scrim behind the sheet.
 * @param hasHandle shows the grab-handle pill at the top of the sheet.
 * @param padding inner padding of the sheet body.
 * @param colors resolved sheet/scrim/border colors; defaults to [BottomSheetDefaults.colors].
 * @param content sheet body, arranged in a vertical column above the scrolling area.
 */
@Composable
public fun BottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    purpose: DialogPurpose = DialogPurpose.Info,
    hasScrim: Boolean = true,
    hasHandle: Boolean = true,
    padding: Dp = BottomSheetDefaults.padding,
    colors: BottomSheetColors = BottomSheetDefaults.colors(),
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!visible) return
    val sheetShape = BottomSheetDefaults.shape
    val sizes = C5Theme.sizes
    val motion = C5Theme.motionScheme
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
            label = "BottomSheetEntrance",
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
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                val maxSheetHeight = maxHeight * BottomSheetDefaults.maxHeightFraction
                Surface(
                    modifier = Modifier
                        .widthIn(max = BottomSheetDefaults.width)
                        .fillMaxWidth()
                        .heightIn(max = maxSheetHeight)
                        .testTag(OverlayTestTags.SheetSurface)
                        .semantics { paneTitle = "Bottom sheet" }
                        .graphicsLayer { translationY = (1f - progress) * size.height }
                        .then(
                            if (hasScrim && purpose == DialogPurpose.Info) {
                                Modifier.pointerInput(Unit) { detectTapGestures {} }
                            } else {
                                Modifier
                            },
                        )
                        .c5Elevation(BottomSheetDefaults.elevation, sheetShape),
                    shape = sheetShape,
                    color = colors.containerColor,
                    contentColor = colors.contentColor,
                    border = BorderStroke(sizes.borderWidth, colors.borderColor),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(
                                    start = padding,
                                    end = padding,
                                    top = if (hasHandle) {
                                        maxOf(padding, BottomSheetTokens.HandleAreaHeight)
                                    } else {
                                        padding
                                    },
                                    bottom = padding,
                                ),
                            content = content,
                        )
                        if (hasHandle) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth()
                                    .height(BottomSheetTokens.HandleAreaHeight)
                                    .background(
                                        Brush.verticalGradient(
                                            colorStops = arrayOf(
                                                0f to colors.containerColor,
                                                0.6f to colors.containerColor,
                                                1f to colors.containerColor.copy(alpha = 0f),
                                            ),
                                        ),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(
                                            width = BottomSheetDefaults.handleWidth,
                                            height = BottomSheetDefaults.handleHeight,
                                        )
                                        .testTag(OverlayTestTags.SheetHandle)
                                        .clip(ShapeKeyTokens.Full.value)
                                        .background(
                                            C5Theme.colorScheme.fromToken(BottomSheetTokens.HandleColor),
                                        ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
