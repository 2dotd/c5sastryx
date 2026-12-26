package io.c5s.astryx

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.internal.DropdownPopup
import io.c5s.astryx.internal.rememberSyncedTextFieldState
import io.c5s.astryx.tokens.SelectorTokens

/** One option for [Selector], [MultiSelector], [ComplexSelector] and [TransferListSelector]. */
@Immutable
public data class SelectorOption(
    val value: String,
    val label: String = value,
    val description: String? = null,
    val disabled: Boolean = false,
    val group: String? = null,
)

/** Colors of the selector family. */
@Immutable
public data class SelectorColors(
    val triggerBackground: Color,
    val triggerBorder: Color,
    val triggerBorderError: Color,
    val triggerDisabledBackground: Color,
    val triggerDisabledBorder: Color,
    val triggerText: Color,
    val triggerPlaceholder: Color,
    val triggerDisabledText: Color,
    val triggerIcon: Color,
    val triggerIconDisabled: Color,
    val labelColor: Color,
    val disabledLabelColor: Color,
    val descriptionColor: Color,
    val errorColor: Color,
    val warningColor: Color,
    val successColor: Color,
    val optionText: Color,
    val optionDescription: Color,
    val optionSelectedBackground: Color,
    val optionCheck: Color,
    val optionDisabledText: Color,
    val optionCheckboxBackground: Color,
    val optionCheckboxBorder: Color,
    val optionCheckboxChecked: Color,
    val optionCheckboxCheck: Color,
    val groupHeader: Color,
    val transferPanelBackground: Color,
    val transferPanelBorder: Color,
    val transferHeader: Color,
)

/** Defaults for the selector family. */
public object SelectorDefaults {
    @Composable
    public fun colors(
        triggerBackground: Color = SelectorTokens.TriggerBackground.value,
        triggerBorder: Color = SelectorTokens.TriggerBorder.value,
        triggerBorderError: Color = SelectorTokens.TriggerBorderError.value,
        triggerDisabledBackground: Color = SelectorTokens.TriggerDisabledBackground.value,
        triggerDisabledBorder: Color = SelectorTokens.TriggerDisabledBorder.value,
        triggerText: Color = SelectorTokens.TriggerText.value,
        triggerPlaceholder: Color = SelectorTokens.TriggerPlaceholder.value,
        triggerDisabledText: Color = SelectorTokens.TriggerDisabledText.value,
        triggerIcon: Color = SelectorTokens.TriggerIcon.value,
        triggerIconDisabled: Color = SelectorTokens.TriggerIconDisabled.value,
        labelColor: Color = SelectorTokens.LabelColor.value,
        disabledLabelColor: Color = SelectorTokens.DisabledLabelColor.value,
        descriptionColor: Color = SelectorTokens.DescriptionColor.value,
        errorColor: Color = SelectorTokens.ErrorColor.value,
        warningColor: Color = SelectorTokens.WarningColor.value,
        successColor: Color = SelectorTokens.SuccessColor.value,
        optionText: Color = SelectorTokens.OptionText.value,
        optionDescription: Color = SelectorTokens.OptionDescription.value,
        optionSelectedBackground: Color = SelectorTokens.OptionSelectedBackground.value,
        optionCheck: Color = SelectorTokens.OptionCheck.value,
        optionDisabledText: Color = SelectorTokens.OptionDisabledText.value,
        optionCheckboxBackground: Color = SelectorTokens.OptionCheckboxBackground.value,
        optionCheckboxBorder: Color = SelectorTokens.OptionCheckboxBorder.value,
        optionCheckboxChecked: Color = SelectorTokens.OptionCheckboxChecked.value,
        optionCheckboxCheck: Color = SelectorTokens.OptionCheckboxCheck.value,
        groupHeader: Color = SelectorTokens.GroupHeader.value,
        transferPanelBackground: Color = SelectorTokens.TransferPanelBackground.value,
        transferPanelBorder: Color = SelectorTokens.TransferPanelBorder.value,
        transferHeader: Color = SelectorTokens.TransferHeader.value,
    ): SelectorColors = SelectorColors(
        triggerBackground = triggerBackground,
        triggerBorder = triggerBorder,
        triggerBorderError = triggerBorderError,
        triggerDisabledBackground = triggerDisabledBackground,
        triggerDisabledBorder = triggerDisabledBorder,
        triggerText = triggerText,
        triggerPlaceholder = triggerPlaceholder,
        triggerDisabledText = triggerDisabledText,
        triggerIcon = triggerIcon,
        triggerIconDisabled = triggerIconDisabled,
        labelColor = labelColor,
        disabledLabelColor = disabledLabelColor,
        descriptionColor = descriptionColor,
        errorColor = errorColor,
        warningColor = warningColor,
        successColor = successColor,
        optionText = optionText,
        optionDescription = optionDescription,
        optionSelectedBackground = optionSelectedBackground,
        optionCheck = optionCheck,
        optionDisabledText = optionDisabledText,
        optionCheckboxBackground = optionCheckboxBackground,
        optionCheckboxBorder = optionCheckboxBorder,
        optionCheckboxChecked = optionCheckboxChecked,
        optionCheckboxCheck = optionCheckboxCheck,
        groupHeader = groupHeader,
        transferPanelBackground = transferPanelBackground,
        transferPanelBorder = transferPanelBorder,
        transferHeader = transferHeader,
    )
}

