package io.c5s.astryx.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.c5s.astryx.C5Theme
import io.c5s.astryx.Surface
import io.c5s.astryx.Text

/**
 * Catalog layout helpers following `.astryx-penpot/LAYOUT-RULE.md`: components sit side by side
 * (cards in a wrapping row, gap 48), each component's variants stack vertically inside its card,
 * and the annotation sits on top of the card.
 */

/** Section board: backgroundBody, radius 16, padding 32, rowGap 24, title 20/600. */
@Composable
fun CatalogSection(
    title: String,
    content: @Composable () -> Unit,
) {
    val spacing = C5Theme.spacing
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = C5Theme.colorScheme.backgroundBody,
                shape = RoundedCornerShape(16.dp),
            )
            .padding(spacing.spacing8),
        verticalArrangement = Arrangement.spacedBy(spacing.spacing6),
    ) {
        Text(
            text = title,
            style = C5Theme.typography.heading2,
            color = C5Theme.colorScheme.textPrimary,
        )
        content()
    }
}

/** Card for one component: annotation (12/500, textSecondary), variants stacked with rowGap 16. */
@Composable
fun ComponentCard(
    annotation: String,
    content: @Composable () -> Unit,
) {
    val spacing = C5Theme.spacing
    Surface(
        shape = C5Theme.shapes.container,
        color = C5Theme.colorScheme.backgroundCard,
        border = BorderStroke(C5Theme.sizes.borderWidth, C5Theme.colorScheme.border),
    ) {
        Column(
            modifier = Modifier.padding(spacing.spacing6),
            verticalArrangement = Arrangement.spacedBy(spacing.spacing4),
        ) {
            Text(
                text = annotation,
                style = C5Theme.typography.supporting.copy(fontWeight = FontWeight.Medium),
                color = C5Theme.colorScheme.textSecondary,
            )
            content()
        }
    }
}

/** Wrapping row of component cards: columnGap 48, rowGap 48, aligned to the top. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CatalogCardRow(
    content: @Composable () -> Unit,
) {
    val gap = C5Theme.spacing.spacing12
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        content()
    }
}

/** Scrollable page body: heading, then sections separated by 32. */
@Composable
fun PageScaffold(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = C5Theme.spacing
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(spacing.spacing8),
        verticalArrangement = Arrangement.spacedBy(spacing.spacing8),
    ) {
        Text(
            text = title,
            modifier = Modifier.testTag("page-title"),
            style = C5Theme.typography.heading1,
            color = C5Theme.colorScheme.textPrimary,
        )
        content()
    }
}

/** A titled component group inside a page (CONVENTIONS §4). */
@Composable
fun PageSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing3)) {
        Text(
            text = title,
            style = C5Theme.typography.heading4,
            color = C5Theme.colorScheme.textPrimary,
        )
        content()
    }
}

/** Shared placeholder for component-group pages not delivered yet. */
@Composable
internal fun StubPage(title: String, scope: String) {
    PageScaffold(title = title) {
        CatalogSection(title = "Coming soon") {
            Text(
                text = scope,
                style = C5Theme.typography.body,
                color = C5Theme.colorScheme.textSecondary,
            )
        }
    }
}
