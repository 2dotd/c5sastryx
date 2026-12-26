package io.c5s.astryx

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.c5s.astryx.tokens.ButtonDestructiveTokens
import io.c5s.astryx.tokens.ButtonPrimaryTokens
import io.c5s.astryx.tokens.ButtonSecondaryTokens
import io.c5s.astryx.tokens.ButtonTokens
import io.c5s.astryx.tokens.ToggleButtonTokens

/** Visual style of [Button] and [IconButton] (Astryx `primary | secondary | ghost | destructive`). */
public enum class ButtonVariant {
    Primary,
    Secondary,
    Ghost,
    Destructive,
}

/** Control height scale shared by buttons, inputs and selectors (`sm | md | lg` → 28/32/36dp). */
public enum class ButtonSize {
    Sm,
    Md,
    Lg,
}

/** Layout direction for [ButtonGroup] and [ToggleButtonGroup]. */
public enum class ButtonOrientation {
    Horizontal,
    Vertical,
}

/** Colors of a [Button] / [IconButton] in its resting state. */
@Immutable
public data class ButtonColors(
    val containerColor: Color,
    val contentColor: Color,
)

/** Defaults for [Button] and [IconButton]. */
public object ButtonDefaults {
    @Composable
    public fun colors(variant: ButtonVariant = ButtonVariant.Secondary): ButtonColors = when (variant) {
        ButtonVariant.Primary -> ButtonColors(
            containerColor = ButtonPrimaryTokens.ContainerColor.value,
            contentColor = ButtonPrimaryTokens.LabelTextColor.value,
        )
        ButtonVariant.Secondary -> ButtonColors(
            containerColor = ButtonSecondaryTokens.ContainerColor.value,
            contentColor = ButtonSecondaryTokens.LabelTextColor.value,
        )
        ButtonVariant.Ghost -> ButtonColors(
            containerColor = Color.Transparent,
            contentColor = ButtonSecondaryTokens.LabelTextColor.value,
        )
        ButtonVariant.Destructive -> ButtonColors(
            containerColor = ButtonDestructiveTokens.ContainerColor.value,
            contentColor = ButtonDestructiveTokens.LabelTextColor.value,
        )
    }
}

/** Defaults for [IconButton]. */
public object IconButtonDefaults {
    /** Icon size for each button size: sm 12, md 16, lg 20. */
    public fun iconSize(size: ButtonSize): Dp = when (size) {
        ButtonSize.Sm -> ButtonTokens.IconSizeSm
        ButtonSize.Md -> ButtonTokens.IconSizeMd
        ButtonSize.Lg -> ButtonTokens.IconSizeLg
    }

    @Composable
    public fun colors(variant: ButtonVariant = ButtonVariant.Secondary): ButtonColors =
        ButtonDefaults.colors(variant)
}

/**
 * Action button with the Astryx look: 8dp radius, label 14/500, 12×8 padding and the
 * primary / secondary / ghost / destructive variants at sm (28dp) / md (32dp) / lg (36dp).
 *
 * Hover, pressed and keyboard-focus states come from the theme's [C5OverlayIndication];
 * destructive buttons use a red focus ring. When [isLoading], a spinner replaces the leading
 * icon and activation is blocked while the button stays focusable.
 */
@Composable
public fun Button(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Secondary,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    icon: ImageVector? = null,
    endContent: (@Composable RowScope.() -> Unit)? = null,
    isIconOnly: Boolean = false,
    elevation: ElevationLevel = ElevationLevel.None,
    colors: ButtonColors = ButtonDefaults.colors(variant),
    shape: Shape = ButtonTokens.ContainerShape.value,
) {
    val height = buttonHeight(size)
    ButtonContainer(
        onClick = onClick,
        modifier = modifier,
        variant = variant,
        enabled = enabled,
        isLoading = isLoading,
        colors = colors,
        shape = shape,
        elevation = elevation,
        height = height,
        square = isIconOnly,
        contentDescription = if (isIconOnly) label else null,
    ) {
        if (isLoading) {
            ButtonSpinner(
                size = buttonSpinnerSize(size),
                strokeWidth = buttonSpinnerStroke(size),
                color = LocalContentColor.current,
            )
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                size = buttonIconSize(size),
                tint = LocalContentColor.current,
            )
        }
        if (!isIconOnly) {
            Text(
                text = label,
                style = ButtonTokens.LabelStyle.value,
                color = LocalContentColor.current,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                softWrap = false,
            )
            endContent?.invoke(this)
        }
    }
}

