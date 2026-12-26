package io.c5s.astryx.internal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.Text

/** Shared header row for modal overlay surfaces (dialog, drawer, sheet): title, subtitle, slots, close. */
@Composable
internal fun OverlayHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String?,
    onClose: (() -> Unit)?,
    closeContentDescription: String,
    startContent: (@Composable RowScope.() -> Unit)?,
    endContent: (@Composable RowScope.() -> Unit)?,
    hasDivider: Boolean,
    titleStyle: TextStyle,
    subtitleStyle: TextStyle,
    titleColor: Color,
    subtitleColor: Color,
    dividerColor: Color,
    dividerHeight: Dp,
    gap: Dp,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            startContent?.invoke(this)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = titleStyle, color = titleColor)
                if (!subtitle.isNullOrEmpty()) {
                    Text(text = subtitle, style = subtitleStyle, color = subtitleColor)
                }
            }
            endContent?.invoke(this)
            if (onClose != null) {
                CloseIconButton(onClick = onClose, contentDescription = closeContentDescription)
            }
        }
        if (hasDivider) {
            Box(
                modifier = Modifier
                    .padding(top = gap)
                    .fillMaxWidth()
                    .height(dividerHeight)
                    .background(dividerColor),
            )
        }
    }
}