/**
 * Single-select dropdown with field chrome. Selecting an option sets [value] and closes the
 * popup; the trigger displays the selected option's label or [placeholder].
 */
@Composable
public fun Selector(
    label: String,
    options: List<SelectorOption>,
    value: String?,
    onValueChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Select…",
    description: String? = null,
    status: FieldStatus? = null,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    isRequired: Boolean = false,
    isOptional: Boolean = false,
    isLabelHidden: Boolean = false,
    searchable: Boolean = false,
    colors: SelectorColors = SelectorDefaults.colors(),
    statusVariant: FieldStatusVariant = FieldStatusVariant.Attached,
) {
    SelectorDropdown(
        label = label,
        options = options,
        selectedValues = value?.let { setOf(it) } ?: emptySet(),
        multi = false,
        searchable = searchable,
        showGroups = false,
        onToggle = { option -> onValueChange(option.value) },
        modifier = modifier,
        placeholder = placeholder,
        description = description,
        status = status,
        size = size,
        enabled = enabled,
        isRequired = isRequired,
        isOptional = isOptional,
        isLabelHidden = isLabelHidden,
        colors = colors,
        statusVariant = statusVariant,
    )
}

/**
 * Multi-select dropdown with checkbox option rows. Toggling an option adds or removes it from
 * [value] and keeps the popup open; the trigger summarises the selection count.
 */
@Composable
public fun MultiSelector(
    label: String,
    options: List<SelectorOption>,
    value: Set<String>,
    onValueChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Select…",
    description: String? = null,
    status: FieldStatus? = null,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    isRequired: Boolean = false,
    isOptional: Boolean = false,
    isLabelHidden: Boolean = false,
    searchable: Boolean = true,
    colors: SelectorColors = SelectorDefaults.colors(),
    statusVariant: FieldStatusVariant = FieldStatusVariant.Attached,
) {
    SelectorDropdown(
        label = label,
        options = options,
        selectedValues = value,
        multi = true,
        searchable = searchable,
        showGroups = false,
        onToggle = { option ->
            onValueChange(
                if (option.value in value) value - option.value else value + option.value,
            )
        },
        modifier = modifier,
        placeholder = placeholder,
        description = description,
        status = status,
        size = size,
        enabled = enabled,
        isRequired = isRequired,
        isOptional = isOptional,
        isLabelHidden = isLabelHidden,
        colors = colors,
        statusVariant = statusVariant,
    )
}

/**
 * Searchable multi-select dropdown that groups options by [SelectorOption.group] under section
 * headers — for long, categorised option lists.
 */
