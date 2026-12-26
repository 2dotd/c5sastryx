package io.c5s.astryx.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.c5s.astryx.AspectRatio
import io.c5s.astryx.AspectRatioShape
import io.c5s.astryx.Avatar
import io.c5s.astryx.AvatarGroup
import io.c5s.astryx.AvatarGroupOverflow
import io.c5s.astryx.AvatarShape
import io.c5s.astryx.AvatarSize
import io.c5s.astryx.AvatarStatusDot
import io.c5s.astryx.AvatarStatusVariant
import io.c5s.astryx.Badge
import io.c5s.astryx.BadgeVariant
import io.c5s.astryx.Blockquote
import io.c5s.astryx.C5Theme
import io.c5s.astryx.Code
import io.c5s.astryx.Divider
import io.c5s.astryx.DividerOrientation
import io.c5s.astryx.DividerVariant
import io.c5s.astryx.Heading
import io.c5s.astryx.HeadingDisplay
import io.c5s.astryx.InfoTip
import io.c5s.astryx.InfoTipSize
import io.c5s.astryx.Kbd
import io.c5s.astryx.Link
import io.c5s.astryx.LinkColor
import io.c5s.astryx.ProgressBar
import io.c5s.astryx.ProgressBarVariant
import io.c5s.astryx.ScrollableArea
import io.c5s.astryx.ScrollableAxis
import io.c5s.astryx.Skeleton
import io.c5s.astryx.SkeletonRadius
import io.c5s.astryx.Spinner
import io.c5s.astryx.SpinnerShade
import io.c5s.astryx.SpinnerSize
import io.c5s.astryx.StatusDot
import io.c5s.astryx.StatusDotVariant
import io.c5s.astryx.Text
import io.c5s.astryx.TextColor
import io.c5s.astryx.TextType
import io.c5s.astryx.Thumbnail
import io.c5s.astryx.Timestamp
import io.c5s.astryx.TimestampFormat
import io.c5s.astryx.Token
import io.c5s.astryx.TokenColor
import io.c5s.astryx.TokenSize
import io.c5s.astryx.VisuallyHidden

/**
 * Primitives page — q1's scope: Text extensions, Heading, Link, Code, Kbd, Blockquote, Divider,
 * Badge, Token, StatusDot, Avatar, Spinner, Skeleton, ProgressBar, AspectRatio, Thumbnail,
 * Timestamp, InfoTip, ScrollableArea, VisuallyHidden.
 */
