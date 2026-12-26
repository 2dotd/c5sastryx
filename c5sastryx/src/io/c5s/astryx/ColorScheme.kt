package io.c5s.astryx

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import io.c5s.astryx.tokens.ColorLightTokens
import io.c5s.astryx.tokens.ColorSchemeKeyTokens
import io.c5s.astryx.tokens.ColorToken
import io.c5s.astryx.tokens.ColorDarkTokens

/**
 * The c5sastryx color scheme: every semantic Astryx color token, light and dark.
 *
 * Mirrors `androidx.compose.material3.ColorScheme`: an immutable value you can `copy()` to
 * derive variants. Defaults are the Astryx light tokens; use [darkColorScheme] for dark mode.
 *
 * Components resolve colors through [ColorSchemeKeyTokens] + [fromToken] instead of hard-coded
 * fields, so a re-themed scheme swaps every dependent color at once.
 */
@Immutable
public data class ColorScheme(
    val accent: Color = ColorLightTokens.accent,
    val accentMuted: Color = ColorLightTokens.accentMuted,
    val onAccent: Color = ColorLightTokens.onAccent,
    val neutral: Color = ColorLightTokens.neutral,
    val backgroundSurface: Color = ColorLightTokens.backgroundSurface,
    val backgroundBody: Color = ColorLightTokens.backgroundBody,
    val backgroundCard: Color = ColorLightTokens.backgroundCard,
    val backgroundPopover: Color = ColorLightTokens.backgroundPopover,
    val backgroundMuted: Color = ColorLightTokens.backgroundMuted,
    val backgroundInverted: Color = ColorLightTokens.backgroundInverted,
    val backgroundErrorInverted: Color = ColorLightTokens.backgroundErrorInverted,
    val overlay: Color = ColorLightTokens.overlay,
    val overlayHover: Color = ColorLightTokens.overlayHover,
    val overlayPressed: Color = ColorLightTokens.overlayPressed,
    val textPrimary: Color = ColorLightTokens.textPrimary,
    val textSecondary: Color = ColorLightTokens.textSecondary,
    val textDisabled: Color = ColorLightTokens.textDisabled,
    val textAccent: Color = ColorLightTokens.textAccent,
    val onDark: Color = ColorLightTokens.onDark,
    val onLight: Color = ColorLightTokens.onLight,
    val iconAccent: Color = ColorLightTokens.iconAccent,
    val iconPrimary: Color = ColorLightTokens.iconPrimary,
    val iconSecondary: Color = ColorLightTokens.iconSecondary,
    val iconDisabled: Color = ColorLightTokens.iconDisabled,
    val info: Color = ColorLightTokens.info,
    val infoMuted: Color = ColorLightTokens.infoMuted,
    val onInfo: Color = ColorLightTokens.onInfo,
    val textInfo: Color = ColorLightTokens.textInfo,
    val iconInfo: Color = ColorLightTokens.iconInfo,
    val borderInfo: Color = ColorLightTokens.borderInfo,
    val onInfoMuted: Color = ColorLightTokens.onInfoMuted,
    val success: Color = ColorLightTokens.success,
    val successMuted: Color = ColorLightTokens.successMuted,
    val onSuccess: Color = ColorLightTokens.onSuccess,
    val textSuccess: Color = ColorLightTokens.textSuccess,
    val iconSuccess: Color = ColorLightTokens.iconSuccess,
    val borderSuccess: Color = ColorLightTokens.borderSuccess,
    val onSuccessMuted: Color = ColorLightTokens.onSuccessMuted,
    val error: Color = ColorLightTokens.error,
    val errorMuted: Color = ColorLightTokens.errorMuted,
    val onError: Color = ColorLightTokens.onError,
    val textError: Color = ColorLightTokens.textError,
    val iconError: Color = ColorLightTokens.iconError,
    val borderError: Color = ColorLightTokens.borderError,
    val onErrorMuted: Color = ColorLightTokens.onErrorMuted,
    val warning: Color = ColorLightTokens.warning,
    val warningMuted: Color = ColorLightTokens.warningMuted,
    val onWarning: Color = ColorLightTokens.onWarning,
    val textWarning: Color = ColorLightTokens.textWarning,
    val iconWarning: Color = ColorLightTokens.iconWarning,
    val borderWarning: Color = ColorLightTokens.borderWarning,
    val onWarningMuted: Color = ColorLightTokens.onWarningMuted,
    val border: Color = ColorLightTokens.border,
    val borderEmphasized: Color = ColorLightTokens.borderEmphasized,
    val borderControl: Color = ColorLightTokens.borderControl,
    val skeleton: Color = ColorLightTokens.skeleton,
    val track: Color = ColorLightTokens.track,
    val shadow: Color = ColorLightTokens.shadow,
    val tintHover: Color = ColorLightTokens.tintHover,
    val backgroundBlue: Color = ColorLightTokens.backgroundBlue,
    val borderBlue: Color = ColorLightTokens.borderBlue,
    val iconBlue: Color = ColorLightTokens.iconBlue,
    val textBlue: Color = ColorLightTokens.textBlue,
    val backgroundCyan: Color = ColorLightTokens.backgroundCyan,
    val borderCyan: Color = ColorLightTokens.borderCyan,
    val iconCyan: Color = ColorLightTokens.iconCyan,
    val textCyan: Color = ColorLightTokens.textCyan,
    val backgroundGray: Color = ColorLightTokens.backgroundGray,
    val borderGray: Color = ColorLightTokens.borderGray,
    val iconGray: Color = ColorLightTokens.iconGray,
    val textGray: Color = ColorLightTokens.textGray,
    val backgroundGreen: Color = ColorLightTokens.backgroundGreen,
    val borderGreen: Color = ColorLightTokens.borderGreen,
    val iconGreen: Color = ColorLightTokens.iconGreen,
    val textGreen: Color = ColorLightTokens.textGreen,
    val backgroundOrange: Color = ColorLightTokens.backgroundOrange,
    val borderOrange: Color = ColorLightTokens.borderOrange,
    val iconOrange: Color = ColorLightTokens.iconOrange,
    val textOrange: Color = ColorLightTokens.textOrange,
    val backgroundPink: Color = ColorLightTokens.backgroundPink,
    val borderPink: Color = ColorLightTokens.borderPink,
    val iconPink: Color = ColorLightTokens.iconPink,
    val textPink: Color = ColorLightTokens.textPink,
    val backgroundPurple: Color = ColorLightTokens.backgroundPurple,
    val borderPurple: Color = ColorLightTokens.borderPurple,
    val iconPurple: Color = ColorLightTokens.iconPurple,
    val textPurple: Color = ColorLightTokens.textPurple,
    val backgroundRed: Color = ColorLightTokens.backgroundRed,
    val borderRed: Color = ColorLightTokens.borderRed,
    val iconRed: Color = ColorLightTokens.iconRed,
    val textRed: Color = ColorLightTokens.textRed,
    val backgroundTeal: Color = ColorLightTokens.backgroundTeal,
    val borderTeal: Color = ColorLightTokens.borderTeal,
    val iconTeal: Color = ColorLightTokens.iconTeal,
    val textTeal: Color = ColorLightTokens.textTeal,
    val backgroundYellow: Color = ColorLightTokens.backgroundYellow,
    val borderYellow: Color = ColorLightTokens.borderYellow,
    val iconYellow: Color = ColorLightTokens.iconYellow,
    val textYellow: Color = ColorLightTokens.textYellow,
)

