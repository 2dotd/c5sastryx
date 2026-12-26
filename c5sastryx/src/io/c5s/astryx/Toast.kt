package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.ShapeKeyTokens
import io.c5s.astryx.tokens.ToastTokens
import kotlinx.coroutines.delay

/** Visual type of a [Toast]; controls the inverted surface color. */
public enum class ToastType {
    Info,
    Error,
}

/** Why a [Toast] asked to be dismissed. */
public enum class ToastDismissReason {
    Auto,
    Manual,
}

/** Resolved colors for a [Toast]. */
@Immutable
public data class ToastColors(
    val containerColor: Color,
    val contentColor: Color,
)

/** Defaults for [Toast]. */
public object ToastDefaults {
    /** Maximum toast width (400dp); shrinks to fit narrower containers. */
    public val width: Dp = ToastTokens.Width

    /** Default auto-hide delay in milliseconds (5000ms). */
    public const val autoHideDurationMillis: Long = ToastTokens.AutoHideMilliseconds

    /** Toasts float over content at the medium elevation step. */
    public val elevation: ElevationLevel = ToastTokens.Elevation

    /** Resolved inverted surface colors for [type] in the current theme. */
    @Composable
    public fun colors(type: ToastType): ToastColors {
        val scheme = C5Theme.colorScheme
        val containerColor = when (type) {
            ToastType.Info -> scheme.fromToken(ToastTokens.InfoBackground)
            ToastType.Error -> scheme.fromToken(ToastTokens.ErrorBackground)
        }
        val contentColor = if (containerColor.luminance() > 0.5f) {
            scheme.fromToken(ToastTokens.OnLight)
        } else {
            scheme.fromToken(ToastTokens.OnDark)
        }
        return ToastColors(containerColor = containerColor, contentColor = contentColor)
    }
}

/**
 * Short-lived feedback message shown over content in an inverted, elevated card.
 *
 * [ToastType.Info] uses the inverted background (`backgroundInverted`); [ToastType.Error] uses the
 * error-inverted background. Content picks the readable on-dark/on-light text color for the
 * painted surface.
 *
 * When [isAutoHide] is true the toast calls [onDismiss] with [ToastDismissReason.Auto] after
 * [autoHideDurationMillis]. The close control calls it with [ToastDismissReason.Manual].
 *
 * @param body the toast message.
 * @param type visual type controlling the background.
 * @param modifier modifier applied to the toast card.
 * @param isAutoHide whether the toast dismisses itself after [autoHideDurationMillis].
 * @param autoHideDurationMillis delay before an auto-hide dismissal, in milliseconds.
 * @param isExiting whether the toast is playing its exit transition; suppresses auto-hide.
 * @param endContent optional trailing actions before the close control.
 * @param onDismiss called with the dismissal reason when the toast hides itself or is closed.
 */
@Composable
public fun Toast(
    body: String,
    type: ToastType = ToastType.Info,
    modifier: Modifier = Modifier,
    isAutoHide: Boolean = true,
    autoHideDurationMillis: Long = ToastDefaults.autoHideDurationMillis,
    isExiting: Boolean = false,
    endContent: (@Composable RowScope.() -> Unit)? = null,
    onDismiss: ((ToastDismissReason) -> Unit)? = null,
) {
    val colors = ToastDefaults.colors(type)
    val shape = ShapeKeyTokens.Container.value
    val scheme = C5Theme.colorScheme
    val sizes = C5Theme.sizes
    val interactionSource = remember { MutableInteractionSource() }
    val indication = remember(scheme.overlayHover, scheme.overlayPressed, colors.contentColor, sizes, shape) {
        C5OverlayIndication(
            hoverColor = scheme.overlayHover,
            pressedColor = scheme.overlayPressed,
            focusColor = colors.contentColor,
            focusWidth = sizes.focusWidth,
            focusOffset = sizes.focusOffset,
            shape = shape,
        )
    }

    LaunchedEffect(isAutoHide, isExiting, autoHideDurationMillis) {
        if (isAutoHide && !isExiting && autoHideDurationMillis > 0L) {
            delay(autoHideDurationMillis)
            onDismiss?.invoke(ToastDismissReason.Auto)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = ToastDefaults.width)
            .c5Elevation(ToastDefaults.elevation, shape)
            .background(colors.containerColor, shape)
            .padding(
                horizontal = ToastTokens.PaddingInline,
                vertical = ToastTokens.PaddingBlock,
            ),
        horizontalArrangement = Arrangement.spacedBy(ToastTokens.RowGap),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = body,
            modifier = Modifier.weight(1f),
            style = ToastTokens.BodyStyle.value,
            color = colors.contentColor,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(ToastTokens.EndGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (endContent != null) {
                endContent()
            }
            Box(
                modifier = Modifier
                    .size(ToastTokens.CloseSize)
                    .clip(shape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = indication,
                        role = Role.Button,
                        onClick = { onDismiss?.invoke(ToastDismissReason.Manual) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = C5Icons.Close,
                    contentDescription = "Dismiss",
                    size = ToastTokens.CloseIconSize,
                    tint = colors.contentColor,
                )
            }
        }
    }
}
