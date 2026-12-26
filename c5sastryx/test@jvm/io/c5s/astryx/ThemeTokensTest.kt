package io.c5s.astryx

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.c5s.astryx.resources.Res
import io.c5s.astryx.resources.inter_bold
import io.c5s.astryx.resources.inter_medium
import io.c5s.astryx.resources.inter_regular
import io.c5s.astryx.resources.inter_semibold
import io.c5s.astryx.resources.jetbrains_mono_regular
import io.c5s.astryx.tokens.ColorSchemeKeyTokens
import io.c5s.astryx.tokens.ElevationTokens
import io.c5s.astryx.tokens.FocusTokens
import io.c5s.astryx.tokens.MotionTokens
import io.c5s.astryx.tokens.RadiusTokens
import io.c5s.astryx.tokens.ShapeKeyTokens
import io.c5s.astryx.tokens.SizeTokens
import io.c5s.astryx.tokens.SpacingTokens
import io.c5s.astryx.tokens.TypeScaleTokens
import io.c5s.astryx.tokens.TypographyKeyTokens
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import org.jetbrains.compose.resources.Font

/**
 * Phase-1 gate: every theme value must equal the Astryx token docs
 * (`.astryx-penpot/tokens.js` + `astryx docs tokens`), the key-token lookup must map
 * every slot, and [C5Theme] must provide the subsystems (and swap them on dark mode).
 */
@OptIn(ExperimentalTestApi::class)
class ThemeTokensTest {

    // ── color scheme == tokens.js ──────────────────────────────────────────

    @Test
    fun lightColorSchemeMatchesTokensJs() {
        val s = lightColorScheme()
        assertEquals(Color(0xFF0064E0), s.accent)
        assertEquals(Color(0x330082FB), s.accentMuted)
        assertEquals(Color(0xFFFFFFFF), s.onAccent)
        assertEquals(Color(0x1A053659), s.neutral)
        assertEquals(Color(0xFFFFFFFF), s.backgroundSurface)
        assertEquals(Color(0xFFF1F4F7), s.backgroundBody)
        assertEquals(Color(0xFFFFFFFF), s.backgroundCard)
        assertEquals(Color(0xFFFFFFFF), s.backgroundPopover)
        assertEquals(Color(0x0C053659), s.backgroundMuted)
        assertEquals(Color(0xFF0A1317), s.backgroundInverted)
        assertEquals(Color(0xFFAA071E), s.backgroundErrorInverted)
        assertEquals(Color(0x66011228), s.overlay)
        assertEquals(Color(0x0C053659), s.overlayHover)
        assertEquals(Color(0x19053659), s.overlayPressed)
        assertEquals(Color(0xFF0A1317), s.textPrimary)
        assertEquals(Color(0xFF445564), s.textSecondary)
        assertEquals(Color(0xFFA4B0BC), s.textDisabled)
        assertEquals(Color(0xFF0064E0), s.textAccent)
        assertEquals(Color(0xFFFFFFFF), s.onDark)
        assertEquals(Color(0xFF000000), s.onLight)
        assertEquals(Color(0xFF0064E0), s.iconAccent)
        assertEquals(Color(0xFF0A1317), s.iconPrimary)
        assertEquals(Color(0xFF4E606F), s.iconSecondary)
        assertEquals(Color(0xFFA4B0BC), s.iconDisabled)
        assertEquals(Color(0xFF0064E0), s.info)
        assertEquals(Color(0x330082FB), s.infoMuted)
        assertEquals(Color(0xFFFFFFFF), s.onInfo)
        assertEquals(Color(0xFF042F97), s.textInfo)
        assertEquals(Color(0xFF042F97), s.iconInfo)
        assertEquals(Color(0xFF042F97), s.borderInfo)
        assertEquals(Color(0xFF042F97), s.onInfoMuted)
        assertEquals(Color(0xFF0D8626), s.success)
        assertEquals(Color(0x330B991F), s.successMuted)
        assertEquals(Color(0xFFFFFFFF), s.onSuccess)
        assertEquals(Color(0xFF09441F), s.textSuccess)
        assertEquals(Color(0xFF09441F), s.iconSuccess)
        assertEquals(Color(0xFF09441F), s.borderSuccess)
        assertEquals(Color(0xFF09441F), s.onSuccessMuted)
        assertEquals(Color(0xFFE3193B), s.error)
        assertEquals(Color(0x33E3193B), s.errorMuted)
        assertEquals(Color(0xFFFFFFFF), s.onError)
        assertEquals(Color(0xFF7B0210), s.textError)
        assertEquals(Color(0xFF7B0210), s.iconError)
        assertEquals(Color(0xFF7B0210), s.borderError)
        assertEquals(Color(0xFF7B0210), s.onErrorMuted)
        assertEquals(Color(0xFFE9AF08), s.warning)
        assertEquals(Color(0x33E2A400), s.warningMuted)
        assertEquals(Color(0xFF0A1317), s.onWarning)
        assertEquals(Color(0xFF753F07), s.textWarning)
        assertEquals(Color(0xFF753F07), s.iconWarning)
        assertEquals(Color(0xFF753F07), s.borderWarning)
        assertEquals(Color(0xFF753F07), s.onWarningMuted)
        assertEquals(Color(0x19053659), s.border)
        assertEquals(Color(0xFFCCD3DB), s.borderEmphasized)
        assertEquals(Color(0xFF878D95), s.borderControl)
        assertEquals(Color(0xFFCCD3DB), s.skeleton)
        assertEquals(Color(0xFFCCD3DB), s.track)
        assertEquals(Color(0x1A053659), s.shadow)
        assertEquals(Color(0xFF000000), s.tintHover)
        assertEquals(Color(0x330171E3), s.backgroundBlue)
        assertEquals(Color(0xFF0064E0), s.borderBlue)
        assertEquals(Color(0xFF0064E0), s.iconBlue)
        assertEquals(Color(0xFF042F97), s.textBlue)
        assertEquals(Color(0x3303A7D7), s.backgroundCyan)
        assertEquals(Color(0xFF089DD0), s.borderCyan)
        assertEquals(Color(0xFF00ACC1), s.iconCyan)
        assertEquals(Color(0xFF014975), s.textCyan)
        assertEquals(Color(0x330A1317), s.backgroundGray)
        assertEquals(Color(0xFF647685), s.borderGray)
        assertEquals(Color(0xFF4E606F), s.iconGray)
        assertEquals(Color(0xFF0A1317), s.textGray)
        assertEquals(Color(0x3324BB5E), s.backgroundGreen)
        assertEquals(Color(0xFF0D8626), s.borderGreen)
        assertEquals(Color(0xFF0D8626), s.iconGreen)
        assertEquals(Color(0xFF09441F), s.textGreen)
        assertEquals(Color(0x33F27902), s.backgroundOrange)
        assertEquals(Color(0xFFEB6E00), s.borderOrange)
        assertEquals(Color(0xFFE9690B), s.iconOrange)
        assertEquals(Color(0xFF6B2203), s.textOrange)
        assertEquals(Color(0x33E638B3), s.backgroundPink)
        assertEquals(Color(0xFFF351C0), s.borderPink)
        assertEquals(Color(0xFFC2185B), s.iconPink)
        assertEquals(Color(0xFF650053), s.textPink)
        assertEquals(Color(0x337952FF), s.backgroundPurple)
        assertEquals(Color(0xFF9081FF), s.borderPurple)
        assertEquals(Color(0xFF5B08D8), s.iconPurple)
        assertEquals(Color(0xFF3E0697), s.textPurple)
        assertEquals(Color(0x33E3193B), s.backgroundRed)
        assertEquals(Color(0xFFE3193B), s.borderRed)
        assertEquals(Color(0xFFD31130), s.iconRed)
        assertEquals(Color(0xFF7B0210), s.textRed)
        assertEquals(Color(0x330DB7AF), s.backgroundTeal)
        assertEquals(Color(0xFF08A3A3), s.borderTeal)
        assertEquals(Color(0xFF009688), s.iconTeal)
        assertEquals(Color(0xFF083943), s.textTeal)
        assertEquals(Color(0x33E2A400), s.backgroundYellow)
        assertEquals(Color(0xFFC58600), s.borderYellow)
        assertEquals(Color(0xFFFBC02D), s.iconYellow)
        assertEquals(Color(0xFF753F07), s.textYellow)
    }

