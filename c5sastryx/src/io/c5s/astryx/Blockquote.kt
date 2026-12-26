package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.c5s.astryx.tokens.BlockquoteTokens

/** Blockquote with a 2dp emphasised start rule, secondary body text and an optional cite line. */
@Composable
public fun Blockquote(
    text: String,
    modifier: Modifier = Modifier,
    cite: String? = null,
) {
    Blockquote(modifier = modifier, cite = cite) {
        Text(
            text = text,
            style = C5Theme.typography.fromToken(BlockquoteTokens.QuoteStyle),
            color = C5Theme.colorScheme.fromToken(BlockquoteTokens.QuoteColor),
        )
    }
}

/** Blockquote with arbitrary quote content and an optional cite line. */
@Composable
public fun Blockquote(
    modifier: Modifier = Modifier,
    cite: String? = null,
    content: @Composable () -> Unit,
) {
    Row(modifier = modifier.height(IntrinsicSize.Min)) {
        Box(
            modifier = Modifier
                .width(C5Theme.spacing.spacing05)
                .fillMaxHeight()
                .background(C5Theme.colorScheme.fromToken(BlockquoteTokens.RuleColor)),
        )
        Column(modifier = Modifier.padding(start = C5Theme.spacing.spacing4)) {
            content()
            if (cite != null) {
                Text(
                    text = cite,
                    modifier = Modifier.padding(top = C5Theme.spacing.spacing2),
                    style = C5Theme.typography.fromToken(BlockquoteTokens.CiteStyle),
                    color = C5Theme.colorScheme.fromToken(BlockquoteTokens.CiteColor),
                )
            }
        }
    }
}