/** The Astryx light color scheme. */
public fun lightColorScheme(): ColorScheme = ColorScheme()

/** The Astryx dark color scheme. */
public fun darkColorScheme(): ColorScheme = ColorScheme(
    accent = ColorDarkTokens.accent,
    accentMuted = ColorDarkTokens.accentMuted,
    onAccent = ColorDarkTokens.onAccent,
    neutral = ColorDarkTokens.neutral,
    backgroundSurface = ColorDarkTokens.backgroundSurface,
    backgroundBody = ColorDarkTokens.backgroundBody,
    backgroundCard = ColorDarkTokens.backgroundCard,
    backgroundPopover = ColorDarkTokens.backgroundPopover,
    backgroundMuted = ColorDarkTokens.backgroundMuted,
    backgroundInverted = ColorDarkTokens.backgroundInverted,
    backgroundErrorInverted = ColorDarkTokens.backgroundErrorInverted,
    overlay = ColorDarkTokens.overlay,
    overlayHover = ColorDarkTokens.overlayHover,
    overlayPressed = ColorDarkTokens.overlayPressed,
    textPrimary = ColorDarkTokens.textPrimary,
    textSecondary = ColorDarkTokens.textSecondary,
    textDisabled = ColorDarkTokens.textDisabled,
    textAccent = ColorDarkTokens.textAccent,
    onDark = ColorDarkTokens.onDark,
    onLight = ColorDarkTokens.onLight,
    iconAccent = ColorDarkTokens.iconAccent,
    iconPrimary = ColorDarkTokens.iconPrimary,
    iconSecondary = ColorDarkTokens.iconSecondary,
    iconDisabled = ColorDarkTokens.iconDisabled,
    info = ColorDarkTokens.info,
    infoMuted = ColorDarkTokens.infoMuted,
    onInfo = ColorDarkTokens.onInfo,
    textInfo = ColorDarkTokens.textInfo,
    iconInfo = ColorDarkTokens.iconInfo,
    borderInfo = ColorDarkTokens.borderInfo,
    onInfoMuted = ColorDarkTokens.onInfoMuted,
    success = ColorDarkTokens.success,
    successMuted = ColorDarkTokens.successMuted,
    onSuccess = ColorDarkTokens.onSuccess,
    textSuccess = ColorDarkTokens.textSuccess,
    iconSuccess = ColorDarkTokens.iconSuccess,
    borderSuccess = ColorDarkTokens.borderSuccess,
    onSuccessMuted = ColorDarkTokens.onSuccessMuted,
    error = ColorDarkTokens.error,
    errorMuted = ColorDarkTokens.errorMuted,
    onError = ColorDarkTokens.onError,
    textError = ColorDarkTokens.textError,
    iconError = ColorDarkTokens.iconError,
    borderError = ColorDarkTokens.borderError,
    onErrorMuted = ColorDarkTokens.onErrorMuted,
    warning = ColorDarkTokens.warning,
    warningMuted = ColorDarkTokens.warningMuted,
    onWarning = ColorDarkTokens.onWarning,
    textWarning = ColorDarkTokens.textWarning,
    iconWarning = ColorDarkTokens.iconWarning,
    borderWarning = ColorDarkTokens.borderWarning,
    onWarningMuted = ColorDarkTokens.onWarningMuted,
    border = ColorDarkTokens.border,
    borderEmphasized = ColorDarkTokens.borderEmphasized,
    borderControl = ColorDarkTokens.borderControl,
    skeleton = ColorDarkTokens.skeleton,
    track = ColorDarkTokens.track,
    shadow = ColorDarkTokens.shadow,
    tintHover = ColorDarkTokens.tintHover,
    backgroundBlue = ColorDarkTokens.backgroundBlue,
    borderBlue = ColorDarkTokens.borderBlue,
    iconBlue = ColorDarkTokens.iconBlue,
    textBlue = ColorDarkTokens.textBlue,
    backgroundCyan = ColorDarkTokens.backgroundCyan,
    borderCyan = ColorDarkTokens.borderCyan,
    iconCyan = ColorDarkTokens.iconCyan,
    textCyan = ColorDarkTokens.textCyan,
    backgroundGray = ColorDarkTokens.backgroundGray,
    borderGray = ColorDarkTokens.borderGray,
    iconGray = ColorDarkTokens.iconGray,
    textGray = ColorDarkTokens.textGray,
    backgroundGreen = ColorDarkTokens.backgroundGreen,
    borderGreen = ColorDarkTokens.borderGreen,
    iconGreen = ColorDarkTokens.iconGreen,
    textGreen = ColorDarkTokens.textGreen,
    backgroundOrange = ColorDarkTokens.backgroundOrange,
    borderOrange = ColorDarkTokens.borderOrange,
    iconOrange = ColorDarkTokens.iconOrange,
    textOrange = ColorDarkTokens.textOrange,
    backgroundPink = ColorDarkTokens.backgroundPink,
    borderPink = ColorDarkTokens.borderPink,
    iconPink = ColorDarkTokens.iconPink,
    textPink = ColorDarkTokens.textPink,
    backgroundPurple = ColorDarkTokens.backgroundPurple,
    borderPurple = ColorDarkTokens.borderPurple,
    iconPurple = ColorDarkTokens.iconPurple,
    textPurple = ColorDarkTokens.textPurple,
    backgroundRed = ColorDarkTokens.backgroundRed,
    borderRed = ColorDarkTokens.borderRed,
    iconRed = ColorDarkTokens.iconRed,
    textRed = ColorDarkTokens.textRed,
    backgroundTeal = ColorDarkTokens.backgroundTeal,
    borderTeal = ColorDarkTokens.borderTeal,
    iconTeal = ColorDarkTokens.iconTeal,
    textTeal = ColorDarkTokens.textTeal,
    backgroundYellow = ColorDarkTokens.backgroundYellow,
    borderYellow = ColorDarkTokens.borderYellow,
    iconYellow = ColorDarkTokens.iconYellow,
    textYellow = ColorDarkTokens.textYellow,
)

