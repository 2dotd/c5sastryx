package io.c5s.astryx.tokens

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal object ButtonPrimaryTokens {
    val ContainerColor = ColorSchemeKeyTokens.Accent
    val LabelTextColor = ColorSchemeKeyTokens.OnAccent
}

internal object ButtonSecondaryTokens {
    val ContainerColor = ColorSchemeKeyTokens.Neutral
    val LabelTextColor = ColorSchemeKeyTokens.TextPrimary
}

internal object ButtonDestructiveTokens {
    val ContainerColor = ColorSchemeKeyTokens.Error
    val LabelTextColor = ColorSchemeKeyTokens.OnError
}

internal object ButtonTokens {
    val ContainerShape = ShapeKeyTokens.Element
    val LabelStyle = TypographyKeyTokens.Label

    val HeightSm = SizeTokens.elementSm
    val HeightMd = SizeTokens.elementMd
    val HeightLg = SizeTokens.elementLg

    val PaddingHorizontal = SpacingTokens.spacing3
    val PaddingVertical = SpacingTokens.spacing2
    val Gap = SpacingTokens.spacing2

    val IconSizeSm: Dp = 12.dp
    val IconSizeMd: Dp = 16.dp
    val IconSizeLg: Dp = 20.dp

    val SpinnerSizeSm: Dp = 10.dp
    val SpinnerSizeMd: Dp = 14.dp
    val SpinnerSizeLg: Dp = 18.dp
    val SpinnerStrokeSm: Dp = 2.dp
    val SpinnerStrokeMd: Dp = 3.dp
    val SpinnerRotationMillis: Int = 900

    val DisabledAlpha: Float = 0.5f
    val LoadingStateDescription: String = "Loading"
}

internal object ToggleButtonTokens {
    val ContainerColor = ColorSchemeKeyTokens.Neutral
    val ContentColor = ColorSchemeKeyTokens.TextPrimary
    val PressedOverlayColor = ColorSchemeKeyTokens.OverlayPressed
    val Shape = ShapeKeyTokens.Element
    val LabelStyle = TypographyKeyTokens.Label

    val PressedFontWeight: Int = 600
    val GroupGap = SpacingTokens.spacing1
}