    @Test
    fun darkColorSchemeMatchesTokensJs() {
        val s = darkColorScheme()
        assertEquals(Color(0xFF0171E3), s.accent)
        assertEquals(Color(0x3F0082FB), s.accentMuted)
        assertEquals(Color(0xFFFFFFFF), s.onAccent)
        assertEquals(Color(0x33DFE2E5), s.neutral)
        assertEquals(Color(0xFF1F1F22), s.backgroundSurface)
        assertEquals(Color(0xFF111112), s.backgroundBody)
        assertEquals(Color(0xFF1F1F22), s.backgroundCard)
        assertEquals(Color(0xFF28292C), s.backgroundPopover)
        assertEquals(Color(0x7F111112), s.backgroundMuted)
        assertEquals(Color(0xFFFFFFFF), s.backgroundInverted)
        assertEquals(Color(0xFFE3193B), s.backgroundErrorInverted)
        assertEquals(Color(0x99111112), s.overlay)
        assertEquals(Color(0x0CFFFFFF), s.overlayHover)
        assertEquals(Color(0x19FFFFFF), s.overlayPressed)
        assertEquals(Color(0xFFDFE2E5), s.textPrimary)
        assertEquals(Color(0xFFB0B5BB), s.textSecondary)
        assertEquals(Color(0xFF6F747C), s.textDisabled)
        assertEquals(Color(0xFF3E9EFB), s.textAccent)
        assertEquals(Color(0xFFFFFFFF), s.onDark)
        assertEquals(Color(0xFF000000), s.onLight)
        assertEquals(Color(0xFF2694FE), s.iconAccent)
        assertEquals(Color(0xFFDFE2E5), s.iconPrimary)
        assertEquals(Color(0xFFAAAFB5), s.iconSecondary)
        assertEquals(Color(0xFF6F747C), s.iconDisabled)
        assertEquals(Color(0xFF0064E0), s.info)
        assertEquals(Color(0x3F0082FB), s.infoMuted)
        assertEquals(Color(0xFFFFFFFF), s.onInfo)
        assertEquals(Color(0xFFAFD7FF), s.textInfo)
        assertEquals(Color(0xFFAFD7FF), s.iconInfo)
        assertEquals(Color(0xFFAFD7FF), s.borderInfo)
        assertEquals(Color(0xFFAFD7FF), s.onInfoMuted)
        assertEquals(Color(0xFF0D8626), s.success)
        assertEquals(Color(0x3F0B991F), s.successMuted)
        assertEquals(Color(0xFFFFFFFF), s.onSuccess)
        assertEquals(Color(0xFFA5F690), s.textSuccess)
        assertEquals(Color(0xFFA5F690), s.iconSuccess)
        assertEquals(Color(0xFFA5F690), s.borderSuccess)
        assertEquals(Color(0xFFA5F690), s.onSuccessMuted)
        assertEquals(Color(0xFFF5394F), s.error)
        assertEquals(Color(0x3FF5394F), s.errorMuted)
        assertEquals(Color(0xFF0A1317), s.onError)
        assertEquals(Color(0xFFFFB2B8), s.textError)
        assertEquals(Color(0xFFFFB2B8), s.iconError)
        assertEquals(Color(0xFFFFB2B8), s.borderError)
        assertEquals(Color(0xFFFFB2B8), s.onErrorMuted)
        assertEquals(Color(0xFFF2C00B), s.warning)
        assertEquals(Color(0x3FE2A400), s.warningMuted)
        assertEquals(Color(0xFF0A1317), s.onWarning)
        assertEquals(Color(0xFFFBCE03), s.textWarning)
        assertEquals(Color(0xFFFBCE03), s.iconWarning)
        assertEquals(Color(0xFFFBCE03), s.borderWarning)
        assertEquals(Color(0xFFFBCE03), s.onWarningMuted)
        assertEquals(Color(0x19F2F4F6), s.border)
        assertEquals(Color(0xFF494D53), s.borderEmphasized)
        assertEquals(Color(0xFF666A70), s.borderControl)
        assertEquals(Color(0xFF5A5E66), s.skeleton)
        assertEquals(Color(0xFF5A5E66), s.track)
        assertEquals(Color(0x4D000000), s.shadow)
        assertEquals(Color(0xFFFFFFFF), s.tintHover)
        assertEquals(Color(0x330171E3), s.backgroundBlue)
        assertEquals(Color(0xFF2694FE), s.borderBlue)
        assertEquals(Color(0xFF2694FE), s.iconBlue)
        assertEquals(Color(0xFFAFD7FF), s.textBlue)
        assertEquals(Color(0x3303A7D7), s.backgroundCyan)
        assertEquals(Color(0xFF0171A4), s.borderCyan)
        assertEquals(Color(0xFF26C6DA), s.iconCyan)
        assertEquals(Color(0xFFA1EEF9), s.textCyan)
        assertEquals(Color(0x4C666A72), s.backgroundGray)
        assertEquals(Color(0xFF748695), s.borderGray)
        assertEquals(Color(0xFFAAAFB5), s.iconGray)
        assertEquals(Color(0xFFE7EAED), s.textGray)
        assertEquals(Color(0x3324BB5E), s.backgroundGreen)
        assertEquals(Color(0xFF0B991F), s.borderGreen)
        assertEquals(Color(0xFF26A756), s.iconGreen)
        assertEquals(Color(0xFFA5F690), s.textGreen)
        assertEquals(Color(0x33F27902), s.backgroundOrange)
        assertEquals(Color(0xFFB34A01), s.borderOrange)
        assertEquals(Color(0xFFFB8C00), s.iconOrange)
        assertEquals(Color(0xFFFDB876), s.textOrange)
        assertEquals(Color(0x33E638B3), s.backgroundPink)
        assertEquals(Color(0xFFC02294), s.borderPink)
        assertEquals(Color(0xFFEC407A), s.iconPink)
        assertEquals(Color(0xFFFEADE3), s.textPink)
        assertEquals(Color(0x337952FF), s.backgroundPurple)
        assertEquals(Color(0xFF7340FE), s.borderPurple)
        assertEquals(Color(0xFF7952FF), s.iconPurple)
        assertEquals(Color(0xFFB3B0FE), s.textPurple)
        assertEquals(Color(0x33E3193B), s.backgroundRed)
        assertEquals(Color(0xFFF5394F), s.borderRed)
        assertEquals(Color(0xFFE3193B), s.iconRed)
        assertEquals(Color(0xFFFFB2B8), s.textRed)
        assertEquals(Color(0x330DB7AF), s.backgroundTeal)
        assertEquals(Color(0xFF08767D), s.borderTeal)
        assertEquals(Color(0xFF26A69A), s.iconTeal)
        assertEquals(Color(0xFF40DCCD), s.textTeal)
        assertEquals(Color(0x33E2A400), s.backgroundYellow)
        assertEquals(Color(0xFFB47700), s.borderYellow)
        assertEquals(Color(0xFFFFEE58), s.iconYellow)
        assertEquals(Color(0xFFFBCE03), s.textYellow)
    }

