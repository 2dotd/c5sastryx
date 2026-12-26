package io.c5s.astryx.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import io.c5s.astryx.LocalContentColor
import io.c5s.astryx.LocalTextStyle

/**
 * A convenience helper to provide values to both [LocalContentColor] and [LocalTextStyle] in one
 * call, merging [textStyle] with the current [LocalTextStyle].
 */
@Composable
@NonRestartableComposable
internal fun ProvideContentColorTextStyle(
    contentColor: Color,
    textStyle: TextStyle,
    content: @Composable () -> Unit,
) {
    val mergedStyle = LocalTextStyle.current.merge(textStyle)
    CompositionLocalProvider(
        LocalContentColor provides contentColor,
        LocalTextStyle provides mergedStyle,
        content = content,
    )
}
