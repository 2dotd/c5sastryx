# c5sastryx — Code structure (follows androidx Compose Material3)

Reference: `../androidx/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/`

```
c5sastryx/src/io/c5s/astryx/          package io.c5s.astryx   (FLAT, like androidx.compose.material3)
├── C5Theme.kt          ~ MaterialTheme.kt   : @Composable C5Theme(colorScheme, typography, shapes, spacing, sizes, elevation, motionScheme, content) + object C5Theme { colorScheme, typography, shapes, spacing, sizes, elevation, motionScheme }
├── ColorScheme.kt      ~ ColorScheme.kt     : @Immutable class ColorScheme(...), lightColorScheme(), darkColorScheme(), internal LocalColorScheme, internal fun ColorScheme.fromToken(ColorToken), internal val ColorToken.value @Composable
├── Typography.kt       ~ Typography.kt      : @Immutable class Typography(...), LocalTypography, fromToken(TypographyToken), TypographyToken.value
├── Shapes.kt           ~ Shapes.kt          : @Immutable class Shapes(...), LocalShapes, fromToken(ShapeToken), ShapeToken.value
├── Spacing.kt / Sizes.kt / Elevation.kt / MotionScheme.kt
├── ContentColor.kt     ~ ContentColor.kt    : LocalContentColor
├── Text.kt             ~ Text.kt            : Text(...), LocalTextStyle, ProvideTextStyle
├── Surface.kt          ~ Surface.kt
├── Indication.kt       ~ Ripple.kt          : Astryx hover/pressed overlay + Modifier.focusRing
├── Icon.kt             ~ Icon.kt
├── Button.kt, Checkbox.kt, Badge.kt, Card.kt, Dialog.kt, ...   ONE FILE PER COMPONENT FAMILY
│     each file: fun Xxx(...), object XxxDefaults { colors(), sizes, ... }, @Immutable class XxxColors (copy + state fns)
│     (split XxxDefaults.kt only when the file gets very large, like IconButtonDefaults.kt)
├── icons/C5Icons.kt                         : public object C5Icons (ImageVector set)
├── tokens/                                   package io.c5s.astryx.tokens  (ALL internal)
│   ├── ColorSchemeKeyTokens.kt  (@JvmInline value class ColorToken(val id: Int); object ColorSchemeKeyTokens { val Accent = ColorToken(0) ... })
│   ├── TypographyKeyTokens.kt, ShapeKeyTokens.kt, SpacingTokens.kt, ElevationTokens.kt, MotionTokens.kt, SizeTokens.kt
│   ├── ColorLightTokens.kt, ColorDarkTokens.kt, PaletteTokens.kt (raw Astryx values)
│   └── <Component>Tokens.kt   per component, e.g. ButtonPrimaryTokens, ButtonSecondaryTokens, CheckboxTokens, CardTokens, DialogTokens
│         internal object ButtonPrimaryTokens { val ContainerColor = ColorSchemeKeyTokens.Accent; val LabelTextColor = ColorSchemeKeyTokens.OnAccent; val ContainerHeight = 32.dp; val ContainerShape = ShapeKeyTokens.Medium ... }
└── internal/                                 package io.c5s.astryx.internal
      ProvideContentColorTextStyle.kt, DropdownPopup.kt, helpers shared by several components

catalog/src/io/c5s/astryx/catalog/            Main.kt, CatalogSection.kt, FoundationPage.kt, PrimitivesPage.kt, InputsPage.kt, DisplayPage.kt, OverlayPage.kt, LayoutPage.kt
```

## Rules
- Naming = camelCase of the keys in Astryx `tokens.js` (`background-surface` → `backgroundSurface`; key tokens PascalCase: `ColorSchemeKeyTokens.BackgroundSurface`).
- Components read values ONLY through `XxxTokens` → `ColorSchemeKeyTokens`/`ShapeKeyTokens`/`TypographyKeyTokens` → theme. No raw hex/dp in component files.
- Depend only on compose runtime/foundation/ui. Never material3.
- Ownership is by FILE: each agent only edits the files of its component families (+ their `tokens/<Component>Tokens.kt` + its catalog page).

## Thứ tự ưu tiên (gate — chỉ sang phase sau khi phase trước build + test PASS)

| Phase | Nội dung | Agent | Gate |
|---|---|---|---|
| 0 | Scaffold: project.yaml, module.yaml (+ test-dependencies), `./kotlin build` + `./kotlin test` chạy được | w2 | "SCAFFOLD OK" |
| 1 | CORE: tokens/ + theme (w1) · ContentColor/Text/Surface/Indication (w3) · Icon + C5Icons + CONVENTIONS.md (w4) · catalog shell + FoundationPage (w2) | cả 4 | build + **test core PASS** → coordinator push → "CORE OK" |
| 2 | Component: mỗi agent làm họ component của mình, mỗi component kèm test | cả 4 | mỗi nhóm build + test PASS → push |
| 3 | Chi tiết: đủ variant/state/size, catalog page, dark mode, polish | cả 4 | build + test PASS → push |

## Test (Phase 1 bắt buộc)
Thư mục: `c5sastryx/test@jvm/io/c5s/astryx/...` (JVM-only — directory `test@jvm` là convention của Kotlin Toolchain cho test chỉ chạy trên JVM). KHÔNG đặt test vào `c5sastryx/test/` (commonTest) — test dùng Compose UI test API (`runComposeUiTest`, `onNodeWithText`) chỉ có trên jvm, đặt vào `test/` sẽ break `./kotlin build` full (native test compile). Dùng `kotlin.test` + Compose UI test.
- w1 `tokens/ThemeTokensTest.kt`: mọi field của lightColorScheme()/darkColorScheme() == giá trị tokens.js (vd accent == 0xFF0064E0, textPrimary == 0xFF0A1317, backgroundBody == 0xFFF1F4F7); `fromToken` map đúng từng `ColorSchemeKeyTokens`; spacing/radius/typeScale đúng dp/sp; `C5Theme {}` cung cấp đúng Local*, `C5Theme.colorScheme` đổi khi truyền darkColorScheme().
- w3 `FoundationTest.kt`: Text mặc định dùng LocalTextStyle + LocalContentColor; ProvideTextStyle merge style; Surface set LocalContentColor = contentColor, áp shape/color/border; Surface(onClick) click được, disabled thì không; focusRing hiển thị khi focus.
- w4 `IconTest.kt`: Icon size mặc định, tint = LocalContentColor, contentDescription → semantics; mọi C5Icons khác null và viewport 24×24.
- w2: catalog compile + smoke test FoundationPage render trong C5Theme light & dark không crash.
