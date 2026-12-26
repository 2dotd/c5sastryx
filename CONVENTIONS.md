# CONVENTIONS — c5sastryx component rules

Mọi component của kit **bắt buộc** theo các quy tắc dưới đây. Cấu trúc file/package theo
`STRUCTURE.md` (giống `androidx.compose.material3`: package phẳng, một file cho mỗi họ component).
Giá trị thiết kế lấy từ Astryx Penpot (`tokens.js` là nguồn đúng); Material3 chỉ là mẫu kiến trúc
code, **không** lấy màu/kích thước/hình dạng từ Material3.

## 1. Vị trí file và package

Tất cả code thư viện nằm trong **một package phẳng `io.c5s.astryx`** (không có
`components.<group>`, không có `theme/` hay `foundation/`):

| Loại | Vị trí | Ghi chú |
|---|---|---|
| Core / theme | `c5sastryx/src/io/c5s/astryx/*.kt` | `C5Theme.kt`, `ColorScheme.kt`, `Typography.kt`, `Shapes.kt`, `Spacing.kt`, `Sizes.kt`, `Elevation.kt`, `MotionScheme.kt`, `ContentColor.kt`, `Text.kt`, `Surface.kt`, `Indication.kt`, `Icon.kt` |
| Component | `c5sastryx/src/io/c5s/astryx/<Family>.kt` | Một file cho mỗi họ component: `Button.kt`, `Checkbox.kt`, `Card.kt`, `Dialog.kt`, ... (chỉ tách `XxxDefaults.kt` khi file quá lớn, như `IconButtonDefaults.kt`) |
| Icon | `c5sastryx/src/io/c5s/astryx/icons/C5Icons.kt` | 23 `ImageVector` 24×24: `Close`, `Check`, `ChevronLeft/Right/Up/Down`, `More`, `Search`, `Plus`, `Minus`, `Calendar`, `Info`, `Warning`, `Error`, `Success`, `Clock`, `Upload`, `ArrowUp`, `ArrowDown`, `Eye`, `EyeOff`, `Menu`, `Send` |
| Tokens | `c5sastryx/src/io/c5s/astryx/tokens/*.kt` | Package `io.c5s.astryx.tokens`, **ALL internal**: `ColorSchemeKeyTokens`, `TypographyKeyTokens`, `ShapeKeyTokens`, `SizeTokens`, `SpacingTokens`, `ElevationTokens`, `MotionTokens`, `ColorLightTokens`, `ColorDarkTokens`, và `<Component>Tokens.kt` theo component |
| Helper dùng chung | `c5sastryx/src/io/c5s/astryx/internal/*.kt` | Package `io.c5s.astryx.internal`: `ProvideContentColorTextStyle`, `DropdownPopup`, helper chia sẻ |

`XxxDefaults` nằm cùng file với component (hoặc `XxxDefaults.kt` khi file lớn); `XxxColors` là
`@Immutable data class` cùng file.

Quy tắc đặt tên: camelCase của key trong Astryx `tokens.js` (`background-surface` →
`backgroundSurface`); key token PascalCase (`ColorSchemeKeyTokens.BackgroundSurface`). Class
không có tiền tố `C5` (trừ `C5Theme`, và các tên core đã có: `C5Icons`, `C5OverlayIndication`).

## 2. Cấu trúc một component

Mỗi họ `Xxx` gồm:

- Composable chính `Xxx(...)` + các overload (ví dụ `Surface(onClick)`).
- `object XxxDefaults` — default colors/sizes/shape; **default của tham số chỉ lấy từ đây**.
- `@Immutable data class XxxColors` — chỉ chứa `Color`; `data class` tự có `copy()`, `equals`,
  `hashCode`.
- `tokens/XxxTokens.kt` (internal) — map token Astryx cho component: màu là
  `ColorSchemeKeyTokens.*`, shape là `ShapeKeyTokens.*`, chữ là `TypographyKeyTokens.*`, kích
  thước là `Dp` từ `tokens/`.

