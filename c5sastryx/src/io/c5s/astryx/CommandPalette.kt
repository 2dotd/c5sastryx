package io.c5s.astryx

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.internal.OverlayTestTags
import io.c5s.astryx.internal.rememberSyncedTextFieldState
import io.c5s.astryx.tokens.CommandPaletteTokens
import io.c5s.astryx.tokens.ShapeKeyTokens

/** Resolved colors for [CommandPalette] and its rows. */
@Immutable
public data class CommandPaletteColors(
    val containerColor: Color,
    val contentColor: Color,
    val scrimColor: Color,
    val placeholderColor: Color,
    val iconColor: Color,
    val dividerColor: Color,
    val itemHighlightedColor: Color,
    val itemSelectedColor: Color,
    val itemIconColor: Color,
    val itemDescriptionColor: Color,
    val headingColor: Color,
    val emptyColor: Color,
    val footerColor: Color,
)

/** Defaults for [CommandPalette] and its parts. */
public object CommandPaletteDefaults {
    /** Default palette width (640dp). */
    public val width: Dp = CommandPaletteTokens.Width

    /** Default palette max height (480dp). */
    public val maxHeight: Dp = CommandPaletteTokens.MaxHeight

    /** Palette surface shape: the Astryx container radius (12dp). */
    public val shape: Shape
        @Composable @ReadOnlyComposable get() = ShapeKeyTokens.Container.value

    /** Palette row shape: the Astryx inner radius (4dp). */
    public val itemShape: Shape
        @Composable @ReadOnlyComposable get() = ShapeKeyTokens.Inner.value

    /** The palette floats over the whole UI (Astryx `--shadow-high`). */
    public val elevation: ElevationLevel = ElevationLevel.High

    /** Default placeholder shown in the search field. */
    public const val placeholder: String = "Type a command or search..."

    /** Default accessibility label for the palette dialog. */
    public const val label: String = "Command palette"

    /** Default empty-state text when the query is blank. */
    public const val emptyBootstrapText: String = "Type to search"

    /** Default empty-state text when a query returns nothing. */
    public const val emptySearchText: String = "No results"

    /** Resolved palette colors in the current theme. */
    @Composable
    public fun colors(): CommandPaletteColors {
        val scheme = C5Theme.colorScheme
        return CommandPaletteColors(
            containerColor = scheme.fromToken(CommandPaletteTokens.ContainerColor),
            contentColor = scheme.fromToken(CommandPaletteTokens.ContentColor),
            scrimColor = scheme.fromToken(CommandPaletteTokens.ScrimColor),
            placeholderColor = scheme.fromToken(CommandPaletteTokens.PlaceholderColor),
            iconColor = scheme.fromToken(CommandPaletteTokens.InputIconColor),
            dividerColor = scheme.fromToken(CommandPaletteTokens.DividerColor),
            itemHighlightedColor = scheme.fromToken(CommandPaletteTokens.ItemHighlightedBackground),
            itemSelectedColor = scheme.fromToken(CommandPaletteTokens.ItemSelectedBackground),
            itemIconColor = scheme.fromToken(CommandPaletteTokens.ItemIconColor),
            itemDescriptionColor = scheme.fromToken(CommandPaletteTokens.ItemDescriptionColor),
            headingColor = scheme.fromToken(CommandPaletteTokens.HeadingColor),
            emptyColor = scheme.fromToken(CommandPaletteTokens.EmptyColor),
            footerColor = scheme.fromToken(CommandPaletteTokens.FooterColor),
        )
    }
}

private val LocalCommandPaletteColors = staticCompositionLocalOf<CommandPaletteColors?> { null }

/**
 * A modal command palette: a search field on top, a scrollable list of commands/groups in the
 * middle and a footer of keyboard hints at the bottom.
 *
 * Standard palette shape: 640dp wide, at most 480dp tall, centered over a scrim on the surface
 * color with high elevation. The query state is hoisted through [query]/[onQueryChange]; results
 * are passed as [content] rows ([CommandPaletteItem], [CommandPaletteGroup], [CommandPaletteEmpty]).
 *
 * @param onDismissRequest called when Escape, a scrim press or the close affordance dismisses.
 * @param modifier modifier applied to the palette dialog container.
 * @param visible when `false` nothing is composed; defaults to `true`.
 * @param query current search text.
 * @param onQueryChange called as the search text changes.
 * @param placeholder placeholder shown while [query] is empty.
 * @param label accessibility pane title of the palette dialog.
 * @param width fixed palette width.
 * @param maxHeight maximum palette height before the list scrolls.
 * @param colors resolved palette colors; defaults to [CommandPaletteDefaults.colors].
 * @param footer custom footer content; defaults to [CommandPaletteFooter].
 * @param content list rows ([CommandPaletteItem], [CommandPaletteGroup], [CommandPaletteEmpty]).
 */