    // ── fromToken maps every key ───────────────────────────────────────────

    @Test
    fun fromTokenResolvesEveryLightKey() {
        val s = lightColorScheme()
        assertEquals(Color(0xFF0064E0), s.fromToken(ColorSchemeKeyTokens.Accent))
        assertEquals(Color(0x330082FB), s.fromToken(ColorSchemeKeyTokens.AccentMuted))
        assertEquals(Color(0xFFFFFFFF), s.fromToken(ColorSchemeKeyTokens.OnAccent))
        assertEquals(Color(0x1A053659), s.fromToken(ColorSchemeKeyTokens.Neutral))
        assertEquals(Color(0xFFFFFFFF), s.fromToken(ColorSchemeKeyTokens.BackgroundSurface))
        assertEquals(Color(0xFFF1F4F7), s.fromToken(ColorSchemeKeyTokens.BackgroundBody))
        assertEquals(Color(0xFFFFFFFF), s.fromToken(ColorSchemeKeyTokens.BackgroundCard))
        assertEquals(Color(0xFFFFFFFF), s.fromToken(ColorSchemeKeyTokens.BackgroundPopover))
        assertEquals(Color(0x0C053659), s.fromToken(ColorSchemeKeyTokens.BackgroundMuted))
        assertEquals(Color(0xFF0A1317), s.fromToken(ColorSchemeKeyTokens.BackgroundInverted))
        assertEquals(Color(0xFFAA071E), s.fromToken(ColorSchemeKeyTokens.BackgroundErrorInverted))
        assertEquals(Color(0x66011228), s.fromToken(ColorSchemeKeyTokens.Overlay))
        assertEquals(Color(0x0C053659), s.fromToken(ColorSchemeKeyTokens.OverlayHover))
        assertEquals(Color(0x19053659), s.fromToken(ColorSchemeKeyTokens.OverlayPressed))
        assertEquals(Color(0xFF0A1317), s.fromToken(ColorSchemeKeyTokens.TextPrimary))
        assertEquals(Color(0xFF445564), s.fromToken(ColorSchemeKeyTokens.TextSecondary))
        assertEquals(Color(0xFFA4B0BC), s.fromToken(ColorSchemeKeyTokens.TextDisabled))
        assertEquals(Color(0xFF0064E0), s.fromToken(ColorSchemeKeyTokens.TextAccent))
        assertEquals(Color(0xFFFFFFFF), s.fromToken(ColorSchemeKeyTokens.OnDark))
        assertEquals(Color(0xFF000000), s.fromToken(ColorSchemeKeyTokens.OnLight))
        assertEquals(Color(0xFF0064E0), s.fromToken(ColorSchemeKeyTokens.IconAccent))
        assertEquals(Color(0xFF0A1317), s.fromToken(ColorSchemeKeyTokens.IconPrimary))
        assertEquals(Color(0xFF4E606F), s.fromToken(ColorSchemeKeyTokens.IconSecondary))
        assertEquals(Color(0xFFA4B0BC), s.fromToken(ColorSchemeKeyTokens.IconDisabled))
        assertEquals(Color(0xFF0064E0), s.fromToken(ColorSchemeKeyTokens.Info))
        assertEquals(Color(0x330082FB), s.fromToken(ColorSchemeKeyTokens.InfoMuted))
        assertEquals(Color(0xFFFFFFFF), s.fromToken(ColorSchemeKeyTokens.OnInfo))
        assertEquals(Color(0xFF042F97), s.fromToken(ColorSchemeKeyTokens.TextInfo))
        assertEquals(Color(0xFF042F97), s.fromToken(ColorSchemeKeyTokens.IconInfo))
        assertEquals(Color(0xFF042F97), s.fromToken(ColorSchemeKeyTokens.BorderInfo))
        assertEquals(Color(0xFF042F97), s.fromToken(ColorSchemeKeyTokens.OnInfoMuted))
        assertEquals(Color(0xFF0D8626), s.fromToken(ColorSchemeKeyTokens.Success))
        assertEquals(Color(0x330B991F), s.fromToken(ColorSchemeKeyTokens.SuccessMuted))
        assertEquals(Color(0xFFFFFFFF), s.fromToken(ColorSchemeKeyTokens.OnSuccess))
        assertEquals(Color(0xFF09441F), s.fromToken(ColorSchemeKeyTokens.TextSuccess))
        assertEquals(Color(0xFF09441F), s.fromToken(ColorSchemeKeyTokens.IconSuccess))
        assertEquals(Color(0xFF09441F), s.fromToken(ColorSchemeKeyTokens.BorderSuccess))
        assertEquals(Color(0xFF09441F), s.fromToken(ColorSchemeKeyTokens.OnSuccessMuted))
        assertEquals(Color(0xFFE3193B), s.fromToken(ColorSchemeKeyTokens.Error))
        assertEquals(Color(0x33E3193B), s.fromToken(ColorSchemeKeyTokens.ErrorMuted))
        assertEquals(Color(0xFFFFFFFF), s.fromToken(ColorSchemeKeyTokens.OnError))
        assertEquals(Color(0xFF7B0210), s.fromToken(ColorSchemeKeyTokens.TextError))
        assertEquals(Color(0xFF7B0210), s.fromToken(ColorSchemeKeyTokens.IconError))
        assertEquals(Color(0xFF7B0210), s.fromToken(ColorSchemeKeyTokens.BorderError))
        assertEquals(Color(0xFF7B0210), s.fromToken(ColorSchemeKeyTokens.OnErrorMuted))
        assertEquals(Color(0xFFE9AF08), s.fromToken(ColorSchemeKeyTokens.Warning))
        assertEquals(Color(0x33E2A400), s.fromToken(ColorSchemeKeyTokens.WarningMuted))
        assertEquals(Color(0xFF0A1317), s.fromToken(ColorSchemeKeyTokens.OnWarning))
        assertEquals(Color(0xFF753F07), s.fromToken(ColorSchemeKeyTokens.TextWarning))
        assertEquals(Color(0xFF753F07), s.fromToken(ColorSchemeKeyTokens.IconWarning))
        assertEquals(Color(0xFF753F07), s.fromToken(ColorSchemeKeyTokens.BorderWarning))
        assertEquals(Color(0xFF753F07), s.fromToken(ColorSchemeKeyTokens.OnWarningMuted))
        assertEquals(Color(0x19053659), s.fromToken(ColorSchemeKeyTokens.Border))
        assertEquals(Color(0xFFCCD3DB), s.fromToken(ColorSchemeKeyTokens.BorderEmphasized))
        assertEquals(Color(0xFF878D95), s.fromToken(ColorSchemeKeyTokens.BorderControl))
        assertEquals(Color(0xFFCCD3DB), s.fromToken(ColorSchemeKeyTokens.Skeleton))
        assertEquals(Color(0xFFCCD3DB), s.fromToken(ColorSchemeKeyTokens.Track))
        assertEquals(Color(0x1A053659), s.fromToken(ColorSchemeKeyTokens.Shadow))
        assertEquals(Color(0xFF000000), s.fromToken(ColorSchemeKeyTokens.TintHover))
        assertEquals(Color(0x330171E3), s.fromToken(ColorSchemeKeyTokens.BackgroundBlue))
        assertEquals(Color(0xFF0064E0), s.fromToken(ColorSchemeKeyTokens.BorderBlue))
        assertEquals(Color(0xFF0064E0), s.fromToken(ColorSchemeKeyTokens.IconBlue))
        assertEquals(Color(0xFF042F97), s.fromToken(ColorSchemeKeyTokens.TextBlue))
        assertEquals(Color(0x3303A7D7), s.fromToken(ColorSchemeKeyTokens.BackgroundCyan))
        assertEquals(Color(0xFF089DD0), s.fromToken(ColorSchemeKeyTokens.BorderCyan))
        assertEquals(Color(0xFF00ACC1), s.fromToken(ColorSchemeKeyTokens.IconCyan))
        assertEquals(Color(0xFF014975), s.fromToken(ColorSchemeKeyTokens.TextCyan))
        assertEquals(Color(0x330A1317), s.fromToken(ColorSchemeKeyTokens.BackgroundGray))
        assertEquals(Color(0xFF647685), s.fromToken(ColorSchemeKeyTokens.BorderGray))
        assertEquals(Color(0xFF4E606F), s.fromToken(ColorSchemeKeyTokens.IconGray))
        assertEquals(Color(0xFF0A1317), s.fromToken(ColorSchemeKeyTokens.TextGray))
        assertEquals(Color(0x3324BB5E), s.fromToken(ColorSchemeKeyTokens.BackgroundGreen))
        assertEquals(Color(0xFF0D8626), s.fromToken(ColorSchemeKeyTokens.BorderGreen))
        assertEquals(Color(0xFF0D8626), s.fromToken(ColorSchemeKeyTokens.IconGreen))
        assertEquals(Color(0xFF09441F), s.fromToken(ColorSchemeKeyTokens.TextGreen))
        assertEquals(Color(0x33F27902), s.fromToken(ColorSchemeKeyTokens.BackgroundOrange))
        assertEquals(Color(0xFFEB6E00), s.fromToken(ColorSchemeKeyTokens.BorderOrange))
        assertEquals(Color(0xFFE9690B), s.fromToken(ColorSchemeKeyTokens.IconOrange))
        assertEquals(Color(0xFF6B2203), s.fromToken(ColorSchemeKeyTokens.TextOrange))
        assertEquals(Color(0x33E638B3), s.fromToken(ColorSchemeKeyTokens.BackgroundPink))
        assertEquals(Color(0xFFF351C0), s.fromToken(ColorSchemeKeyTokens.BorderPink))
        assertEquals(Color(0xFFC2185B), s.fromToken(ColorSchemeKeyTokens.IconPink))
        assertEquals(Color(0xFF650053), s.fromToken(ColorSchemeKeyTokens.TextPink))
        assertEquals(Color(0x337952FF), s.fromToken(ColorSchemeKeyTokens.BackgroundPurple))
        assertEquals(Color(0xFF9081FF), s.fromToken(ColorSchemeKeyTokens.BorderPurple))
        assertEquals(Color(0xFF5B08D8), s.fromToken(ColorSchemeKeyTokens.IconPurple))
        assertEquals(Color(0xFF3E0697), s.fromToken(ColorSchemeKeyTokens.TextPurple))
        assertEquals(Color(0x33E3193B), s.fromToken(ColorSchemeKeyTokens.BackgroundRed))
        assertEquals(Color(0xFFE3193B), s.fromToken(ColorSchemeKeyTokens.BorderRed))
        assertEquals(Color(0xFFD31130), s.fromToken(ColorSchemeKeyTokens.IconRed))
        assertEquals(Color(0xFF7B0210), s.fromToken(ColorSchemeKeyTokens.TextRed))
        assertEquals(Color(0x330DB7AF), s.fromToken(ColorSchemeKeyTokens.BackgroundTeal))
        assertEquals(Color(0xFF08A3A3), s.fromToken(ColorSchemeKeyTokens.BorderTeal))
        assertEquals(Color(0xFF009688), s.fromToken(ColorSchemeKeyTokens.IconTeal))
        assertEquals(Color(0xFF083943), s.fromToken(ColorSchemeKeyTokens.TextTeal))
        assertEquals(Color(0x33E2A400), s.fromToken(ColorSchemeKeyTokens.BackgroundYellow))
        assertEquals(Color(0xFFC58600), s.fromToken(ColorSchemeKeyTokens.BorderYellow))
        assertEquals(Color(0xFFFBC02D), s.fromToken(ColorSchemeKeyTokens.IconYellow))
        assertEquals(Color(0xFF753F07), s.fromToken(ColorSchemeKeyTokens.TextYellow))
    }