```kotlin
package io.c5s.astryx

@Composable
public fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.colors(),
    content: @Composable RowScope.() -> Unit,
) { ... }

public object ButtonDefaults {
    @Composable
    public fun colors(
        containerColor: Color = ButtonPrimaryTokens.ContainerColor.value,
        contentColor: Color = ButtonPrimaryTokens.LabelTextColor.value,
    ): ButtonColors = ButtonColors(containerColor, contentColor)
}

@Immutable
public data class ButtonColors(
    val containerColor: Color,
    val contentColor: Color,
)
```

```kotlin
// tokens/ButtonTokens.kt — package io.c5s.astryx.tokens, internal
internal object ButtonPrimaryTokens {
    val ContainerColor = ColorSchemeKeyTokens.Accent
    val LabelTextColor = ColorSchemeKeyTokens.OnAccent
    val ContainerHeight = SizeTokens.elementMd
    val ContainerShape = ShapeKeyTokens.Element
}
```

## 3. Quy ước tham số

- `modifier: Modifier = Modifier` luôn ở vị trí thứ 2: sau các tham số bắt buộc (`onClick`, `value`,
  `checked`, ...), trước `colors`/`shape`/`size`/... và `content` luôn cuối cùng.
- `colors: XxxColors = XxxDefaults.colors()` — không hard-code màu trong body.
- Màu state (disabled/hover/selected...) đặt trong `XxxColors`/`XxxDefaults` bằng hàm hoặc token,
  không rải rác trong composable.
- Tham số chuỗi/boolean/`enabled` theo thứ tự: bắt buộc → `modifier` → state/`enabled` →
  `colors`/`shape`/`size` → `content`.
- `XxxColors` có thể có hàm state (ví dụ `containerColor(enabled: Boolean)`) khi cần.

## 4. Chỉ dùng token — không raw value

Component đọc giá trị **chỉ** qua `XxxTokens` → key token → theme:

- Màu: `ColorSchemeKeyTokens.*` + `.value` (hoặc `C5Theme.colorScheme.*` cho default trong
  `XxxDefaults`).
- Shape: `ShapeKeyTokens.*` + `.value`, hoặc `C5Theme.shapes.element` (control),
  `.container` (card/panel/dialog), `.inner` (nested), `.full` (pill), `.page`, `.chat`, `.dataKey`.
- Chữ: `TypographyKeyTokens.*` + `.value`, hoặc `C5Theme.typography.*` (`display*`, `heading1..6`,
  `body`, `large`, `label`, `code`, `supporting`).
- Spacing: `C5Theme.spacing.spacing0..spacing12` (0, 0.5, 1, 1.5, 2, 3, ... 12).
- Kích thước control: `C5Theme.sizes.elementSm/elementMd/elementLg` (28/32/36dp),
  `sizes.borderWidth` (1dp), `sizes.focusWidth`, `sizes.focusOffset`.
- Elevation: `C5Theme.elevation` + `ElevationLevel` (shadow layer theo light/dark).
- Motion: `C5Theme.motionScheme.durationFast/durationMedium/durationSlow/durationExit` và
  `easeStandard/easeEntrance/easeMove/easeExit`.

**KHÔNG** hex/px hard-code, **KHÔNG** `Color(0x...)`, **KHÔNG** `16.dp` tự đặt trong component.
Ngoại lệ duy nhất là nội bộ `IconDefaults` (thang size icon Astryx: xsm 12, sm 16, md 20, lg 24dp).

## 5. Dùng core primitives

- Text: luôn qua `io.c5s.astryx.Text` (không gọi `BasicText`/`Text` gốc trực tiếp). `Text` mặc
  định đọc `LocalTextStyle` (đã merge `style`) và `LocalContentColor`.
