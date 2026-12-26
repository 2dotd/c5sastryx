package io.c5s.astryx

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.internal.rememberSyncedTextFieldState
import io.c5s.astryx.tokens.FieldTokens
import io.c5s.astryx.tokens.PaginationTokens
import io.c5s.astryx.tokens.ShapeKeyTokens

/** Content shown between the previous/next controls of a [Pagination]. */
public enum class PaginationVariant {
    /** Numbered page buttons with ellipsis. */
    Pages,

    /** "X–Y of Z" summary text. */
    Count,

    /** "Page X of Y" text; opt-in first/last buttons with `hasFirstLast`. */
    Compact,

    /** Dot indicators for carousels or walkthroughs. */
    Dots,

    /** Editable page box: "Page [ n ] / N", with first/last buttons by default. */
    Input,

    /** Just the previous/next buttons. */
    None,
}

/** Control size of a [Pagination]. */
public enum class PaginationSize {
    Sm,
    Md,
}

/** Resolved colors for a [Pagination]. */
@Immutable
public data class PaginationColors(
    val textColor: Color,
    val mutedColor: Color,
    val activeBackgroundColor: Color,
    val activeContentColor: Color,
    val dotColor: Color,
    val dotActiveColor: Color,
    val inputBackgroundColor: Color,
    val inputBorderColor: Color,
    val inputFocusBorderColor: Color,
    val inputTextColor: Color,
)

/** Defaults for [Pagination]. */
public object PaginationDefaults {
    /** Root row gap between page-size selector and controls (16dp). */
    public val rootGap: Dp = PaginationTokens.RootGap

    /** Gap between pagination controls (4dp). */
    public val controlsGap: Dp = PaginationTokens.ControlsGap

    /** Size of a page/arrow button at medium size (32dp). */
    public val itemSizeMd: Dp = PaginationTokens.ItemSizeMd

    /** Size of a page/arrow button at small size (28dp). */
    public val itemSizeSm: Dp = PaginationTokens.ItemSizeSm

    /** Dot diameter at medium size (8dp). */
    public val dotSize: Dp = PaginationTokens.DotSize

    /** Dot diameter at small size (6dp). */
    public val dotSizeSm: Dp = PaginationTokens.DotSizeSm

    /** Accessible name of the navigation landmark. */
    public const val label: String = "Pagination"

    /** Resolved pagination colors in the current theme. */
    @Composable
    public fun colors(): PaginationColors {
        val scheme = C5Theme.colorScheme
        return PaginationColors(
            textColor = scheme.fromToken(PaginationTokens.TextColor),
            mutedColor = scheme.fromToken(PaginationTokens.MutedColor),
            activeBackgroundColor = scheme.fromToken(PaginationTokens.ActiveBackground),
            activeContentColor = scheme.fromToken(PaginationTokens.ActiveContent),
            dotColor = scheme.fromToken(PaginationTokens.DotColor),
            dotActiveColor = scheme.fromToken(PaginationTokens.DotActiveColor),
            inputBackgroundColor = scheme.fromToken(PaginationTokens.InputBackground),
            inputBorderColor = scheme.fromToken(PaginationTokens.InputBorder),
            inputFocusBorderColor = scheme.fromToken(PaginationTokens.InputBorderFocused),
            inputTextColor = scheme.fromToken(PaginationTokens.InputTextColor),
        )
    }
}

/**
 * Page navigation controls: previous/next arrows around a variant-specific indicator, with an
 * optional leading page-size slot.
 *
 * [page] is 1-based. Total pages come from [totalPages] when given, otherwise from [totalItems] and
 * [pageSize], otherwise unknown (cursor pagination with [hasMore]).
 *
 * [hasFirstLast] adds double-chevron first/last buttons: on by default for
 * [PaginationVariant.Input], opt-in for [PaginationVariant.Compact], ignored by other variants,
 * and omitted while the page count is unknown.
 *
 * @param page current 1-based page.
 * @param onChange called with the requested page when a control activates.
 * @param modifier modifier applied to the root row.
 * @param totalItems total number of items; used to compute pages and the count range.
 * @param totalPages total page count; takes precedence over [totalItems].
 * @param hasMore whether another page follows when the total is unknown.
 * @param pageSize items per page, used for count ranges and page math.
 * @param variant what appears between the arrows.
 * @param pageLabel leading noun for the [PaginationVariant.Input] variant.
 * @param hasFirstLast whether first/last buttons are shown (variant-dependent).
 * @param step pages advanced per previous/next click.
 * @param siblingCount page buttons on each side of the current page in [PaginationVariant.Pages].
 * @param size control size.
 * @param enabled whether controls accept input; disabled controls dim to 50%.
 * @param label accessible name of the navigation landmark.
 * @param pageSizeContent optional leading slot (for example a page-size selector).
 * @param colors resolved colors; defaults to [PaginationDefaults.colors].
 */
