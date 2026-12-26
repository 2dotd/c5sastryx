# Handoff for c5s-q1..q4 (coordinator: hl-763c348e)

Read first: `STRUCTURE.md` (Material3-style layout + phase gates + test plan) and `CONVENTIONS.md`.
Specs: `/Users/votiendat/WorkSpace/prent/prent-ui/.astryx-penpot/` (tokens.js = truth for values; comps/, n2/, n3/, n3b/, n4/, qa/, LAYOUT-RULE.md). Astryx MCP is available. Material3 reference: `/Users/votiendat/WorkSpace/prent/application/androidx/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/`.

## State at handoff (previous opencode agents stopped mid-migration)
- Pushed to origin/main: scaffold (b2eee14). Build cmds: `./kotlin build -p jvm`, `./kotlin test -p jvm`.
- Uncommitted WIP: tokens/ (9 files), theme/ (8 files, OLD naming C5*), new flat ColorScheme.kt (migration started), foundation/ (5 files, OLD location), catalog pages, ThemeSmokeTest/ThemeTokensTest.
- jvm build currently FAILS (3 errors):
  1. ColorScheme.kt:343 Unresolved reference 'C5Theme' (half-migrated theme).
  2-3. foundation/Indication.kt:123 wrong argument order (Float/LayoutDirection/Density) in an Outline/createOutline call.
- Duplicate: theme/ColorSchemeKeyTokens.kt and tokens/ColorSchemeKeyTokens.kt — keep only tokens/ (internal).

## Target (STRUCTURE.md)
Flat package `io.c5s.astryx`: C5Theme.kt, ColorScheme.kt, Typography.kt, Shapes.kt, Spacing.kt, Sizes.kt, Elevation.kt, MotionScheme.kt, ContentColor.kt, Text.kt, Surface.kt, Indication.kt, Icon.kt, one file per component family. `tokens/` internal. `internal/` helpers. `icons/C5Icons.kt`. No `theme/` or `foundation/` dirs. Classes without C5 prefix except `C5Theme`.

## Roles
| Agent | Phase 1 (core, with tests) | Phase 2 (after "CORE OK") |
|---|---|---|
| q1 | tokens/ + C5Theme/ColorScheme/Typography/Shapes/Spacing/Sizes/Elevation/MotionScheme (finish migration, delete theme/), ThemeTokensTest | 21 primitives: Text ext, Heading, Link, Code, Kbd, Blockquote, Divider, Badge, Token, StatusDot, Avatar(+Group, StatusDot), Spinner, Skeleton, ProgressBar, AspectRatio, Thumbnail, Timestamp, InfoTip, ScrollableArea, VisuallyHidden |
| q2 | catalog shell (Main.kt nav + light/dark, CatalogSection/ComponentCard, FoundationPage, 5 stub pages) + smoke test; keep build green | inputs: Button(+IconButton, ButtonGroup, ToggleButton), Checkbox(+List), Radio, Switch, SegmentedControl, SelectableCardGroup, Slider, Stepper, Field(+InputGroup, FormLayout), TextInput, TextArea, NumberInput, DateInput, TimeInput, FileInput, ListInput, Selector(+Multi/Complex), Typeahead, Tokenizer, PowerSearch |
| q3 | move foundation/* to flat ContentColor/Text/Surface/Indication (+internal/ProvideContentColorTextStyle), fix Indication.kt + Text.kt (textAlign non-null), FoundationTest | display: Card, Item, List(+ListItem), MetadataList(+Item), Table, Pagination, TreeList, OverflowList, EmptyState, Banner, Toast, Timer, Collapsible, Carousel, Markdown, CodeBlock, CodeDiff, Citation, Outline, CommentPin |
| q4 | Icon.kt + icons/C5Icons.kt (Close, Check, ChevronLeft/Right/Up/Down, More, Search, Plus, Minus, Calendar, Info, Warning, Error, Success, Clock, Upload, ArrowUp, ArrowDown, Eye, EyeOff, Menu, Send), IconTest, review CONVENTIONS.md | overlay: Overlay, Popover, Tooltip, HoverCard, Dialog, Drawer, BottomSheet, DropdownMenu, ContextMenu, MoreMenu, CommandPalette, Calendar, Lightbox · layout: AppShell, Layout, Navigation, Breadcrumbs, Tabs, Toolbar, Chat |

Dependency direction: core <- primitives <- inputs <- display <- overlay/layout. Inputs popups use compose `Popup` + Surface via `internal/DropdownPopup.kt` (no dependency on overlay).

## Rules
- TESTS GO IN `c5sastryx/test@jvm/io/c5s/astryx/` (JVM-only source dir, Kotlin Toolchain convention). Never create files in `c5sastryx/test/` — that dir is commonTest for ALL targets and Compose UI test APIs are jvm-only, so anything there breaks the full native build. Existing tests were moved `test/` → `test@jvm/`; when committing your family, `git add` the `test@jvm` paths (git shows the old paths as deleted).
- Only edit your own files. Need something in another agent's file? Message that agent via herdr link.
- GIT (updated): when YOUR part passes `./kotlin build -p jvm` + `./kotlin test -p jvm`, commit and push it yourself:
  `git add <only your files>` (never `git add -A`/`.`; never add build/, .kotlin/, .mcp.json, secrets) →
  `git commit -m "<area>: <what>" -m "Co-Authored-By: <your agent name>"` → `git pull --rebase origin main` → re-run build+test → `git push origin main`.
  Never force-push, never rewrite history. If rebase conflicts in another agent's file, stop and message that agent + coordinator.
  Then report to coordinator: commit hash + what was pushed. No accepting licenses / system changes without asking coordinator. Do not launch the catalog GUI.
- Report to `hl-763c348e` via herdr link: "THEME PASS" / "CATALOG PASS" / "FOUNDATION PASS" / "ICON PASS" when `./kotlin build -p jvm` + `./kotlin test -p jvm` pass. Write code immediately; don't re-read specs at length.
