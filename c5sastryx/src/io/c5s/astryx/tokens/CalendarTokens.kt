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
    val DayTodayInRangeRingColor = ColorSchemeKeyTokens.TextPrimary
    val DayRangeBackground = ColorSchemeKeyTokens.AccentMuted
    val DayRangePreviewBackground = ColorSchemeKeyTokens.OverlayHover
    const val DayDisabledAlpha = 0.3f
    const val DayOutsideAlpha = 0.5f

    val DayNameStyle = TypographyKeyTokens.Supporting
    val DayNameColor = ColorSchemeKeyTokens.TextSecondary
    val DayNamePaddingBottom = SpacingTokens.spacing1

    val WeekNumberStyle = TypographyKeyTokens.Supporting
    val WeekNumberColor = ColorSchemeKeyTokens.TextSecondary
    val WeekNumberWidth = SizeTokens.elementMd
    val NavButtonSize = SizeTokens.elementMd

    /** Range band inset from the cell top/bottom and at the run's endpoints (`2px`). */
    val RangeBandInset = SpacingTokens.spacing05
    val RangeBandCornerRadius = DaySize / 2
}
