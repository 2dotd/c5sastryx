package io.c5s.astryx.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.c5s.astryx.C5Theme
import io.c5s.astryx.ElevationLevel
import io.c5s.astryx.Spacing
import io.c5s.astryx.Surface
import io.c5s.astryx.Text
import io.c5s.astryx.c5Elevation

/** Foundation page: every theme subsystem rendered from the live [C5Theme]. */
@Composable
public fun FoundationPage() {
    PageScaffold(title = "Foundation") {
        ColorSection()
        TypographySection()
        RadiusSection()
        SpacingSection()
        SizeSection()
        ElevationSection()
        MotionSection()
    }
}

@Composable
private fun ColorSection() {
    val scheme = C5Theme.colorScheme
    CatalogSection(title = "Color scheme") {
        CatalogCardRow {
            ComponentCard(annotation = "brand & surface") {
                SwatchRow("accent", scheme.accent)
                SwatchRow("accentMuted", scheme.accentMuted)
                SwatchRow("onAccent", scheme.onAccent)
                SwatchRow("neutral", scheme.neutral)
                SwatchRow("backgroundSurface", scheme.backgroundSurface)
                SwatchRow("backgroundBody", scheme.backgroundBody)
                SwatchRow("backgroundCard", scheme.backgroundCard)
                SwatchRow("backgroundPopover", scheme.backgroundPopover)
                SwatchRow("backgroundMuted", scheme.backgroundMuted)
                SwatchRow("backgroundInverted", scheme.backgroundInverted)
                SwatchRow("backgroundErrorInverted", scheme.backgroundErrorInverted)
            }
            ComponentCard(annotation = "overlay & tint") {
                SwatchRow("overlay", scheme.overlay)
                SwatchRow("overlayHover", scheme.overlayHover)
                SwatchRow("overlayPressed", scheme.overlayPressed)
                SwatchRow("tintHover", scheme.tintHover)
            }
            ComponentCard(annotation = "text & icon") {
                SwatchRow("textPrimary", scheme.textPrimary)
                SwatchRow("textSecondary", scheme.textSecondary)
                SwatchRow("textDisabled", scheme.textDisabled)
                SwatchRow("textAccent", scheme.textAccent)
                SwatchRow("onDark", scheme.onDark)
                SwatchRow("onLight", scheme.onLight)
                SwatchRow("iconAccent", scheme.iconAccent)
                SwatchRow("iconPrimary", scheme.iconPrimary)
                SwatchRow("iconSecondary", scheme.iconSecondary)
                SwatchRow("iconDisabled", scheme.iconDisabled)
            }
            ComponentCard(annotation = "status — info") {
                SwatchRow("info", scheme.info)
                SwatchRow("infoMuted", scheme.infoMuted)
                SwatchRow("onInfo", scheme.onInfo)
                SwatchRow("textInfo", scheme.textInfo)
                SwatchRow("iconInfo", scheme.iconInfo)
                SwatchRow("borderInfo", scheme.borderInfo)
                SwatchRow("onInfoMuted", scheme.onInfoMuted)
            }
            ComponentCard(annotation = "status — success") {
                SwatchRow("success", scheme.success)
                SwatchRow("successMuted", scheme.successMuted)
                SwatchRow("onSuccess", scheme.onSuccess)
                SwatchRow("textSuccess", scheme.textSuccess)
                SwatchRow("iconSuccess", scheme.iconSuccess)
                SwatchRow("borderSuccess", scheme.borderSuccess)
                SwatchRow("onSuccessMuted", scheme.onSuccessMuted)
            }
            ComponentCard(annotation = "status — error") {
                SwatchRow("error", scheme.error)
                SwatchRow("errorMuted", scheme.errorMuted)
                SwatchRow("onError", scheme.onError)
                SwatchRow("textError", scheme.textError)
                SwatchRow("iconError", scheme.iconError)
                SwatchRow("borderError", scheme.borderError)
                SwatchRow("onErrorMuted", scheme.onErrorMuted)
            }
            ComponentCard(annotation = "status — warning") {
                SwatchRow("warning", scheme.warning)
                SwatchRow("warningMuted", scheme.warningMuted)
                SwatchRow("onWarning", scheme.onWarning)
                SwatchRow("textWarning", scheme.textWarning)
                SwatchRow("iconWarning", scheme.iconWarning)
                SwatchRow("borderWarning", scheme.borderWarning)
                SwatchRow("onWarningMuted", scheme.onWarningMuted)
            }
            ComponentCard(annotation = "border & track") {
                SwatchRow("border", scheme.border)
                SwatchRow("borderEmphasized", scheme.borderEmphasized)
                SwatchRow("borderControl", scheme.borderControl)
                SwatchRow("skeleton", scheme.skeleton)
                SwatchRow("track", scheme.track)
                SwatchRow("shadow", scheme.shadow)
            }
            ColorFamilyCard(
                name = "blue",
                background = scheme.backgroundBlue,
                border = scheme.borderBlue,
                icon = scheme.iconBlue,
                text = scheme.textBlue,
            )
            ColorFamilyCard(
                name = "cyan",
                background = scheme.backgroundCyan,
                border = scheme.borderCyan,
                icon = scheme.iconCyan,
                text = scheme.textCyan,
            )
            ColorFamilyCard(
                name = "gray",
                background = scheme.backgroundGray,
                border = scheme.borderGray,
                icon = scheme.iconGray,
                text = scheme.textGray,
            )
            ColorFamilyCard(
                name = "green",
                background = scheme.backgroundGreen,
                border = scheme.borderGreen,
                icon = scheme.iconGreen,
                text = scheme.textGreen,
            )
            ColorFamilyCard(
                name = "orange",
                background = scheme.backgroundOrange,
                border = scheme.borderOrange,
                icon = scheme.iconOrange,
                text = scheme.textOrange,
            )
            ColorFamilyCard(
                name = "pink",
                background = scheme.backgroundPink,
                border = scheme.borderPink,
                icon = scheme.iconPink,
                text = scheme.textPink,
            )
            ColorFamilyCard(
                name = "purple",
                background = scheme.backgroundPurple,
                border = scheme.borderPurple,
                icon = scheme.iconPurple,
                text = scheme.textPurple,
            )
            ColorFamilyCard(
                name = "red",
                background = scheme.backgroundRed,
                border = scheme.borderRed,
                icon = scheme.iconRed,
                text = scheme.textRed,
            )
            ColorFamilyCard(
                name = "teal",
                background = scheme.backgroundTeal,
                border = scheme.borderTeal,
                icon = scheme.iconTeal,
                text = scheme.textTeal,
            )
            ColorFamilyCard(
                name = "yellow",
                background = scheme.backgroundYellow,
                border = scheme.borderYellow,
                icon = scheme.iconYellow,
                text = scheme.textYellow,
            )
        }
    }
}

