package io.c5s.astryx

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.BannerTokens
import io.c5s.astryx.tokens.RadiusTokens
import io.c5s.astryx.tokens.ShapeKeyTokens

/** Status of a [Banner]; controls its icon and muted color pairing only. */
public enum class BannerStatus {
    Info,
    Warning,
    Error,
    Success,
}

/** Visual variant of a [Banner]. */
public enum class BannerContainer {
    /** Standalone rounded card. */
    Card,

    /** Full-width, square-cornered section banner. */
    Section,
}

/** Resolved colors for a [Banner]. */
@Immutable
public data class BannerColors(
    val containerColor: Color,
    val contentColor: Color,
    val descriptionColor: Color,
    val cardColor: Color,
    val contentBorderColor: Color,
)

/** Defaults for [Banner]. */
public object BannerDefaults {
    /** Default card radius: container shape (12dp). */
    public val shape: Shape
        @Composable get() = ShapeKeyTokens.Container.value

    /** Default dismiss accessible name for a given title. */
    public fun dismissLabel(title: String): String = "Dismiss $title"

    /** Status icon shown before the message unless overridden. */
    public fun icon(status: BannerStatus): ImageVector = when (status) {
        BannerStatus.Info -> C5Icons.Info
        BannerStatus.Warning -> C5Icons.Warning
        BannerStatus.Error -> C5Icons.Error
        BannerStatus.Success -> C5Icons.Success
    }

    /** Resolved colors for [status] in the current theme. */
    @Composable
    public fun colors(status: BannerStatus): BannerColors {
        val scheme = C5Theme.colorScheme
        val token = when (status) {
            BannerStatus.Info -> BannerTokens.StatusToken.Info
            BannerStatus.Warning -> BannerTokens.StatusToken.Warning
            BannerStatus.Error -> BannerTokens.StatusToken.Error
            BannerStatus.Success -> BannerTokens.StatusToken.Success
        }
        return BannerColors(
            containerColor = scheme.fromToken(BannerTokens.containerColor(token)),
            contentColor = scheme.fromToken(BannerTokens.contentColor(token)),
            descriptionColor = scheme.fromToken(BannerTokens.DescriptionColor),
            cardColor = scheme.fromToken(BannerTokens.ContentBackground),
            contentBorderColor = scheme.fromToken(BannerTokens.ContentBorderColor),
        )
    }
}

/**
 * Persistent status message shown at the top of a page or section.
 *
 * [status] drives the background and foreground pairing ([BannerStatus] colors are paired muted
 * surfaces) and the default icon. Either [BannerContainer.Card] (rounded, optionally elevated) or
 * [BannerContainer.Section] (square full width).
 *
 * When [content] is present it renders below the header in a card-background area. By default the
 * area sits behind an expand/collapse chevron and starts collapsed ([collapsible] = true). Set
 * [collapsible] = false to pin it open without a toggle, [defaultIsOpen] = true to start open, or
 * pass [isOpen] + [onOpenChange] to control it.
 *
 * Setting [isDismissable] = true shows a close control; the banner always hides itself on click,
 * then calls [onDismiss].
 *
 * @param status status pairing controlling colors and icon.
 * @param title primary message.
 * @param modifier modifier applied to the banner frame.
 * @param description optional supporting text below the title.
 * @param icon optional icon override; defaults to [BannerDefaults.icon].
 * @param isDismissable whether a dismiss button is shown.
 * @param onDismiss called after the banner dismisses itself.
 * @param dismissLabel accessible name of the dismiss button.
 * @param endContent optional actions rendered at the header end.
 * @param container card or section variant.
 * @param elevation resting shadow depth; `None` for inline banners.
 * @param collapsible whether [content] sits behind an expand/collapse toggle.
 * @param defaultIsOpen initial expansion when [collapsible] is true and [isOpen] is null.
 * @param isOpen optional controlled expansion state.
 * @param onOpenChange called when the toggle requests an expansion change.
 * @param content optional detail content below the header.
 */
