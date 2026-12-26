package io.c5s.astryx.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * The built-in c5sastryx icon set — 23 glyphs on a 24×24 viewport, matching the Astryx default
 * icon registry (1.5px round stroke; status glyphs are solid fills with even-odd cutouts).
 *
 * Every icon is a single-color vector meant to be tinted by [io.c5s.astryx.Icon] through
 * `LocalContentColor`, so the same glyph works in light and dark schemes.
 */
public object C5Icons {
    public val Close: ImageVector by lazy {
        strokeIcon("C5Icons.Close", "M6 6l12 12M6 18L18 6")
    }

    public val Check: ImageVector by lazy {
        strokeIcon("C5Icons.Check", "M5 13l4 4L19 7")
    }

    public val ChevronLeft: ImageVector by lazy {
        strokeIcon("C5Icons.ChevronLeft", "M15 6l-6 6 6 6")
    }

    public val ChevronRight: ImageVector by lazy {
        strokeIcon("C5Icons.ChevronRight", "M9 6l6 6-6 6")
    }

    public val ChevronUp: ImageVector by lazy {
        strokeIcon("C5Icons.ChevronUp", "M6 15l6-6 6 6")
    }

    public val ChevronDown: ImageVector by lazy {
        strokeIcon("C5Icons.ChevronDown", "M6 9l6 6 6-6")
    }

    public val More: ImageVector by lazy {
        solidIcon(
            "C5Icons.More",
            "M5 10.5a1.5 1.5 0 1 0 0 3a1.5 1.5 0 1 0 0-3z" +
                "M12 10.5a1.5 1.5 0 1 0 0 3a1.5 1.5 0 1 0 0-3z" +
                "M19 10.5a1.5 1.5 0 1 0 0 3a1.5 1.5 0 1 0 0-3z",
        )
    }

    public val Search: ImageVector by lazy {
        strokeIcon(
            "C5Icons.Search",
            "M11 3a8 8 0 1 0 0 16a8 8 0 1 0 0-16z",
            "M21 21l-4.35-4.35",
        )
    }

    public val Plus: ImageVector by lazy {
        strokeIcon("C5Icons.Plus", "M12 5v14M5 12h14")
    }

    public val Minus: ImageVector by lazy {
        strokeIcon("C5Icons.Minus", "M5 12h14")
    }

    public val Calendar: ImageVector by lazy {
        strokeIcon(
            "C5Icons.Calendar",
            "M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z",
            "M16 2v4M8 2v4M3 10h18",
        )
    }

    public val Info: ImageVector by lazy {
        solidIcon(
            "C5Icons.Info",
            "M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18z" +
                "M12 7a1 1 0 1 0 0 2a1 1 0 1 0 0-2z" +
                "M11.25 10.75a.75 .75 0 0 1 1.5 0v5.5a.75 .75 0 0 1-1.5 0z",
            fillType = PathFillType.EvenOdd,
        )
    }

    public val Warning: ImageVector by lazy {
        solidIcon(
            "C5Icons.Warning",
            "M10.29 3.86L2.07 19.05A2 2 0 0 0 3.78 22h16.44a2 2 0 0 0 1.71-2.95L13.71 3.86a2 2 0 0 0-3.42 0z" +
                "M12 9a.75 .75 0 0 1 .75 .75v4.5a.75 .75 0 0 1-1.5 0v-4.5A.75 .75 0 0 1 12 9z" +
                "M12 16a1 1 0 1 0 0 2a1 1 0 1 0 0-2z",
            fillType = PathFillType.EvenOdd,
        )
    }

    public val Error: ImageVector by lazy {
        solidIcon(
            "C5Icons.Error",
            "M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18z" +
                "M9.53 8.47a.75 .75 0 0 0-1.06 1.06L10.94 12l-2.47 2.47a.75 .75 0 1 0 1.06 1.06L12 13.06l2.47 2.47a.75 .75 0 1 0 1.06-1.06L13.06 12l2.47-2.47a.75 .75 0 0 0-1.06-1.06L12 10.94l-2.47-2.47z",
            fillType = PathFillType.EvenOdd,
        )
    }

