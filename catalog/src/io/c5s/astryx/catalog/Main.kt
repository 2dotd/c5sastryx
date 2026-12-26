package io.c5s.astryx.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import io.c5s.astryx.C5Theme
import io.c5s.astryx.Surface
import io.c5s.astryx.Text
import io.c5s.astryx.darkColorScheme
import io.c5s.astryx.lightColorScheme

/** The catalog's left-nav destinations, in team order. */
public enum class CatalogPage(public val label: String) {
    Foundation("Foundation"),
    Primitives("Primitives"),
    Inputs("Inputs"),
    Display("Display"),
    Overlay("Overlay"),
    Layout("Layout"),
}

public fun main() = application {
    var dark by remember { mutableStateOf(false) }
    var page by remember { mutableStateOf(CatalogPage.Foundation) }
    Window(
        onCloseRequest = ::exitApplication,
        title = "c5sastryx — catalog",
    ) {
        C5Theme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
            CatalogShell(
                page = page,
                onPageChange = { page = it },
                dark = dark,
                onToggleDark = { dark = !dark },
            )
        }
    }
}

/** Nav rail + page content, themed by the enclosing [C5Theme]. */
@Composable
internal fun CatalogShell(
    page: CatalogPage,
    onPageChange: (CatalogPage) -> Unit,
    dark: Boolean,
    onToggleDark: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(C5Theme.colorScheme.backgroundSurface),
    ) {
        NavRail(
            current = page,
            onSelect = onPageChange,
            dark = dark,
            onToggleDark = onToggleDark,
            modifier = Modifier
                .width(220.dp)
                .fillMaxHeight(),
        )
        Box(
            modifier = Modifier
                .width(C5Theme.sizes.borderWidth)
                .fillMaxHeight()
                .background(C5Theme.colorScheme.border),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            when (page) {
                CatalogPage.Foundation -> FoundationPage()
                CatalogPage.Primitives -> PrimitivesPage()
                CatalogPage.Inputs -> InputsPage()
                CatalogPage.Display -> DisplayPage()
                CatalogPage.Overlay -> OverlayPage()
                CatalogPage.Layout -> LayoutPage()
            }
        }
    }
}

@Composable
private fun NavRail(
    current: CatalogPage,
    onSelect: (CatalogPage) -> Unit,
    dark: Boolean,
    onToggleDark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = C5Theme.spacing
    Column(modifier = modifier.padding(spacing.spacing4)) {
        Text(
            text = "c5sastryx",
            style = C5Theme.typography.heading3,
            color = C5Theme.colorScheme.textPrimary,
        )
        Spacer(Modifier.height(spacing.spacing4))
        CatalogPage.entries.forEach { entry ->
            NavItem(
                entry = entry,
                selected = entry == current,
                onClick = { onSelect(entry) },
            )
        }
        Spacer(Modifier.weight(1f))
        Surface(
            onClick = onToggleDark,
            shape = C5Theme.shapes.element,
            color = C5Theme.colorScheme.backgroundMuted,
            contentColor = C5Theme.colorScheme.textPrimary,
            border = BorderStroke(C5Theme.sizes.borderWidth, C5Theme.colorScheme.border),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("theme-toggle"),
        ) {
            Text(
                text = if (dark) "Light mode" else "Dark mode",
                style = C5Theme.typography.body,
                modifier = Modifier.padding(horizontal = spacing.spacing3, vertical = spacing.spacing2),
            )
        }
    }
}

@Composable
private fun NavItem(
    entry: CatalogPage,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val spacing = C5Theme.spacing
    Surface(
        onClick = onClick,
        shape = C5Theme.shapes.element,
        color = if (selected) C5Theme.colorScheme.accentMuted else Color.Transparent,
        contentColor = if (selected) C5Theme.colorScheme.textAccent else C5Theme.colorScheme.textPrimary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = spacing.spacing05)
            .testTag("nav-${entry.name}"),
    ) {
        Text(
            text = entry.label,
            style = C5Theme.typography.body,
            modifier = Modifier.padding(horizontal = spacing.spacing3, vertical = spacing.spacing2),
        )
    }
}
