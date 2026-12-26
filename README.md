# c5sastryx

UI kit **Compose Multiplatform** do lai design system **Astryx** (v0.7.35/0.7.36, light + dark)
bang Kotlin/Compose, voi kien truc giong `androidx.compose.material3` (MaterialTheme, ColorScheme,
Typography, Shapes, ContentColor, Text, ButtonDefaults...). Kit **chi** phu thuoc
`compose.runtime/foundation/ui` — khong dung material3.

## Cau truc

```
c5sastryx/
├── project.yaml              # modules: c5sastryx (kmp/lib), catalog (jvm/app)
├── kotlin / kotlin.bat       # Kotlin Toolchain wrapper
├── CONVENTIONS.md            # quy tac bat buoc cho component (doc truoc khi viet!)
├── STRUCTURE.md              # cau truc kieu Material3 + thu tu phase + ke hoach test
├── c5sastryx/                # thu vien UI (android, iosArm64, iosSimulatorArm64, jvm)
│   ├── src/io/c5s/astryx/    # package phang io.c5s.astryx (giong androidx.compose.material3)
│   │   ├── C5Theme.kt, ColorScheme.kt, Typography.kt, Shapes.kt, Spacing.kt,
│   │   │   Sizes.kt, Elevation.kt, MotionScheme.kt          # theme + CompositionLocals
│   │   ├── ContentColor.kt, Text.kt, Surface.kt, Indication.kt, Icon.kt
│   │   ├── <Component>.kt    # moi ho component 1 file (Xxx + XxxDefaults + XxxColors)
│   │   ├── icons/C5Icons.kt  # bo icon ImageVector
│   │   ├── tokens/           # internal: ColorSchemeKeyTokens, Color{Light,Dark}Tokens,
│   │   │                     #   TypographyKeyTokens, ShapeKeyTokens, <Component>Tokens...
│   │   └── internal/         # helper dung chung
│   └── test/io/c5s/astryx/   # ThemeTokensTest, FoundationTest, IconTest, ...
└── catalog/                  # ung dung desktop de xem token + component
    └── src/io/c5s/astryx/catalog/
        ├── Main.kt, CatalogApp.kt      # nav trai + nut doi light/dark
        ├── FoundationPage.kt           # swatch mau, type scale, radius, spacing, elevation...
        └── {Primitives,Inputs,Display,Overlay,Layout}Page.kt  # stub cho 5 nhom component
```

## Chay

```sh
./kotlin build                       # build all (lan dau tai toolchain, co the lau)
./kotlin build -m catalog -p jvm     # chi catalog + thu vien, rieng jvm
./kotlin run -m catalog              # mo catalog desktop
```

## Tich hop vao project Kotlin Multiplatform

`c5sastryx` la module `kmp/lib` cua **Kotlin Toolchain** (`./kotlin`), target: `android`, `iosArm64`,
`iosSimulatorArm64`, `jvm`. Thu vien chi phu thuoc `compose.runtime`, `compose.foundation`, `compose.ui`
(khong co material3), nen project dung no phai bat Compose Multiplatform.

> Hien **chua publish len Maven**. Cach duoc ho tro va da kiem thu la dung thu vien nhu **module
> source** trong project Kotlin Toolchain (cach 1). Project Gradle xem cach 2.

### Cach 1 — Project Kotlin Toolchain (khuyen dung, da kiem thu)

**Buoc 1. Dua source vao project** (git submodule de de cap nhat):

```sh
git submodule add https://github.com/2dotd/c5sastryx.git vendor/c5sastryx
# cap nhat ve sau:
git submodule update --remote vendor/c5sastryx
```

**Buoc 2. Khai bao module trong `project.yaml`** cua project:

```yaml
modules:
  - shared
  - androidApp
  - desktopApp
  - iosApp
  - vendor/c5sastryx/c5sastryx     # thu vien UI
```

**Buoc 3. Them dependency** vao module dung UI (thuong la `shared/module.yaml`, la `kmp/lib`):

```yaml
product:
  type: kmp/lib
  platforms: [android, iosArm64, iosSimulatorArm64, jvm]

dependencies:
  - //vendor/c5sastryx/c5sastryx   # duong dan tinh tu goc project
  - $compose.runtime
  - $compose.foundation
  - $compose.ui

settings:
  compose:
    enabled: true
```

Module app tung nen tang (`androidApp`, `desktopApp`, `iosApp`) chi can phu thuoc `//shared` nhu binh
thuong; `c5sastryx` di theo qua `shared`. Neu app dung truc tiep component thi them
`- //vendor/c5sastryx/c5sastryx` vao app do. Desktop can them `$compose.desktop.currentOs`.

