package io.c5s.astryx

import androidx.compose.foundation.LocalIndication
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/**
 * The c5sastryx theme: provides the Astryx design system to its subtree, exactly the way
 * `MaterialTheme` provides Material 3.
 *
 * All values may be set; anything unset inherits from the enclosing [C5Theme] or falls back to
 * the Astryx defaults. When [elevation] is null it is derived from [colorScheme] (light or dark
 * shadow set), so switching schemes with [lightColorScheme]/[darkColorScheme] is enough.
 *
 * @param colorScheme the Astryx semantic colors for this hierarchy
 * @param typography the Astryx type scale
 * @param shapes the Astryx radius scale as shapes
 * @param spacing the Astryx spacing steps
 * @param sizes control heights, border width and focus-ring geometry
 * @param elevation shadow layers + inset state rings; null derives from [colorScheme]
 * @param motionScheme durations and easing curves
 * @param content the content inheriting this theme
 */
@Composable
public fun C5Theme(
    colorScheme: ColorScheme = LocalColorScheme.current,
    typography: Typography? = null,
    shapes: Shapes = LocalShapes.current,
    spacing: Spacing = LocalSpacing.current,
    sizes: Sizes = LocalSizes.current,
    elevation: Elevation? = null,
    motionScheme: MotionScheme = LocalMotionScheme.current,
    content: @Composable () -> Unit,
) {
    val defaultTypography = rememberDefaultTypography()
    val resolvedTypography = typography ?: LocalTypography.current ?: defaultTypography
    val resolvedElevation = elevation
        ?: if (colorScheme == darkColorScheme()) Elevation.dark() else Elevation.light()
    val indication = C5OverlayIndication(
        hoverColor = colorScheme.overlayHover,
        pressedColor = colorScheme.overlayPressed,
        focusColor = colorScheme.accent,
        focusWidth = sizes.focusWidth,
        focusOffset = sizes.focusOffset,
        shape = shapes.element,
    )
    CompositionLocalProvider(
        LocalColorScheme provides colorScheme,
        LocalTypography provides resolvedTypography,
        LocalShapes provides shapes,
        LocalSpacing provides spacing,
        LocalSizes provides sizes,
        LocalElevation provides resolvedElevation,
        LocalMotionScheme provides motionScheme,
        LocalIndication provides indication,
        LocalContentColor provides colorScheme.textPrimary,
    ) {
        ProvideTextStyle(value = resolvedTypography.body, content = content)
    }
}

/**
 * Accessors for the current theme values at the call site's position in the hierarchy — the
 * c5sastryx twin of `MaterialTheme.colorScheme` and friends.
 */
public object C5Theme {

    /** The current [ColorScheme]. */
    public val colorScheme: ColorScheme
        @Composable @ReadOnlyComposable get() = LocalColorScheme.current

    /** The current [Typography]. */
    public val typography: Typography
        @Composable @ReadOnlyComposable get() = LocalTypography.current ?: Typography()

    /** The current [Shapes]. */
    public val shapes: Shapes
        @Composable @ReadOnlyComposable get() = LocalShapes.current

    /** The current [Spacing]. */
    public val spacing: Spacing
        @Composable @ReadOnlyComposable get() = LocalSpacing.current

    /** The current [Sizes]. */
    public val sizes: Sizes
        @Composable @ReadOnlyComposable get() = LocalSizes.current

    /** The current [Elevation]. */
    public val elevation: Elevation
        @Composable @ReadOnlyComposable get() = LocalElevation.current

    /** The current [MotionScheme]. */
    public val motionScheme: MotionScheme
        @Composable @ReadOnlyComposable get() = LocalMotionScheme.current
}