/**
 * Square icon-only button (`IconButton` in Astryx). [label] is the accessible name; [icon] is
 * rendered centered at the size's icon scale.
 */
@Composable
public fun IconButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Secondary,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    elevation: ElevationLevel = ElevationLevel.None,
    colors: ButtonColors = IconButtonDefaults.colors(variant),
    shape: Shape = ButtonTokens.ContainerShape.value,
    iconSize: Dp = IconButtonDefaults.iconSize(size),
) {
    ButtonContainer(
        onClick = onClick,
        modifier = modifier,
        variant = variant,
        enabled = enabled,
        isLoading = isLoading,
        colors = colors,
        shape = shape,
        elevation = elevation,
        height = buttonHeight(size),
        square = true,
        contentDescription = label,
    ) {
        if (isLoading) {
            ButtonSpinner(
                size = buttonSpinnerSize(size),
                strokeWidth = buttonSpinnerStroke(size),
                color = LocalContentColor.current,
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                size = iconSize,
                tint = LocalContentColor.current,
            )
        }
    }
}

/** Builder scope for the buttons inside a [ButtonGroup]. */
public interface ButtonGroupScope {
    /** Adds a labelled button to the group. */
    public fun button(
        label: String,
        onClick: () -> Unit,
        enabled: Boolean = true,
        icon: ImageVector? = null,
        isLoading: Boolean = false,
        variant: ButtonVariant? = null,
    )

    /** Adds a square icon-only button to the group. */
    public fun iconButton(
        label: String,
        icon: ImageVector,
        onClick: () -> Unit,
        enabled: Boolean = true,
        isLoading: Boolean = false,
        variant: ButtonVariant? = null,
    )
}

/**
 * Joins related buttons into one connected control: items touch with no gap and only the outer
 * corners get the 8dp element radius. [label] names the group for assistive technology.
 */
@Composable
public fun ButtonGroup(
    label: String,
    modifier: Modifier = Modifier,
    orientation: ButtonOrientation = ButtonOrientation.Horizontal,
    size: ButtonSize = ButtonSize.Md,
    variant: ButtonVariant = ButtonVariant.Secondary,
    enabled: Boolean = true,
    elevation: ElevationLevel = ElevationLevel.None,
    content: ButtonGroupScope.() -> Unit,
) {
    val scope = remember { ButtonGroupScopeImpl() }
    scope.reset(variant)
    scope.content()
    val items = scope.items

    val radius = with(LocalDensity.current) { C5Theme.shapes.radii.element.x.toDp() }

    val groupContent: @Composable () -> Unit = {
        items.forEachIndexed { index, item ->
            val itemShape = itemShape(index, items.size, orientation, radius)
            val itemVariant = item.variant ?: variant
            val itemColors = ButtonDefaults.colors(itemVariant)
            val itemEnabled = enabled && item.enabled
            if (item is GroupIconItem) {
                ButtonContainer(
                    onClick = item.onClick,
                    modifier = Modifier,
                    variant = itemVariant,
                    enabled = itemEnabled,
                    isLoading = item.isLoading,
                    colors = itemColors,
                    shape = itemShape,
                    elevation = elevation,
                    height = buttonHeight(size),
                    square = true,
                    contentDescription = item.label,
                ) {
                    if (item.isLoading) {
                        ButtonSpinner(
                            size = buttonSpinnerSize(size),
                            strokeWidth = buttonSpinnerStroke(size),
                            color = LocalContentColor.current,
                        )
                    } else {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            size = buttonIconSize(size),
                            tint = LocalContentColor.current,
                        )
                    }
                }
            } else {
                val textItem = item as GroupButtonItem
                ButtonContainer(
                    onClick = textItem.onClick,
                    modifier = Modifier,
                    variant = itemVariant,
                    enabled = itemEnabled,
                    isLoading = textItem.isLoading,
                    colors = itemColors,
                    shape = itemShape,
                    elevation = elevation,
                    height = buttonHeight(size),
                    square = false,
                    contentDescription = null,
                ) {
                    if (textItem.isLoading) {
                        ButtonSpinner(
                            size = buttonSpinnerSize(size),
                            strokeWidth = buttonSpinnerStroke(size),
                            color = LocalContentColor.current,
                        )
                    } else if (textItem.icon != null) {
                        Icon(
                            imageVector = textItem.icon,
                            contentDescription = null,
                            size = buttonIconSize(size),
                            tint = LocalContentColor.current,
                        )
                    }
                    Text(
                        text = textItem.label,
                        style = ButtonTokens.LabelStyle.value,
                        color = LocalContentColor.current,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        softWrap = false,
                    )
                }
            }
        }
    }

    val groupModifier = modifier.semantics { contentDescription = label }
    if (orientation == ButtonOrientation.Horizontal) {
        Row(modifier = groupModifier, verticalAlignment = Alignment.CenterVertically) {
            groupContent()
        }
    } else {
        Column(modifier = groupModifier) {
            groupContent()
        }
    }
}