    @Test
    fun fromTokenResolvesEveryDarkKey() {
        val s = darkColorScheme()
        assertEquals(Color(0xFF0171E3), s.fromToken(ColorSchemeKeyTokens.Accent))
        assertEquals(Color(0x3F0082FB), s.fromToken(ColorSchemeKeyTokens.AccentMuted))
        assertEquals(Color(0xFFFFFFFF), s.fromToken(ColorSchemeKeyTokens.OnAccent))
        assertEquals(Color(0x33DFE2E5), s.fromToken(ColorSchemeKeyTokens.Neutral))
        assertEquals(Color(0xFF1F1F22), s.fromToken(ColorSchemeKeyTokens.BackgroundSurface))
        assertEquals(Color(0xFF111112), s.fromToken(ColorSchemeKeyTokens.BackgroundBody))
        assertEquals(Color(0xFF1F1F22), s.fromToken(ColorSchemeKeyTokens.BackgroundCard))
        assertEquals(Color(0xFF28292C), s.fromToken(ColorSchemeKeyTokens.BackgroundPopover))
        assertEquals(Color(0x7F111112), s.fromToken(ColorSchemeKeyTokens.BackgroundMuted))
        assertEquals(Color(0xFFFFFFFF), s.fromToken(ColorSchemeKeyTokens.BackgroundInverted))
        assertEquals(Color(0xFFE3193B), s.fromToken(ColorSchemeKeyTokens.BackgroundErrorInverted))
        assertEquals(Color(0x99111112), s.fromToken(ColorSchemeKeyTokens.Overlay))
        assertEquals(Color(0x0CFFFFFF), s.fromToken(ColorSchemeKeyTokens.OverlayHover))
        assertEquals(Color(0x19FFFFFF), s.fromToken(ColorSchemeKeyTokens.OverlayPressed))
        assertEquals(Color(0xFFDFE2E5), s.fromToken(ColorSchemeKeyTokens.TextPrimary))
        assertEquals(Color(0xFFB0B5BB), s.fromToken(ColorSchemeKeyTokens.TextSecondary))
        assertEquals(Color(0xFF6F747C), s.fromToken(ColorSchemeKeyTokens.TextDisabled))
        assertEquals(Color(0xFF3E9EFB), s.fromToken(ColorSchemeKeyTokens.TextAccent))
        assertEquals(Color(0xFFFFFFFF), s.fromToken(ColorSchemeKeyTokens.OnDark))
        assertEquals(Color(0xFF000000), s.fromToken(ColorSchemeKeyTokens.OnLight))
        assertEquals(Color(0xFF2694FE), s.fromToken(ColorSchemeKeyTokens.IconAccent))
        assertEquals(Color(0xFFDFE2E5), s.fromToken(ColorSchemeKeyTokens.IconPrimary))
        assertEquals(Color(0xFFAAAFB5), s.fromToken(ColorSchemeKeyTokens.IconSecondary))
        assertEquals(Color(0xFF6F747C), s.fromToken(ColorSchemeKeyTokens.IconDisabled))
        assertEquals(Color(0xFF0064E0), s.fromToken(ColorSchemeKeyTokens.Info))
        assertEquals(Color(0x3F0082FB), s.fromToken(ColorSchemeKeyTokens.InfoMuted))
        assertEquals(Color(0xFFFFFFFF), s.fromToken(ColorSchemeKeyTokens.OnInfo))
        assertEquals(Color(0xFFAFD7FF), s.fromToken(ColorSchemeKeyTokens.TextInfo))
        assertEquals(Color(0xFFAFD7FF), s.fromToken(ColorSchemeKeyTokens.IconInfo))
        assertEquals(Color(0xFFAFD7FF), s.fromToken(ColorSchemeKeyTokens.BorderInfo))
        assertEquals(Color(0xFFAFD7FF), s.fromToken(ColorSchemeKeyTokens.OnInfoMuted))
        assertEquals(Color(0xFF0D8626), s.fromToken(ColorSchemeKeyTokens.Success))
        assertEquals(Color(0x3F0B991F), s.fromToken(ColorSchemeKeyTokens.SuccessMuted))
        assertEquals(Color(0xFFFFFFFF), s.fromToken(ColorSchemeKeyTokens.OnSuccess))
        assertEquals(Color(0xFFA5F690), s.fromToken(ColorSchemeKeyTokens.TextSuccess))
        assertEquals(Color(0xFFA5F690), s.fromToken(ColorSchemeKeyTokens.IconSuccess))
        assertEquals(Color(0xFFA5F690), s.fromToken(ColorSchemeKeyTokens.BorderSuccess))
        assertEquals(Color(0xFFA5F690), s.fromToken(ColorSchemeKeyTokens.OnSuccessMuted))
        assertEquals(Color(0xFFF5394F), s.fromToken(ColorSchemeKeyTokens.Error))
        assertEquals(Color(0x3FF5394F), s.fromToken(ColorSchemeKeyTokens.ErrorMuted))
        assertEquals(Color(0xFF0A1317), s.fromToken(ColorSchemeKeyTokens.OnError))
        assertEquals(Color(0xFFFFB2B8), s.fromToken(ColorSchemeKeyTokens.TextError))
        assertEquals(Color(0xFFFFB2B8), s.fromToken(ColorSchemeKeyTokens.IconError))
        assertEquals(Color(0xFFFFB2B8), s.fromToken(ColorSchemeKeyTokens.BorderError))
        assertEquals(Color(0xFFFFB2B8), s.fromToken(ColorSchemeKeyTokens.OnErrorMuted))
        assertEquals(Color(0xFFF2C00B), s.fromToken(ColorSchemeKeyTokens.Warning))
        assertEquals(Color(0x3FE2A400), s.fromToken(ColorSchemeKeyTokens.WarningMuted))
        assertEquals(Color(0xFF0A1317), s.fromToken(ColorSchemeKeyTokens.OnWarning))
        assertEquals(Color(0xFFFBCE03), s.fromToken(ColorSchemeKeyTokens.TextWarning))
        assertEquals(Color(0xFFFBCE03), s.fromToken(ColorSchemeKeyTokens.IconWarning))
        assertEquals(Color(0xFFFBCE03), s.fromToken(ColorSchemeKeyTokens.BorderWarning))
        assertEquals(Color(0xFFFBCE03), s.fromToken(ColorSchemeKeyTokens.OnWarningMuted))
        assertEquals(Color(0x19F2F4F6), s.fromToken(ColorSchemeKeyTokens.Border))
        assertEquals(Color(0xFF494D53), s.fromToken(ColorSchemeKeyTokens.BorderEmphasized))
        assertEquals(Color(0xFF666A70), s.fromToken(ColorSchemeKeyTokens.BorderControl))
        assertEquals(Color(0xFF5A5E66), s.fromToken(ColorSchemeKeyTokens.Skeleton))
        assertEquals(Color(0xFF5A5E66), s.fromToken(ColorSchemeKeyTokens.Track))
        assertEquals(Color(0x4D000000), s.fromToken(ColorSchemeKeyTokens.Shadow))
        assertEquals(Color(0xFFFFFFFF), s.fromToken(ColorSchemeKeyTokens.TintHover))
        assertEquals(Color(0x330171E3), s.fromToken(ColorSchemeKeyTokens.BackgroundBlue))
        assertEquals(Color(0xFF2694FE), s.fromToken(ColorSchemeKeyTokens.BorderBlue))
        assertEquals(Color(0xFF2694FE), s.fromToken(ColorSchemeKeyTokens.IconBlue))
        assertEquals(Color(0xFFAFD7FF), s.fromToken(ColorSchemeKeyTokens.TextBlue))
        assertEquals(Color(0x3303A7D7), s.fromToken(ColorSchemeKeyTokens.BackgroundCyan))
        assertEquals(Color(0xFF0171A4), s.fromToken(ColorSchemeKeyTokens.BorderCyan))
        assertEquals(Color(0xFF26C6DA), s.fromToken(ColorSchemeKeyTokens.IconCyan))
        assertEquals(Color(0xFFA1EEF9), s.fromToken(ColorSchemeKeyTokens.TextCyan))
        assertEquals(Color(0x4C666A72), s.fromToken(ColorSchemeKeyTokens.BackgroundGray))
        assertEquals(Color(0xFF748695), s.fromToken(ColorSchemeKeyTokens.BorderGray))
        assertEquals(Color(0xFFAAAFB5), s.fromToken(ColorSchemeKeyTokens.IconGray))
        assertEquals(Color(0xFFE7EAED), s.fromToken(ColorSchemeKeyTokens.TextGray))
        assertEquals(Color(0x3324BB5E), s.fromToken(ColorSchemeKeyTokens.BackgroundGreen))
        assertEquals(Color(0xFF0B991F), s.fromToken(ColorSchemeKeyTokens.BorderGreen))
        assertEquals(Color(0xFF26A756), s.fromToken(ColorSchemeKeyTokens.IconGreen))
        assertEquals(Color(0xFFA5F690), s.fromToken(ColorSchemeKeyTokens.TextGreen))
        assertEquals(Color(0x33F27902), s.fromToken(ColorSchemeKeyTokens.BackgroundOrange))
        assertEquals(Color(0xFFB34A01), s.fromToken(ColorSchemeKeyTokens.BorderOrange))
        assertEquals(Color(0xFFFB8C00), s.fromToken(ColorSchemeKeyTokens.IconOrange))
        assertEquals(Color(0xFFFDB876), s.fromToken(ColorSchemeKeyTokens.TextOrange))
        assertEquals(Color(0x33E638B3), s.fromToken(ColorSchemeKeyTokens.BackgroundPink))
        assertEquals(Color(0xFFC02294), s.fromToken(ColorSchemeKeyTokens.BorderPink))
        assertEquals(Color(0xFFEC407A), s.fromToken(ColorSchemeKeyTokens.IconPink))
        assertEquals(Color(0xFFFEADE3), s.fromToken(ColorSchemeKeyTokens.TextPink))
        assertEquals(Color(0x337952FF), s.fromToken(ColorSchemeKeyTokens.BackgroundPurple))
        assertEquals(Color(0xFF7340FE), s.fromToken(ColorSchemeKeyTokens.BorderPurple))
        assertEquals(Color(0xFF7952FF), s.fromToken(ColorSchemeKeyTokens.IconPurple))
        assertEquals(Color(0xFFB3B0FE), s.fromToken(ColorSchemeKeyTokens.TextPurple))
        assertEquals(Color(0x33E3193B), s.fromToken(ColorSchemeKeyTokens.BackgroundRed))
        assertEquals(Color(0xFFF5394F), s.fromToken(ColorSchemeKeyTokens.BorderRed))
        assertEquals(Color(0xFFE3193B), s.fromToken(ColorSchemeKeyTokens.IconRed))
        assertEquals(Color(0xFFFFB2B8), s.fromToken(ColorSchemeKeyTokens.TextRed))
        assertEquals(Color(0x330DB7AF), s.fromToken(ColorSchemeKeyTokens.BackgroundTeal))
        assertEquals(Color(0xFF08767D), s.fromToken(ColorSchemeKeyTokens.BorderTeal))
        assertEquals(Color(0xFF26A69A), s.fromToken(ColorSchemeKeyTokens.IconTeal))
        assertEquals(Color(0xFF40DCCD), s.fromToken(ColorSchemeKeyTokens.TextTeal))
        assertEquals(Color(0x33E2A400), s.fromToken(ColorSchemeKeyTokens.BackgroundYellow))
        assertEquals(Color(0xFFB47700), s.fromToken(ColorSchemeKeyTokens.BorderYellow))
        assertEquals(Color(0xFFFFEE58), s.fromToken(ColorSchemeKeyTokens.IconYellow))
        assertEquals(Color(0xFFFBCE03), s.fromToken(ColorSchemeKeyTokens.TextYellow))
    }

