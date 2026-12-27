# Gap audit: c5sastryx vs Astryx v0.7.36

Snapshot of what is still missing compared to `@astryxdesign/core` v0.7.36 (`dist/`), taken
after commit 90faac3. Web/DOM-only props (ref, as, className, style, aria/data attributes,
htmlName/autoComplete/form attributes, DOM ids, href/target/rel navigation, async
changeAction) are excluded everywhere. In progress at the time: Calendar range mode and
DateRangeInput; DateTimeInput is done (f7c4bbd).

## Missing components

| Astryx | Note |
|---|---|
| AlertDialog | missing |
| Center, Grid (+GridSpan), HStack, VStack, Stack (+StackItem) | layout primitives missing |
| Section | missing |
| MobileNav (+MobileNavToggle) | missing |
| NavHeadingMenu / NavHeadingMenuItem | missing (NavMenu exists) |
| Resizable (+ResizeHandle) | missing |
| Swipe / swipe actions | missing; also absent on Item/List |
| TransferList | standalone missing (TransferListSelector exists) |
| ToastViewport / ToastProvider / useToast | host missing (Toast exists) |

Missing subcomponents:
- DropdownMenu: CheckboxItem, RadioGroup, RadioItem, SubMenu.
- Chat: ToolCalls, TokenizedText, ComposerDrawer, ComposerTokenElement, PastedTextToken,
  LayoutScrollButton.

Skipped as React/web infrastructure: SnapPaging, Indicator, InteractiveRoleContext,
SizeContext, Layer, NavItem (styles only).

## Structural mismatches (highest priority)

| Component | c5sastryx today | Astryx |
|---|---|---|
| ComplexSelector | static multi-select dropdown | render-prop dialog shell (children(value, onChange, close), renderTrigger, placement, ...) |
| ListInput | `List<String>` | generic `T` with columns, getItemKey, createItem, item/field status, reorderable |
| PowerSearch | plain search input | structured filter builder (config, filters, onChange(filters, changeType, index), ...) |
| Stepper | numeric stepper input | step list (activeStep, Step model, orientation, onStepClick, density) |
| Tokenizer / Typeahead | static options, String values | async searchSource, renderItem/renderToken, debounce, hasCreate, ... |
| Table | manual composition | data-driven data/columns/idKey, plugins, virtualization |
| Toast | `body: String`, no host | renderContent + ToastViewport/Provider |

## Missing props on existing components