@Composable
public fun ComplexSelector(
    label: String,
    options: List<SelectorOption>,
    value: Set<String>,
    onValueChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Select…",
    description: String? = null,
    status: FieldStatus? = null,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    isRequired: Boolean = false,
    isOptional: Boolean = false,
    isLabelHidden: Boolean = false,
    searchable: Boolean = true,
    colors: SelectorColors = SelectorDefaults.colors(),
    statusVariant: FieldStatusVariant = FieldStatusVariant.Attached,
) {
    SelectorDropdown(
        label = label,
        options = options,
        selectedValues = value,
        multi = true,
        searchable = searchable,
        showGroups = true,
        onToggle = { option ->
            onValueChange(
                if (option.value in value) value - option.value else value + option.value,
            )
        },
        modifier = modifier,
        placeholder = placeholder,
        description = description,
        status = status,
        size = size,
        enabled = enabled,
        isRequired = isRequired,
        isOptional = isOptional,
        isLabelHidden = isLabelHidden,
        colors = colors,
        statusVariant = statusVariant,
    )
}

/**
 * Two-panel transfer list: unselected options appear in the Available panel and selected ones in
 * the Selected panel. Clicking a row moves it between panels.
 */
@Composable
public fun TransferListSelector(
    label: String,
    options: List<SelectorOption>,
    value: Set<String>,
    onValueChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    status: FieldStatus? = null,
    enabled: Boolean = true,
    isRequired: Boolean = false,
    isOptional: Boolean = false,
    isLabelHidden: Boolean = false,
    colors: SelectorColors = SelectorDefaults.colors(),
    statusVariant: FieldStatusVariant = FieldStatusVariant.Attached,
) {
    val available = options.filter { it.value !in value }
    val selected = options.filter { it.value in value }
    fun toggle(option: SelectorOption) {
        onValueChange(
            if (option.value in value) value - option.value else value + option.value,
        )
    }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SelectorTokens.FieldGap),
    ) {
        if (!isLabelHidden) {
            FieldLabel(
                text = label,
                isRequired = isRequired,
                isOptional = isOptional,
                isDisabled = !enabled,
                colors = FieldDefaults.colors(
                    labelColor = colors.labelColor,
                    disabledLabelColor = colors.disabledLabelColor,
                ),
            )
        }
        if (description != null) {
            Text(
                text = description,
                style = SelectorTokens.SupportingStyle.value,
                color = colors.descriptionColor,
            )
        }
        val statusColors = FieldDefaults.colors(
            disabledLabelColor = colors.disabledLabelColor,
            errorColor = colors.errorColor,
            warningColor = colors.warningColor,
            successColor = colors.successColor,
        )
        FieldControlWithStatus(
            status = status,
            variant = statusVariant,
            colors = statusColors,
            isDisabled = !enabled,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(SelectorTokens.TransferListHeight),
                horizontalArrangement = Arrangement.spacedBy(SelectorTokens.TransferGap),
            ) {
                TransferPanel(
                    title = "Available",
                    options = available,
                    selected = false,
                    enabled = enabled,
                    colors = colors,
                    onToggle = ::toggle,
                    modifier = Modifier.weight(1f),
                )
                TransferPanel(
                    title = "Selected",
                    options = selected,
                    selected = true,
                    enabled = enabled,
                    colors = colors,
                    onToggle = ::toggle,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TransferPanel(
    title: String,
    options: List<SelectorOption>,
    selected: Boolean,
    enabled: Boolean,
    colors: SelectorColors,
    onToggle: (SelectorOption) -> Unit,
    modifier: Modifier,
) {
    val shape = SelectorTokens.PanelShape.value
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(shape)
            .background(colors.transferPanelBackground)
            .border(SelectorTokens.BorderWidth, colors.transferPanelBorder, shape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SelectorTokens.TransferHeaderPadding),
            horizontalArrangement = Arrangement.spacedBy(SelectorTokens.Gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = SelectorTokens.LabelStyle.value,
                color = colors.transferHeader,
            )
            Text(
                text = options.size.toString(),
                style = SelectorTokens.SupportingStyle.value,
                color = colors.transferHeader,
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            if (options.isEmpty()) {
                Text(
                    text = "No options",
                    modifier = Modifier.padding(SelectorTokens.OptionPaddingHorizontal),
                    style = SelectorTokens.SupportingStyle.value,
                    color = colors.descriptionColor,
                )
            }
            options.forEach { option ->
                SelectorOptionRow(
                    option = option,
                    selected = selected,
                    multi = true,
                    enabled = enabled,
                    colors = colors,
                    onClick = { onToggle(option) },
                )
            }
        }
    }
}

@Composable
private fun SelectorDropdown(
    label: String,
    options: List<SelectorOption>,
    selectedValues: Set<String>,
    multi: Boolean,
    searchable: Boolean,
    showGroups: Boolean,
    onToggle: (SelectorOption) -> Unit,
    modifier: Modifier,
    placeholder: String,
    description: String?,
    status: FieldStatus?,
    size: ButtonSize,
    enabled: Boolean,
    isRequired: Boolean,
    isOptional: Boolean,
    isLabelHidden: Boolean,
    colors: SelectorColors,
    statusVariant: FieldStatusVariant = FieldStatusVariant.Attached,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedOption = if (selectedValues.size == 1) {
        options.firstOrNull { it.value in selectedValues }
    } else {
        null
    }
    val displayText = when {
        selectedValues.isEmpty() -> placeholder
        selectedOption != null -> selectedOption.label
        multi -> "${selectedValues.size} selected"
        else -> placeholder
    }
    val labelColor = if (enabled) colors.labelColor else colors.disabledLabelColor
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SelectorTokens.FieldGap),
    ) {
        if (!isLabelHidden) {
            FieldLabel(
                text = label,
                isRequired = isRequired,
                isOptional = isOptional,
                isDisabled = !enabled,
                colors = FieldDefaults.colors(
                    labelColor = colors.labelColor,
                    disabledLabelColor = colors.disabledLabelColor,
                ),
            )
        }
        if (description != null) {
            Text(
                text = description,
                style = SelectorTokens.SupportingStyle.value,
                color = colors.descriptionColor,
            )
        }
        val statusColors = FieldDefaults.colors(
            disabledLabelColor = colors.disabledLabelColor,
            errorColor = colors.errorColor,
            warningColor = colors.warningColor,
            successColor = colors.successColor,
        )
        FieldControlWithStatus(
            status = status,
            variant = statusVariant,
            colors = statusColors,
            isDisabled = !enabled,
        ) {
        DropdownPopup(
            expanded = expanded && enabled,
            onDismissRequest = { expanded = false },
            matchAnchorWidth = true,
            anchor = {
                SelectorTrigger(
                    label = label,
                    displayText = displayText,
                    hasSelection = selectedValues.isNotEmpty(),
                    enabled = enabled,
                    size = size,
                    status = status,
                    statusVariant = statusVariant,
                    statusColors = statusColors,
                    colors = colors,
                    onClick = { expanded = true },
                )
            },
        ) {
            SelectorPopupContent(
                options = options,
                selectedValues = selectedValues,
                multi = multi,
                searchable = searchable,
                showGroups = showGroups,
                enabled = enabled,
                colors = colors,
                onOptionClick = { option ->
                    onToggle(option)
                    if (!multi) expanded = false
                },
            )
        }
        }
    }
}

