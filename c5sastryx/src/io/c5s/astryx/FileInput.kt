package io.c5s.astryx

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.FileInputTokens

/** Colors of a [FileInput]. */
@Immutable
public data class FileInputColors(
    val containerColor: Color,
    val containerBorderColor: Color,
    val containerBorderColorError: Color,
    val textColor: Color,
    val hintColor: Color,
    val labelColor: Color,
    val disabledLabelColor: Color,
    val descriptionColor: Color,
    val errorColor: Color,
    val warningColor: Color,
    val successColor: Color,
    val fileTextColor: Color,
    val removeIconColor: Color,
)

/** Defaults for [FileInput]. */
public object FileInputDefaults {
    @Composable
    public fun colors(
        containerColor: Color = FileInputTokens.ContainerColor.value,
        containerBorderColor: Color = FileInputTokens.ContainerBorderColor.value,
        containerBorderColorError: Color = FileInputTokens.ContainerBorderColorError.value,
        textColor: Color = FileInputTokens.TextColor.value,
        hintColor: Color = FileInputTokens.HintColor.value,
        labelColor: Color = FileInputTokens.LabelColor.value,
        disabledLabelColor: Color = FileInputTokens.DisabledLabelColor.value,
        descriptionColor: Color = FileInputTokens.DescriptionColor.value,
        errorColor: Color = FileInputTokens.ErrorColor.value,
        warningColor: Color = FileInputTokens.WarningColor.value,
        successColor: Color = FileInputTokens.SuccessColor.value,
        fileTextColor: Color = FileInputTokens.FileTextColor.value,
        removeIconColor: Color = FileInputTokens.RemoveIconColor.value,
    ): FileInputColors = FileInputColors(
        containerColor = containerColor,
        containerBorderColor = containerBorderColor,
        containerBorderColorError = containerBorderColorError,
        textColor = textColor,
        hintColor = hintColor,
        labelColor = labelColor,
        disabledLabelColor = disabledLabelColor,
        descriptionColor = descriptionColor,
        errorColor = errorColor,
        warningColor = warningColor,
        successColor = successColor,
        fileTextColor = fileTextColor,
        removeIconColor = removeIconColor,
    )
}

/**
 * File upload field: a muted dropzone with an upload glyph and "Click to upload" prompt that
 * invokes [onBrowse] (platform file picker is the caller's responsibility). Selected [files] are
 * listed underneath with an optional remove button. Shows the same label/description/status
 * chrome as other fields.
 */
@Composable
public fun FileInput(
    label: String,
    onBrowse: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    status: FieldStatus? = null,
    accept: String? = null,
    multiple: Boolean = false,
    files: List<String> = emptyList(),
    enabled: Boolean = true,
    isRequired: Boolean = false,
    isOptional: Boolean = false,
    isLabelHidden: Boolean = false,
    onRemoveFile: ((String) -> Unit)? = null,
    colors: FileInputColors = FileInputDefaults.colors(),
) {
    val borderColor = when {
        status?.type == FieldStatusType.Error -> colors.containerBorderColorError
        else -> colors.containerBorderColor
    }
    val shape = FileInputTokens.ContainerShape.value
    Column(
        modifier = modifier.alpha(if (enabled) 1f else FileInputTokens.DisabledAlpha),
        verticalArrangement = Arrangement.spacedBy(FileInputTokens.FieldGap),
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
                    hintColor = colors.hintColor,
                ),
            )
        }
        if (description != null) {
            Text(
                text = description,
                style = FileInputTokens.SupportingStyle.value,
                color = colors.descriptionColor,
            )
        }
        Surface(
            onClick = onBrowse,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            shape = shape,
            color = colors.containerColor,
            contentColor = colors.textColor,
            border = BorderStroke(FileInputTokens.BorderWidth, borderColor),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(FileInputTokens.Padding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(FileInputTokens.Gap),
            ) {
                Icon(
                    imageVector = C5Icons.Upload,
                    contentDescription = null,
                    size = FileInputTokens.IconSize,
                    tint = colors.hintColor,
                )
                Text(
                    text = "Click to upload",
                    style = FileInputTokens.BodyStyle.value,
                    color = if (enabled) colors.textColor else colors.disabledLabelColor,
                )
                Text(
                    text = if (multiple) "or drag and drop files" else "or drag and drop a file",
                    style = FileInputTokens.SupportingStyle.value,
                    color = colors.hintColor,
                )
                if (accept != null) {
                    Text(
                        text = "Accepted: $accept",
                        style = FileInputTokens.HintStyle.value,
                        color = colors.hintColor,
                    )
                }
            }
        }
        files.forEach { file ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = FileInputTokens.FileRowPaddingVertical),
                horizontalArrangement = Arrangement.spacedBy(FileInputTokens.Gap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = file,
                    modifier = Modifier.weight(1f),
                    style = FileInputTokens.BodyStyle.value,
                    color = colors.fileTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (onRemoveFile != null) {
                    IconButton(
                        label = "Remove $file",
                        icon = C5Icons.Close,
                        onClick = { onRemoveFile(file) },
                        variant = ButtonVariant.Ghost,
                        size = ButtonSize.Sm,
                        enabled = enabled,
                        iconSize = FileInputTokens.RemoveIconSize,
                    )
                }
            }
        }
        if (status != null) {
            val statusColor = when (status.type) {
                FieldStatusType.Error -> colors.errorColor
                FieldStatusType.Warning -> colors.warningColor
                FieldStatusType.Success -> colors.successColor
            }
            val statusIcon = when (status.type) {
                FieldStatusType.Error -> C5Icons.Error
                FieldStatusType.Warning -> C5Icons.Warning
                FieldStatusType.Success -> C5Icons.Success
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(FileInputTokens.StatusGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    size = FileInputTokens.StatusIconSize,
                    tint = if (enabled) statusColor else colors.disabledLabelColor,
                )
                Text(
                    text = status.message,
                    style = FileInputTokens.SupportingStyle.value,
                    color = if (enabled) statusColor else colors.disabledLabelColor,
                )
            }
        }
    }
}