- Surface/khung: dùng `Surface(...)` (có overload `onClick`), chọn shape từ `C5Theme.shapes`.
  `Surface` tự provide `contentColor` vào `LocalContentColor` cho subtree.
- Shadow: `Modifier.c5Elevation(ElevationLevel.X, shape)` — không tự viết `Modifier.shadow`.
- Icon: `Icon(imageVector, contentDescription, modifier = ..., size = IconDefaults.Size,
  tint = LocalContentColor.current)`; bộ icon built-in là `io.c5s.astryx.icons.C5Icons`
  (`C5Icons.Close`, `C5Icons.Search`, ...). Icon decorative truyền `contentDescription = null`;
  icon có nghĩa truyền mô tả để set semantics `Role.Image`.
- Hover/pressed/focus: để `LocalIndication` (C5Theme đã provide `C5OverlayIndication`); component
  chỉ cần `clickable`/`Surface(onClick)`. Nếu cần shape khác (pill, circle), tạo
  `C5OverlayIndication` riêng với shape đó. Focus ring dùng `sizes.focusWidth/focusOffset`.
- Motion: dùng duration/easing từ `C5Theme.motionScheme`; `durationFast` cho tương tác thường
  xuyên, `durationMedium` cho panel/dialog.
- Popup của inputs: compose `Popup` + `Surface` qua helper `internal/DropdownPopup.kt` — inputs
  không phụ thuộc overlay.

## 6. Phân chia nhóm và quyền sở hữu

Kiến trúc phẳng nên quyền sở hữu theo **FILE** (không theo package):

| Nhóm | File component | Agent | Trang catalog |
|---|---|---|---|
| Core/theme | `C5Theme.kt`, `ColorScheme.kt`, `Typography.kt`, `Shapes.kt`, `Spacing.kt`, `Sizes.kt`, `Elevation.kt`, `MotionScheme.kt`, `tokens/` | q1 | `FoundationPage.kt` |
| Foundation | `ContentColor.kt`, `Text.kt`, `Surface.kt`, `Indication.kt`, `internal/ProvideContentColorTextStyle.kt` | q3 | — |
| Icon | `Icon.kt`, `icons/C5Icons.kt` | q4 | `PrimitivesPage.kt` (icon demo) |
| Primitives | `Text` extensions, `Heading`, `Link`, `Code`, `Kbd`, `Blockquote`, `Divider`, `Badge`, `Token`, `StatusDot`, `Avatar(+Group, StatusDot)`, `Spinner`, `Skeleton`, `ProgressBar`, `AspectRatio`, `Thumbnail`, `Timestamp`, `InfoTip`, `ScrollableArea`, `VisuallyHidden` | q1 | `PrimitivesPage.kt` |
| Inputs | `Button(+IconButton, ButtonGroup, ToggleButton)`, `Checkbox(+List)`, `Radio`, `Switch`, `SegmentedControl`, `SelectableCardGroup`, `Slider`, `Stepper`, `Field(+InputGroup, FormLayout)`, `TextInput`, `TextArea`, `NumberInput`, `DateInput`, `TimeInput`, `FileInput`, `ListInput`, `Selector(+Multi/Complex)`, `Typeahead`, `Tokenizer`, `PowerSearch` | q2 | `InputsPage.kt` |
| Display | `Card`, `Item`, `List(+ListItem)`, `MetadataList(+Item)`, `Table`, `Pagination`, `TreeList`, `OverflowList`, `EmptyState`, `Banner`, `Toast`, `Timer`, `Collapsible`, `Carousel`, `Markdown`, `CodeBlock`, `CodeDiff`, `Citation`, `Outline`, `CommentPin` | q3 | `DisplayPage.kt` |
| Overlay | `Overlay`, `Popover`, `Tooltip`, `HoverCard`, `Dialog`, `Drawer`, `BottomSheet`, `DropdownMenu`, `ContextMenu`, `MoreMenu`, `CommandPalette`, `Calendar`, `Lightbox` | q4 | `OverlayPage.kt` |
| Layout | `AppShell`, `Layout`, `Navigation`, `Breadcrumbs`, `Tabs`, `Toolbar`, `Chat` | q4 | `LayoutPage.kt` |