    public val Success: ImageVector by lazy {
        solidIcon(
            "C5Icons.Success",
            "M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18z" +
                "M16.06 9.56a.75 .75 0 0 0-1.12-1l-3.94 4.4-1.94-1.94a.75 .75 0 0 0-1.06 1.06l2.5 2.5a.75 .75 0 0 0 1.09-.03l4.47-5z",
            fillType = PathFillType.EvenOdd,
        )
    }

    public val Clock: ImageVector by lazy {
        strokeIcon(
            "C5Icons.Clock",
            "M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18z",
            "M12 7v5l3 3",
        )
    }

    public val Upload: ImageVector by lazy {
        strokeIcon(
            "C5Icons.Upload",
            "M12 16V4m0 0L7 9m5-5l5 5M4 15v4a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-4",
        )
    }

    public val ArrowUp: ImageVector by lazy {
        strokeIcon("C5Icons.ArrowUp", "M12 19V5m0 0l-7 7m7-7l7 7")
    }

    public val ArrowDown: ImageVector by lazy {
        strokeIcon("C5Icons.ArrowDown", "M12 5v14m0 0l7-7m-7 7l-7-7")
    }

    public val Eye: ImageVector by lazy {
        strokeIcon(
            "C5Icons.Eye",
            "M2.036 12.322a1.012 1.012 0 0 1 0-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z",
            "M15 12a3 3 0 1 1-6 0a3 3 0 0 1 6 0z",
        )
    }

    public val EyeOff: ImageVector by lazy {
        strokeIcon(
            "C5Icons.EyeOff",
            "M3.98 8.223A10.477 10.477 0 0 0 1.934 12c1.292 4.338 5.31 7.5 10.066 7.5.993 0 1.953-.138 2.863-.395" +
                "M6.228 6.228A10.45 10.45 0 0 1 12 4.5c4.756 0 8.773 3.162 10.065 7.498a10.523 10.523 0 0 1-4.293 5.774" +
                "M6.228 6.228L3 3m3.228 3.228l3.65 3.65m7.894 7.894L21 21m-3.228-3.228l-3.65-3.65m0 0a3 3 0 1 0-4.243-4.243m4.242 4.242L9.88 9.88",
        )
    }

    public val Menu: ImageVector by lazy {
        strokeIcon("C5Icons.Menu", "M4 6h16M4 12h16M4 18h16", strokeWidth = 2f)
    }

    public val Send: ImageVector by lazy {
        strokeIcon(
            "C5Icons.Send",
            "M6 12L3.269 3.126A59.768 59.768 0 0 1 21.485 12A59.77 59.77 0 0 1 3.27 20.876L5.999 12zM6 12h7.5",
        )
    }

    /** Every icon in the set, in declaration order — used by tests and the catalog. */
    public val all: List<ImageVector> by lazy {
        listOf(
            Close,
            Check,
            ChevronLeft,
            ChevronRight,
            ChevronUp,
            ChevronDown,
            More,
            Search,
            Plus,
            Minus,
            Calendar,
            Info,
            Warning,
            Error,
            Success,
            Clock,
            Upload,
            ArrowUp,
            ArrowDown,
            Eye,
            EyeOff,
            Menu,
            Send,
        )
    }
}

private const val DefaultStrokeWidth = 1.5f

private fun strokeIcon(
    name: String,
    vararg paths: String,
    strokeWidth: Float = DefaultStrokeWidth,
): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        paths.forEach { pathData ->
            addPath(
                pathData = addPathNodes(pathData),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()

private fun solidIcon(
    name: String,
    pathData: String,
    fillType: PathFillType = PathFillType.NonZero,
): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).addPath(
        pathData = addPathNodes(pathData),
        pathFillType = fillType,
        fill = SolidColor(Color.Black),
    ).build()
