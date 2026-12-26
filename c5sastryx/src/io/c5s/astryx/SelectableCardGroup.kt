package io.c5s.astryx

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.c5s.astryx.tokens.SelectableCardGroupTokens

/** Builder scope for the cards inside a [SelectableCardGroup]. */
public interface SelectableCardGroupScope {
    /** Adds a selectable card identified by [value] whose body is [content]. */
    public fun item(
        value: String,
        enabled: Boolean = true,
        content: @Composable () -> Unit,
    )
}

/**
 * Single-select group of [SelectableCard]s with a required group [label]. The selected card is
 * identified by [value]; clicking another selects it, clicking the selected one clears it when
 * [isClearable] is true.
 */
@Composable
public fun SelectableCardGroup(
    label: String,
    value: String?,
    onValueChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
    orientation: ButtonOrientation = ButtonOrientation.Horizontal,
    enabled: Boolean = true,
    isClearable: Boolean = false,
    isLabelHidden: Boolean = false,
    description: String? = null,
    content: SelectableCardGroupScope.() -> Unit,
) {
    val scope = remember { SelectableCardGroupScopeImpl() }
    scope.items.clear()
    scope.content()
    val items = scope.items
    SelectableCardGroupLayout(
        label = label,
        modifier = modifier,
        orientation = orientation,
        enabled = enabled,
        isLabelHidden = isLabelHidden,
        description = description,
    ) {
        items.forEach { item ->
            val selected = item.value == value
            SelectableCard(
                selected = selected,
                onClick = {
                    onValueChange(if (selected && isClearable) null else item.value)
                },
                enabled = enabled && item.enabled,
                label = label,
            ) {
                item.content()
            }
        }
    }
}

/**
 * Multi-select group of [SelectableCard]s: [value] holds the selected card keys and clicking a
 * card toggles its membership in the set.
 */
@Composable
public fun SelectableCardGroup(
    label: String,
    value: Set<String>,
    onValueChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    orientation: ButtonOrientation = ButtonOrientation.Horizontal,
    enabled: Boolean = true,
    isLabelHidden: Boolean = false,
    description: String? = null,
    content: SelectableCardGroupScope.() -> Unit,
) {
    val scope = remember { SelectableCardGroupScopeImpl() }
    scope.items.clear()
    scope.content()
    val items = scope.items
    SelectableCardGroupLayout(
        label = label,
        modifier = modifier,
        orientation = orientation,
        enabled = enabled,
        isLabelHidden = isLabelHidden,
        description = description,
    ) {
        items.forEach { item ->
            val selected = item.value in value
            SelectableCard(
                selected = selected,
                onClick = {
                    onValueChange(if (selected) value - item.value else value + item.value)
                },
                enabled = enabled && item.enabled,
                label = label,
            ) {
                item.content()
            }
        }
    }
}

@Composable
private fun SelectableCardGroupLayout(
    label: String,
    modifier: Modifier,
    orientation: ButtonOrientation,
    enabled: Boolean,
    isLabelHidden: Boolean,
    description: String?,
    content: @Composable () -> Unit,
) {
    val labelColor = if (enabled) {
        SelectableCardGroupTokens.LabelColor.value
    } else {
        SelectableCardGroupTokens.DisabledLabelColor.value
    }
    Column(
        modifier = modifier.semantics { contentDescription = label },
        verticalArrangement = Arrangement.spacedBy(SelectableCardGroupTokens.FieldGap),
    ) {
        if (!isLabelHidden) {
            Text(
                text = label,
                style = SelectableCardGroupTokens.LabelStyle.value,
                color = labelColor,
            )
        }
        if (description != null) {
            Text(
                text = description,
                style = SelectableCardGroupTokens.DescriptionStyle.value,
                color = SelectableCardGroupTokens.DescriptionColor.value,
            )
        }
        val itemContent: @Composable () -> Unit = {
            content()
        }
        if (orientation == ButtonOrientation.Horizontal) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(SelectableCardGroupTokens.Gap),
            ) {
                itemContent()
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(SelectableCardGroupTokens.Gap),
            ) {
                itemContent()
            }
        }
    }
}

private data class SelectableCardGroupItem(
    val value: String,
    val enabled: Boolean,
    val content: @Composable () -> Unit,
)

private class SelectableCardGroupScopeImpl : SelectableCardGroupScope {
    val items = mutableListOf<SelectableCardGroupItem>()

    override fun item(
        value: String,
        enabled: Boolean,
        content: @Composable () -> Unit,
    ) {
        items += SelectableCardGroupItem(value = value, enabled = enabled, content = content)
    }
}