@Composable
private fun ColorFamilyCard(
    name: String,
    background: Color,
    border: Color,
    icon: Color,
    text: Color,
) {
    ComponentCard(annotation = "color — $name") {
        SwatchRow("background${name.replaceFirstChar { it.uppercase() }}", background)
        SwatchRow("border${name.replaceFirstChar { it.uppercase() }}", border)
        SwatchRow("icon${name.replaceFirstChar { it.uppercase() }}", icon)
        SwatchRow("text${name.replaceFirstChar { it.uppercase() }}", text)
    }
}

@Composable
private fun SwatchRow(name: String, color: Color) {
    val spacing = C5Theme.spacing
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.spacing2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val shape = C5Theme.shapes.inner
        Box(
            Modifier
                .size(24.dp)
                .background(color, shape)
                .border(BorderStroke(C5Theme.sizes.borderWidth, C5Theme.colorScheme.border), shape),
        )
        Column {
            Text(
                text = name,
                style = C5Theme.typography.supporting.copy(fontWeight = FontWeight.Medium),
                color = C5Theme.colorScheme.textPrimary,
            )
            Text(
                text = color.toHex(),
                style = C5Theme.typography.supporting,
                color = C5Theme.colorScheme.textSecondary,
            )
        }
    }
}

private fun Color.toHex(): String =
    "#" + toArgb().toUInt().toString(16).padStart(8, '0').uppercase()

@Composable
private fun TypographySection() {
    val typo = C5Theme.typography
    CatalogSection(title = "Type scale") {
        CatalogCardRow {
            ComponentCard(annotation = "display & heading") {
                TypeRow("display1", typo.display1)
                TypeRow("display2", typo.display2)
                TypeRow("display3", typo.display3)
                TypeRow("heading1", typo.heading1)
                TypeRow("heading2", typo.heading2)
                TypeRow("heading3", typo.heading3)
                TypeRow("heading4", typo.heading4)
                TypeRow("heading5", typo.heading5)
                TypeRow("heading6", typo.heading6)
            }
            ComponentCard(annotation = "body & supporting") {
                TypeRow("body", typo.body)
                TypeRow("large", typo.large)
                TypeRow("label", typo.label)
                TypeRow("supporting", typo.supporting)
                TypeRow("code", typo.code)
            }
        }
    }
}

