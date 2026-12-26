# c5sastryx

A **Compose Multiplatform** UI kit that reimplements the **Astryx** design system (v0.7.35/0.7.36,
light + dark) in Kotlin. Visual values (colors, sizes, radii, typography, states) follow the Astryx
designs in Penpot; the code architecture follows `androidx.compose.material3` (`MaterialTheme`,
`ColorScheme`, `Typography`, `Shapes`, `ContentColor`, `Text`, `XxxDefaults` / `XxxColors`, key tokens).

The library depends **only** on `compose.runtime`, `compose.foundation` and `compose.ui` — it does
**not** use material3.

Targets: `android`, `iosArm64`, `iosSimulatorArm64`, `jvm` (desktop).

## Project layout

```
c5sastryx/
├── project.yaml              # modules: c5sastryx (kmp/lib), catalog (jvm/app)
├── kotlin / kotlin.bat       # Kotlin Toolchain wrapper (self-bootstrapping)
├── STRUCTURE.md              # Material3-style code layout, phase gates, test plan
├── CONVENTIONS.md            # mandatory rules for writing components
├── c5sastryx/                # the UI library
│   ├── src/io/c5s/astryx/    # flat package io.c5s.astryx (like androidx.compose.material3)
│   │   ├── C5Theme.kt, ColorScheme.kt, Typography.kt, Shapes.kt, Spacing.kt,
│   │   │   Sizes.kt, Elevation.kt, MotionScheme.kt          # theme + CompositionLocals
│   │   ├── ContentColor.kt, Text.kt, Surface.kt, Indication.kt, Icon.kt
│   │   ├── <Component>.kt    # one file per component family (Xxx + XxxDefaults + XxxColors)
│   │   ├── icons/C5Icons.kt  # built-in ImageVector icon set
│   │   ├── tokens/           # internal: ColorSchemeKeyTokens, Color{Light,Dark}Tokens,
│   │   │                     #   TypographyKeyTokens, ShapeKeyTokens, <Component>Tokens, ...
│   │   └── internal/         # shared helpers
│   └── test@jvm/io/c5s/astryx/  # unit + Compose UI tests (jvm-only source set)
└── catalog/                  # desktop app showing every token and component
    └── src/io/c5s/astryx/catalog/
        ├── Main.kt, CatalogSection.kt         # left nav + light/dark toggle, section helpers
        ├── FoundationPage.kt                  # color swatches, type scale, radius, spacing, ...
        └── {Primitives,Inputs,Display,Overlay,Layout}Page.kt
```

## Build, test, run

```sh
./kotlin build                 # build every module and target (first run downloads the toolchain)
./kotlin build -p jvm          # jvm only (fastest)
./kotlin test -p jvm           # run the test suite
./kotlin run -m catalog        # open the desktop catalog
```

## Components

| Group | Components |
|---|---|
| Foundation | `C5Theme`, `ColorScheme`, `Typography`, `Shapes`, `Spacing`, `Sizes`, `Elevation`, `MotionScheme`, `Text`, `Surface`, `Icon`, `C5Icons`, `LocalContentColor`, `ProvideTextStyle` |
| Primitives | `Heading`, `Link`, `Code`, `Kbd`, `Blockquote`, `Divider`, `Badge`, `Token`, `StatusDot`, `Avatar` (+ `AvatarGroup`, `AvatarStatusDot`), `Spinner`, `Skeleton`, `ProgressBar`, `AspectRatio`, `Thumbnail`, `Timestamp`, `InfoTip`, `ScrollableArea`, `VisuallyHidden` |
| Inputs | `Button` (+ `IconButton`, `ButtonGroup`, `ToggleButton`, `ToggleButtonGroup`), `SegmentedControl`, `Checkbox`, `Radio`, `Switch`, `Slider`, `Field` (+ `FieldLabel`, `FieldStatus`, `InputGroup`, `FormLayout`), `TextInput`, `TextArea`, `NumberInput`, `Stepper`, `FileInput`, `ListInput`, `SelectableCardGroup` |
| Display | `Card` (+ `ClickableCard`, `SelectableCard`), `Item`, `List` (+ `ListItem`), `MetadataList` (+ `MetadataListItem`), `Table` (+ header/body/footer/row/cell parts) |
| Overlay | `Overlay`, `Popover`, `Tooltip`, `HoverCard`, `Dialog`, `Drawer`, `BottomSheet`, `DropdownMenu`, `ContextMenu`, `MoreMenu`, `CommandPalette`, `Calendar`, `Lightbox` |
| Layout | `Layout`, `AppShell`, `Navigation` (`SideNav`, `TopNav` and their items), `Breadcrumbs`, `Tabs` |