@Composable
private fun SelectorTrigger(
    label: String,
    displayText: String,
    hasSelection: Boolean,
    enabled: Boolean,
    size: ButtonSize,
    status: FieldStatus?,
    colors: SelectorColors,
    onClick: () -> Unit,
    statusVariant: FieldStatusVariant = FieldStatusVariant.Attached,
    statusColors: FieldColors? = null,
) {
    val shape = SelectorTokens.TriggerShape.value
    val borderColor = when {
        !enabled -> colors.triggerDisabledBorder
        status != null && statusColors != null -> statusColors.controlBorderColor(
            enabled = true,
            status = status,
            focused = false,
        )
        else -> colors.triggerBorder
    }
    val textColor = when {
        !enabled -> colors.triggerDisabledText
        hasSelection -> colors.triggerText
        else -> colors.triggerPlaceholder
    }
    val iconColor = if (enabled) colors.triggerIcon else colors.triggerIconDisabled
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = label
                role = Role.DropdownList
            },
        enabled = enabled,
        shape = shape,
        color = if (enabled) colors.triggerBackground else colors.triggerDisabledBackground,
        contentColor = textColor,
        border = BorderStroke(SelectorTokens.BorderWidth, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(selectorHeight(size))
                .padding(horizontal = selectorPaddingHorizontal(size)),
            horizontalArrangement = Arrangement.spacedBy(SelectorTokens.Gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = displayText,
                modifier = Modifier.weight(1f),
                style = SelectorTokens.BodyStyle.value,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (statusColors != null) {
                FieldStatusIcon(status, statusVariant, statusColors, enabled)
            }
            Icon(
                imageVector = C5Icons.ChevronDown,
                contentDescription = null,
                size = SelectorTokens.IconSize,
                tint = iconColor,
            )
        }
    }
}

