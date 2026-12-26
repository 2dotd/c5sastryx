package io.c5s.astryx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import io.c5s.astryx.icons.C5Icons
import io.c5s.astryx.internal.OverlayTestTags
import io.c5s.astryx.tokens.BottomSheetTokens
import io.c5s.astryx.tokens.CalendarTokens
import io.c5s.astryx.tokens.CommandPaletteTokens
import io.c5s.astryx.tokens.DialogTokens
import io.c5s.astryx.tokens.DrawerTokens
import io.c5s.astryx.tokens.HoverCardTokens
import io.c5s.astryx.tokens.LightboxTokens
import io.c5s.astryx.tokens.MenuTokens
import io.c5s.astryx.tokens.PopoverTokens
import io.c5s.astryx.tokens.ShapeKeyTokens
import io.c5s.astryx.tokens.SpacingTokens
import io.c5s.astryx.tokens.TooltipTokens
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private val DpRect.w: Dp get() = right - left
private val DpRect.h: Dp get() = bottom - top

@OptIn(ExperimentalTestApi::class)
class OverlaySizeAuditTest {

    @Test
    fun overlayTokensCarryAstryxDimensions() {
        assertEquals(400.dp, DialogTokens.Width)
        assertEquals(16.dp, DialogTokens.Padding)
        assertEquals(16.dp, DialogTokens.ViewportGutter)
        assertEquals((-8).dp, DialogTokens.HeaderRowOffset)
        assertEquals(2.dp, DialogTokens.HeaderTitlePaddingBlock)
        assertEquals(8.dp, DialogTokens.HeaderStartPaddingBlock)
        assertEquals(8.dp, DialogTokens.HeaderEndOffset)
        assertEquals(8.dp, DialogTokens.HeaderCloseBleedInline)
        assertEquals(8.dp, DialogTokens.HeaderEndGap)
        assertEquals(32.dp, DialogTokens.HeaderCloseSize)
        assertEquals(16.dp, DialogTokens.HeaderCloseIconSize)

        assertEquals(400.dp, DrawerTokens.Width)
        assertEquals(16.dp, DrawerTokens.Padding)
        assertEquals((-8).dp, DrawerTokens.HeaderRowOffset)
        assertEquals(32.dp, DrawerTokens.HeaderCloseSize)
        assertEquals(16.dp, DrawerTokens.HeaderCloseIconSize)

        assertEquals(640.dp, BottomSheetTokens.Width)
        assertEquals(0.62f, BottomSheetTokens.MaxHeightFraction)
        assertEquals(24.dp, BottomSheetTokens.HandleAreaHeight)
        assertEquals(36.dp, BottomSheetTokens.HandleWidth)
        assertEquals(4.dp, BottomSheetTokens.HandleHeight)

        assertEquals(12.dp, PopoverTokens.Padding)
        assertEquals(4.dp, PopoverTokens.Gap)
        assertEquals(8.dp, TooltipTokens.PaddingHorizontal)
        assertEquals(4.dp, TooltipTokens.PaddingVertical)
        assertEquals(300.dp, TooltipTokens.MaxWidth)

        assertEquals(4.dp, MenuTokens.Padding)
        assertEquals(2.dp, MenuTokens.Gap)
        assertEquals(300.dp, MenuTokens.MaxHeight)
        assertEquals(160.dp, MenuTokens.ContextMinWidth)
        assertEquals(8.dp, MenuTokens.ItemPaddingInline)
        assertEquals(4.dp, MenuTokens.ItemPaddingBlockSm)
        assertEquals(6.dp, MenuTokens.ItemPaddingBlockMd)
        assertEquals(8.dp, MenuTokens.ItemPaddingBlockLg)
        assertEquals(16.dp, MenuTokens.ItemIconSize)

        assertEquals(640.dp, CommandPaletteTokens.Width)
        assertEquals(480.dp, CommandPaletteTokens.MaxHeight)
        assertEquals(16.dp, CommandPaletteTokens.InputIconSize)
        assertEquals(4.dp, CommandPaletteTokens.ListPadding)
        assertEquals(2.dp, CommandPaletteTokens.ListGap)
        assertEquals(12.dp, CommandPaletteTokens.ItemPaddingInline)
        assertEquals(8.dp, CommandPaletteTokens.ItemPaddingBlock)

        assertEquals(32.dp, LightboxTokens.ControlSize)
        assertEquals(16.dp, LightboxTokens.ControlIconSize)
        assertEquals(0.dp, LightboxTokens.CounterPaddingBlock)
        assertEquals(8.dp, LightboxTokens.CounterPaddingInline)
        assertEquals(48.dp, LightboxTokens.CaptionBandHeight)
        assertEquals(12.dp, LightboxTokens.CaptionBandPaddingBottom)
        assertEquals(8.dp, LightboxTokens.CaptionPaddingTop)
        assertEquals(0.dp, LightboxTokens.CaptionPaddingBottom)
        assertEquals(12.dp, LightboxTokens.CaptionPaddingInline)
        assertEquals(600.dp, LightboxTokens.CaptionMaxWidth)
    }