@Composable
public fun CommandPalette(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    query: String = "",
    onQueryChange: (String) -> Unit = {},
    placeholder: String = CommandPaletteDefaults.placeholder,
    label: String = CommandPaletteDefaults.label,
    width: Dp = CommandPaletteDefaults.width,
    maxHeight: Dp = CommandPaletteDefaults.maxHeight,
    colors: CommandPaletteColors = CommandPaletteDefaults.colors(),
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!visible) return
    val shape = CommandPaletteDefaults.shape
    val motion = C5Theme.motionScheme
    val scrimInteraction = remember { MutableInteractionSource() }
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
        ),
    ) {
        var appeared by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { appeared = true }
        val progress by animateFloatAsState(
            targetValue = if (appeared) 1f else 0f,
            animationSpec = tween(
                durationMillis = motion.durationMedium,
                easing = motion.easeEntrance,
            ),
            label = "CommandPaletteEntrance",
        )
        Box(modifier = modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = progress }
                    .background(colors.scrimColor)
                    .clickable(
                        interactionSource = scrimInteraction,
                        indication = null,
                        onClick = onDismissRequest,
                    ),
            )
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier
                        .width(width)
                        .heightIn(max = maxHeight)
                        .testTag(OverlayTestTags.CommandPaletteSurface)
                        .semantics { paneTitle = label }
                        .graphicsLayer {
                            alpha = progress
                            val scale = 0.96f + 0.04f * progress
                            scaleX = scale
                            scaleY = scale
                        }
                        .pointerInput(Unit) { detectTapGestures {} }
                        .c5Elevation(CommandPaletteDefaults.elevation, shape),
                    shape = shape,
                    color = colors.containerColor,
                    contentColor = colors.contentColor,
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        PaletteSearchField(
                            query = query,
                            onQueryChange = onQueryChange,
                            placeholder = placeholder,
                            colors = colors,
                        )
                        PaletteDivider(colors = colors)
                        CompositionLocalProvider(LocalCommandPaletteColors provides colors) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = false)
                                    .verticalScroll(rememberScrollState())
                                    .padding(CommandPaletteTokens.ListPadding),
                                verticalArrangement = Arrangement.spacedBy(CommandPaletteTokens.ListGap),
                                content = content,
                            )
                        }
                        PaletteDivider(colors = colors)
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (footer != null) {
                                footer()
                            } else {
                                CommandPaletteFooter()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaletteSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    colors: CommandPaletteColors,
) {
    val textStyle = C5Theme.typography.fromToken(CommandPaletteTokens.InputTextStyle)
    val sync = rememberSyncedTextFieldState(query, onQueryChange)
    val state = sync.state
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = CommandPaletteTokens.InputPaddingInline,
                vertical = CommandPaletteTokens.InputPaddingBlock,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CommandPaletteTokens.InputGap),
    ) {
        Icon(
            imageVector = C5Icons.Search,
            contentDescription = null,
            size = CommandPaletteTokens.InputIconSize,
            tint = colors.iconColor,
        )
        BasicTextField(
            state = state,
            modifier = Modifier.weight(1f).height(CommandPaletteTokens.InputHeight),
            inputTransformation = sync.inputTransformation,
            textStyle = textStyle.copy(color = colors.contentColor),
            lineLimits = TextFieldLineLimits.SingleLine,
            cursorBrush = SolidColor(C5Theme.colorScheme.accent),
            decorator = TextFieldDecorator { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (state.text.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = textStyle,
                            color = colors.placeholderColor,
                            maxLines = 1,
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}

@Composable
private fun PaletteDivider(colors: CommandPaletteColors) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(CommandPaletteTokens.DividerHeight)
            .background(colors.dividerColor),
    )
}

/**
 * A single row in a [CommandPalette] list: optional [icon], [label], optional [description] and
 * trailing [endContent]. Selected rows paint the accent-muted background; keyboard-highlighted
 * rows paint the hover overlay; disabled rows sit at 50% opacity.
 *
 * @param label primary row text.
 * @param onClick invoked when the row is activated.
 * @param modifier modifier applied to the row.
 * @param icon optional leading icon.
 * @param description optional supporting text below the label.
 * @param endContent optional trailing content (shortcut hint, badge, …).
 * @param selected marks the row as the current picker value (accent-muted background).
 * @param highlighted marks the row as the keyboard highlight (hover overlay background).
 * @param enabled when `false` the row is dimmed and ignores input.
 * @param colors row colors; defaults to the enclosing palette's colors.
 */
@Composable
public fun CommandPaletteItem(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    description: String? = null,
    endContent: (@Composable RowScope.() -> Unit)? = null,
    selected: Boolean = false,
    highlighted: Boolean = false,
    enabled: Boolean = true,
    colors: CommandPaletteColors? = null,
) {
    val resolvedColors = colors ?: LocalCommandPaletteColors.current ?: CommandPaletteDefaults.colors()
    val shape = CommandPaletteDefaults.itemShape
    val background = when {
        !enabled -> Color.Transparent
        selected -> resolvedColors.itemSelectedColor
        highlighted -> resolvedColors.itemHighlightedColor
        else -> Color.Transparent
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else CommandPaletteTokens.ItemDisabledAlpha)
            .background(color = background, shape = shape)
            .clip(shape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(
                horizontal = CommandPaletteTokens.ItemPaddingInline,
                vertical = CommandPaletteTokens.ItemPaddingBlock,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CommandPaletteTokens.ItemGap),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                size = CommandPaletteTokens.ItemIconSize,
                tint = resolvedColors.itemIconColor,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = CommandPaletteTokens.ItemLabelStyle.value,
                color = resolvedColors.contentColor,
            )
            if (!description.isNullOrEmpty()) {
                Text(
                    text = description,
                    style = CommandPaletteTokens.ItemDescriptionStyle.value,
                    color = resolvedColors.itemDescriptionColor,
                )
            }
        }
        endContent?.invoke(this)
    }
}

