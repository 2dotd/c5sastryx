package io.c5s.astryx

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.tokens.CollapsibleTokens

/** Row density for the items of a [CollapsibleGroup], controlling trigger and content padding. */
public enum class CollapsibleDensity {
    Compact,
    Balanced,
    Spacious,
}

/** Logical position of a [Collapsible]'s disclosure chevron. */
public enum class CollapsibleChevronPosition {
    /** Leading arrow: points into the row when collapsed and down when expanded. */
    Start,

    /** Trailing indicator: points down when collapsed and up when expanded. */
    End,
}

/** Whether a [CollapsibleGroup] allows one open item or many at a time. */
public enum class CollapsibleGroupType {
    Single,
    Multiple,
}

internal class CollapsibleGroupContext(
    val isOpen: (String) -> Boolean,
    val toggle: (String) -> Unit,
)

internal class CollapsiblePresentation(
    val hasDividers: Boolean,
    val density: CollapsibleDensity?,
    val chevronPosition: CollapsibleChevronPosition?,
    private val indexAllocator: () -> Int,
) {
    fun allocateIndex(): Int = indexAllocator()
}

internal val LocalCollapsibleGroup = staticCompositionLocalOf<CollapsibleGroupContext?> { null }
internal val LocalCollapsiblePresentation = staticCompositionLocalOf<CollapsiblePresentation?> { null }

/**
 * Groups [Collapsible] items so only one ([CollapsibleGroupType.Single], the default) or any
 * number ([CollapsibleGroupType.Multiple]) can be open. Items participate by passing a `value`
 * matching an entry in [defaultValue]/[value]; the group owns their open state and reports changes
 * through [onChange] as the list of open values (empty when the single open item closes).
 *
 * With [hasDividers] the group renders a column wrapper and each item draws a 1dp top divider
 * except the first; rows default to [CollapsibleDensity.Balanced] padding. Without it the group
 * adds no layout wrapper and items stay unpadded unless [density] is given. [chevronPosition]
 * sets the shared disclosure position for direct items; an item's own position still wins.
 */
@Composable
public fun CollapsibleGroup(
    modifier: Modifier = Modifier,
    type: CollapsibleGroupType = CollapsibleGroupType.Single,
    defaultValue: List<String> = emptyList(),
    value: List<String>? = null,
    onChange: ((List<String>) -> Unit)? = null,
    hasDividers: Boolean = false,
    density: CollapsibleDensity? = null,
    chevronPosition: CollapsibleChevronPosition? = null,
    content: @Composable () -> Unit,
) {
    var internalValue by remember { mutableStateOf(defaultValue) }
    val openValues = value ?: internalValue
    val latestOnChange by rememberUpdatedState(onChange)
    val context = remember(type, openValues, value) {
        val isOpen: (String) -> Boolean = { itemValue -> itemValue in openValues }
        val toggle: (String) -> Unit = { itemValue ->
            val next = when (type) {
                CollapsibleGroupType.Single -> if (itemValue in openValues) emptyList() else listOf(itemValue)
                CollapsibleGroupType.Multiple -> if (itemValue in openValues) {
                    openValues - itemValue
                } else {
                    openValues + itemValue
                }
            }
            if (value == null) {
                internalValue = next
            }
            latestOnChange?.invoke(next)
        }
        CollapsibleGroupContext(isOpen = isOpen, toggle = toggle)
    }
    val resolvedDensity = density ?: if (hasDividers) CollapsibleDensity.Balanced else null
    val presentation = remember(hasDividers, resolvedDensity, chevronPosition) {
        val counter = intArrayOf(0)
        CollapsiblePresentation(
            hasDividers = hasDividers,
            density = resolvedDensity,
            chevronPosition = chevronPosition,
            indexAllocator = { counter[0]++ },
        )
    }
    CompositionLocalProvider(
        LocalCollapsibleGroup provides context,
        LocalCollapsiblePresentation provides presentation,
    ) {
        if (hasDividers) {
            Column(modifier = modifier) { content() }
        } else {
            content()
        }
    }
}

/**
 * Makes any content collapsible: a full-width trigger row with a chevron toggles a content area.
 * Standalone, it manages its own open state starting from [defaultIsOpen] (default true), or
 * follows [isOpen] when controlled. Inside a [CollapsibleGroup], passing [value] defers open state
 * to the group and its `onChange` is the notification callback.
 *
 * The trigger uses the Large semibold text style and primary text color; the content uses Body.
 * A trailing chevron ([CollapsibleChevronPosition.End]) points down closed and rotates up open;
 * a leading one rotates from right (inward) to down. When [isDisabled], the trigger is dimmed to
 * 50% opacity and cannot be toggled, while leaving the current open state untouched. An item's
 * [chevronPosition] overrides the group's.
 */