Dependency direction: `core <- primitives <- inputs <- display <- overlay/layout`.
**Mỗi agent chỉ sửa file của mình** (+ `tokens/<Component>Tokens.kt` + trang catalog của nhóm
mình). Cần thay đổi file agent khác → nhắn agent đó qua herdr link; không sửa chéo. Năm file
`*Page.kt` trong catalog là stub — agent nhóm nào thay nội dung file đó, không tạo page khác.

## 7. Đăng ký trang catalog

Catalog có nav trái 6 mục (Foundation, Primitives, Inputs, Display, Overlay, Layout) và nút đổi
light/dark trong `Main.kt`. Mỗi component xong phải được render trong `PageSection` (helper trong
`CatalogSection.kt`: `PageScaffold`, `PageSection`, `ComponentCard`, `CatalogSection`,
`CatalogCardRow`):

```kotlin
PageSection(title = "Button") {
    Button(onClick = { }) { Text("Save") }
    // các variant: enabled/disabled, sizes, status...
}
```

Component tự dùng `C5Theme` hiện hành nên tự đúng ở cả light và dark mode.

## 8. Kiến trúc core đã xong (không sửa)

- `io.c5s.astryx.tokens.*` (internal): giá trị gốc Astryx — `ColorLightTokens/ColorDarkTokens`,
  `SpacingTokens`, `RadiusTokens`, `SizeTokens`, `TypeScaleTokens`, `ElevationTokens`,
  `MotionTokens`, `FocusTokens`, và key token (`ColorSchemeKeyTokens`, `TypographyKeyTokens`,
  `ShapeKeyTokens`).
- `io.c5s.astryx` (public): `ColorScheme` (`lightColorScheme()`/`darkColorScheme()`, `copy()`,
  `fromToken`), `Typography`, `Shapes` (+`Radii`), `Spacing`, `Sizes`, `Elevation` (+`ElevationLevel`,
  `ShadowLayer`), `MotionScheme`, `C5Theme` (composable + object accessors:
  `C5Theme.colorScheme/typography/shapes/spacing/sizes/elevation/motionScheme`).
- Foundation (flat package): `LocalContentColor`, `LocalTextStyle`/`ProvideTextStyle`, `Text`,
  `Surface` (cả overload `onClick`), `C5OverlayIndication`, `Modifier.c5Elevation`; helper
  internal `ProvideContentColorTextStyle`.
- Icon: `Icon` (overload `ImageVector`/`ImageBitmap`/`Painter`/`Painter+ColorProducer`, default
  size `IconDefaults.Size` = 20dp, tint = `LocalContentColor.current`, `contentDescription` →
  semantics `Role.Image`), `IconDefaults` (`SizeXSm` 12, `SizeSm` 16, `SizeMd` 20, `SizeLg` 24,
  `Size` = `SizeMd`), `icons/C5Icons` (23 icon 24×24 viewport + `C5Icons.all`).

Kit chỉ phụ thuộc `compose.runtime/foundation/ui` — **không** material3, **không** material icons.

## 9. Test

Test đặt tại `c5sastryx/test/io/c5s/astryx/<Area>Test.kt` (hoặc cùng tên component), dùng
`kotlin.test` + Compose UI test (`runComposeUiTest`). Mỗi component mới cần test: render được
trong `C5Theme` light/dark, variant/state/size chính, semantics (contentDescription/label/role) và
hành vi click/disabled. Gate: `./kotlin build -p jvm` + `./kotlin test -p jvm` PASS mới được
commit/push các file của mình (chi tiết git xem `HANDOFF.md` mục "GIT (updated)").
