package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object CalendarTokens {
    val ContainerPadding = SpacingTokens.spacing3
    val MinWidth = 220.dp
    val HeaderGap = SpacingTokens.spacing2
    val HeaderMarginBottom = SpacingTokens.spacing2
    val MonthLabelStyle = TypographyKeyTokens.Heading4
    val MonthsGap = SpacingTokens.spacing4

    val CellSize = SizeTokens.elementMd
    val DaySize = SizeTokens.elementSm
    val DayShape = ShapeKeyTokens.Full
    val DayTextStyle = TypographyKeyTokens.Body
    val DayTextColor = ColorSchemeKeyTokens.TextPrimary
    val DayOutsideTextColor = ColorSchemeKeyTokens.TextSecondary
    val DaySelectedBackground = ColorSchemeKeyTokens.Accent
    val DaySelectedTextColor = ColorSchemeKeyTokens.OnAccent
    val DayTodayRingColor = ColorSchemeKeyTokens.BorderEmphasized
    val DayRangeBackground = ColorSchemeKeyTokens.AccentMuted
    const val DayDisabledAlpha = 0.3f

    val DayNameStyle = TypographyKeyTokens.Supporting
    val DayNameColor = ColorSchemeKeyTokens.TextSecondary
    val DayNamePaddingBottom = SpacingTokens.spacing1

    val WeekNumberStyle = TypographyKeyTokens.Supporting
    val WeekNumberColor = ColorSchemeKeyTokens.TextSecondary
    val WeekNumberWidth = SizeTokens.elementMd
    val NavButtonSize = SizeTokens.elementMd
}