@Composable
public fun Pagination(
    page: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    totalItems: Int? = null,
    totalPages: Int? = null,
    hasMore: Boolean? = null,
    pageSize: Int = 10,
    variant: PaginationVariant = PaginationVariant.Pages,
    pageLabel: String = "Page",
    hasFirstLast: Boolean? = null,
    step: Int = 1,
    siblingCount: Int = 1,
    size: PaginationSize = PaginationSize.Md,
    enabled: Boolean = true,
    label: String = PaginationDefaults.label,
    pageSizeContent: (@Composable () -> Unit)? = null,
    colors: PaginationColors = PaginationDefaults.colors(),
) {
    val scheme = C5Theme.colorScheme
    val effectiveStep = step.coerceAtLeast(1)
    val effectivePageSize = pageSize.coerceAtLeast(1)
    val effectiveSibling = siblingCount.coerceAtLeast(0)
    val current = page.coerceAtLeast(1)
    val pages: Int? = when {
        totalPages != null -> totalPages.coerceAtLeast(0)
        totalItems != null -> (totalItems.coerceAtLeast(0) + effectivePageSize - 1) / effectivePageSize
        else -> null
    }
    val hasPrev = current > 1
    val hasNext = if (pages != null) current < pages else hasMore == true
    val showFirstLast = when (variant) {
        PaginationVariant.Input -> hasFirstLast ?: true
        PaginationVariant.Compact -> hasFirstLast == true
        else -> false
    } && pages != null
    val itemSize = if (size == PaginationSize.Sm) PaginationDefaults.itemSizeSm else PaginationDefaults.itemSizeMd
    val isSm = size == PaginationSize.Sm
    val itemShape = ShapeKeyTokens.Element.value
    val sizes = C5Theme.sizes
    val indication = remember(scheme.overlayHover, scheme.overlayPressed, scheme.accent, sizes, itemShape) {
        C5OverlayIndication(
            hoverColor = scheme.overlayHover,
            pressedColor = scheme.overlayPressed,
            focusColor = scheme.accent,
            focusWidth = sizes.focusWidth,
            focusOffset = sizes.focusOffset,
            shape = itemShape,
        )
    }

    fun goTo(target: Int, max: Int? = pages) {
        if (!enabled) return
        val clamped = if (max != null) target.coerceIn(1, max.coerceAtLeast(1)) else target.coerceAtLeast(1)
        if (clamped != current) onChange(clamped)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(PaginationDefaults.rootGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (pageSizeContent != null) {
            Box(modifier = Modifier.alpha(if (enabled) 1f else PaginationTokens.DisabledAlpha)) {
                pageSizeContent()
            }
        }
        Row(
            modifier = Modifier.alpha(if (enabled) 1f else PaginationTokens.DisabledAlpha),
            horizontalArrangement = Arrangement.spacedBy(PaginationDefaults.controlsGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showFirstLast) {
                PaginationArrowButton(
                    label = "First page",
                    icon = C5Icons.ChevronLeft,
                    double = true,
                    enabled = enabled && hasPrev,
                    size = itemSize,
                    isSm = isSm,
                    colors = colors,
                    indication = indication,
                    onClick = { goTo(1) },
                )
            }
            PaginationArrowButton(
                label = "Previous page",
                icon = C5Icons.ChevronLeft,
                double = false,
                enabled = enabled && hasPrev,
                size = itemSize,
                isSm = isSm,
                colors = colors,
                indication = indication,
                onClick = { goTo(current - effectiveStep) },
            )
            when (variant) {
                PaginationVariant.Pages -> {
                    if (pages != null) {
                        for (item in pageRange(current, pages, effectiveSibling)) {
                            if (item == null) {
                                PaginationEllipsis(isSm = isSm, colors = colors)
                            } else {
                                PaginationPageButton(
                                    page = item,
                                    isActive = item == current,
                                    enabled = enabled,
                                    size = itemSize,
                                    isSm = isSm,
                                    colors = colors,
                                    indication = indication,
                                    onClick = { goTo(item) },
                                )
                            }
                        }
                    }
                }

                PaginationVariant.Count -> {
                    if (totalItems != null) {
                        val start = (current - 1) * effectivePageSize + 1
                        val end = minOf(current * effectivePageSize, totalItems.coerceAtLeast(0))
                        PaginationInfoText(text = "$start–$end of $totalItems", isSm = isSm, colors = colors)
                    }
                }

                PaginationVariant.Compact -> {
                    if (pages != null) {
                        PaginationInfoText(text = "Page $current of $pages", isSm = isSm, colors = colors)
                    }
                }

                PaginationVariant.Dots -> {
                    if (pages != null) {
                        Row(
                            modifier = Modifier.padding(horizontal = PaginationTokens.DotsGap),
                            horizontalArrangement = Arrangement.spacedBy(PaginationTokens.DotsGap),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val dotSize = if (isSm) PaginationDefaults.dotSizeSm else PaginationDefaults.dotSize
                            for (index in 1..pages) {
                                val active = index == current
                                val dotInteraction = remember { MutableInteractionSource() }
                                Box(
                                    modifier = Modifier
                                        .size(PaginationTokens.DotHitSize)
                                        .clip(CircleShape)
                                        .clickable(
                                            interactionSource = dotInteraction,
                                            indication = indication,
                                            enabled = enabled,
                                            role = Role.RadioButton,
                                            onClick = { goTo(index) },
                                        )
                                        .semantics {
                                            contentDescription = "Page $index"
                                            selected = active
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(dotSize)
                                            .clip(CircleShape)
                                            .background(if (active) colors.dotActiveColor else colors.dotColor),
                                    )
                                }
                            }
                        }
                    }
                }

                PaginationVariant.Input -> {
                    PaginationPageInput(
                        page = current,
                        pages = pages,
                        label = pageLabel,
                        enabled = enabled,
                        isSm = isSm,
                        size = itemSize,
                        colors = colors,
                        onCommit = { target -> goTo(target, pages) },
                    )
                }

                PaginationVariant.None -> Unit
            }
            PaginationArrowButton(
                label = "Next page",
                icon = C5Icons.ChevronRight,
                double = false,
                enabled = enabled && hasNext,
                size = itemSize,
                isSm = isSm,
                colors = colors,
                indication = indication,
                onClick = { goTo(current + effectiveStep) },
            )
            if (showFirstLast && pages != null) {
                PaginationArrowButton(
                    label = "Last page",
                    icon = C5Icons.ChevronRight,
                    double = true,
                    enabled = enabled && hasNext,
                    size = itemSize,
                    isSm = isSm,
                    colors = colors,
                    indication = indication,
                    onClick = { goTo(pages) },
                )
            }
        }
    }
}

/** Returns page numbers with `null` marking an ellipsis gap. */
private fun pageRange(current: Int, totalPages: Int, siblingCount: Int): List<Int?> {
    val totalSlots = 5 + 2 * siblingCount
    if (totalPages <= totalSlots) return (1..totalPages).toList()
    val left = maxOf(current - siblingCount, 1)
    val right = minOf(current + siblingCount, totalPages)
    val showLeft = left > 2
    val showRight = right < totalPages - 1
    val result = mutableListOf<Int?>()
    if (!showLeft && showRight) {
        val leftRange = 3 + 2 * siblingCount
        for (i in 1..leftRange) result.add(i)
        result.add(null)
        result.add(totalPages)
    } else if (showLeft && !showRight) {
        val rightRange = 3 + 2 * siblingCount
        result.add(1)
        result.add(null)
        for (i in totalPages - rightRange + 1..totalPages) result.add(i)
    } else {
        result.add(1)
        result.add(null)
        for (i in left..right) result.add(i)
        result.add(null)
        result.add(totalPages)
    }
    return result
}

@Composable
private fun PaginationPageButton(
    page: Int,
    isActive: Boolean,
    enabled: Boolean,
    size: Dp,
    isSm: Boolean,
    colors: PaginationColors,
    indication: androidx.compose.foundation.IndicationNodeFactory,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(size)
            .clip(ShapeKeyTokens.Element.value)
            .background(if (isActive) colors.activeBackgroundColor else Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = indication,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics {
                contentDescription = "Go to page $page"
                if (isActive) selected = true
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = page.toString(),
            style = if (isSm) PaginationTokens.ItemStyleSm.value else PaginationTokens.ItemStyle.value,
            color = if (isActive) colors.activeContentColor else colors.textColor,
            fontWeight = if (isActive) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1,
        )
    }
}

@Composable
private fun PaginationArrowButton(
    label: String,
    icon: ImageVector,
    double: Boolean,
    enabled: Boolean,
    size: Dp,
    isSm: Boolean,
    colors: PaginationColors,
    indication: androidx.compose.foundation.IndicationNodeFactory,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val iconSize = if (isSm) 14.dp else 16.dp
    Box(
        modifier = Modifier
            .size(size)
            .clip(ShapeKeyTokens.Element.value)
            .clickable(
                interactionSource = interactionSource,
                indication = indication,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        if (double) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    size = iconSize * 0.7f,
                    tint = colors.textColor,
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    size = iconSize * 0.7f,
                    tint = colors.textColor,
                )
            }
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                size = iconSize,
                tint = colors.textColor,
            )
        }
    }
}

