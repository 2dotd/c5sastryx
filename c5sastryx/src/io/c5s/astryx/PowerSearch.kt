package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.PowerSearchTokens

/** Defaults for [PowerSearch]. */
public object PowerSearchDefaults {
    @Composable
    public fun colors(): FieldColors = FieldDefaults.colors()
}

/**
 * Search input with a leading search icon, a clear button that appears once [value] is non-empty,
 * and a submit action invoked from the keyboard (IME Search) when provided.
 */
@Composable
public fun PowerSearch(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = "Search…",
    description: String? = null,
    status: FieldStatus? = null,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    isReadOnly: Boolean = false,
    isRequired: Boolean = false,
    isOptional: Boolean = false,
    isLabelHidden: Boolean = false,
    onSubmit: (() -> Unit)? = null,
    colors: FieldColors = PowerSearchDefaults.colors(),
    statusVariant: FieldStatusVariant = FieldStatusVariant.Attached,
) {
    TextInput(
        label = label,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        description = description,
        status = status,
        size = size,
        enabled = enabled,
        isReadOnly = isReadOnly,
        isRequired = isRequired,
        isOptional = isOptional,
        isLabelHidden = isLabelHidden,
        leadingIcon = C5Icons.Search,
        trailingContent = if (value.isNotEmpty() && enabled && !isReadOnly) {
            {
                ClearSearchButton(
                    onClick = { onValueChange("") },
                    tint = colors.groupTextColor,
                )
            }
        } else {
            null
        },
        onSubmit = onSubmit,
        colors = colors,
        statusVariant = statusVariant,
    )
}

@Composable
private fun ClearSearchButton(
    onClick: () -> Unit,
    tint: Color,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .size(PowerSearchTokens.ClearButtonSize)
            .semantics { contentDescription = "Clear search" },
        shape = C5Theme.shapes.full,
        color = Color.Transparent,
        contentColor = tint,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = C5Icons.Close,
                contentDescription = null,
                size = PowerSearchTokens.ClearIconSize,
            )
        }
    }
}