    // ── spacing / radius / sizes / motion ──────────────────────────────────

    @Test
    fun spacingTokensMatchTokensJs() {
        assertEquals(0.dp, SpacingTokens.spacing0)
        assertEquals(2.dp, SpacingTokens.spacing05)
        assertEquals(4.dp, SpacingTokens.spacing1)
        assertEquals(6.dp, SpacingTokens.spacing15)
        assertEquals(8.dp, SpacingTokens.spacing2)
        assertEquals(12.dp, SpacingTokens.spacing3)
        assertEquals(16.dp, SpacingTokens.spacing4)
        assertEquals(20.dp, SpacingTokens.spacing5)
        assertEquals(24.dp, SpacingTokens.spacing6)
        assertEquals(28.dp, SpacingTokens.spacing7)
        assertEquals(32.dp, SpacingTokens.spacing8)
        assertEquals(36.dp, SpacingTokens.spacing9)
        assertEquals(40.dp, SpacingTokens.spacing10)
        assertEquals(44.dp, SpacingTokens.spacing11)
        assertEquals(48.dp, SpacingTokens.spacing12)
        val sp = Spacing()
        assertEquals(4.dp, sp.spacing1)
        assertEquals(16.dp, sp.spacing4)
        assertEquals(48.dp, sp.spacing12)
    }

