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

## Them component

Doc `CONVENTIONS.md` truoc. Moi nhom mot package
`io.c5s.astryx.components.<group>` (primitives, inputs, display, overlay, layout), render vao
`<Group>Page.kt` cua minh trong catalog.