@Composable
public fun Collapsible(
    trigger: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    value: String? = null,
    defaultIsOpen: Boolean = true,
    isOpen: Boolean? = null,
    isDisabled: Boolean = false,
    onOpenChange: ((Boolean) -> Unit)? = null,
    chevronPosition: CollapsibleChevronPosition? = null,
    content: @Composable () -> Unit,
) {
    val group = LocalCollapsibleGroup.current
    val presentation = LocalCollapsiblePresentation.current
    val isGroupControlled = group != null && value != null
    var internalIsOpen by remember { mutableStateOf(defaultIsOpen) }
    val resolvedIsOpen = when {
        isGroupControlled -> group!!.isOpen(value!!)
        isOpen != null -> isOpen
        else -> internalIsOpen
    }
    val latestOnOpenChange by rememberUpdatedState(onOpenChange)
    val setIsOpen: (Boolean) -> Unit = { next ->
        if (isGroupControlled) {
            if (next != resolvedIsOpen) {
                group!!.toggle(value!!)
            }
        } else {
            if (isOpen == null) {
                internalIsOpen = next
            }
            latestOnOpenChange?.invoke(next)
        }
    }
    val handleToggle: () -> Unit = {
        if (!isDisabled) {
            setIsOpen(!resolvedIsOpen)
        }
    }
    val itemIndex = remember(presentation) {
        if (presentation?.hasDividers == true) presentation.allocateIndex() else -1
    }

    val resolvedPosition = chevronPosition ?: presentation?.chevronPosition ?: CollapsibleChevronPosition.End
    val resolvedDensity = presentation?.density
    val triggerPadding = resolvedDensity.triggerPadding()
    val contentPaddingEnd = resolvedDensity.contentPaddingEnd()

    val triggerColor = C5Theme.colorScheme.fromToken(CollapsibleTokens.TriggerColor)
    val triggerStyle = C5Theme.typography.fromToken(CollapsibleTokens.TriggerStyle)
    val contentColor = C5Theme.colorScheme.fromToken(CollapsibleTokens.ContentColor)
    val contentStyle = C5Theme.typography.fromToken(CollapsibleTokens.ContentStyle)
    val chevronColor = C5Theme.colorScheme.fromToken(CollapsibleTokens.ChevronColor)
    val dividerColor = C5Theme.colorScheme.fromToken(CollapsibleTokens.DividerColor)
    val dividerWidthPx = with(LocalDensity.current) { CollapsibleTokens.DividerWidth.toPx() }
    val motion = C5Theme.motionScheme

    val targetRotation = when (resolvedPosition) {
        CollapsibleChevronPosition.End -> if (resolvedIsOpen) 180f else 0f
        CollapsibleChevronPosition.Start -> if (resolvedIsOpen) 90f else 0f
    }
    val rotation by animateFloatAsState(
        targetValue = targetRotation,
        animationSpec = tween(durationMillis = motion.durationFast, easing = motion.easeStandard),
        label = "collapsibleChevron",
    )

    val showDivider = presentation?.hasDividers == true && itemIndex > 0
    val rootModifier = modifier
        .fillMaxWidth()
        .then(
            if (showDivider) {
                Modifier.drawBehind {
                    drawRect(
                        color = dividerColor,
                        size = Size(size.width, dividerWidthPx),
                    )
                }
            } else {
                Modifier
            },
        )

    Column(modifier = rootModifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (isDisabled) CollapsibleTokens.DisabledAlpha else 1f)
                .clickable(
                    enabled = !isDisabled,
                    role = Role.Button,
                    onClick = handleToggle,
                )
                .semantics {
                    stateDescription = if (resolvedIsOpen) {
                        CollapsibleTokens.StateExpanded
                    } else {
                        CollapsibleTokens.StateCollapsed
                    }
                }
                .padding(vertical = triggerPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (resolvedPosition == CollapsibleChevronPosition.Start) {
                CollapsibleChevron(
                    rotation = rotation,
                    color = chevronColor,
                    modifier = Modifier.padding(end = CollapsibleTokens.ChevronStartMarginEnd),
                    icon = C5Icons.ChevronRight,
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                CompositionLocalProvider(
                    LocalContentColor provides triggerColor,
                    LocalTextStyle provides triggerStyle,
                ) {
                    trigger()
                }
            }
            if (resolvedPosition == CollapsibleChevronPosition.End) {
                CollapsibleChevron(
                    rotation = rotation,
                    color = chevronColor,
                    modifier = Modifier,
                    icon = C5Icons.ChevronDown,
                )
            }
        }
        if (resolvedIsOpen) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = CollapsibleTokens.ContentPaddingBlockStart,
                        bottom = contentPaddingEnd,
                    ),
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides contentColor,
                    LocalTextStyle provides contentStyle,
                    LocalCollapsiblePresentation provides null,
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun CollapsibleChevron(
    rotation: Float,
    color: Color,
    modifier: Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        modifier = modifier.rotate(rotation),
        size = CollapsibleTokens.ChevronSize,
        tint = color,
    )
}

private fun CollapsibleDensity?.triggerPadding(): Dp = when (this) {
    CollapsibleDensity.Compact -> CollapsibleTokens.TriggerPaddingBlockCompact
    CollapsibleDensity.Balanced -> CollapsibleTokens.TriggerPaddingBlockBalanced
    CollapsibleDensity.Spacious -> CollapsibleTokens.TriggerPaddingBlockSpacious
    null -> 0.dp
}

private fun CollapsibleDensity?.contentPaddingEnd(): Dp = when (this) {
    CollapsibleDensity.Compact -> CollapsibleTokens.ContentPaddingBlockEndCompact
    CollapsibleDensity.Balanced -> CollapsibleTokens.ContentPaddingBlockEndBalanced
    CollapsibleDensity.Spacious -> CollapsibleTokens.ContentPaddingBlockEndSpacious
    null -> 0.dp
}
