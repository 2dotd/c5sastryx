package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object BannerTokens {
    val Shape = ShapeKeyTokens.Container
    val SectionShape = ShapeKeyTokens.None
    val HeaderPaddingInline = SpacingTokens.spacing4
    val HeaderPaddingBlock = SpacingTokens.spacing3
    val HeaderGap = SpacingTokens.spacing2
    val HeaderRowGap = SpacingTokens.spacing3
    val TitleStyle = TypographyKeyTokens.Label
    val DescriptionStyle = TypographyKeyTokens.Supporting
    val DescriptionColor = ColorSchemeKeyTokens.TextSecondary
    val IconSize = 16.dp
    val EndAreaGap = SpacingTokens.spacing2
    val EndAreaMarginBlock = -SpacingTokens.spacing1
    val ControlSize = SizeTokens.elementSm
    val ControlIconSize = 16.dp

    val ContentPaddingInline = SpacingTokens.spacing4
    val ContentPaddingBlock = SpacingTokens.spacing3
    val ContentBackground = ColorSchemeKeyTokens.BackgroundCard
    val ContentBorderColor = ColorSchemeKeyTokens.Border
    val ContentBorderWidth = SizeTokens.borderWidth

    fun containerColor(status: StatusToken): ColorToken = when (status) {
        StatusToken.Info -> ColorSchemeKeyTokens.InfoMuted
        StatusToken.Warning -> ColorSchemeKeyTokens.WarningMuted
        StatusToken.Error -> ColorSchemeKeyTokens.ErrorMuted
        StatusToken.Success -> ColorSchemeKeyTokens.SuccessMuted
    }

    fun contentColor(status: StatusToken): ColorToken = when (status) {
        StatusToken.Info -> ColorSchemeKeyTokens.OnInfoMuted
        StatusToken.Warning -> ColorSchemeKeyTokens.OnWarningMuted
        StatusToken.Error -> ColorSchemeKeyTokens.OnErrorMuted
        StatusToken.Success -> ColorSchemeKeyTokens.OnSuccessMuted
    }

    enum class StatusToken { Info, Warning, Error, Success }
}