@Composable
private fun SelectorPopupContent(
    options: List<SelectorOption>,
    selectedValues: Set<String>,
    multi: Boolean,
    searchable: Boolean,
    showGroups: Boolean,
    enabled: Boolean,
    colors: SelectorColors,
    onOptionClick: (SelectorOption) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = if (query.isBlank()) {
        options
    } else {
        options.filter { option ->
            option.label.contains(query, ignoreCase = true) ||
                option.description?.contains(query, ignoreCase = true) == true
        }
    }
    Column(
        modifier = Modifier
            .heightIn(max = SelectorTokens.MaxPopupHeight)
            .verticalScroll(rememberScrollState())
            .padding(vertical = SelectorTokens.PopupPaddingVertical),
    ) {
        if (searchable) {
            SelectorSearchField(
                query = query,
                onQueryChange = { query = it },
                colors = colors,
            )
        }
        if (filtered.isEmpty()) {
            Text(
                text = "No results",
                modifier = Modifier.padding(
                    horizontal = SelectorTokens.OptionPaddingHorizontal,
                    vertical = SelectorTokens.OptionPaddingVertical,
                ),
                style = SelectorTokens.SupportingStyle.value,
                color = colors.descriptionColor,
            )
        } else if (showGroups) {
            filtered.groupBy { it.group }.forEach { (group, groupOptions) ->
                if (group != null) {
                    Text(
                        text = group,
                        modifier = Modifier.padding(
                            horizontal = SelectorTokens.OptionPaddingHorizontal,
                            vertical = SelectorTokens.GroupHeaderPaddingVertical,
                        ),
                        style = SelectorTokens.GroupHeaderStyle.value,
                        color = colors.groupHeader,
                    )
                }
                groupOptions.forEach { option ->
                    SelectorOptionRow(
                        option = option,
                        selected = option.value in selectedValues,
                        multi = multi,
                        enabled = enabled,
                        colors = colors,
                        onClick = { onOptionClick(option) },
                    )
                }
            }
        } else {
            filtered.forEach { option ->
                SelectorOptionRow(
                    option = option,
                    selected = option.value in selectedValues,
                    multi = multi,
                    enabled = enabled,
                    colors = colors,
                    onClick = { onOptionClick(option) },
                )
            }
        }
    }
}