@Composable
public fun Banner(
    status: BannerStatus,
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: ImageVector? = null,
    isDismissable: Boolean = false,
    onDismiss: (() -> Unit)? = null,
    dismissLabel: String? = null,
    endContent: (@Composable RowScope.() -> Unit)? = null,
    container: BannerContainer = BannerContainer.Card,
    elevation: ElevationLevel = ElevationLevel.None,
    collapsible: Boolean = true,
    defaultIsOpen: Boolean = false,
    isOpen: Boolean? = null,
    onOpenChange: ((Boolean) -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) {
    var dismissed by remember { mutableStateOf(false) }
    if (dismissed) return

    var internalOpen by remember { mutableStateOf(defaultIsOpen) }
    val hasContent = content != null
    val expanded = !hasContent || !collapsible || (isOpen ?: internalOpen)
    val colors = BannerDefaults.colors(status)
    val isCard = container == BannerContainer.Card
    val radius = if (isCard) BannerDefaults.shape else RectangleShape
    val headerShape: Shape = if (hasContent) {
        if (isCard) {
            val corner = RadiusTokens.container
            RoundedCornerShape(topStart = corner, topEnd = corner, bottomStart = 0.dp, bottomEnd = 0.dp)
        } else {
            RectangleShape
        }
    } else {
        radius
    }
    val contentShape: Shape = if (isCard) {
        val corner = RadiusTokens.container
        RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = corner, bottomEnd = corner)
    } else {
        RectangleShape
    }
    val frameModifier = modifier
        .then(if (elevation != ElevationLevel.None) Modifier.c5Elevation(elevation, radius) else Modifier)
        .fillMaxWidth()

    Column(modifier = frameModifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.containerColor, headerShape)
                .padding(
                    horizontal = BannerTokens.HeaderPaddingInline,
                    vertical = BannerTokens.HeaderPaddingBlock,
                ),
            horizontalArrangement = Arrangement.spacedBy(BannerTokens.HeaderGap),
            verticalAlignment = if (description == null) Alignment.CenterVertically else Alignment.Top,
        ) {
            Icon(
                imageVector = icon ?: BannerDefaults.icon(status),
                contentDescription = null,
                size = BannerTokens.IconSize,
                tint = colors.contentColor,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(BannerTokens.HeaderGap),
            ) {
                Text(
                    text = title,
                    style = BannerTokens.TitleStyle.value.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.contentColor,
                )
                if (description != null) {
                    Text(
                        text = description,
                        style = BannerTokens.DescriptionStyle.value,
                        color = colors.descriptionColor,
                    )
                }
            }
            if (endContent != null || hasContent && collapsible || isDismissable) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(BannerTokens.EndAreaGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (endContent != null) {
                        endContent()
                    }
                    if (hasContent && collapsible) {
                        val rotation by animateFloatAsState(
                            targetValue = if (expanded) 180f else 0f,
                            animationSpec = tween(C5Theme.motionScheme.durationFast),
                            label = "bannerChevron",
                        )
                        BannerControl(
                            icon = C5Icons.ChevronDown,
                            label = if (expanded) "Collapse" else "Expand",
                            tint = colors.contentColor,
                            iconModifier = Modifier.graphicsLayer { rotationZ = rotation },
                            stateDescription = if (expanded) "Expanded" else "Collapsed",
                            onClick = {
                                val next = !expanded
                                if (isOpen == null) internalOpen = next
                                onOpenChange?.invoke(next)
                            },
                        )
                    }
                    if (isDismissable) {
                        BannerControl(
                            icon = C5Icons.Close,
                            label = dismissLabel ?: BannerDefaults.dismissLabel(title),
                            tint = colors.contentColor,
                            onClick = {
                                dismissed = true
                                onDismiss?.invoke()
                            },
                        )
                    }
                }
            }
        }
        if (hasContent && expanded) {
            val borderWidth = BannerTokens.ContentBorderWidth
            val corner = if (isCard) RadiusTokens.container else 0.dp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.cardColor, contentShape)
                    .bannerBottomBorder(corner, colors.contentBorderColor, borderWidth)
                    .padding(
                        horizontal = BannerTokens.ContentPaddingInline,
                        vertical = BannerTokens.ContentPaddingBlock,
                    ),
            ) {
                content()
            }
        }
    }
}

@Composable
private fun BannerControl(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier,
    stateDescription: String? = null,
) {
    val scheme = C5Theme.colorScheme
    val sizes = C5Theme.sizes
    val shape = C5Theme.shapes.fromToken(ShapeKeyTokens.Element)
    val interactionSource = remember { MutableInteractionSource() }
    val indication = remember(sizes, shape) {
        C5OverlayIndication(
            hoverColor = scheme.overlayHover,
            pressedColor = scheme.overlayPressed,
            focusColor = scheme.accent,
            focusWidth = sizes.focusWidth,
            focusOffset = sizes.focusOffset,
            shape = shape,
        )
    }
    Box(
        modifier = modifier
            .size(BannerTokens.ControlSize)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = indication,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics {
                if (stateDescription != null) this.stateDescription = stateDescription
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = iconModifier,
            size = BannerTokens.ControlIconSize,
            tint = tint,
        )
    }
}

/** Draws only the inline-start, inline-end and block-end borders, following the bottom corners. */
private fun Modifier.bannerBottomBorder(corner: Dp, color: Color, width: Dp): Modifier = drawBehind {
    val stroke = width.toPx()
    val w = size.width
    val h = size.height
    val r = corner.toPx().coerceAtMost(minOf(w, h) / 2f)
    val path = Path().apply {
        moveTo(0f, 0f)
        lineTo(0f, h - r)
        if (r > 0f) {
            arcTo(Rect(0f, h - 2 * r, 2 * r, h), 180f, -90f, false)
        }
        lineTo(w - r, h)
        if (r > 0f) {
            arcTo(Rect(w - 2 * r, h - 2 * r, w, h), 90f, -90f, false)
        }
        lineTo(w, 0f)
    }
    drawPath(path, color, style = Stroke(width = stroke))
}
