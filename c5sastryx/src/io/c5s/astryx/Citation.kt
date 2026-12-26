package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import io.c5s.astryx.tokens.CitationTokens

/** Source data for a [Citation]: its title, optional link, and optional leading icon. */
public data class CitationSource(
    val title: String? = null,
    val url: String? = null,
    val icon: (@Composable () -> Unit)? = null,
)

/** Display style of a [Citation]: a labelled source chip or a compact superscript number. */
public enum class CitationVariant {
    Label,
    Number,
}

private val CITATION_CONTROL_CHARS = Regex("[\\u0000-\\u001F\\u007F]")
private val CITATION_SCHEME_SPACES = Regex("^([a-z][a-z0-9+.-]*:) +")

internal fun isSafeCitationUrl(url: String): Boolean {
    val normalized = url.replace(CITATION_CONTROL_CHARS, "").trim()
    val comparable = normalized.lowercase().replace(CITATION_SCHEME_SPACES, "$1")
    return !(
        comparable.startsWith("javascript:") ||
            comparable.startsWith("vbscript:") ||
            comparable.startsWith("data:text/html")
        )
}

/**
 * Inline reference to an external source. The [CitationVariant.Label] variant (default) renders a
 * rounded chip with the source title, an optional 16dp circular icon well, and a 1dp border;
 * [CitationVariant.Number] renders a compact superscript badge showing [number].
 *
 * A safe [CitationSource.url] makes the citation interactive (hover surface, accent link action
 * that opens the URL); missing or rejected schemes (javascript, vbscript, data:text/html) leave it
 * as an inert reference. The accessible description is `"Citation {number}: {title}"`, where the
 * title falls back to the number when omitted.
 */
@Composable
public fun Citation(
    source: CitationSource,
    number: Int,
    modifier: Modifier = Modifier,
    variant: CitationVariant = CitationVariant.Label,
) {
    val title = source.title ?: number.toString()
    val rawUrl = source.url
    val href = if (rawUrl != null && rawUrl.isNotBlank() && isSafeCitationUrl(rawUrl)) rawUrl else null
    val accessibleLabel = "Citation $number: $title"
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val uriHandler = LocalUriHandler.current
    val interactive = href != null

    val shape = when (variant) {
        CitationVariant.Label -> C5Theme.shapes.fromToken(CitationTokens.LabelShape)
        CitationVariant.Number -> C5Theme.shapes.fromToken(CitationTokens.NumberShape)
    }
    val borderColor = C5Theme.colorScheme.fromToken(CitationTokens.BorderColor)
    val borderWidth = CitationTokens.BorderWidth

    val interactiveModifier = if (href != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            role = Role.Button,
            onClick = { uriHandler.openUri(href) },
        )
    } else {
        Modifier
    }

    when (variant) {
        CitationVariant.Number -> {
            val textSecondary = C5Theme.colorScheme.fromToken(CitationTokens.NumberColor)
            val background = if (interactive && hovered) {
                C5Theme.colorScheme.fromToken(CitationTokens.NumberHoverBackground)
            } else {
                C5Theme.colorScheme.fromToken(CitationTokens.NumberBackground)
            }
            val numberStyle = C5Theme.typography.fromToken(CitationTokens.NumberStyle)
                .copy(fontWeight = CitationTokens.NumberWeight)
            Box(
                modifier = modifier
                    .defaultMinSize(
                        minWidth = CitationTokens.NumberMinWidth,
                        minHeight = CitationTokens.LabelMinHeight,
                    )
                    .clip(shape)
                    .background(background, shape)
                    .then(interactiveModifier)
                    .semantics(mergeDescendants = true) {
                        contentDescription = accessibleLabel
                    }
                    .padding(horizontal = CitationTokens.NumberPaddingInline),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = number.toString(),
                    style = numberStyle,
                    color = textSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }

        CitationVariant.Label -> {
            val labelColor = if (interactive && hovered) {
                C5Theme.colorScheme.fromToken(CitationTokens.LabelHoverColor)
            } else {
                C5Theme.colorScheme.fromToken(CitationTokens.LabelColor)
            }
            val background = if (interactive && hovered) {
                C5Theme.colorScheme.fromToken(CitationTokens.HoverBackground)
            } else {
                androidx.compose.ui.graphics.Color.Transparent
            }
            val labelStyle = C5Theme.typography.fromToken(CitationTokens.LabelStyle)
            val hasIcon = source.icon != null
            Row(
                modifier = modifier
                    .padding(start = CitationTokens.LabelMarginInlineStart)
                    .widthIn(max = CitationTokens.LabelMaxWidth)
                    .defaultMinSize(minHeight = CitationTokens.LabelMinHeight)
                    .clip(shape)
                    .background(background, shape)
                    .border(borderWidth, borderColor, shape)
                    .then(interactiveModifier)
                    .semantics(mergeDescendants = true) {
                        contentDescription = accessibleLabel
                    }
                    .padding(
                        start = if (hasIcon) {
                            CitationTokens.LabelPaddingInlineWithIcon
                        } else {
                            CitationTokens.LabelPaddingInline
                        },
                        end = CitationTokens.LabelPaddingInline,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CitationTokens.LabelGap),
            ) {
                if (source.icon != null) {
                    CitationIconWrap(icon = source.icon)
                }
                Text(
                    text = title,
                    modifier = Modifier.weight(1f, fill = false),
                    style = labelStyle,
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun CitationIconWrap(
    icon: @Composable () -> Unit,
) {
    val circleShape = C5Theme.shapes.fromToken(CitationTokens.NumberShape)
    val background = C5Theme.colorScheme.fromToken(CitationTokens.IconWrapBackground)
    val borderColor = C5Theme.colorScheme.fromToken(CitationTokens.IconWrapBorder)
    val iconColor = C5Theme.colorScheme.fromToken(CitationTokens.IconColor)
    Box(
        modifier = Modifier
            .size(CitationTokens.IconWrapSize)
            .clip(circleShape)
            .background(background)
            .border(CitationTokens.BorderWidth, borderColor, circleShape),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides iconColor) {
            Box(
                modifier = Modifier.size(CitationTokens.IconSize),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }
        }
    }
}