    @Test
    fun radiusTokensAndShapesMatchTokensJs() {
        assertEquals(0.dp, RadiusTokens.none)
        assertEquals(4.dp, RadiusTokens.inner)
        assertEquals(8.dp, RadiusTokens.element)
        assertEquals(12.dp, RadiusTokens.container)
        assertEquals(28.dp, RadiusTokens.page)
        assertEquals(12.dp, RadiusTokens.chat)
        assertEquals(9999.dp, RadiusTokens.full)
        assertEquals(2.dp, RadiusTokens.dataKey)
        val shapes = Shapes()
        val radii = shapes.radii
        assertEquals(0f, radii.none.x)
        assertEquals(4f, radii.inner.x)
        assertEquals(8f, radii.element.x)
        assertEquals(12f, radii.container.x)
        assertEquals(28f, radii.page.x)
        assertEquals(12f, radii.chat.x)
        assertEquals(2f, radii.dataKey.x)
        assertNotNull(shapes.element)
    }

    @Test
    fun sizeTokensMatchTokensJs() {
        assertEquals(28.dp, SizeTokens.elementSm)
        assertEquals(32.dp, SizeTokens.elementMd)
        assertEquals(36.dp, SizeTokens.elementLg)
        assertEquals(1.dp, SizeTokens.borderWidth)
        assertEquals(2.dp, FocusTokens.width)
        assertEquals(3.dp, FocusTokens.offset)
        val sizes = Sizes()
        assertEquals(28.dp, sizes.elementSm)
        assertEquals(32.dp, sizes.elementMd)
        assertEquals(36.dp, sizes.elementLg)
        assertEquals(1.dp, sizes.borderWidth)
        assertEquals(2.dp, sizes.focusWidth)
        assertEquals(3.dp, sizes.focusOffset)
    }