@Composable
private fun TypeRow(name: String, style: TextStyle) {
    val spacing = C5Theme.spacing
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.spacing2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Aa",
            style = style,
            color = C5Theme.colorScheme.textPrimary,
            modifier = Modifier.width(64.dp),
        )
        Column {
            Text(
                text = name,
                style = C5Theme.typography.supporting.copy(fontWeight = FontWeight.Medium),
                color = C5Theme.colorScheme.textPrimary,
            )
            Text(
                text = "${style.fontSize.value.toInt()}sp / w${style.fontWeight?.weight ?: 400} / lh ${style.lineHeight.value.toInt()}sp",
                style = C5Theme.typography.supporting,
                color = C5Theme.colorScheme.textSecondary,
            )
        }
    }
}

@Composable
private fun RadiusSection() {
    val shapes = C5Theme.shapes
    val radii = shapes.radii
    CatalogSection(title = "Radius") {
        CatalogCardRow {
            ComponentCard(annotation = "semantic levels") {
                RadiusRow("none", shapes.none, radiusLabel(radii.none.x))
                RadiusRow("inner", shapes.inner, radiusLabel(radii.inner.x))
                RadiusRow("element", shapes.element, radiusLabel(radii.element.x))
                RadiusRow("container", shapes.container, radiusLabel(radii.container.x))
                RadiusRow("page", shapes.page, radiusLabel(radii.page.x))
                RadiusRow("chat", shapes.chat, radiusLabel(radii.chat.x))
                RadiusRow("dataKey", shapes.dataKey, radiusLabel(radii.dataKey.x))
                RadiusRow("full", shapes.full, "pill")
            }
        }
    }
}

private fun radiusLabel(radius: Float): String = "${radius.toInt()}dp"

private fun dpLabel(value: Dp): String {
    val v = value.value
    return if (v == v.toInt().toFloat()) "${v.toInt()}dp" else "${v}dp"
}

@Composable
private fun RadiusRow(name: String, shape: Shape, label: String) {
    val spacing = C5Theme.spacing
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.spacing2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(48.dp)
                .background(C5Theme.colorScheme.accentMuted, shape),
        )
        Column {
            Text(
                text = name,
                style = C5Theme.typography.supporting.copy(fontWeight = FontWeight.Medium),
                color = C5Theme.colorScheme.textPrimary,
            )
            Text(
                text = label,
                style = C5Theme.typography.supporting,
                color = C5Theme.colorScheme.textSecondary,
            )
        }
    }
}

@Composable
private fun SpacingSection() {
    val spacing = C5Theme.spacing
    CatalogSection(title = "Spacing") {
        CatalogCardRow {
            ComponentCard(annotation = "spacing0 … spacing12") {
                spacing.entriesRow().forEach { (name, value) ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing.spacing2),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .width(value)
                                .height(spacing.spacing3)
                                .background(C5Theme.colorScheme.accent),
                        )
                        Text(
                            text = "$name = ${dpLabel(value)}",
                            style = C5Theme.typography.supporting,
                            color = C5Theme.colorScheme.textPrimary,
                        )
                    }
                }
            }
        }
    }
}

private fun Spacing.entriesRow(): List<Pair<String, Dp>> = listOf(
    "spacing0" to spacing0,
    "spacing05" to spacing05,
    "spacing1" to spacing1,
    "spacing15" to spacing15,
    "spacing2" to spacing2,
    "spacing3" to spacing3,
    "spacing4" to spacing4,
    "spacing5" to spacing5,
    "spacing6" to spacing6,
    "spacing7" to spacing7,
    "spacing8" to spacing8,
    "spacing9" to spacing9,
    "spacing10" to spacing10,
    "spacing11" to spacing11,
    "spacing12" to spacing12,
)