In progress: `Selector` family, `Typeahead`, `Tokenizer`, `PowerSearch`, `DateInput`, `TimeInput`,
`TreeList`, `OverflowList`, `Pagination`, `EmptyState`, `Banner`, `Toast`, `Timer`,
`Collapsible`, `Carousel`, `Markdown`, `CodeBlock`, `CodeDiff`, `Citation`, `Outline`, `CommentPin`,
`Toolbar`, `Chat`.

## Using c5sastryx in a Kotlin Multiplatform project

Your project must have Compose Multiplatform enabled, and its platforms must be a subset of the ones
c5sastryx supports (android, iosArm64, iosSimulatorArm64, jvm). To support another target (wasm, js,
iosX64, ...) add it to `c5sastryx/module.yaml` first.

> The library is **not published to Maven yet**. The supported and tested way is to consume it as a
> **source module** in a Kotlin Toolchain project (option 1). For Gradle projects see option 2.

### Option 1 — Kotlin Toolchain project (recommended, tested)

Tested by building a `jvm/app` module that depends directly on `//vendor/c5sastryx/c5sastryx` with the
usage example below.

**Step 1. Add the sources** (a git submodule makes updates easy):

```sh
git submodule add https://github.com/2dotd/c5sastryx.git vendor/c5sastryx
# later, to update:
git submodule update --remote vendor/c5sastryx
```

**Step 2. Register the module** in your project's `project.yaml`:

```yaml
modules:
  - shared
  - androidApp
  - desktopApp
  - iosApp
  - vendor/c5sastryx/c5sastryx     # the UI library
```

**Step 3. Add the dependency** to the module that contains your UI (usually `shared/module.yaml`):

```yaml
product:
  type: kmp/lib
  platforms: [android, iosArm64, iosSimulatorArm64, jvm]

dependencies:
  - //vendor/c5sastryx/c5sastryx   # path relative to the project root
  - $compose.runtime
  - $compose.foundation
  - $compose.ui

settings:
  compose:
    enabled: true
```

Platform app modules (`androidApp`, `desktopApp`, `iosApp`) keep depending on `//shared` as usual;
c5sastryx comes along through `shared`. If an app module uses components directly, add
`- //vendor/c5sastryx/c5sastryx` to it as well. Desktop apps also need `$compose.desktop.currentOs`.

**Step 4. Build:** `./kotlin build` (or `./kotlin build -p jvm` for a quick check).

### Option 2 — Gradle project (Kotlin Multiplatform plugin)

Gradle cannot read Kotlin Toolchain `module.yaml` files directly. Two choices:

1. **Publish to a Maven repository** (recommended for Gradle). Add publishing settings to
   `c5sastryx/module.yaml`, for example:
   ```yaml
   settings:
     publishing:
       enabled: true
       group: io.github.2dotd
       version: 0.1.0
       artifactId: c5sastryx

   repositories:
     - id: github
       url: https://maven.pkg.github.com/2dotd/c5sastryx
       publish: true
       credentials:
         file: ../local.properties          # never commit this file
         usernameKey: gpr.user
         passwordKey: gpr.key
   ```
   then run `./kotlin publish github -m c5sastryx`. On the Gradle side:
   ```kotlin
   // settings.gradle.kts
   dependencyResolutionManagement {
       repositories {
           maven("https://maven.pkg.github.com/2dotd/c5sastryx") { credentials { /* gpr.user / gpr.key */ } }
       }
   }
   // shared/build.gradle.kts
   kotlin {
       sourceSets {
           commonMain.dependencies { implementation("io.github.2dotd:c5sastryx:0.1.0") }
       }
   }
   ```
   > Not configured in this repo yet and **untested** — the `credentials` block is an example; check
   > `./kotlin publish --help`. The Kotlin Toolchain cannot publish to a `file://` path, so an HTTP
   > repository (GitHub Packages, Nexus, ...) is required.