/**
 * A titled group of [CommandPaletteItem] rows. The [heading] renders in supporting typography with
 * the secondary text color; rows follow below with the list's 2dp gap.
 *
 * @param heading non-interactive group heading text.
 * @param modifier modifier applied to the group column.
 * @param colors colors for the heading; defaults to the enclosing palette's colors.
 * @param content rows of the group.
 */
@Composable
public fun CommandPaletteGroup(
    heading: String,
    modifier: Modifier = Modifier,
    colors: CommandPaletteColors? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val resolvedColors = colors ?: LocalCommandPaletteColors.current ?: CommandPaletteDefaults.colors()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = CommandPaletteTokens.GroupPaddingBlock),
        verticalArrangement = Arrangement.spacedBy(CommandPaletteTokens.GroupGap),
    ) {
        Text(
            text = heading,
            modifier = Modifier.padding(
                horizontal = CommandPaletteTokens.HeadingPaddingInline,
                vertical = CommandPaletteTokens.HeadingPaddingBlock,
            ),
            style = CommandPaletteTokens.HeadingStyle.value,
            color = resolvedColors.headingColor,
        )
        content()
    }
}

/**
 * Centered empty state for the palette list, with generous vertical padding and supporting text.
 *
 * @param text message shown; defaults to [CommandPaletteDefaults.emptySearchText].
 * @param modifier modifier applied to the container.
 * @param colors text colors; defaults to the enclosing palette's colors.
 */
@Composable
public fun CommandPaletteEmpty(
    text: String = CommandPaletteDefaults.emptySearchText,
    modifier: Modifier = Modifier,
    colors: CommandPaletteColors? = null,
) {
    val resolvedColors = colors ?: LocalCommandPaletteColors.current ?: CommandPaletteDefaults.colors()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = CommandPaletteTokens.EmptyPaddingInline,
                vertical = CommandPaletteTokens.EmptyPaddingBlock,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = CommandPaletteTokens.EmptyStyle.value,
            color = resolvedColors.emptyColor,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Footer of a [CommandPalette]: supporting-size secondary text with keyboard hints. Pass custom
 * [content] to replace the default arrow-key navigation hints.
 *
 * @param modifier modifier applied to the footer row.
 * @param colors text colors; defaults to the enclosing palette's colors.
 * @param content optional custom footer content in place of the default hints.
 */
@Composable
public fun CommandPaletteFooter(
    modifier: Modifier = Modifier,
    colors: CommandPaletteColors? = null,
    content: (@Composable RowScope.() -> Unit)? = null,
) {
    val resolvedColors = colors ?: LocalCommandPaletteColors.current ?: CommandPaletteDefaults.colors()
    val style = CommandPaletteTokens.FooterStyle.value
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = CommandPaletteTokens.FooterPaddingInline,
                vertical = CommandPaletteTokens.FooterPaddingBlock,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CommandPaletteTokens.FooterGap),
    ) {
        if (content != null) {
            content()
        } else {
            Text(text = "↑↓ to navigate", style = style, color = resolvedColors.footerColor)
            Text(text = "Enter to select", style = style, color = resolvedColors.footerColor)
            Text(text = "Esc to close", style = style, color = resolvedColors.footerColor)
        }
    }
}