@Composable
private fun SizeSection() {
    val sizes = C5Theme.sizes
    CatalogSection(title = "Sizes") {
        CatalogCardRow {
            ComponentCard(annotation = "control heights, border & focus") {
                SizeRow("elementSm", sizes.elementSm)
                SizeRow("elementMd", sizes.elementMd)
                SizeRow("elementLg", sizes.elementLg)
                SizeRow("borderWidth", sizes.borderWidth)
                SizeRow("focusWidth", sizes.focusWidth)
                SizeRow("focusOffset", sizes.focusOffset)
            }
        }
    }
}

@Composable
private fun SizeRow(name: String, size: Dp) {
    val spacing = C5Theme.spacing
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.spacing2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(64.dp)
                .height(size)
                .background(C5Theme.colorScheme.accentMuted, C5Theme.shapes.element),
        )
        Text(
            text = "$name = ${dpLabel(size)}",
            style = C5Theme.typography.supporting,
            color = C5Theme.colorScheme.textPrimary,
        )
    }
}

@Composable
private fun ElevationSection() {
    val elevation = C5Theme.elevation
    CatalogSection(title = "Elevation") {
        CatalogCardRow {
            ComponentCard(annotation = "shadow levels") {
                ElevationLevel.entries.forEach { level ->
                    ElevationRow(level = level, layerCount = elevation.layers(level).size)
                }
            }
            ComponentCard(annotation = "inset state rings") {
                RingRow("insetHover", elevation.insetHover)
                RingRow("insetSelected", elevation.insetSelected)
                RingRow("insetSuccess", elevation.insetSuccess)
                RingRow("insetWarning", elevation.insetWarning)
                RingRow("insetError", elevation.insetError)
            }
        }
    }
}

@Composable
private fun ElevationRow(level: ElevationLevel, layerCount: Int) {
    val spacing = C5Theme.spacing
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.spacing3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier
                .size(width = 64.dp, height = 32.dp)
                .c5Elevation(level, C5Theme.shapes.element),
            shape = C5Theme.shapes.element,
            color = C5Theme.colorScheme.backgroundCard,
            border = BorderStroke(C5Theme.sizes.borderWidth, C5Theme.colorScheme.border),
        ) {}
        Text(
            text = "${level.name} — $layerCount layer(s)",
            style = C5Theme.typography.supporting,
            color = C5Theme.colorScheme.textPrimary,
        )
    }
}

@Composable
private fun RingRow(name: String, color: Color) {
    val spacing = C5Theme.spacing
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.spacing2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val shape = C5Theme.shapes.full
        Box(
            Modifier
                .size(24.dp)
                .background(color, shape)
                .border(BorderStroke(C5Theme.sizes.borderWidth, C5Theme.colorScheme.border), shape),
        )
        Text(
            text = name,
            style = C5Theme.typography.supporting,
            color = C5Theme.colorScheme.textPrimary,
        )
    }
}

@Composable
private fun MotionSection() {
    val motion = C5Theme.motionScheme
    CatalogSection(title = "Motion") {
        CatalogCardRow {
            ComponentCard(annotation = "duration bands (ms)") {
                MotionRow("fast", motion.durationFastMin, motion.durationFast, motion.durationFastMax)
                MotionRow("medium", motion.durationMediumMin, motion.durationMedium, motion.durationMediumMax)
                MotionRow("slow", motion.durationSlowMin, motion.durationSlow, motion.durationSlowMax)
                MotionRow("exit", motion.durationExit, motion.durationExit, motion.durationExit)
            }
            ComponentCard(annotation = "easing") {
                MotionText("easeStandard", "cubic-bezier(0.24, 1, 0.4, 1)")
                MotionText("easeEntrance", "cubic-bezier(0.24, 1, 0.4, 1)")
                MotionText("easeMove", "cubic-bezier(0.24, 1, 0.4, 1)")
                MotionText("easeExit", "cubic-bezier(0.3, 0, 0.6, 0.6)")
            }
        }
    }
}

@Composable
private fun MotionRow(name: String, min: Int, base: Int, max: Int) {
    Text(
        text = "$name: $min / $base / $max ms",
        style = C5Theme.typography.supporting,
        color = C5Theme.colorScheme.textPrimary,
    )
}

@Composable
private fun MotionText(name: String, curve: String) {
    Column {
        Text(
            text = name,
            style = C5Theme.typography.supporting.copy(fontWeight = FontWeight.Medium),
            color = C5Theme.colorScheme.textPrimary,
        )
        Text(
            text = curve,
            style = C5Theme.typography.code,
            color = C5Theme.colorScheme.textSecondary,
        )
    }
}