@Composable
public fun PrimitivesPage() {
    PageScaffold(title = "Primitives") {
        TypographyPrimitivesSection()
        InlinePrimitivesSection()
        FeedbackPrimitivesSection()
        AvatarSection()
        MediaPrimitivesSection()
        LayoutPrimitivesSection()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TypographyPrimitivesSection() {
    val gap = C5Theme.spacing.spacing2
    CatalogSection(title = "Typography") {
        CatalogCardRow {
            ComponentCard(annotation = "text — types") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    Text("Body copy", TextType.Body)
                    Text("Large copy", TextType.Large)
                    Text("Label", TextType.Label)
                    Text("Supporting", TextType.Supporting)
                    Text("Code", TextType.Code)
                    Text("Display 1", TextType.Display1)
                    Text("Display 2", TextType.Display2)
                    Text("Display 3", TextType.Display3)
                }
            }
            ComponentCard(annotation = "text — colors") {
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    Text("Primary", TextType.Body, color = TextColor.Primary)
                    Text("Secondary", TextType.Body, color = TextColor.Secondary)
                    Text("Disabled", TextType.Body, color = TextColor.Disabled)
                    Text("Placeholder", TextType.Body, color = TextColor.Placeholder)
                    Text("Accent", TextType.Body, color = TextColor.Accent)
                }
            }
            ComponentCard(annotation = "heading — levels 1…6") {
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    for (level in 1..6) {
                        Heading("Heading $level", level)
                    }
                }
            }
            ComponentCard(annotation = "heading — display") {
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    Heading("Display 1", 1, display = HeadingDisplay.Display1)
                    Heading("Display 2", 1, display = HeadingDisplay.Display2)
                    Heading("Display 3", 1, display = HeadingDisplay.Display3)
                }
            }
            ComponentCard(annotation = "link — states") {
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    Link("Accent link", onClick = {})
                    Link("Underlined link", onClick = {}, hasUnderline = true)
                    Link("External link", onClick = {}, isExternal = true)
                    Link("Secondary link", onClick = {}, color = LinkColor.Secondary)
                    Link("Disabled link", onClick = {}, enabled = false)
                }
            }
            ComponentCard(annotation = "code, kbd, blockquote & divider") {
                Column(verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing3)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(gap),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Code("npm run build")
                        Code("copy", color = io.c5s.astryx.CodeColor.Secondary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        Kbd("mod+k")
                        Kbd("shift+enter")
                        Kbd("esc")
                    }
                    Blockquote(
                        text = "Design is not just what it looks like and feels like. Design is how it works.",
                        cite = "Steve Jobs",
                    )
                    Divider()
                    Divider(variant = DividerVariant.Strong)
                    Divider(label = "or")
                    Row(
                        modifier = Modifier.height(32.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Left", TextType.Supporting)
                        Divider(
                            modifier = Modifier.weight(1f),
                            orientation = DividerOrientation.Vertical,
                        )
                        Text("Right", TextType.Supporting)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InlinePrimitivesSection() {
    val gap = C5Theme.spacing.spacing2
    CatalogSection(title = "Inline indicators") {
        CatalogCardRow {
            ComponentCard(annotation = "badge — semantic variants") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalArrangement = Arrangement.spacedBy(gap),
                ) {
                    listOf(
                        BadgeVariant.Neutral,
                        BadgeVariant.Info,
                        BadgeVariant.Success,
                        BadgeVariant.Warning,
                        BadgeVariant.Error,
                    ).forEach { variant ->
                        Badge(label = variant.name, variant = variant)
                    }
                }
            }
            ComponentCard(annotation = "badge — palette & icon") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalArrangement = Arrangement.spacedBy(gap),
                ) {
                    listOf(
                        BadgeVariant.Blue,
                        BadgeVariant.Cyan,
                        BadgeVariant.Green,
                        BadgeVariant.Orange,
                        BadgeVariant.Pink,
                        BadgeVariant.Purple,
                        BadgeVariant.Red,
                        BadgeVariant.Teal,
                        BadgeVariant.Yellow,
                    ).forEach { variant ->
                        Badge(label = variant.name, variant = variant)
                    }
                }
            }
            ComponentCard(annotation = "token — sizes & colors") {
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        Token("Small", size = TokenSize.Sm)
                        Token("Medium", size = TokenSize.Md)
                        Token("Large", size = TokenSize.Lg)
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(gap),
                        verticalArrangement = Arrangement.spacedBy(gap),
                    ) {
                        Token("Default")
                        Token("Red", color = TokenColor.Red)
                        Token("Orange", color = TokenColor.Orange)
                        Token("Yellow", color = TokenColor.Yellow)
                        Token("Green", color = TokenColor.Green)
                        Token("Teal", color = TokenColor.Teal)
                        Token("Cyan", color = TokenColor.Cyan)
                        Token("Blue", color = TokenColor.Blue)
                        Token("Purple", color = TokenColor.Purple)
                        Token("Pink", color = TokenColor.Pink)
                        Token("Gray", color = TokenColor.Gray)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        Token("Clickable", onClick = {})
                        Token("Removable", onRemove = {})
                        Token("Disabled", enabled = false, onRemove = {})
                    }
                }
            }
            ComponentCard(annotation = "status dot — variants") {
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    StatusDot(variant = StatusDotVariant.Success, label = "Online")
                    StatusDot(variant = StatusDotVariant.Warning, label = "Away")
                    StatusDot(variant = StatusDotVariant.Error, label = "Offline")
                    StatusDot(variant = StatusDotVariant.Accent, label = "Busy")
                    StatusDot(variant = StatusDotVariant.Neutral, label = "Unknown")
                    StatusDot(
                        variant = StatusDotVariant.Success,
                        label = "Live",
                        isPulsing = true,
                    )
                }
            }
            ComponentCard(annotation = "spinner — sizes & shades") {
                Column(verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing3)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing3),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Spinner(size = SpinnerSize.Sm)
                        Spinner(size = SpinnerSize.Md)
                        Spinner(size = SpinnerSize.Lg)
                        Spinner(size = SpinnerSize.Xl)
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing3),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Spinner(shade = SpinnerShade.Default)
                        Spinner(shade = SpinnerShade.Subtle)
                        Spinner(shade = SpinnerShade.Inherit)
                    }
                    Spinner(label = "Loading results…")
                }
            }
        }
    }
}

