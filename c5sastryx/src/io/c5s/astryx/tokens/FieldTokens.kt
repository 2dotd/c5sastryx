package io.c5s.astryx.tokens

import androidx.compose.ui.unit.dp

internal object FieldTokens {
    val ContainerColor = ColorSchemeKeyTokens.BackgroundSurface
    val ContainerBorderColor = ColorSchemeKeyTokens.BorderControl
    val ContainerBorderColorFocused = ColorSchemeKeyTokens.Accent
    val ContainerBorderColorError = ColorSchemeKeyTokens.BorderError
    val DisabledContainerColor = ColorSchemeKeyTokens.BackgroundMuted
    val DisabledBorderColor = ColorSchemeKeyTokens.Border
    val TextColor = ColorSchemeKeyTokens.TextPrimary
    val PlaceholderColor = ColorSchemeKeyTokens.TextSecondary
    val DisabledTextColor = ColorSchemeKeyTokens.TextDisabled
    val LabelColor = ColorSchemeKeyTokens.TextPrimary
    val DisabledLabelColor = ColorSchemeKeyTokens.TextDisabled
    val DescriptionColor = ColorSchemeKeyTokens.TextSecondary
    val HintColor = ColorSchemeKeyTokens.TextSecondary
    val ErrorColor = ColorSchemeKeyTokens.Error
    val WarningColor = ColorSchemeKeyTokens.Warning
    val SuccessColor = ColorSchemeKeyTokens.Success
    val GroupTextColor = ColorSchemeKeyTokens.TextSecondary
    val GroupDisabledTextColor = ColorSchemeKeyTokens.TextDisabled

    // Status (astryx.css inputStatusBorderStyles / FieldStatus / useInputStatusIcon).
    val ErrorBorderColor = ColorSchemeKeyTokens.BorderError
    val WarningBorderColor = ColorSchemeKeyTokens.BorderWarning
    val SuccessBorderColor = ColorSchemeKeyTokens.BorderSuccess
    val ErrorIconColor = ColorSchemeKeyTokens.IconError
    val WarningIconColor = ColorSchemeKeyTokens.IconWarning
    val SuccessIconColor = ColorSchemeKeyTokens.IconSuccess
    val ErrorMutedColor = ColorSchemeKeyTokens.ErrorMuted
    val WarningMutedColor = ColorSchemeKeyTokens.WarningMuted
    val SuccessMutedColor = ColorSchemeKeyTokens.SuccessMuted
    val OnErrorMutedColor = ColorSchemeKeyTokens.OnErrorMuted
    val OnWarningMutedColor = ColorSchemeKeyTokens.OnWarningMuted
    val OnSuccessMutedColor = ColorSchemeKeyTokens.OnSuccessMuted

    val ContainerShape = ShapeKeyTokens.Element
    val LabelStyle = TypographyKeyTokens.Label
    val InputStyle = TypographyKeyTokens.Body
    val SupportingStyle = TypographyKeyTokens.Supporting
    val HintStyle = TypographyKeyTokens.Supporting

    val HeightSm = SizeTokens.elementSm
    val HeightMd = SizeTokens.elementMd
    val HeightLg = SizeTokens.elementLg
    val BorderWidth = SizeTokens.borderWidth

    val PaddingHorizontalSm = SpacingTokens.spacing2
    val PaddingHorizontal = SpacingTokens.spacing3
    val PaddingVertical = SpacingTokens.spacing2
    val Gap = SpacingTokens.spacing2
    val FieldGap = SpacingTokens.spacing2
    val LabelGap = SpacingTokens.spacing1
    val StatusGap = SpacingTokens.spacing1

    /** Attached box tucks this far under the control (`--_field-status-overlap`, spacing-1-5). */
    val StatusOverlap = SpacingTokens.spacing15
    /** Status box padding: inline 8, block 8 (attached adds [StatusOverlap] on top). */
    val StatusPaddingInline = SpacingTokens.spacing2
    val StatusPaddingBlock = SpacingTokens.spacing2
    /** Detached status sits 4dp below the control (margin-top spacing-1). */
    val StatusDetachedGap = SpacingTokens.spacing1
    val StatusShape = ShapeKeyTokens.Element
    val StatusStyle = TypographyKeyTokens.Supporting
    /** Icon inside a detached status box (Icon `sm`). */
    val StatusMessageIconSize = 16.dp
    /** On-field status icon at the end of the control (Icon `md`). */
    val StatusIconSize = 20.dp
    val FormGap = SpacingTokens.spacing4
    val IconSize = 16.dp
    val StepperButtonSize = 20.dp
    val StepperIconSize = 12.dp

    val TextAreaMinHeight = 84.dp
    val TextAreaPaddingHorizontal = SpacingTokens.spacing3
    val TextAreaPaddingVertical = SpacingTokens.spacing2

    val CounterStyle = TypographyKeyTokens.Supporting
    val DisabledAlpha = 0.5f
}
