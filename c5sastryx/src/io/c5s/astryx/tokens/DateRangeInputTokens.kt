package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object DateRangeInputTokens {
    const val StartFieldLabel: String = "Start date"
    const val EndFieldLabel: String = "End date"
    const val StartPlaceholder: String = StartFieldLabel
    const val EndPlaceholder: String = EndFieldLabel
    const val Separator: String = "–"
    const val OpenCalendarLabel: String = "Open calendar"
    const val ClearLabel: String = "Clear date range"
    const val DefaultNumberOfMonths: Int = 2
    val MinWidth = 280.dp
    val MaxWidth = 460.dp
    val IconSize = 16.dp
    val IconButtonSize = 20.dp
    val PopoverPadding = SpacingTokens.spacing0
    val TriggerGap = FieldTokens.Gap
    val FieldGap = FieldTokens.Gap
}
