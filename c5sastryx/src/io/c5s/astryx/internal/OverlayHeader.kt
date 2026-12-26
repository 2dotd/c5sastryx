package io.c5s.astryx.internal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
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
    rowOffset: Dp,
    titlePaddingBlock: Dp,
    startPaddingBlock: Dp,
    endOffset: Dp,
    closeBleedInline: Dp,
    endGap: Dp,
    closeSize: Dp,
    closeIconSize: Dp,
) {
    val hasClose = onClose != null
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = rowOffset),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            if (startContent != null) {
                Row(
                    modifier = Modifier.padding(vertical = startPaddingBlock),
                    verticalAlignment = Alignment.CenterVertically,
                    content = startContent,
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = titlePaddingBlock),
            ) {
                Text(text = title, style = titleStyle, color = titleColor)
                if (!subtitle.isNullOrEmpty()) {
                    Text(text = subtitle, style = subtitleStyle, color = subtitleColor)
                }
            }
            if (endContent != null || hasClose) {
                Row(
                    modifier = Modifier.offset(
                        x = if (hasClose) {
                            if (rtl) -closeBleedInline else closeBleedInline
                        } else {
                            0.dp
                        },
                        y = if (hasClose) 0.dp else endOffset,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(endGap),
                ) {
                    endContent?.invoke(this)
                    if (onClose != null) {
                        CloseIconButton(
                            onClick = onClose,
                            contentDescription = closeContentDescription,
                            size = closeSize,
                            iconSize = closeIconSize,
                        )
                    }
                }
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
