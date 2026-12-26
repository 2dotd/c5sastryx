package io.c5s.astryx.internal

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.text.TextRange
import kotlinx.coroutines.flow.distinctUntilChanged

/** A synced [TextFieldState] plus the [InputTransformation] that reports edits synchronously. */
internal class SyncedTextFieldState(
    val state: TextFieldState,
    val inputTransformation: InputTransformation,
)

private class TextFieldSync(initialText: String) {
    var lastText: String = initialText

    fun notify(remoteValue: String, newText: String, onValueChange: (String) -> Unit) {
        if (newText == lastText) return
        lastText = newText
        if (newText != remoteValue) {
            onValueChange(newText)
        }
    }
}

/**
 * Bridges a controlled `value: String` field onto a state-based `TextFieldState`.
 * User edits flow out through [onValueChange] synchronously via the returned transformation;
 * external [value] updates are written into the state while preserving a clamped selection so
 * typing in the middle does not jump the cursor. Pass a field-specific filter (for example a
 * numeric filter) as [inputTransformation]; it runs before the change is reported.
 */
@Composable
internal fun rememberSyncedTextFieldState(
    value: String,
    onValueChange: (String) -> Unit,
    inputTransformation: InputTransformation? = null,
): SyncedTextFieldState {
    val state = rememberTextFieldState(value)
    val latestValue = rememberUpdatedState(value)
    val latestOnValueChange = rememberUpdatedState(onValueChange)
    val sync = remember { TextFieldSync(value) }

    val syncedTransformation = remember(inputTransformation) {
        InputTransformation {
            if (inputTransformation != null) {
                with(inputTransformation) { transformInput() }
            }
            sync.notify(latestValue.value, asCharSequence().toString(), latestOnValueChange.value)
        }
    }

    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                sync.notify(latestValue.value, text, latestOnValueChange.value)
            }
    }

    LaunchedEffect(value) {
        sync.lastText = value
        if (state.text.toString() != value) {
            val oldSelection = state.selection
            state.edit {
                replace(0, length, value)
                val start = oldSelection.start.coerceIn(0, value.length)
                val end = oldSelection.end.coerceIn(0, value.length)
                selection = TextRange(start, end)
            }
        }
    }

    return SyncedTextFieldState(state, syncedTransformation)
}
