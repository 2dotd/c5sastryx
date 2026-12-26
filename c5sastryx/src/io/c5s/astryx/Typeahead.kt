package io.c5s.astryx

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.c5s.astryx.internal.DropdownPopup
import io.c5s.astryx.tokens.SelectorTokens

/** One suggestion shown by [Typeahead]. */
@Immutable
public data class TypeaheadItem(
    val value: String,
    val label: String = value,
    val description: String? = null,
    val disabled: Boolean = false,
)

/** Defaults for [Typeahead]. */
public object TypeaheadDefaults {
    @Composable
    public fun colors(): FieldColors = FieldDefaults.colors()

    @Composable
    public fun optionColors(): SelectorColors = SelectorDefaults.colors()
}

/**
 * Combobox that filters [options] by the current [value] as the user types and shows matching
 * suggestions in a popup anchored under the field. Choosing a suggestion calls [onValueChange]
 * with the item's label and [onOptionSelected] with the item.
 */
@Composable
public fun Typeahead(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    options: List<TypeaheadItem>,
    modifier: Modifier = Modifier,
    onOptionSelected: ((TypeaheadItem) -> Unit)? = null,
    placeholder: String? = null,
    description: String? = null,
    status: FieldStatus? = null,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    isReadOnly: Boolean = false,
    isRequired: Boolean = false,
    isOptional: Boolean = false,
    isLabelHidden: Boolean = false,
    colors: FieldColors = TypeaheadDefaults.colors(),
    optionColors: SelectorColors = TypeaheadDefaults.optionColors(),
    statusVariant: FieldStatusVariant = FieldStatusVariant.Attached,
) {
    var dismissed by remember { mutableStateOf(false) }
    val filtered = if (value.isBlank()) {
        emptyList()
    } else {
        options.filter { option ->
            option.label.contains(value, ignoreCase = true) ||
                option.description?.contains(value, ignoreCase = true) == true
        }
    }
    val expanded = enabled && !isReadOnly && !dismissed && filtered.isNotEmpty()
    DropdownPopup(
        expanded = expanded,
        onDismissRequest = { dismissed = true },
        matchAnchorWidth = true,
        anchor = {
            TextInput(
                label = label,
                value = value,
                onValueChange = {
                    dismissed = false
                    onValueChange(it)
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = placeholder,
                description = description,
                status = status,
                size = size,
                enabled = enabled,
                isReadOnly = isReadOnly,
                isRequired = isRequired,
                isOptional = isOptional,
                isLabelHidden = isLabelHidden,
                colors = colors,
                statusVariant = statusVariant,
            )
        },
    ) {
        Column(
            modifier = Modifier
                .heightIn(max = SelectorTokens.MaxPopupHeight)
                .verticalScroll(rememberScrollState())
                .padding(vertical = SelectorTokens.PopupPaddingVertical),
        ) {
            filtered.forEach { option ->
                SelectorOptionRow(
                    option = SelectorOption(
                        value = option.value,
                        label = option.label,
                        description = option.description,
                        disabled = option.disabled,
                    ),
                    selected = option.label == value,
                    multi = false,
                    enabled = enabled,
                    colors = optionColors,
                    onClick = {
                        if (!option.disabled) {
                            dismissed = true
                            onValueChange(option.label)
                            onOptionSelected?.invoke(option)
                        }
                    },
                )
            }
        }
    }
}