| Component | Missing |
|---|---|
| AppShell | mobileNav, hiddenRegions |
| Avatar | tooltip; AvatarGroupOverflow onClick |
| BottomSheet | label, height, snapPoints |
| Breadcrumbs | custom separator, label; item menu, menuSize |
| Button / IconButton | width, tooltip, isInterruptible; ToggleButton tooltip, value |
| Calendar | handleRef (navigateTo); weekStartsOn as Int only; non-Gregorian systems unsupported by design |
| Card | width, height, maxWidth, minHeight; SelectableCard labelField, renderIndicator |
| Carousel | SnapPaging config (hasSnap is Boolean) |
| Chat | ChatLayout scrollButton/scrollRef; MessageList scrollToTopAction, gap, align, isStreaming; Bubble width; Metadata footer; Composer headerContext, drawer, input, sendButton, status, statusPosition; ComposerInput triggers, debounceMs, hasHistory, pasteAsToken, onFiles, onKeyDown; SendButton sendIcon/stopIcon; DictationButton full dictation object |
| CheckboxInput / CheckboxList | status/statusVariant, isRequired, isOptional, isReadOnly, disabledMessage, width; item align |
| Code / CodeBlock / CodeDiff | Code size; CodeBlock width, tokenizer, highlightMode, syntaxTheme; CodeDiff codeLanguages, syntaxTheme, collapsible config |
| Collapsible | animatedLayout |
| CommandPalette | isInline, searchSource, input, renderItem, emptySearchText, emptyBootstrapText |
| ContextMenu / MoreMenu | data-driven items, presentation |
| DateInput | disabledMessage |
| Dialog | isInline, maxHeight, position; header endContentEdgeCompensation |
| Divider | isFullBleed |
| Drawer | isFullWidthOnMobile; header endContentEdgeCompensation |
| DropdownMenu | menuMaxHeight, header, footer, hasChevron, presentation, data items |
| EmptyState | headingLevel |
| Field | labelIcon, labelTooltip, width, isGroupLabel |
| FileInput | maxSize, maxFiles, isLoading, placeholder, mode, disabledMessage, width, labelTooltip |
| FormLayout | direction, defaultOptionality, defaultEntryErrorBehavior |
| HoverCard | label, onOpenChange, isDefaultOpen, focusTrigger, touchTrigger, hasHoverIndication |
| Icon | named icon registry (IconName), variant |
| InputGroup | label, isLabelHidden, description, isOptional, isRequired, labelTooltip, disabledMessage |
| Item / List | swipe*, animatedLayout, reorderable, edge, edgeCompensation, itemKey |
| Layout | defaultHasDividers; LayoutPanel resizable; LayoutHeader paddingBlockEnd |
| Lightbox | hasAutoPlay |
| Link | URI opening, tooltip, type/size/weight/display |
| Markdown | plugins, inlinePlugins, components, codeLanguages; cancellable onLinkClick |
| MultiSelector | hasClear, hasSelectAll, hasCreate, triggerDisplay, formatValue, maxBadges, renderOption, variant, startIcon, search/empty texts, isLoading, isReadOnly, presentation, isDefaultOpen, renderTrigger, disabledMessage, width, labelTooltip |
| SideNav | resizable, collapsible config; heading headerEndContent, menu; item actions, nested children; collapse button size |
| TopNav | label; heading logo, logoLabel, headerEndContent, menu; item isIconOnly, size; menus delay/hideDelay/data items; mega menu featured, onOpenChange |
| NumberInput | units, isIntegerOnly, formatValue, hasClear, startIcon, labelIcon, entry-error props, isWheelEnabled, hasAutoFocus, disabledMessage, width, labelTooltip |
| Outline | offset, hasScrollOnClick |
| OverflowList | behavior |
| Pagination | built-in pageSizeOptions/onPageSizeChange |
| Popover | enabled, isModal, role, hasCloseButton, closeButtonLabel, hasAutoFocus, hasLightDismiss, hasEscapeDismiss, presentation |
| ProgressBar | isLabelHidden, marks |
| RadioList | status, disabledMessage, isRequired, isOptional, labelTooltip, width; item align |
| ScrollableArea | overscroll, stickyContainment, isFullBleed, sizing and padding variants |
| SegmentedControl | disabledMessage |
| Selector | hasClear, variant, startIcon, isLoading, search/empty texts, renderOption, renderValue, indicatorPosition, placement, presentation, isDefaultOpen, renderTrigger, isReadOnly, disabledMessage, width, labelTooltip; option icon, layout, endContent |
| Slider | range mode, orientation, formatValue, valueDisplay, marks, status, disabledMessage, isOptional, isRequired, labelTooltip, width |
| StatusDot | tooltip |
| Switch | status, isRequired, isOptional, disabledMessage, labelTooltip, labelSpacing, width |
| TabList / Tab | isFullBleed, edge, overflow; Tab isLabelHidden |
| Table | emptyState, rowIndexStart, rowCount; cell colSpan, rowSpan, scope, contextMenuActions |
| Text | size, weight, display, hasTruncateTooltip, wordBreak, textWrap, justify, hasCapsize, hasStrikethrough, hasTabularNumbers |
| TextArea | isLoading, startIcon, hasSpellCheck, maxLength, size, hasAutoFocus, onPaste, disabledMessage, width, labelTooltip, focus callbacks |
| TextInput | type (password/email/...), hasClear, isLoading, hasAutoFocus, hasSpellCheck, disabledMessage, width, labelTooltip, key/focus callbacks |
| Thumbnail | showRemoveOn |
| TimeInput | nativePicker, presentation, entry-error props, hasAutoFocus, disabledMessage, width, labelTooltip |
| Timer / Timestamp | semantic size/weight; Timestamp timezoneID, hasTooltip, tooltipEntries, isTimezoneShown |
| Token | description, isLabelHidden |
| Toolbar | variant, dividers |
| Tooltip | focusTrigger, touchTrigger, onOpenChange, hasHoverIndication, isDefaultOpen |
| TreeList | animatedLayout |

No gaps in main props: AspectRatio, Badge, Banner, Blockquote, ButtonGroup,
ToggleButtonGroup, Citation, CommentPin, InfoTip, FieldStatus, Overlay, MetadataList,
VisuallyHidden, Kbd, SelectableCardGroup, SideNavSection, NavIcon, Skeleton, Spinner,
TransferListSelector, TabMenu.