    @Test
    fun overlayShapesMatchAstryxRadii() {
        var containerShape: Shape? = null
        var elementShape: Shape? = null
        var noneShape: Shape? = null
        var dialogShape: Shape? = null
        var drawerShape: Shape? = null
        var sheetShape: Shape? = null
        var popoverShape: Shape? = null
        var tooltipShape: Shape? = null
        var hoverCardShape: Shape? = null
        var menuShape: Shape? = null
        var menuItemShape: Shape? = null
        var paletteShape: Shape? = null
        runComposeUiTest {
            setContent {
                C5Theme {
                    containerShape = C5Theme.shapes.container
                    elementShape = C5Theme.shapes.element
                    noneShape = C5Theme.shapes.none
                    dialogShape = DialogDefaults.shape
                    drawerShape = DrawerDefaults.shape
                    sheetShape = BottomSheetDefaults.shape
                    popoverShape = PopoverDefaults.shape
                    tooltipShape = TooltipDefaults.shape
                    hoverCardShape = HoverCardDefaults.shape
                    menuShape = MenuDefaults.shape
                    menuItemShape = MenuDefaults.itemShape
                    paletteShape = CommandPaletteDefaults.shape
                    Text("shapes")
                }
            }
            waitForIdle()
        }
        assertEquals(containerShape, dialogShape)
        assertEquals(noneShape, drawerShape)
        assertEquals(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp), sheetShape)
        assertEquals(containerShape, popoverShape)
        assertEquals(containerShape, tooltipShape)
        assertEquals(containerShape, hoverCardShape)
        assertEquals(containerShape, menuShape)
        assertEquals(elementShape, menuItemShape)
        assertEquals(containerShape, paletteShape)
        assertEquals(ShapeKeyTokens.Container, DialogTokens.Shape)
        assertEquals(ShapeKeyTokens.Full, BottomSheetTokens.HandleShape)
        assertEquals(ShapeKeyTokens.Full, CalendarTokens.DayShape)
        assertEquals(ShapeKeyTokens.Full, LightboxTokens.CounterShape)
        assertEquals(ShapeKeyTokens.Container, PopoverTokens.Shape)
        assertEquals(ShapeKeyTokens.Container, HoverCardTokens.Shape)
        assertEquals(ShapeKeyTokens.Container, MenuTokens.Shape)
        assertEquals(ShapeKeyTokens.Element, MenuTokens.ItemShape)
    }

    @Test
    fun dialogStandardHasFixedWidthPaddingAndHeaderGeometry() = runComposeUiTest {
        setContent {
            C5Theme {
                Dialog(onDismissRequest = {}, purpose = DialogPurpose.Required) {
                    DialogHeader(title = "Dialog title", onClose = {})
                    Text("Body", modifier = Modifier.testTag("dialogBody"))
                }
            }
        }
        waitForIdle()
        val surface = onNodeWithTag(OverlayTestTags.DialogSurface).getUnclippedBoundsInRoot()
        val title = onNodeWithText("Dialog title").getUnclippedBoundsInRoot()
        val close = onNodeWithTag(OverlayTestTags.HeaderClose).getUnclippedBoundsInRoot()
        val body = onNodeWithTag("dialogBody").getUnclippedBoundsInRoot()
        assertEquals(400.dp, surface.w)
        assertEquals(16.dp, title.left - surface.left)
        assertEquals(10.dp, title.top - surface.top)
        assertEquals(28.dp, title.h)
        assertEquals(32.dp, close.w)
        assertEquals(32.dp, close.h)
        assertEquals(8.dp, surface.right - close.right)
        assertEquals(8.dp, close.top - surface.top)
        assertEquals(16.dp, body.left - surface.left)
        assertEquals(48.dp, body.top - surface.top)
        assertEquals(16.dp, surface.bottom - body.bottom)
        assertEquals(84.dp, surface.h)
    }

    @Test
    fun dialogHeaderOffsetsWithSubtitle() = runComposeUiTest {
        setContent {
            C5Theme {
                Dialog(onDismissRequest = {}, purpose = DialogPurpose.Required) {
                    DialogHeader(title = "Title", subtitle = "Subtitle", onClose = {})
                    Text("Body", modifier = Modifier.testTag("dialogBody"))
                }
            }
        }
        waitForIdle()
        val surface = onNodeWithTag(OverlayTestTags.DialogSurface).getUnclippedBoundsInRoot()
        val title = onNodeWithText("Title").getUnclippedBoundsInRoot()
        val subtitle = onNodeWithText("Subtitle").getUnclippedBoundsInRoot()
        val body = onNodeWithTag("dialogBody").getUnclippedBoundsInRoot()
        assertEquals(10.dp, title.top - surface.top)
        assertEquals(28.dp, title.h)
        assertEquals(title.bottom, subtitle.top)
        assertEquals(20.dp, subtitle.h)
        assertEquals(68.dp, body.top - surface.top)
        assertEquals(16.dp, surface.bottom - body.bottom)
        assertEquals(104.dp, surface.h)
    }

    @Test
    fun dialogHeaderPlacesStartAndEndSlotsByAstryxEscape() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Dialog(onDismissRequest = {}, purpose = DialogPurpose.Required) {
                        DialogHeader(
                            title = "Slots",
                            onClose = {},
                            startContent = {
                                IconButton(
                                    label = "Back",
                                    icon = C5Icons.ChevronLeft,
                                    onClick = {},
                                    modifier = Modifier.testTag("startButton"),
                                )
                            },
                            endContent = {
                                IconButton(
                                    label = "Edit",
                                    icon = C5Icons.ChevronRight,
                                    onClick = {},
                                    modifier = Modifier.testTag("endButton"),
                                )
                            },
                        )
                        Text("Body", modifier = Modifier.testTag("dialogBody"))
                    }
                }
            }
            waitForIdle()
            val surface = onNodeWithTag(OverlayTestTags.DialogSurface).getUnclippedBoundsInRoot()
            val start = onNodeWithTag("startButton").getUnclippedBoundsInRoot()
            val end = onNodeWithTag("endButton").getUnclippedBoundsInRoot()
            val close = onNodeWithTag(OverlayTestTags.HeaderClose).getUnclippedBoundsInRoot()
            val title = onNodeWithText("Slots").getUnclippedBoundsInRoot()
            val body = onNodeWithTag("dialogBody").getUnclippedBoundsInRoot()
            assertEquals(16.dp, start.top - surface.top)
            assertEquals(16.dp, start.left - surface.left)
            assertEquals(60.dp, title.left - surface.left)
            assertEquals(8.dp, end.top - surface.top)
            assertEquals(8.dp, close.top - surface.top)
            assertEquals(8.dp, surface.right - close.right)
            assertEquals(8.dp, close.left - end.right)
            assertEquals(64.dp, body.top - surface.top)
        }
        runComposeUiTest {
            setContent {
                C5Theme {
                    Dialog(onDismissRequest = {}, purpose = DialogPurpose.Required) {
                        DialogHeader(
                            title = "No close",
                            endContent = {
                                IconButton(
                                    label = "Edit",
                                    icon = C5Icons.ChevronRight,
                                    onClick = {},
                                    modifier = Modifier.testTag("endButton"),
                                )
                            },
                        )
                        Text("Body", modifier = Modifier.testTag("dialogBody"))
                    }
                }
            }
            waitForIdle()
            val surface = onNodeWithTag(OverlayTestTags.DialogSurface).getUnclippedBoundsInRoot()
            val end = onNodeWithTag("endButton").getUnclippedBoundsInRoot()
            val body = onNodeWithTag("dialogBody").getUnclippedBoundsInRoot()
            assertEquals(16.dp, end.top - surface.top)
            assertEquals(16.dp, surface.right - end.right)
            assertEquals(48.dp, body.top - surface.top)
        }
    }

    @Test
    fun drawerHasFixedWidthPaddingAndAstryxHeader() = runComposeUiTest {
        setContent {
            C5Theme {
                Drawer(onDismissRequest = {}, purpose = DialogPurpose.Required) {
                    DrawerHeader(title = "Drawer title", onClose = {})
                    Text("Body", modifier = Modifier.testTag("drawerBody"))
                }
            }
        }
        waitForIdle()
        val surface = onNodeWithTag(OverlayTestTags.DrawerSurface).getUnclippedBoundsInRoot()
        val title = onNodeWithText("Drawer title").getUnclippedBoundsInRoot()
        val close = onNodeWithTag(OverlayTestTags.HeaderClose).getUnclippedBoundsInRoot()
        val body = onNodeWithTag("drawerBody").getUnclippedBoundsInRoot()
        assertEquals(400.dp, surface.w)
        assertEquals(16.dp, title.left - surface.left)
        assertEquals(10.dp, title.top - surface.top)
        assertEquals(28.dp, title.h)
        assertEquals(32.dp, close.w)
        assertEquals(32.dp, close.h)
        assertEquals(8.dp, close.top - surface.top)
        assertEquals(8.dp, surface.right - close.right)
        assertEquals(16.dp, body.left - surface.left)
        assertEquals(48.dp, body.top - surface.top)
    }

    @Test
    fun bottomSheetPlacesHandleOutOfFlowAndPadsContent() = runComposeUiTest {
        setContent {
            C5Theme {
                BottomSheet(onDismissRequest = {}, hasScrim = false) {
                    Text("Sheet body", modifier = Modifier.testTag("sheetBody"))
                }
            }
        }
        waitForIdle()
        val surface = onNodeWithTag(OverlayTestTags.SheetSurface).getUnclippedBoundsInRoot()
        val handle = onNodeWithTag(OverlayTestTags.SheetHandle).getUnclippedBoundsInRoot()
        val body = onNodeWithTag("sheetBody").getUnclippedBoundsInRoot()
        assertEquals(640.dp, surface.w)
        assertEquals(36.dp, handle.w)
        assertEquals(4.dp, handle.h)
        assertEquals(10.dp, handle.top - surface.top)
        assertEquals((handle.left - surface.left), (surface.right - handle.right))
        assertEquals(16.dp, body.left - surface.left)
        assertEquals(24.dp, body.top - surface.top)
        assertEquals(16.dp, surface.bottom - body.bottom)
        assertEquals(60.dp, surface.h)
    }

    @Test
    fun bottomSheetWithoutHandleAndAtCappedMaxHeight() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    BottomSheet(onDismissRequest = {}, hasScrim = false, hasHandle = false) {
                        Text("Sheet body", modifier = Modifier.testTag("sheetBody"))
                    }
                }
            }
            waitForIdle()
            val surface = onNodeWithTag(OverlayTestTags.SheetSurface).getUnclippedBoundsInRoot()
            val body = onNodeWithTag("sheetBody").getUnclippedBoundsInRoot()
            assertEquals(16.dp, body.left - surface.left)
            assertEquals(16.dp, body.top - surface.top)
            assertEquals(16.dp, surface.bottom - body.bottom)
            assertEquals(52.dp, surface.h)
            onNodeWithTag(OverlayTestTags.SheetHandle).assertDoesNotExist()
        }
        runComposeUiTest {
            setContent {
                C5Theme {
                    BottomSheet(
                        onDismissRequest = {},
                        modifier = Modifier.testTag("sheetRoot"),
                        hasScrim = false,
                    ) {
                        Column {
                            repeat(60) { index ->
                                Text("Line $index")
                            }
                        }
                    }
                }
            }
            waitForIdle()
            val root = onNodeWithTag("sheetRoot").getUnclippedBoundsInRoot()
            val surface = onNodeWithTag(OverlayTestTags.SheetSurface).getUnclippedBoundsInRoot()
            val expected = root.h * BottomSheetTokens.MaxHeightFraction
            assertTrue(surface.h <= expected, "surface height ${surface.h} exceeds $expected")
            assertTrue(surface.h >= expected - 1.dp, "surface height ${surface.h} is under $expected")
            assertEquals(root.bottom, surface.bottom)
        }
    }

    @Test
    fun popoverPadsContentMatchesTriggerWidthAndPinsExplicitWidth() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Popover(
                        expanded = true,
                        onDismissRequest = {},
                        trigger = {
                            Box(modifier = Modifier.width(150.dp).height(32.dp).testTag("popTrigger"))
                        },
                    ) {
                        Text("Hi", modifier = Modifier.testTag("popContent"))
                    }
                }
            }
            waitForIdle()
            val surface = onNodeWithTag(OverlayTestTags.PopoverSurface).getUnclippedBoundsInRoot()
            val content = onNodeWithTag("popContent").getUnclippedBoundsInRoot()
            assertEquals(150.dp, surface.w)
            assertEquals(44.dp, surface.h)
            assertEquals(12.dp, content.left - surface.left)
            assertEquals(12.dp, content.top - surface.top)
            assertEquals(12.dp, surface.right - content.right)
            assertEquals(12.dp, surface.bottom - content.bottom)
        }
        runComposeUiTest {
            setContent {
                C5Theme {
                    Popover(
                        expanded = true,
                        onDismissRequest = {},
                        width = 200.dp,
                        trigger = { Box(modifier = Modifier.width(60.dp).height(32.dp)) },
                    ) {
                        Text("Hi", modifier = Modifier.testTag("popContent"))
                    }
                }
            }
            waitForIdle()
            val surface = onNodeWithTag(OverlayTestTags.PopoverSurface).getUnclippedBoundsInRoot()
            assertEquals(200.dp, surface.w)
        }
    }

    @Test
    fun tooltipPaddingHeightAndMaxWidth() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Tooltip(text = "Hint", expanded = true, content = { Text("Trigger") })
                }
            }
            waitForIdle()
            val surface = onNodeWithTag(OverlayTestTags.TooltipSurface).getUnclippedBoundsInRoot()
            val text = onNodeWithText("Hint").getUnclippedBoundsInRoot()
            assertEquals(28.dp, surface.h)
            assertEquals(8.dp, text.left - surface.left)
            assertEquals(4.dp, text.top - surface.top)
            assertEquals(8.dp, surface.right - text.right)
            assertEquals(4.dp, surface.bottom - text.bottom)
            assertEquals(16.dp, surface.w - text.w)
        }
        runComposeUiTest {
            setContent {
                C5Theme {
                    Tooltip(
                        text = "word ".repeat(80),
                        expanded = true,
                        content = { Text("Trigger") },
                    )
                }
            }
            waitForIdle()
            val surface = onNodeWithTag(OverlayTestTags.TooltipSurface).getUnclippedBoundsInRoot()
            assertEquals(300.dp, surface.w)
            assertTrue(surface.h > 28.dp)
        }
    }

    @Test
    fun hoverCardPadsContentAndDoesNotCapWidth() = runComposeUiTest {
        setContent {
            C5Theme {
                HoverCard(expanded = true, trigger = { Text("Trigger") }) {
                    Box(modifier = Modifier.width(400.dp).height(20.dp).testTag("hcContent"))
                }
            }
        }
        waitForIdle()
        val surface = onNodeWithTag(OverlayTestTags.HoverCardSurface).getUnclippedBoundsInRoot()
        val content = onNodeWithTag("hcContent").getUnclippedBoundsInRoot()
        assertEquals(424.dp, surface.w)
        assertEquals(44.dp, surface.h)
        assertEquals(12.dp, content.left - surface.left)
        assertEquals(12.dp, content.top - surface.top)
        assertEquals(12.dp, surface.right - content.right)
        assertEquals(12.dp, surface.bottom - content.bottom)
    }

    @Test
    fun dropdownMenuRowsAndSurfaceMeasurements() = runComposeUiTest {
        setContent {
            C5Theme {
                DropdownMenu(
                    expanded = true,
                    onDismissRequest = {},
                    trigger = { Box(modifier = Modifier.width(200.dp).height(32.dp)) },
                ) {
                    DropdownMenuItem(
                        label = "Small",
                        onClick = {},
                        size = MenuSize.Sm,
                        modifier = Modifier.testTag("itemSm"),
                    )
                    DropdownMenuItem(
                        label = "Medium",
                        onClick = {},
                        size = MenuSize.Md,
                        modifier = Modifier.testTag("itemMd"),
                    )
                    DropdownMenuItem(
                        label = "Large",
                        onClick = {},
                        size = MenuSize.Lg,
                        modifier = Modifier.testTag("itemLg"),
                    )
                }
            }
        }
        waitForIdle()
        val surface = onNodeWithTag(OverlayTestTags.MenuSurface).getUnclippedBoundsInRoot()
        val sm = onNodeWithTag("itemSm").getUnclippedBoundsInRoot()
        val md = onNodeWithTag("itemMd").getUnclippedBoundsInRoot()
        val lg = onNodeWithTag("itemLg").getUnclippedBoundsInRoot()
        val smLabel = onNodeWithText("Small", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals(200.dp, surface.w)
        assertEquals(28.dp, sm.h)
        assertEquals(32.dp, md.h)
        assertEquals(36.dp, lg.h)
        assertEquals(4.dp, sm.left - surface.left)
        assertEquals(4.dp, sm.top - surface.top)
        assertEquals(2.dp, md.top - sm.bottom)
        assertEquals(2.dp, lg.top - md.bottom)
        assertEquals(4.dp, surface.right - sm.right)
        assertEquals(8.dp, smLabel.left - sm.left)
        assertEquals(4.dp, surface.bottom - lg.bottom)
        assertEquals(4.dp + 28.dp + 2.dp + 32.dp + 2.dp + 36.dp + 4.dp, surface.h)
    }

    @Test
    fun contextMenuMinWidthAndMoreMenuTriggerAndRow() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    ContextMenu(
                        expanded = true,
                        onExpandedChange = {},
                        content = { Box(modifier = Modifier.size(48.dp)) },
                    ) {
                        DropdownMenuItem(
                            label = "Open",
                            onClick = {},
                            modifier = Modifier.testTag("ctxItem"),
                        )
                    }
                }
            }
            waitForIdle()
            val surface = onNodeWithTag(OverlayTestTags.MenuSurface).getUnclippedBoundsInRoot()
            val item = onNodeWithTag("ctxItem").getUnclippedBoundsInRoot()
            val label = onNodeWithText("Open", useUnmergedTree = true).getUnclippedBoundsInRoot()
            assertEquals(160.dp, surface.w)
            assertEquals(32.dp, item.h)
            assertEquals(4.dp, item.left - surface.left)
            assertEquals(4.dp, item.top - surface.top)
            assertEquals(8.dp, label.left - item.left)
        }
        runComposeUiTest {
            setContent {
                C5Theme {
                    MoreMenu(expanded = false) {
                        DropdownMenuItem(label = "Rename", onClick = {})
                    }
                }
            }
            waitForIdle()
            val trigger = onNodeWithContentDescription("More options").getUnclippedBoundsInRoot()
            assertEquals(32.dp, trigger.w)
            assertEquals(32.dp, trigger.h)
        }
        runComposeUiTest {
            setContent {
                C5Theme {
                    MoreMenu(expanded = true, onExpandedChange = {}) {
                        DropdownMenuItem(
                            label = "Rename",
                            onClick = {},
                            modifier = Modifier.testTag("moreItem"),
                        )
                    }
                }
            }
            waitForIdle()
            val item = onNodeWithTag("moreItem").getUnclippedBoundsInRoot()
            assertEquals(32.dp, item.h)
        }
    }

    @Test
    fun commandPaletteSurfaceInputRowItemAndFooter() = runComposeUiTest {
        setContent {
            C5Theme {
                CommandPalette(
                    onDismissRequest = {},
                    modifier = Modifier.testTag("cpRoot"),
                    placeholder = "Search commands",
                    footer = {
                        CommandPaletteFooter(modifier = Modifier.testTag("cpFooter"))
                    },
                ) {
                    CommandPaletteItem(
                        label = "Open file",
                        onClick = {},
                        modifier = Modifier.testTag("cpItem"),
                    )
                }
            }
        }
        waitForIdle()
        val root = onNodeWithTag("cpRoot").getUnclippedBoundsInRoot()
        val surface = onNodeWithTag(OverlayTestTags.CommandPaletteSurface).getUnclippedBoundsInRoot()
        val placeholder = onNodeWithText("Search commands", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val item = onNodeWithTag("cpItem").getUnclippedBoundsInRoot()
        val label = onNodeWithText("Open file", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val footer = onNodeWithTag("cpFooter").getUnclippedBoundsInRoot()
        val footerText = onNodeWithText("↑↓ to navigate").getUnclippedBoundsInRoot()
        assertEquals(640.dp, surface.w)
        assertEquals(126.dp, surface.h)
        assertEquals((surface.left - root.left), (root.right - surface.right))
        assertEquals((surface.top - root.top), (root.bottom - surface.bottom))
        assertEquals(12.dp, placeholder.top - surface.top)
        assertEquals(40.dp, placeholder.left - surface.left)
        assertEquals(36.dp, item.h)
        assertEquals(49.dp, item.top - surface.top)
        assertEquals(4.dp, item.left - surface.left)
        assertEquals(12.dp, label.left - item.left)
        assertEquals(36.dp, footer.h)
        assertEquals(8.dp, footerText.top - footer.top)
        assertEquals(16.dp, footerText.left - surface.left)
    }

    @Test
    fun commandPaletteGroupEmptyAndScrollingMaxHeight() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    CommandPalette(onDismissRequest = {}) {
                        CommandPaletteGroup(
                            heading = "Actions",
                            modifier = Modifier.testTag("cpGroup"),
                        ) {
                            CommandPaletteItem(
                                label = "Open",
                                onClick = {},
                                modifier = Modifier.testTag("groupItem"),
                            )
                        }
                    }
                }
            }
            waitForIdle()
            val group = onNodeWithTag("cpGroup").getUnclippedBoundsInRoot()
            val heading = onNodeWithText("Actions").getUnclippedBoundsInRoot()
            val item = onNodeWithTag("groupItem").getUnclippedBoundsInRoot()
            assertEquals(74.dp, group.h)
            assertEquals(12.dp, heading.left - group.left)
            assertEquals(8.dp, heading.top - group.top)
            assertEquals(34.dp, item.top - group.top)
            assertEquals(36.dp, item.h)
            assertEquals(4.dp, group.bottom - item.bottom)
        }
        runComposeUiTest {
            setContent {
                C5Theme {
                    CommandPalette(onDismissRequest = {}) {
                        CommandPaletteEmpty(modifier = Modifier.testTag("cpEmpty"))
                    }
                }
            }
            waitForIdle()
            val empty = onNodeWithTag("cpEmpty").getUnclippedBoundsInRoot()
            val surface = onNodeWithTag(OverlayTestTags.CommandPaletteSurface).getUnclippedBoundsInRoot()
            assertEquals(84.dp, empty.h)
            assertEquals(174.dp, surface.h)
        }
        runComposeUiTest {
            setContent {
                C5Theme {
                    CommandPalette(onDismissRequest = {}) {
                        repeat(30) { index ->
                            CommandPaletteItem(label = "Item $index", onClick = {})
                        }
                    }
                }
            }
            waitForIdle()
            val surface = onNodeWithTag(OverlayTestTags.CommandPaletteSurface).getUnclippedBoundsInRoot()
            assertEquals(480.dp, surface.h)
        }
    }

    @Test
    fun calendarRendersAstryxDimensions() = runComposeUiTest {
        setContent {
            C5Theme {
                Calendar(
                    modifier = Modifier.testTag("calendar"),
                    value = CalendarDate(2026, 2, 1),
                    hasOutsideDays = false,
                    weekStartsOn = 0,
                )
            }
        }
        waitForIdle()
        val calendar = onNodeWithTag("calendar").getUnclippedBoundsInRoot()
        val prev = onNodeWithContentDescription("Previous month").getUnclippedBoundsInRoot()
        val next = onNodeWithContentDescription("Next month").getUnclippedBoundsInRoot()
        val label = onNodeWithText("February 2026").getUnclippedBoundsInRoot()
        val day = onNodeWithText("1").getUnclippedBoundsInRoot()
        assertEquals(248.dp, calendar.w)
        assertEquals(32.dp, prev.w)
        assertEquals(32.dp, prev.h)
        assertEquals(32.dp, next.w)
        assertEquals(32.dp, next.h)
        assertEquals(12.dp, prev.left - calendar.left)
        assertEquals(12.dp, prev.top - calendar.top)
        assertEquals(12.dp, calendar.right - next.right)
        assertEquals(20.dp, label.h)
        assertEquals(28.dp, day.w)
        assertEquals(28.dp, day.h)
        assertEquals(14.dp, day.left - calendar.left)
        assertEquals(90.dp, day.top - calendar.top)
    }

    @Test
    fun lightboxControlsCounterAndCaptionGeometry() {
        runComposeUiTest {
            setContent {
                C5Theme {
                    Lightbox(
                        onDismissRequest = {},
                        modifier = Modifier.testTag("lightboxRoot"),
                        pageCount = 3,
                        defaultIndex = 1,
                        caption = "Sunset",
                        media = { page -> Text("Media $page") },
                    )
                }
            }
            waitForIdle()
            val root = onNodeWithTag("lightboxRoot").getUnclippedBoundsInRoot()
            val close = onNodeWithTag(OverlayTestTags.LightboxClose).getUnclippedBoundsInRoot()
            val prev = onNodeWithTag(OverlayTestTags.LightboxPrev).getUnclippedBoundsInRoot()
            val next = onNodeWithTag(OverlayTestTags.LightboxNext).getUnclippedBoundsInRoot()
            val counter = onNodeWithTag(OverlayTestTags.LightboxCounter, useUnmergedTree = true).getUnclippedBoundsInRoot()
            val counterText = onNodeWithText("2 / 3", useUnmergedTree = true).getUnclippedBoundsInRoot()
            val band = onNodeWithTag(OverlayTestTags.LightboxCaption, useUnmergedTree = true).getUnclippedBoundsInRoot()
            val captionText = onNodeWithTag(OverlayTestTags.LightboxCaptionText, useUnmergedTree = true).getUnclippedBoundsInRoot()
            assertEquals(32.dp, close.w)
            assertEquals(32.dp, close.h)
            assertEquals(12.dp, close.top - root.top)
            assertEquals(12.dp, root.right - close.right)
            assertEquals(32.dp, prev.w)
            assertEquals(32.dp, prev.h)
            assertEquals(12.dp, prev.left - root.left)
            assertEquals(prev.top - root.top, root.bottom - prev.bottom)
            assertEquals(32.dp, next.w)
            assertEquals(32.dp, next.h)
            assertEquals(12.dp, root.right - next.right)
            assertEquals(next.top - root.top, root.bottom - next.bottom)
            assertEquals(20.dp, counter.h)
            assertEquals(12.dp, counter.top - root.top)
            assertEquals(12.dp, counter.left - root.left)
            assertEquals(8.dp, counterText.left - counter.left)
            assertEquals(0.dp, counterText.top - counter.top)
            assertEquals(20.dp, counterText.h)
            assertEquals(60.dp, band.h)
            assertEquals(root.left, band.left)
            assertEquals(root.right, band.right)
            assertEquals(root.bottom, band.bottom)
            assertEquals(28.dp, captionText.h)
            assertEquals(0.dp, captionText.top - band.top)
            assertEquals(captionText.left - band.left, band.right - captionText.right)
        }
        runComposeUiTest {
            setContent {
                C5Theme {
                    Lightbox(
                        onDismissRequest = {},
                        pageCount = 1,
                        caption = "caption ".repeat(120),
                        media = { Text("Solo") },
                    )
                }
            }
            waitForIdle()
            val band = onNodeWithTag(OverlayTestTags.LightboxCaption, useUnmergedTree = true).getUnclippedBoundsInRoot()
            val captionText = onNodeWithTag(OverlayTestTags.LightboxCaptionText, useUnmergedTree = true).getUnclippedBoundsInRoot()
            assertEquals(60.dp, band.h)
            assertEquals(600.dp, captionText.w)
            assertEquals(48.dp, captionText.h)
            onNodeWithTag(OverlayTestTags.LightboxPrev).assertDoesNotExist()
            onNodeWithTag(OverlayTestTags.LightboxNext).assertDoesNotExist()
        }
    }
}
