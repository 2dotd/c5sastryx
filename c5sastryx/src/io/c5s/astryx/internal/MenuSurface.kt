package io.c5s.astryx.internal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.c5s.astryx.MenuColors
import io.c5s.astryx.MenuDefaults
import io.c5s.astryx.MenuSize
import io.c5s.astryx.Surface
import io.c5s.astryx.c5Elevation

/** Menu size inherited by rows inside a menu surface; defaults to the md scale. */
internal val LocalMenuSize = staticCompositionLocalOf { MenuSize.Md }

/** Menu colors inherited by rows inside a menu surface; `null` falls back to theme defaults. */
internal val LocalMenuColors = staticCompositionLocalOf<MenuColors?> { null }

/** Callback that closes the enclosing menu after a row is activated; `null` when unmanaged. */
internal val LocalMenuDismiss = staticCompositionLocalOf<(() -> Unit)?> { null }

/**
 * Shared popup menu surface: popover background, container radius, Low elevation, 4dp inset,
 * 2dp row gap and a 300dp scrollable height cap.
 */
@Composable
internal fun MenuSurface(
    modifier: Modifier = Modifier,
    minWidth: Dp = 0.dp,
    width: Dp? = null,
    colors: MenuColors = MenuDefaults.colors(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = MenuDefaults.shape
    val widthModifier = if (width != null) {
        Modifier.width(width)
    } else {
        Modifier.widthIn(min = minWidth).width(IntrinsicSize.Max)
    }
    Surface(
        modifier = modifier
            .heightIn(max = MenuDefaults.maxHeight)
            .testTag(OverlayTestTags.MenuSurface)
            .c5Elevation(MenuDefaults.elevation, shape),
        shape = shape,
        color = colors.containerColor,
        contentColor = colors.contentColor,
    ) {
        Column(
            modifier = widthModifier
                .verticalScroll(rememberScrollState())
                .padding(MenuDefaults.padding),
            verticalArrangement = Arrangement.spacedBy(MenuDefaults.gap),
            content = content,
        )
    }
}
