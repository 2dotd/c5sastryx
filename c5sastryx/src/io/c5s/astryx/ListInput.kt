package io.c5s.astryx

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.ListInputTokens

/**
 * Editable list of text entries: each value renders as a labeled-hidden [TextInput] with a remove
 * button (when above [minItems]), followed by an "Add item" button (enabled while under
 * [maxItems]). Emits a new list on every edit, removal or add.
 */
@Composable
public fun ListInput(
    label: String,
    values: List<String>,
    onValuesChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    addLabel: String = "Add item",
    minItems: Int = 0,
    maxItems: Int? = null,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    isRequired: Boolean = false,
    isOptional: Boolean = false,
    isLabelHidden: Boolean = false,
    description: String? = null,
    status: FieldStatus? = null,
    colors: FieldColors = FieldDefaults.colors(),
) {
    val canAdd = enabled && (maxItems == null || values.size < maxItems)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(ListInputTokens.FieldGap),
    ) {
        if (!isLabelHidden) {
            FieldLabel(
                text = label,
                isRequired = isRequired,
                isOptional = isOptional,
                isDisabled = !enabled,
                colors = colors,
            )
        }
        if (description != null) {
            Text(
                text = description,
                style = ListInputTokens.SupportingStyle.value,
                color = colors.descriptionColor,
            )
        }
        FieldControlWithStatus(
            status = status,
            variant = FieldStatusVariant.Detached,
            colors = colors,
            isDisabled = !enabled,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(ListInputTokens.FieldGap)) {
                Column(verticalArrangement = Arrangement.spacedBy(ListInputTokens.RowGap)) {
                    values.forEachIndexed { index, item ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(ListInputTokens.Gap),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextInput(
                                label = "$label item ${index + 1}",
                                value = item,
                                onValueChange = { updated ->
                                    onValuesChange(values.toMutableList().also { it[index] = updated })
                                },
                                modifier = Modifier.weight(1f),
                                placeholder = placeholder,
                                size = size,
                                enabled = enabled,
                                isLabelHidden = true,
                                colors = colors,
                            )
                            if (values.size > minItems) {
                                IconButton(
                                    label = "Remove $label item ${index + 1}",
                                    icon = C5Icons.Close,
                                    onClick = {
                                        onValuesChange(values.toMutableList().also { it.removeAt(index) })
                                    },
                                    variant = ButtonVariant.Ghost,
                                    size = size,
                                    enabled = enabled,
                                )
                            }
                        }
                    }
                }
                Button(
                    label = addLabel,
                    onClick = { onValuesChange(values + "") },
                    variant = ButtonVariant.Secondary,
                    size = size,
                    enabled = canAdd,
                    icon = C5Icons.Plus,
                )
            }
        }
    }
}