@Composable
private fun FeedbackPrimitivesSection() {
    val gap = C5Theme.spacing.spacing2
    CatalogSection(title = "Feedback") {
        CatalogCardRow {
            ComponentCard(annotation = "skeleton") {
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    Skeleton(height = 12.dp)
                    Skeleton(height = 12.dp)
                    Skeleton(width = 160.dp, height = 12.dp)
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        Skeleton(width = 48.dp, height = 48.dp, radius = SkeletonRadius.Full)
                        Skeleton(width = 48.dp, height = 48.dp, radius = SkeletonRadius.Element)
                        Skeleton(width = 48.dp, height = 48.dp, radius = SkeletonRadius.Inner)
                    }
                    Skeleton(height = 36.dp, radius = SkeletonRadius.Element, isAnimated = true)
                }
            }
            ComponentCard(annotation = "progress bar — variants") {
                Column(verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing3)) {
                    ProgressBar(
                        label = "Accent",
                        value = 60f,
                        variant = ProgressBarVariant.Accent,
                        hasValueLabel = true,
                    )
                    ProgressBar(
                        label = "Success",
                        value = 100f,
                        variant = ProgressBarVariant.Success,
                    )
                    ProgressBar(
                        label = "Warning",
                        value = 45f,
                        variant = ProgressBarVariant.Warning,
                    )
                    ProgressBar(
                        label = "Error",
                        value = 25f,
                        variant = ProgressBarVariant.Error,
                    )
                    ProgressBar(
                        label = "Neutral",
                        value = 70f,
                        variant = ProgressBarVariant.Neutral,
                    )
                    ProgressBar(
                        label = "Disabled",
                        value = 50f,
                        isDisabled = true,
                    )
                    ProgressBar(
                        label = "Indeterminate",
                        value = 0f,
                        isIndeterminate = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun AvatarSection() {
    val gap = C5Theme.spacing.spacing3
    CatalogSection(title = "Avatars") {
        CatalogCardRow {
            ComponentCard(annotation = "avatar — sizes") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Avatar(name = "Ada Lovelace", size = AvatarSize.XSm)
                    Avatar(name = "Ada Lovelace", size = AvatarSize.Sm)
                    Avatar(name = "Ada Lovelace", size = AvatarSize.Md)
                    Avatar(name = "Ada Lovelace", size = AvatarSize.Lg)
                    Avatar(name = "Ada Lovelace", size = AvatarSize.Xl)
                }
            }
            ComponentCard(annotation = "avatar — shapes & fallbacks") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Avatar(name = "Grace Hopper", shape = AvatarShape.Circle, size = AvatarSize.Lg)
                    Avatar(name = "Grace Hopper", shape = AvatarShape.Rounded, size = AvatarSize.Lg)
                    Avatar(name = "Grace Hopper", shape = AvatarShape.Square, size = AvatarSize.Lg)
                    Avatar(size = AvatarSize.Lg)
                }
            }
            ComponentCard(annotation = "avatar — status") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Avatar(
                        name = "Alan Turing",
                        size = AvatarSize.Lg,
                        status = { AvatarStatusDot(variant = AvatarStatusVariant.Success) },
                    )
                    Avatar(
                        name = "Alan Turing",
                        size = AvatarSize.Lg,
                        status = { AvatarStatusDot(variant = AvatarStatusVariant.Neutral) },
                    )
                    Avatar(
                        name = "Alan Turing",
                        size = AvatarSize.Lg,
                        status = { AvatarStatusDot(variant = AvatarStatusVariant.Error) },
                    )
                }
            }
            ComponentCard(annotation = "avatar group") {
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    AvatarGroup(size = AvatarSize.Md, overflowCount = 2) {
                        Avatar(name = "Ada Lovelace", size = AvatarSize.Md)
                        Avatar(name = "Grace Hopper", size = AvatarSize.Md)
                        Avatar(name = "Alan Turing", size = AvatarSize.Md)
                    }
                    AvatarGroup(size = AvatarSize.Sm, overflowCount = 3) {
                        Avatar(name = "Ada Lovelace", size = AvatarSize.Sm)
                        Avatar(name = "Grace Hopper", size = AvatarSize.Sm)
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaPrimitivesSection() {
    val gap = C5Theme.spacing.spacing3
    CatalogSection(title = "Media & time") {
        CatalogCardRow {
            ComponentCard(annotation = "thumbnail") {
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    Thumbnail(label = "Image preview")
                    Thumbnail(label = "Loading preview", isLoading = true)
                    Thumbnail(label = "Removable", onRemove = {})
                    Thumbnail(label = "Disabled", enabled = false)
                }
            }
            ComponentCard(annotation = "aspect ratio") {
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    AspectRatio(
                        ratio = 16f / 9f,
                        modifier = Modifier.width(120.dp),
                    ) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(C5Theme.colorScheme.accentMuted),
                        )
                    }
                    AspectRatio(
                        ratio = 1f,
                        modifier = Modifier.width(64.dp),
                        shape = AspectRatioShape.Ellipse,
                    ) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(C5Theme.colorScheme.accentMuted),
                        )
                    }
                }
            }
            ComponentCard(annotation = "timestamp") {
                Column(verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing1)) {
                    Timestamp(value = 1_740_000_000_000L, format = TimestampFormat.Relative)
                    Timestamp(value = 1_740_000_000_000L, format = TimestampFormat.RelativeShort)
                    Timestamp(value = 1_740_000_000_000L, format = TimestampFormat.Date)
                    Timestamp(value = 1_740_000_000_000L, format = TimestampFormat.DateLong)
                    Timestamp(value = 1_740_000_000_000L, format = TimestampFormat.DateWeekday)
                    Timestamp(value = 1_740_000_000_000L, format = TimestampFormat.DateTime)
                    Timestamp(value = 1_740_000_000_000L, format = TimestampFormat.Time)
                    Timestamp(value = 1_740_000_000_000L, format = TimestampFormat.SystemDateTime)
                    Timestamp(value = 1_740_000_000_000L, format = TimestampFormat.UnixSeconds)
                }
            }
            ComponentCard(annotation = "info tip") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    InfoTip(content = "Extra context for this field", size = InfoTipSize.XSm)
                    InfoTip(content = "Extra context for this field", size = InfoTipSize.Sm)
                    InfoTip(content = "Extra context for this field", size = InfoTipSize.Md)
                    InfoTip(content = "Extra context for this field", size = InfoTipSize.Lg)
                }
            }
        }
    }
}

@Composable
private fun LayoutPrimitivesSection() {
    CatalogSection(title = "Layout helpers") {
        CatalogCardRow {
            ComponentCard(annotation = "scrollable area") {
                ScrollableArea(
                    modifier = Modifier
                        .width(200.dp)
                        .height(96.dp),
                    label = "Scrollable examples",
                    axis = ScrollableAxis.Block,
                    padding = C5Theme.spacing.spacing2,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2)) {
                        for (index in 1..10) {
                            Text("Row $index", TextType.Supporting, color = TextColor.Secondary)
                        }
                    }
                }
            }
            ComponentCard(annotation = "visually hidden") {
                Column(verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2)) {
                    Text("Visible label", TextType.Body, color = TextColor.Primary)
                    VisuallyHidden {
                        Text("Screen-reader only", TextType.Body)
                    }
                }
            }
        }
    }
}