    @Test
    fun motionTokensMatchTokensJs() {
        assertEquals(130, MotionTokens.durationFastMin)
        assertEquals(175, MotionTokens.durationFast)
        assertEquals(230, MotionTokens.durationFastMax)
        assertEquals(310, MotionTokens.durationMediumMin)
        assertEquals(410, MotionTokens.durationMedium)
        assertEquals(550, MotionTokens.durationMediumMax)
        assertEquals(730, MotionTokens.durationSlowMin)
        assertEquals(975, MotionTokens.durationSlow)
        assertEquals(1300, MotionTokens.durationSlowMax)
        assertEquals(175, MotionTokens.durationExit)
        val m = MotionScheme()
        assertEquals(175, m.durationFast)
        assertEquals(410, m.durationMedium)
        assertEquals(975, m.durationSlow)
    }

    // ── type scale ──────────────────────────────────────────────────────────

    @Test
    fun typeScaleTokensMatchTokensJs() {
        val ts = TypeScaleTokens.TypeScale
        assertEquals(42, ts.display1.size)
        assertEquals(35, ts.display2.size)
        assertEquals(29, ts.display3.size)
        assertEquals(24, ts.heading1.size)
        assertEquals(20, ts.heading2.size)
        assertEquals(17, ts.heading3.size)
        assertEquals(14, ts.heading4.size)
        assertEquals(12, ts.heading5.size)
        assertEquals(10, ts.heading6.size)
        assertEquals(14, ts.body.size)
        assertEquals(17, ts.large.size)
        assertEquals(14, ts.label.size)
        assertEquals(14, ts.code.size)
        assertEquals(12, ts.supporting.size)
        assertEquals(400, TypeScaleTokens.FontWeights.NORMAL)
        assertEquals(500, TypeScaleTokens.FontWeights.MEDIUM)
        assertEquals(600, TypeScaleTokens.FontWeights.SEMIBOLD)
        assertEquals(700, TypeScaleTokens.FontWeights.BOLD)
    }