> Platform cua module dung phai la tap con cua platform `c5sastryx` ho tro
> (android, iosArm64, iosSimulatorArm64, jvm). Can them target khac (wasm, js, iosX64...) thi phai
> them vao `c5sastryx/module.yaml` truoc.

**Buoc 4. Build:** `./kotlin build` (hoac `./kotlin build -p jvm` cho nhanh).

### Cach 2 — Project Gradle (KMP plugin)

Gradle khong doc truc tiep `module.yaml` cua Kotlin Toolchain. Hai lua chon:

1. **Publish len Maven repository (khuyen dung cho Gradle).** Them vao `c5sastryx/module.yaml`:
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
         file: ../local.properties          # khong commit file nay
         usernameKey: gpr.user
         passwordKey: gpr.key
   ```
   roi chay `./kotlin publish github -m c5sastryx`. Phia Gradle:
   ```kotlin
   // settings.gradle.kts
   dependencyResolutionManagement { repositories { maven("https://maven.pkg.github.com/2dotd/c5sastryx") { credentials { /* gpr.user / gpr.key */ } } } }
   // shared/build.gradle.kts
   kotlin { sourceSets { commonMain.dependencies { implementation("io.github.2dotd:c5sastryx:0.1.0") } } }
   ```
   > Chua cau hinh trong repo. Kotlin Toolchain **khong** publish duoc vao duong dan `file://`, nen
   > can mot repository HTTP (GitHub Packages, Nexus...).
2. **Copy source**: chep `c5sastryx/src/io/c5s/astryx/**` vao `commonMain` cua module Gradle
   (can Compose Multiplatform plugin + `compose.runtime/foundation/ui`). Don gian nhung phai tu
   dong bo khi thu vien cap nhat.

### Su dung trong code

Boc UI bang `C5Theme` (tuong duong `MaterialTheme`). Moi component doc mau/kich thuoc tu theme.

```kotlin
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import io.c5s.astryx.*                     // C5Theme, Text, Button, Card, Badge, Heading, Icon...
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
                Heading("Don hang #1024", level = 3)
                Badge("Cho thanh toan", variant = BadgeVariant.Warning)
            }
            Text("Tong: 1.250.000d", color = C5Theme.colorScheme.textSecondary)
            Button(label = "Thanh toan", onClick = onPay, variant = ButtonVariant.Primary)
        }
    }
}
```

Diem vao tung nen tang (giong moi app Compose Multiplatform):

```kotlin
// Android — androidApp: MainActivity
setContent { AppTheme { App() } }

// Desktop — desktopApp: main.kt
fun main() = application { Window(onCloseRequest = ::exitApplication) { AppTheme { App() } } }

// iOS — shared/src@ios: MainViewController.kt
fun MainViewController() = ComposeUIViewController { AppTheme { App() } }
```

### Tuy bien theme

```kotlin
C5Theme(
    colorScheme = lightColorScheme().copy(accent = Color(0xFF7C3AED)),   // doi mau thuong hieu
    spacing = Spacing(),            // hoac truyen gia tri khac cho app day/thoang hon
) { App() }
```

- Doc token trong code: `C5Theme.colorScheme.*`, `C5Theme.typography.*`, `C5Theme.shapes.*`,
  `C5Theme.spacing.*`, `C5Theme.sizes.*`, `C5Theme.elevation`, `C5Theme.motionScheme`.
- Tuy bien 1 component: truyen `colors = XxxDefaults.colors(...)` (vd `BadgeDefaults.colors(variant)`).
- Ten token = camelCase cua token Astryx (`background-surface` → `backgroundSurface`).

### Luu y

- Khong them `material3` vao cung module neu khong can — ten `Text`, `Surface`, `Icon`, `Button`
  trung voi material3; neu dung ca hai, import tuong minh `io.c5s.astryx.Button`.
- Xem toan bo component va variant: `./kotlin run -m catalog` (app desktop trong repo).

## Them component

Doc `STRUCTURE.md` va `CONVENTIONS.md` truoc. Moi ho component la **1 file phang** trong package
`io.c5s.astryx` (`Button.kt` gom `Button` + `ButtonDefaults` + `ButtonColors`), token rieng o
`tokens/<Component>Tokens.kt` (internal), test o `c5sastryx/test/io/c5s/astryx/`, demo trong
`catalog/src/io/c5s/astryx/catalog/<Group>Page.kt`. Gia tri giao dien lay theo thiet ke Penpot.