@Composable
private fun PaginationEllipsis(isSm: Boolean, colors: PaginationColors) {
    val size = if (isSm) PaginationTokens.ItemSizeSm else PaginationTokens.ItemSizeMd
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "…",
            style = if (isSm) PaginationTokens.ItemStyleSm.value else PaginationTokens.ItemStyle.value,
            color = colors.mutedColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun PaginationInfoText(text: String, isSm: Boolean, colors: PaginationColors) {
    Text(
        text = text,
        modifier = Modifier.padding(horizontal = PaginationTokens.ControlsGap),
        style = if (isSm) PaginationTokens.ItemStyleSm.value else PaginationTokens.ItemStyle.value,
        color = colors.mutedColor,
        maxLines = 1,
        overflow = TextOverflow.Clip,
    )
}

@Composable
private fun PaginationPageInput(
    page: Int,
    pages: Int?,
    label: String,
    enabled: Boolean,
    isSm: Boolean,
    size: Dp,
    colors: PaginationColors,
    onCommit: (Int) -> Unit,
) {
    val inputEnabled = enabled && pages != null
    var text by remember { mutableStateOf(page.toString()) }
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()

    fun commit() {
        val parsed = text.toIntOrNull()
        if (parsed == null) {
            text = page.toString()
            return
        }
        val target = if (pages != null) parsed.coerceIn(1, pages.coerceAtLeast(1)) else parsed
        text = target.toString()
        onCommit(target)
    }

    LaunchedEffect(page) { text = page.toString() }
    LaunchedEffect(focused) {
        if (!focused) commit()
    }
    val sync = rememberSyncedTextFieldState(
        value = text,
        onValueChange = { text = it },
        inputTransformation = PageInputTransformation,
    )
    val inputState = sync.state

    val textStyle = if (isSm) PaginationTokens.ItemStyleSm.value else PaginationTokens.ItemStyle.value
    val shape = ShapeKeyTokens.Element.value
    val borderColor = if (focused) colors.inputFocusBorderColor else colors.inputBorderColor
    Row(
        horizontalArrangement = Arrangement.spacedBy(PaginationTokens.InputGroupGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(end = PaginationTokens.InputGroupGap),
            style = if (isSm) PaginationTokens.LabelStyleSm.value else PaginationTokens.LabelStyle.value,
            color = colors.mutedColor,
            maxLines = 1,
        )
        BasicTextField(
            state = inputState,
            modifier = Modifier
                .width(size)
                .height(size)
                .background(colors.inputBackgroundColor, shape)
                .border(PaginationTokens.BorderWidth, borderColor, shape),
            enabled = inputEnabled,
            inputTransformation = sync.inputTransformation,
            textStyle = textStyle.copy(color = colors.inputTextColor, textAlign = TextAlign.Center),
            lineLimits = TextFieldLineLimits.SingleLine,
            interactionSource = interactionSource,
            cursorBrush = SolidColor(C5Theme.colorScheme.accent),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            onKeyboardAction = KeyboardActionHandler { commit() },
            decorator = TextFieldDecorator { innerTextField ->
                Box(contentAlignment = Alignment.Center) { innerTextField() }
            },
        )
        if (pages != null) {
            Text(
                text = "/ $pages",
                style = if (isSm) PaginationTokens.LabelStyleSm.value else PaginationTokens.LabelStyle.value,
                color = colors.mutedColor,
                maxLines = 1,
            )
        }
    }
}

private val PageInputTransformation = InputTransformation {
    val filtered = asCharSequence().filter { it.isDigit() }.take(6).toString()
    if (asCharSequence().toString() != filtered) {
        replace(0, length, filtered)
    }
    selection = TextRange(filtered.length)
}