/** Colors of a [ToggleButton]. */
@Immutable
public data class ToggleButtonColors(
    val containerColor: Color,
    val contentColor: Color,
    val pressedOverlayColor: Color,
)

/** Defaults for [ToggleButton] and [ToggleButtonGroup]. */
public object ToggleButtonDefaults {
    @Composable
    public fun colors(
        containerColor: Color = ToggleButtonTokens.ContainerColor.value,
        contentColor: Color = ToggleButtonTokens.ContentColor.value,
        pressedOverlayColor: Color = ToggleButtonTokens.PressedOverlayColor.value,
    ): ToggleButtonColors = ToggleButtonColors(containerColor, contentColor, pressedOverlayColor)
}

/**
 * Two-state toggle button: unselected paints the neutral fill, pressed layers the pressed
 * overlay and bumps the label weight to 600. Semantics expose a toggleable checkbox role.
 */
@Composable
public fun ToggleButton(
    label: String,
    isPressed: Boolean,
    onPressedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    icon: ImageVector? = null,
    pressedIcon: ImageVector? = null,
    isIconOnly: Boolean = false,
    elevation: ElevationLevel = ElevationLevel.None,
    colors: ToggleButtonColors = ToggleButtonDefaults.colors(),
    shape: Shape = ToggleButtonTokens.Shape.value,
) {
    val height = buttonHeight(size)
    val scheme = C5Theme.colorScheme
    val sizes = C5Theme.sizes
    val interactionSource = remember { MutableInteractionSource() }
    val indication = remember(scheme.overlayHover, scheme.overlayPressed, scheme.accent, sizes.focusWidth, sizes.focusOffset, shape) {
        C5OverlayIndication(
            hoverColor = scheme.overlayHover,
            pressedColor = scheme.overlayPressed,
            focusColor = scheme.accent,
            focusWidth = sizes.focusWidth,
            focusOffset = sizes.focusOffset,
            shape = shape,
        )
    }
    val alpha = if (enabled) 1f else ButtonTokens.DisabledAlpha
    val labelStyle = ToggleButtonTokens.LabelStyle.value.let { base ->
        if (isPressed) base.copy(fontWeight = FontWeight(ToggleButtonTokens.PressedFontWeight)) else base
    }
    val resolvedIcon = if (isPressed && pressedIcon != null) pressedIcon else icon

    Surface(
        modifier = modifier
            .height(height)
            .then(if (isIconOnly) Modifier.width(height) else Modifier)
            .alpha(alpha)
            .c5Elevation(elevation, shape)
            .clip(shape)
            .toggleable(
                value = isPressed,
                interactionSource = interactionSource,
                indication = indication,
                enabled = enabled && !isLoading,
                role = Role.Checkbox,
                onValueChange = onPressedChange,
            )
            .semantics {
                if (isIconOnly) contentDescription = label
                if (isLoading) stateDescription = ButtonTokens.LoadingStateDescription
            },
        shape = shape,
        color = colors.containerColor,
        contentColor = colors.contentColor,
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .then(if (isIconOnly) Modifier.fillMaxWidth() else Modifier),
        ) {
            if (isPressed) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(colors.pressedOverlayColor),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .then(if (isIconOnly) Modifier.fillMaxWidth() else Modifier)
                    .then(
                        if (isIconOnly) {
                            Modifier
                        } else {
                            Modifier.padding(
                                horizontal = ButtonTokens.PaddingHorizontal,
                                vertical = ButtonTokens.PaddingVertical,
                            )
                        },
                    ),
                horizontalArrangement = Arrangement.spacedBy(ButtonTokens.Gap, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isLoading) {
                    ButtonSpinner(
                        size = buttonSpinnerSize(size),
                        strokeWidth = buttonSpinnerStroke(size),
                        color = LocalContentColor.current,
                    )
                } else if (resolvedIcon != null) {
                    Icon(
                        imageVector = resolvedIcon,
                        contentDescription = null,
                        size = buttonIconSize(size),
                        tint = LocalContentColor.current,
                    )
                }
                if (!isIconOnly) {
                    Text(
                        text = label,
                        style = labelStyle,
                        color = LocalContentColor.current,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

/** Builder scope for the toggles inside a [ToggleButtonGroup]. */
public interface ToggleButtonGroupScope {
    /**
     * Adds a toggle to the group. [value] identifies the toggle in the group's selection
     * (`String?` for single-select groups, `Set<String>` for multi-select groups).
     */
    public fun toggle(
        value: String,
        label: String,
        icon: ImageVector? = null,
        pressedIcon: ImageVector? = null,
        isIconOnly: Boolean = false,
        enabled: Boolean = true,
    )
}

/**
 * Exclusive (single-select) toggle group: [value] is the selected toggle value or `null`.
 * Selecting the active toggle again clears the selection.
 */
@Composable
public fun ToggleButtonGroup(
    label: String,
    value: String?,
    onValueChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
    orientation: ButtonOrientation = ButtonOrientation.Horizontal,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    content: ToggleButtonGroupScope.() -> Unit,
) {
    ToggleButtonGroupLayout(
        label = label,
        modifier = modifier,
        orientation = orientation,
        size = size,
        enabled = enabled,
        isPressed = { it == value },
        onToggle = { toggled -> onValueChange(if (toggled == value) null else toggled) },
        content = content,
    )
}

/**
 * Multi-select toggle group: [value] holds every selected toggle value; pressing a toggle adds
 * or removes it.
 */
@Composable
public fun ToggleButtonGroup(
    label: String,
    value: Set<String>,
    onValueChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    orientation: ButtonOrientation = ButtonOrientation.Horizontal,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    content: ToggleButtonGroupScope.() -> Unit,
) {
    ToggleButtonGroupLayout(
        label = label,
        modifier = modifier,
        orientation = orientation,
        size = size,
        enabled = enabled,
        isPressed = { it in value },
        onToggle = { toggled ->
            onValueChange(if (toggled in value) value - toggled else value + toggled)
        },
        content = content,
    )
}

@Composable
private fun ToggleButtonGroupLayout(
    label: String,
    modifier: Modifier,
    orientation: ButtonOrientation,
    size: ButtonSize,
    enabled: Boolean,
    isPressed: (String) -> Boolean,
    onToggle: (String) -> Unit,
    content: ToggleButtonGroupScope.() -> Unit,
) {
    val scope = remember { ToggleButtonGroupScopeImpl() }
    scope.items.clear()
    scope.content()
    val items = scope.items

    val groupModifier = modifier.semantics { contentDescription = label }
    val groupContent: @Composable () -> Unit = {
        items.forEach { item ->
            val pressed = isPressed(item.value)
            ToggleButton(
                label = item.label,
                isPressed = pressed,
                onPressedChange = { onToggle(item.value) },
                size = size,
                enabled = enabled && item.enabled,
                icon = item.icon,
                pressedIcon = item.pressedIcon,
                isIconOnly = item.isIconOnly,
            )
        }
    }
    if (orientation == ButtonOrientation.Horizontal) {
        Row(
            modifier = groupModifier,
            horizontalArrangement = Arrangement.spacedBy(ToggleButtonTokens.GroupGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            groupContent()
        }
    } else {
        Column(
            modifier = groupModifier,
            verticalArrangement = Arrangement.spacedBy(ToggleButtonTokens.GroupGap),
        ) {
            groupContent()
        }
    }
}

@Composable
private fun ButtonContainer(
    onClick: () -> Unit,
    modifier: Modifier,
    variant: ButtonVariant,
    enabled: Boolean,
    isLoading: Boolean,
    colors: ButtonColors,
    shape: Shape,
    elevation: ElevationLevel,
    height: Dp,
    square: Boolean,
    contentDescription: String?,
    content: @Composable RowScope.() -> Unit,
) {
    val scheme = C5Theme.colorScheme
    val sizes = C5Theme.sizes
    val focusColor = if (variant == ButtonVariant.Destructive) scheme.error else scheme.accent
    val indication = remember(scheme.overlayHover, scheme.overlayPressed, focusColor, sizes.focusWidth, sizes.focusOffset, shape) {
        C5OverlayIndication(
            hoverColor = scheme.overlayHover,
            pressedColor = scheme.overlayPressed,
            focusColor = focusColor,
            focusWidth = sizes.focusWidth,
            focusOffset = sizes.focusOffset,
            shape = shape,
        )
    }
    val alpha = if (enabled) 1f else ButtonTokens.DisabledAlpha
    val containerModifier = modifier
        .height(height)
        .then(if (square) Modifier.width(height) else Modifier)
        .alpha(alpha)
        .c5Elevation(elevation, shape)
        .semantics {
            role = Role.Button
            if (contentDescription != null) this.contentDescription = contentDescription
            if (isLoading) stateDescription = ButtonTokens.LoadingStateDescription
        }
    Surface(
        onClick = onClick,
        modifier = containerModifier,
        enabled = enabled && !isLoading,
        shape = shape,
        color = colors.containerColor,
        contentColor = colors.contentColor,
        indication = indication,
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .then(if (square) Modifier.fillMaxWidth() else Modifier)
                .then(
                    if (square) {
                        Modifier
                    } else {
                        Modifier.padding(
                            horizontal = ButtonTokens.PaddingHorizontal,
                            vertical = ButtonTokens.PaddingVertical,
                        )
                    },
                ),
            horizontalArrangement = Arrangement.spacedBy(ButtonTokens.Gap, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
internal fun ButtonSpinner(
    size: Dp,
    strokeWidth: Dp,
    color: Color,
) {
    val transition = rememberInfiniteTransition(label = "button-spinner")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = ButtonTokens.SpinnerRotationMillis,
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "spinner-angle",
    )
    Canvas(modifier = Modifier.size(size)) {
        val strokePx = strokeWidth.toPx()
        rotate(angle) {
            drawArc(
                color = color,
                startAngle = 0f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(strokePx / 2f, strokePx / 2f),
                size = Size(this.size.width - strokePx, this.size.height - strokePx),
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
        }
    }
}

private fun buttonHeight(size: ButtonSize): Dp = when (size) {
    ButtonSize.Sm -> ButtonTokens.HeightSm
    ButtonSize.Md -> ButtonTokens.HeightMd
    ButtonSize.Lg -> ButtonTokens.HeightLg
}

private fun buttonIconSize(size: ButtonSize): Dp = when (size) {
    ButtonSize.Sm -> ButtonTokens.IconSizeSm
    ButtonSize.Md -> ButtonTokens.IconSizeMd
    ButtonSize.Lg -> ButtonTokens.IconSizeLg
}

private fun buttonSpinnerSize(size: ButtonSize): Dp = when (size) {
    ButtonSize.Sm -> ButtonTokens.SpinnerSizeSm
    ButtonSize.Md -> ButtonTokens.SpinnerSizeMd
    ButtonSize.Lg -> ButtonTokens.SpinnerSizeLg
}

private fun buttonSpinnerStroke(size: ButtonSize): Dp =
    if (size == ButtonSize.Sm) ButtonTokens.SpinnerStrokeSm else ButtonTokens.SpinnerStrokeMd

private fun itemShape(
    index: Int,
    count: Int,
    orientation: ButtonOrientation,
    radius: Dp,
): Shape {
    val zero = 0.dp
    val first = index == 0
    val last = index == count - 1
    return if (orientation == ButtonOrientation.Horizontal) {
        RoundedCornerShape(
            topStart = if (first) radius else zero,
            bottomStart = if (first) radius else zero,
            topEnd = if (last) radius else zero,
            bottomEnd = if (last) radius else zero,
        )
    } else {
        RoundedCornerShape(
            topStart = if (first) radius else zero,
            topEnd = if (first) radius else zero,
            bottomStart = if (last) radius else zero,
            bottomEnd = if (last) radius else zero,
        )
    }
}

private sealed interface GroupItem {
    val label: String
    val onClick: () -> Unit
    val enabled: Boolean
    val isLoading: Boolean
    val variant: ButtonVariant?
}

private data class GroupButtonItem(
    override val label: String,
    override val onClick: () -> Unit,
    override val enabled: Boolean,
    override val isLoading: Boolean,
    override val variant: ButtonVariant?,
    val icon: ImageVector?,
) : GroupItem

private data class GroupIconItem(
    override val label: String,
    val icon: ImageVector,
    override val onClick: () -> Unit,
    override val enabled: Boolean,
    override val isLoading: Boolean,
    override val variant: ButtonVariant?,
) : GroupItem

private class ButtonGroupScopeImpl : ButtonGroupScope {
    val items = mutableListOf<GroupItem>()
    private var defaultVariant: ButtonVariant? = null

    fun reset(variant: ButtonVariant) {
        items.clear()
        defaultVariant = variant
    }

    override fun button(
        label: String,
        onClick: () -> Unit,
        enabled: Boolean,
        icon: ImageVector?,
        isLoading: Boolean,
        variant: ButtonVariant?,
    ) {
        items += GroupButtonItem(
            label = label,
            onClick = onClick,
            enabled = enabled,
            isLoading = isLoading,
            variant = variant ?: defaultVariant,
            icon = icon,
        )
    }

    override fun iconButton(
        label: String,
        icon: ImageVector,
        onClick: () -> Unit,
        enabled: Boolean,
        isLoading: Boolean,
        variant: ButtonVariant?,
    ) {
        items += GroupIconItem(
            label = label,
            icon = icon,
            onClick = onClick,
            enabled = enabled,
            isLoading = isLoading,
            variant = variant ?: defaultVariant,
        )
    }
}

private data class ToggleGroupItem(
    val value: String,
    val label: String,
    val icon: ImageVector?,
    val pressedIcon: ImageVector?,
    val isIconOnly: Boolean,
    val enabled: Boolean,
)

private class ToggleButtonGroupScopeImpl : ToggleButtonGroupScope {
    val items = mutableListOf<ToggleGroupItem>()

    override fun toggle(
        value: String,
        label: String,
        icon: ImageVector?,
        pressedIcon: ImageVector?,
        isIconOnly: Boolean,
        enabled: Boolean,
    ) {
        items += ToggleGroupItem(
            value = value,
            label = label,
            icon = icon,
            pressedIcon = pressedIcon,
            isIconOnly = isIconOnly,
            enabled = enabled,
        )
    }
}
