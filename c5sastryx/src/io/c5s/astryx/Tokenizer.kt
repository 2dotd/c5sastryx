package io.c5s.astryx

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.internal.rememberSyncedTextFieldState
import io.c5s.astryx.tokens.TokenizerTokens

/** Defaults for [Tokenizer]. */
public object TokenizerDefaults {
    @Composable
    public fun colors(): FieldColors = FieldDefaults.colors()
}

/**
 * Free-form token input: committed [tokens] render as removable chips inside the field, and the
 * user adds a token by typing and pressing Enter/IME Done or by clicking an entry in
 * [suggestions]. Duplicate and blank tokens are ignored.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
public fun Tokenizer(
    label: String,
    tokens: List<String>,
    onTokensChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
    suggestions: List<String> = emptyList(),
    placeholder: String = "Add token…",
    description: String? = null,
    status: FieldStatus? = null,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    isRequired: Boolean = false,
    isOptional: Boolean = false,
    isLabelHidden: Boolean = false,
    colors: FieldColors = TokenizerDefaults.colors(),
    statusVariant: FieldStatusVariant = FieldStatusVariant.Attached,
) {
    var input by remember { mutableStateOf("") }
    val sync = rememberSyncedTextFieldState(
        value = input,
        onValueChange = { input = it },
    )
    val inputState = sync.state
    val scheme = C5Theme.colorScheme
    val shape = TokenizerTokens.ContainerShape.value
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val borderColor = colors.controlBorderColor(enabled, status, focused)
    val textColor = if (enabled) colors.textColor else colors.disabledTextColor
    val textStyle = TokenizerTokens.BodyStyle.value.copy(color = textColor)
    val horizontalPadding = if (size == ButtonSize.Sm) {
        TokenizerTokens.PaddingHorizontalSm
    } else {
        TokenizerTokens.PaddingHorizontal
    }

    fun addToken(raw: String) {
        val token = raw.trim()
        if (token.isEmpty() || token in tokens) return
        onTokensChange(tokens + token)
        input = ""
        if (inputState.text.isNotEmpty()) {
            inputState.edit { replace(0, length, "") }
        }
    }

    val remainingSuggestions = suggestions.filter { it.isNotBlank() && it !in tokens }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(TokenizerTokens.FieldGap),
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
                style = TokenizerTokens.SupportingStyle.value,
                color = colors.descriptionColor,
            )
        }
        FieldControlWithStatus(
            status = status,
            variant = statusVariant,
            colors = colors,
            isDisabled = !enabled,
        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = when (size) {
                    ButtonSize.Sm -> TokenizerTokens.HeightSm
                    ButtonSize.Md -> TokenizerTokens.HeightMd
                    ButtonSize.Lg -> TokenizerTokens.HeightLg
                })
                .clip(shape)
                .background(if (enabled) colors.containerColor else colors.disabledContainerColor)
                .border(TokenizerTokens.BorderWidth, borderColor, shape)
                .padding(horizontal = horizontalPadding, vertical = TokenizerTokens.PaddingVertical),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(TokenizerTokens.Gap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(TokenizerTokens.Gap),
                    verticalArrangement = Arrangement.spacedBy(TokenizerTokens.Gap),
                ) {
                tokens.forEach { token ->
                    Row(
                        modifier = Modifier
                            .clip(TokenizerTokens.ChipShape.value)
                            .background(TokenizerTokens.ChipBackground.value)
                            .padding(
                                start = TokenizerTokens.ChipPaddingHorizontal,
                                end = TokenizerTokens.ChipGap,
                                top = TokenizerTokens.ChipPaddingVertical,
                                bottom = TokenizerTokens.ChipPaddingVertical,
                            )
                            .alpha(if (enabled) 1f else TokenizerTokens.DisabledAlpha),
                        horizontalArrangement = Arrangement.spacedBy(TokenizerTokens.ChipGap),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = token,
                            style = TokenizerTokens.BodyStyle.value,
                            color = TokenizerTokens.ChipText.value,
                            maxLines = 1,
                        )
                        Box(
                            modifier = Modifier
                                .size(TokenizerTokens.ChipRemoveTargetSize)
                                .clip(TokenizerTokens.ChipShape.value)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = LocalIndication.current,
                                    enabled = enabled,
                                    role = Role.Button,
                                    onClick = { onTokensChange(tokens - token) },
                                )
                                .semantics { contentDescription = "Remove $token" },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = C5Icons.Close,
                                contentDescription = null,
                                size = TokenizerTokens.RemoveIconSize,
                                tint = TokenizerTokens.ChipRemoveIcon.value,
                            )
                        }
                    }
                }
                BasicTextField(
                    state = inputState,
                    modifier = Modifier
                        .widthIn(min = TokenizerTokens.InputMinWidth)
                        .heightIn(min = TokenizerTokens.InputMinHeight)
                        .semantics {
                            if (isLabelHidden) contentDescription = label
                        }
                        .onPreviewKeyEvent { event ->
                            val isEnter = event.key == Key.Enter || event.key == Key.NumPadEnter
                            if (event.type == KeyEventType.KeyDown && isEnter && enabled) {
                                addToken(inputState.text.toString())
                                true
                            } else {
                                false
                            }
                        },
                    enabled = enabled,
                    inputTransformation = sync.inputTransformation,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    interactionSource = interactionSource,
                    textStyle = textStyle,
                    cursorBrush = SolidColor(scheme.accent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    onKeyboardAction = KeyboardActionHandler {
                        if (enabled) addToken(inputState.text.toString())
                    },
                    decorator = TextFieldDecorator { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (inputState.text.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = TokenizerTokens.BodyStyle.value,
                                    color = colors.placeholderColor,
                                    maxLines = 1,
                                )
                            }
                            innerTextField()
                        }
                    },
                )
                }
                FieldStatusIcon(status, statusVariant, colors, enabled)
            }
        }
        }
        if (remainingSuggestions.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(TokenizerTokens.SuggestionGap),
                verticalArrangement = Arrangement.spacedBy(TokenizerTokens.SuggestionGap),
            ) {
                remainingSuggestions.forEach { suggestion ->
                    Surface(
                        onClick = { if (enabled) addToken(suggestion) },
                        enabled = enabled,
                        modifier = Modifier,
                        shape = TokenizerTokens.ChipShape.value,
                        color = TokenizerTokens.SuggestionBackground.value,
                        contentColor = TokenizerTokens.SuggestionText.value,
                        border = BorderStroke(
                            TokenizerTokens.BorderWidth,
                            TokenizerTokens.SuggestionBorder.value,
                        ),
                    ) {
                        Text(
                            text = suggestion,
                            modifier = Modifier.padding(
                                horizontal = TokenizerTokens.SuggestionPaddingHorizontal,
                                vertical = TokenizerTokens.SuggestionPaddingVertical,
                            ),
                            style = TokenizerTokens.BodyStyle.value,
                        )
                    }
                }
            }
        }
    }
}