/** The color scheme at the call site's position — provided by [C5Theme]. */
internal val LocalColorScheme: ProvidableCompositionLocal<ColorScheme> =
    staticCompositionLocalOf { lightColorScheme() }

/** Resolves [value] (one [ColorSchemeKeyTokens] slot) against this scheme. */
internal fun ColorScheme.fromToken(value: ColorToken): Color =
    when (value.id) {
        0 -> accent
        1 -> accentMuted
        2 -> onAccent
        3 -> neutral
        4 -> backgroundSurface
        5 -> backgroundBody
        6 -> backgroundCard
        7 -> backgroundPopover
        8 -> backgroundMuted
        9 -> backgroundInverted
        10 -> backgroundErrorInverted
        11 -> overlay
        12 -> overlayHover
        13 -> overlayPressed
        14 -> textPrimary
        15 -> textSecondary
        16 -> textDisabled
        17 -> textAccent
        18 -> onDark
        19 -> onLight
        20 -> iconAccent
        21 -> iconPrimary
        22 -> iconSecondary
        23 -> iconDisabled
        24 -> info
        25 -> infoMuted
        26 -> onInfo
        27 -> textInfo
        28 -> iconInfo
        29 -> borderInfo
        30 -> onInfoMuted
        31 -> success
        32 -> successMuted
        33 -> onSuccess
        34 -> textSuccess
        35 -> iconSuccess
        36 -> borderSuccess
        37 -> onSuccessMuted
        38 -> error
        39 -> errorMuted
        40 -> onError
        41 -> textError
        42 -> iconError
        43 -> borderError
        44 -> onErrorMuted
        45 -> warning
        46 -> warningMuted
        47 -> onWarning
        48 -> textWarning
        49 -> iconWarning
        50 -> borderWarning
        51 -> onWarningMuted
        52 -> border
        53 -> borderEmphasized
        54 -> borderControl
        55 -> skeleton
        56 -> track
        57 -> shadow
        58 -> tintHover
        59 -> backgroundBlue
        60 -> borderBlue
        61 -> iconBlue
        62 -> textBlue
        63 -> backgroundCyan
        64 -> borderCyan
        65 -> iconCyan
        66 -> textCyan
        67 -> backgroundGray
        68 -> borderGray
        69 -> iconGray
        70 -> textGray
        71 -> backgroundGreen
        72 -> borderGreen
        73 -> iconGreen
        74 -> textGreen
        75 -> backgroundOrange
        76 -> borderOrange
        77 -> iconOrange
        78 -> textOrange
        79 -> backgroundPink
        80 -> borderPink
        81 -> iconPink
        82 -> textPink
        83 -> backgroundPurple
        84 -> borderPurple
        85 -> iconPurple
        86 -> textPurple
        87 -> backgroundRed
        88 -> borderRed
        89 -> iconRed
        90 -> textRed
        91 -> backgroundTeal
        92 -> borderTeal
        93 -> iconTeal
        94 -> textTeal
        95 -> backgroundYellow
        96 -> borderYellow
        97 -> iconYellow
        98 -> textYellow
        else -> throw IllegalArgumentException("Unknown color token ${value.id}")
    }

/** The color this token resolves to in the current [C5Theme]. */
internal val ColorToken.value: Color
    @Composable @ReadOnlyComposable get() = C5Theme.colorScheme.fromToken(this)
