package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.tokens.AppShellTokens

/** Background treatment of [AppShell] (Astryx `wash | surface | section | elevated`). */
public enum class AppShellVariant {
    Wash,
    Surface,
    Section,
    Elevated,
}

/**
 * Application shell: optional banner and top nav above a row of optional side nav and main
 * content. [variant] picks the wash (background-body) or surface (white) palette; [Elevated] clips
 * the main region with the 28dp rounded corner. The main region is focusable and exposed to
 * accessibility as the main content landmark; [showSkipLink] renders a visually hidden skip link
 * that moves focus there on activation.
 */
@Composable
public fun AppShell(
    modifier: Modifier = Modifier,
    variant: AppShellVariant = AppShellVariant.Elevated,
    height: LayoutHeight = LayoutHeight.Fill,
    contentPadding: Dp = C5Theme.spacing.spacing0,
    topNav: (@Composable () -> Unit)? = null,
    sideNav: (@Composable () -> Unit)? = null,
    banner: (@Composable () -> Unit)? = null,
    skipLinkLabel: String = "Skip to main content",
    mainLabel: String = "Main content",
    showSkipLink: Boolean = true,
    content: @Composable () -> Unit,
) {
    val background: androidx.compose.ui.graphics.Color = when (variant) {
        AppShellVariant.Wash, AppShellVariant.Elevated ->
            C5Theme.colorScheme.fromToken(AppShellTokens.BackgroundWash)
        AppShellVariant.Surface, AppShellVariant.Section ->
            C5Theme.colorScheme.fromToken(AppShellTokens.BackgroundSurface)
    }
    val mainBackground = C5Theme.colorScheme.fromToken(AppShellTokens.MainSurface)
    val mainShape = C5Theme.shapes.fromToken(AppShellTokens.ElevatedCorner)
    val focusRequester = remember { FocusRequester() }
    Column(
        modifier = modifier
            .then(
                if (height == LayoutHeight.Fill) Modifier.fillMaxSize() else Modifier.fillMaxWidth(),
            )
            .background(background),
    ) {
        if (showSkipLink) {
            VisuallyHidden {
                Box(
                    modifier = Modifier
                        .background(
                            C5Theme.colorScheme.fromToken(AppShellTokens.SkipLinkBackground),
                        )
                        .clickable { focusRequester.requestFocus() }
                        .padding(
                            horizontal = AppShellTokens.SkipLinkPaddingInline,
                            vertical = AppShellTokens.SkipLinkPaddingBlock,
                        )
                        .semantics { contentDescription = skipLinkLabel },
                ) {
                    Text(
                        text = skipLinkLabel,
                        type = TextType.Supporting,
                        color = TextColor.Accent,
                    )
                }
            }
        }
        if (banner != null) {
            Box(modifier = Modifier.fillMaxWidth()) { banner() }
        }
        if (topNav != null) {
            Box(modifier = Modifier.fillMaxWidth()) { topNav() }
        }
        Row(
            modifier = Modifier
                .then(
                    if (height == LayoutHeight.Fill) Modifier.weight(1f) else Modifier,
                )
                .fillMaxWidth(),
        ) {
            if (sideNav != null) {
                Box(modifier = Modifier.align(Alignment.Top)) { sideNav() }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(if (height == LayoutHeight.Fill) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
                    .focusRequester(focusRequester)
                    .focusable()
                    .clip(mainShape)
                    .background(mainBackground)
                    .padding(contentPadding)
                    .semantics { contentDescription = mainLabel },
            ) {
                content()
            }
        }
    }
}