2. **Copy the sources**: copy `c5sastryx/src/io/c5s/astryx/**` into your Gradle module's `commonMain`
   (requires the Compose Multiplatform plugin and `compose.runtime/foundation/ui`). Simple, but you
   have to sync updates by hand.

### Usage

Wrap your UI in `C5Theme` (the equivalent of `MaterialTheme`). Every component reads its colors and
sizes from the theme.

```kotlin
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import io.c5s.astryx.*                     // C5Theme, Text, Button, Card, Badge, Heading, Icon, ...
import io.c5s.astryx.icons.C5Icons

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    C5Theme(
        colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme(),
        content = content,
    )
}

@Composable
fun OrderCard(onPay: () -> Unit) {
    Card {
        Column(verticalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing3)) {
            Row(horizontalArrangement = Arrangement.spacedBy(C5Theme.spacing.spacing2)) {
                Icon(C5Icons.Info, contentDescription = null)
                Heading("Order #1024", level = 3)
                Badge("Awaiting payment", variant = BadgeVariant.Warning)
            }
            Text("Total: $125.00", color = C5Theme.colorScheme.textSecondary)
            Button(label = "Pay now", onClick = onPay, variant = ButtonVariant.Primary)
        }
    }
}
```

Platform entry points (same as any Compose Multiplatform app):

```kotlin
// Android — androidApp: MainActivity
setContent { AppTheme { App() } }

// Desktop — desktopApp: main.kt
fun main() = application { Window(onCloseRequest = ::exitApplication) { AppTheme { App() } } }

// iOS — shared/src@ios: MainViewController.kt
fun MainViewController() = ComposeUIViewController { AppTheme { App() } }
```

### Customizing the theme

```kotlin
C5Theme(
    colorScheme = lightColorScheme().copy(accent = Color(0xFF7C3AED)),   // brand color
    spacing = Spacing(),            // or pass different values for a denser / roomier app
) { App() }
```

- Read tokens in code: `C5Theme.colorScheme.*`, `C5Theme.typography.*`, `C5Theme.shapes.*`,
  `C5Theme.spacing.*`, `C5Theme.sizes.*`, `C5Theme.elevation`, `C5Theme.motionScheme`.
- Customize a single component by passing `colors = XxxDefaults.colors(...)`
  (e.g. `BadgeDefaults.colors(variant)`).
- Token names are the camelCase form of the Astryx token names
  (`background-surface` → `backgroundSurface`).

### Notes

- Avoid adding `material3` to the same module unless you need it: `Text`, `Surface`, `Icon` and
  `Button` share names with material3. If you use both, import explicitly (`io.c5s.astryx.Button`).
- Browse every component, variant and state with `./kotlin run -m catalog`.

## Contributing a component

Read `STRUCTURE.md` and `CONVENTIONS.md` first.

- Each component family is **one flat file** in package `io.c5s.astryx`
  (`Button.kt` holds `Button` + `ButtonDefaults` + `ButtonColors`).
- Component-specific tokens live in `tokens/<Component>Tokens.kt` (internal) and reference
  `ColorSchemeKeyTokens` / `ShapeKeyTokens` / `TypographyKeyTokens` — no raw hex or dp in components.
- Visual values come from the Astryx designs in Penpot; material3 is only the structural template.
- Add tests under `c5sastryx/test@jvm/io/c5s/astryx/` (never `test/`: it compiles for iOS too) and a demo in
  `catalog/src/io/c5s/astryx/catalog/<Group>Page.kt`.
- `./kotlin test -p jvm` and the full `./kotlin build -m c5sastryx` (android + iOS) must pass before you push.