    @Test
    fun typographyResolvesTypeScale() {
        val t = Typography()
        assertEquals(42.sp, t.display1.fontSize)
        assertEquals(35.sp, t.display2.fontSize)
        assertEquals(29.sp, t.display3.fontSize)
        assertEquals(24.sp, t.heading1.fontSize)
        assertEquals(20.sp, t.heading2.fontSize)
        assertEquals(17.sp, t.heading3.fontSize)
        assertEquals(14.sp, t.heading4.fontSize)
        assertEquals(12.sp, t.heading5.fontSize)
        assertEquals(10.sp, t.heading6.fontSize)
        assertEquals(14.sp, t.body.fontSize)
        assertEquals(17.sp, t.large.fontSize)
        assertEquals(14.sp, t.label.fontSize)
        assertEquals(14.sp, t.code.fontSize)
        assertEquals(12.sp, t.supporting.fontSize)
        assertEquals(600, t.heading1.fontWeight?.weight)
        assertEquals(400, t.body.fontWeight?.weight)
        assertEquals(500, t.label.fontWeight?.weight)
        assertEquals(600, t.large.fontWeight?.weight)
        assertEquals(32.sp, t.heading1.lineHeight)
        assertEquals(44.sp, t.display2.lineHeight)
        assertEquals(20.sp, t.body.lineHeight)
        val expectedLineHeightStyle = LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Center,
            trim = LineHeightStyle.Trim.None,
        )
        // every style resolves a rounded line height above its font size with centered half-leading
        for (style in listOf(
            t.display1, t.display2, t.display3, t.heading1, t.heading2, t.heading3,
            t.heading4, t.heading5, t.heading6, t.body, t.large, t.label, t.code, t.supporting,
        )) {
            assertNotNull(style.lineHeight)
            assert(style.lineHeight == TextUnit.Unspecified || style.lineHeight > style.fontSize)
            assertEquals(expectedLineHeightStyle, style.lineHeightStyle)
        }
    }

    @Test
    fun textLineHeightMatchesTypeScale() = runComposeUiTest {
        setContent {
            C5Theme {
                androidx.compose.foundation.layout.Column {
                    Text("Hello")
                    Text("Heading", style = C5Theme.typography.heading1)
                }
            }
        }
        val bodyBounds = onNodeWithText("Hello").getUnclippedBoundsInRoot()
        val headingBounds = onNodeWithText("Heading").getUnclippedBoundsInRoot()
        assertEquals(20.dp, bodyBounds.bottom - bodyBounds.top)
        assertEquals(32.dp, headingBounds.bottom - headingBounds.top)
    }

    @Test
    fun c5ThemeUsesEmbeddedInterAndJetBrainsMono() = runComposeUiTest {
        var bodyFamily: FontFamily? = null
        var codeFamily: FontFamily? = null
        var labelFamily: FontFamily? = null
        var expectedInter: FontFamily? = null
        var expectedMono: FontFamily? = null
        setContent {
            val interRegular = Font(Res.font.inter_regular, FontWeight(400))
            val interMedium = Font(Res.font.inter_medium, FontWeight(500))
            val interSemiBold = Font(Res.font.inter_semibold, FontWeight(600))
            val interBold = Font(Res.font.inter_bold, FontWeight(700))
            val monoRegular = Font(Res.font.jetbrains_mono_regular, FontWeight(400))
            expectedInter = FontFamily(interRegular, interMedium, interSemiBold, interBold)
            expectedMono = FontFamily(monoRegular)
            C5Theme {
                bodyFamily = C5Theme.typography.body.fontFamily
                codeFamily = C5Theme.typography.code.fontFamily
                labelFamily = C5Theme.typography.label.fontFamily
            }
        }
        waitForIdle()
        assertNotEquals(FontFamily.SansSerif, bodyFamily)
        assertNotEquals(FontFamily.Monospace, codeFamily)
        assertEquals(expectedInter, bodyFamily)
        assertEquals(expectedInter, labelFamily)
        assertEquals(expectedMono, codeFamily)
    }

    // ── elevation ───────────────────────────────────────────────────────────

    @Test
    fun elevationTokensMatchTokensJs() {
        val e = Elevation.light()
        assertEquals(2, e.layers(io.c5s.astryx.ElevationLevel.Low).size)
        assertEquals(0.dp, e.layers(io.c5s.astryx.ElevationLevel.Low)[0].offsetX)
        assertEquals(1.dp, e.layers(io.c5s.astryx.ElevationLevel.Low)[0].offsetY)
        assertEquals(1.dp, e.layers(io.c5s.astryx.ElevationLevel.Low)[0].blur)
        assertEquals(0.dp, e.layers(io.c5s.astryx.ElevationLevel.High)[1].offsetX)
        assertEquals(8.dp, e.layers(io.c5s.astryx.ElevationLevel.High)[1].offsetY)
        assertEquals(24.dp, e.layers(io.c5s.astryx.ElevationLevel.High)[1].blur)
        assertEquals(0, e.layers(io.c5s.astryx.ElevationLevel.None).size)
        assertEquals(Color(0x26053659), e.insetHover)
        assertEquals(Color(0x800171E3), e.insetSelected)
        assertEquals(Color(0x4D26A756), e.insetSuccess)
        assertEquals(Color(0x4DE2A400), e.insetWarning)
        assertEquals(Color(0x4DE3193B), e.insetError)
        val d = Elevation.dark()
        assertEquals(Color(0x33DFE2E5), d.insetHover)
        assertEquals(ElevationTokens.lowDark[0].color, d.layers(io.c5s.astryx.ElevationLevel.Low)[0].color)
    }

    // ── C5Theme provisioning ────────────────────────────────────────────────

    @Test
    fun c5ThemeProvidesAllSubsystems() = runComposeUiTest {
        var scheme: ColorScheme? = null
        var typo: Typography? = null
        var shapes: Shapes? = null
        var spacing: Spacing? = null
        var sizes: Sizes? = null
        var elevation: Elevation? = null
        var motion: MotionScheme? = null
        setContent {
            C5Theme {
                scheme = C5Theme.colorScheme
                typo = C5Theme.typography
                shapes = C5Theme.shapes
                spacing = C5Theme.spacing
                sizes = C5Theme.sizes
                elevation = C5Theme.elevation
                motion = C5Theme.motionScheme
            }
        }
        assertEquals(lightColorScheme(), scheme)
        assertEquals(14.sp, typo?.body?.fontSize)
        assertNotNull(shapes?.element)
        assertEquals(16.dp, spacing?.spacing4)
        assertEquals(32.dp, sizes?.elementMd)
        assertNotNull(elevation)
        assertNotNull(motion)
    }

    @Test
    fun c5ThemeSwitchesToDarkScheme() = runComposeUiTest {
        var scheme: ColorScheme? = null
        var elevation: Elevation? = null
        setContent {
            C5Theme(colorScheme = darkColorScheme()) {
                scheme = C5Theme.colorScheme
                elevation = C5Theme.elevation
            }
        }
        assertEquals(darkColorScheme(), scheme)
        assertEquals(Elevation.dark(), elevation)
    }

    @Test
    fun nestedThemeOverridesEnclosingScheme() = runComposeUiTest {
        var inner: ColorScheme? = null
        setContent {
            C5Theme {
                C5Theme(colorScheme = darkColorScheme()) {
                    inner = C5Theme.colorScheme
                }
            }
        }
        assertEquals(darkColorScheme(), inner)
    }

    // ── typography / shape key tokens ──────────────────────────────────────

    @Test
    fun typographyKeyTokensResolve() {
        val t = Typography()
        val expected = listOf(
            t.display1, t.display2, t.display3,
            t.heading1, t.heading2, t.heading3, t.heading4, t.heading5, t.heading6,
            t.body, t.large, t.label, t.code, t.supporting,
        )
        val keys = listOf(
            TypographyKeyTokens.Display1, TypographyKeyTokens.Display2, TypographyKeyTokens.Display3,
            TypographyKeyTokens.Heading1, TypographyKeyTokens.Heading2, TypographyKeyTokens.Heading3,
            TypographyKeyTokens.Heading4, TypographyKeyTokens.Heading5, TypographyKeyTokens.Heading6,
            TypographyKeyTokens.Body, TypographyKeyTokens.Large, TypographyKeyTokens.Label,
            TypographyKeyTokens.Code, TypographyKeyTokens.Supporting,
        )
        keys.forEachIndexed { i, key -> assertEquals(expected[i], t.fromToken(key)) }
        runComposeUiTest {
            var theme: Typography? = null
            var resolved: List<TextStyle> = emptyList()
            setContent {
                C5Theme {
                    theme = C5Theme.typography
                    resolved = keys.map { it.value }
                }
            }
            val themed = theme!!
            val expectedThemed = listOf(
                themed.display1, themed.display2, themed.display3,
                themed.heading1, themed.heading2, themed.heading3, themed.heading4,
                themed.heading5, themed.heading6, themed.body, themed.large, themed.label,
                themed.code, themed.supporting,
            )
            assertEquals(expectedThemed, resolved)
        }
    }

    @Test
    fun shapeKeyTokensResolve() {
        val s = Shapes()
        val expected = listOf(s.none, s.inner, s.element, s.container, s.page, s.chat, s.full, s.dataKey)
        val keys = listOf(
            ShapeKeyTokens.None, ShapeKeyTokens.Inner, ShapeKeyTokens.Element, ShapeKeyTokens.Container,
            ShapeKeyTokens.Page, ShapeKeyTokens.Chat, ShapeKeyTokens.Full, ShapeKeyTokens.DataKey,
        )
        keys.forEachIndexed { i, key -> assertEquals(expected[i], s.fromToken(key)) }
        runComposeUiTest {
            var resolved: List<Shape> = emptyList()
            setContent {
                C5Theme {
                    resolved = keys.map { it.value }
                }
            }
            assertEquals(expected, resolved)
        }
    }
}