@Composable
private fun SelectorSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    colors: SelectorColors,
) {
    val scheme = C5Theme.colorScheme
    val shape = SelectorTokens.TriggerShape.value
    val sync = rememberSyncedTextFieldState(query, onQueryChange)
    val state = sync.state
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SelectorTokens.OptionPaddingHorizontal)
            .padding(bottom = SelectorTokens.PopupPaddingVertical),
    ) {
        BasicTextField(
            state = state,
            modifier = Modifier
                .fillMaxWidth()
                .height(selectorHeight(ButtonSize.Md))
                .clip(shape)
                .border(SelectorTokens.BorderWidth, colors.triggerBorder, shape)
                .padding(horizontal = SelectorTokens.PaddingHorizontal)
                .semantics { contentDescription = "Search options" },
            inputTransformation = sync.inputTransformation,
            textStyle = SelectorTokens.BodyStyle.value.copy(color = colors.triggerText),
            lineLimits = TextFieldLineLimits.SingleLine,
            cursorBrush = SolidColor(scheme.accent),
            decorator = TextFieldDecorator { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (state.text.isEmpty()) {
                        Text(
                            text = "Search…",
                            style = SelectorTokens.BodyStyle.value,
                            color = colors.triggerPlaceholder,
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}

/** One option row shared by selector popups and transfer panels. */
@Composable
internal fun SelectorOptionRow(
    option: SelectorOption,
    selected: Boolean,
    multi: Boolean,
    enabled: Boolean,
    colors: SelectorColors,
    onClick: () -> Unit,
) {
    val rowEnabled = enabled && !option.disabled
    val shape = SelectorTokens.OptionShape.value
    val interactionSource = remember { MutableInteractionSource() }
    val textColor = if (rowEnabled) colors.optionText else colors.optionDisabledText
    val descriptionColor = if (rowEnabled) colors.optionDescription else colors.optionDisabledText
    val toggleModifier = if (multi) {
        Modifier.toggleable(
            value = selected,
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = rowEnabled,
            role = Role.Checkbox,
            onValueChange = { onClick() },
        )
    } else {
        Modifier.selectable(
            selected = selected,
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = rowEnabled,
            role = Role.RadioButton,
            onClick = onClick,
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = SelectorTokens.MinOptionHeight)
            .clip(shape)
            .then(
                if (selected) Modifier.background(colors.optionSelectedBackground) else Modifier,
            )
            .then(toggleModifier)
            .padding(
                horizontal = SelectorTokens.OptionPaddingHorizontal,
                vertical = SelectorTokens.OptionPaddingVertical,
            ),
        horizontalArrangement = Arrangement.spacedBy(SelectorTokens.Gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (multi) {
            SelectorCheckbox(checked = selected, enabled = rowEnabled, colors = colors)
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(SelectorTokens.LabelGap),
        ) {
            Text(
                text = option.label,
                style = SelectorTokens.BodyStyle.value,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (option.description != null) {
                Text(
                    text = option.description,
                    style = SelectorTokens.SupportingStyle.value,
                    color = descriptionColor,
                )
            }
        }
        if (!multi && selected) {
            Icon(
                imageVector = C5Icons.Check,
                contentDescription = null,
                size = SelectorTokens.CheckSize,
                tint = colors.optionCheck,
            )
        }
    }
}

@Composable
private fun SelectorCheckbox(
    checked: Boolean,
    enabled: Boolean,
    colors: SelectorColors,
) {
    val shape = C5Theme.shapes.inner
    Box(
        modifier = Modifier
            .size(SelectorTokens.CheckboxSize)
            .alpha(if (enabled) 1f else SelectorTokens.DisabledAlpha)
            .clip(shape)
            .background(if (checked) colors.optionCheckboxChecked else colors.optionCheckboxBackground)
            .then(
                if (checked) {
                    Modifier
                } else {
                    Modifier.border(SelectorTokens.BorderWidth, colors.optionCheckboxBorder, shape)
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(
                imageVector = C5Icons.Check,
                contentDescription = null,
                size = SelectorTokens.CheckboxIconSize,
                tint = colors.optionCheckboxCheck,
            )
        }
    }
}

private fun selectorHeight(size: ButtonSize): Dp = when (size) {
    ButtonSize.Sm -> SelectorTokens.HeightSm
    ButtonSize.Md -> SelectorTokens.HeightMd
    ButtonSize.Lg -> SelectorTokens.HeightLg
}

private fun selectorPaddingHorizontal(size: ButtonSize): Dp =
    if (size == ButtonSize.Sm) {
        SelectorTokens.PaddingHorizontalSm
    } else {
        SelectorTokens.PaddingHorizontal
    }
