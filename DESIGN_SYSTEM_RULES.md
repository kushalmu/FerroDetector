# Ferro MK·IV — Design System & Figma MCP Rules

> **Purpose:** Authoritative design-system rules for integrating Figma designs (via the Figma Model Context Protocol) into the **Ferro MK·IV** Android Jetpack Compose codebase.  
> **Aesthetic Direction:** *Anodized Aerospace Obsidian × Leica/Braun Precision Instrument* — restrained dark hardware surfaces, hairline specular catch-lights, tabular monospace numerals, and zero cheap neon-green clichés.

---

## 1. Token Definitions

### Where Tokens Live
All design tokens are centralized in a single Kotlin file:
- `app/src/main/java/com/ferro/detector/ui/theme/FerroTheme.kt`

### Format & Structure
Tokens are defined as strongly typed Compose `object` singletons (`FerroColors` and `FerroType`) and mapped into Material 3 via `darkColorScheme(...)`.

#### Color Tokens (`FerroColors`)
```kotlin
object FerroColors {
    // Architectural Obsidian Surfaces
    val Void = Color(0xFF060709)
    val Obsidian = Color(0xFF090A0E)
    val SurfaceCard = Color(0xFF101218)
    val SurfaceElevated = Color(0xFF151820)
    val SurfaceRecessed = Color(0xFF07080B)

    // Machined Hairline Borders (top specular highlight vs recessed edge)
    val SpecularEdge = Color(0xFF2B313C)
    val Hairline = Color(0xFF1D222B)
    val HairlineSubtle = Color(0xFF141820)
    val GridLine = Color(0xFF141922)

    // Typography Ink Ramp
    val InkPrimary = Color(0xFFF1F4F9)
    val InkSecondary = Color(0xFF98A2B3)
    val InkMuted = Color(0xFF5D6675)
    val InkGhost = Color(0xFF343B48)

    // Calibrated Signal Palette (no neon green)
    val Platinum = Color(0xFFC8D2E1)
    val Titanium = Color(0xFF7D899C)
    val Amber = Color(0xFFEBA83A)
    val AmberSoft = Color(0x33EBA83A)
    val Vermilion = Color(0xFFFF4D29)     // Primary signal accent
    val VermilionSoft = Color(0x33FF4D29)
    val Crimson = Color(0xFFFF2442)
    val EmeraldLed = Color(0xFF2AD69B)    // Reserved strictly for status LED dots

    // Tri-Axis Telemetry Colors
    val AxisX = Color(0xFFFF6B4A)
    val AxisY = Color(0xFFEBA83A)
    val AxisZ = Color(0xFF6BA6FF)
}
```

#### Typography Tokens (`FerroType`)
All live numeric readouts **MUST** include `fontFeatureSettings = "tnum"` (tabular numerals) so values never jitter horizontally at 60Hz:
```kotlin
object FerroType {
    val HeroNumber = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraLight,
        fontSize = 62.sp,
        lineHeight = 64.sp,
        letterSpacing = (-2.2).sp,
        fontFeatureSettings = "tnum"
    )
    val TelemetryLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.4).sp,
        fontFeatureSettings = "tnum"
    )
    val TelemetrySmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp,
        fontFeatureSettings = "tnum"
    )
    val MicroLabel = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 9.5.sp,
        lineHeight = 12.sp,
        letterSpacing = 1.6.sp
    )
    val Wordmark = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        letterSpacing = 4.2.sp
    )
}
```

### Token Transformation Systems
- No external token compiler (e.g., Style Dictionary) is used; tokens are native Compose `Color` and `TextStyle` values.
- Dynamic semantic ramps are computed in code via:
  - `FerroColors.colorForTier(tier: SignalTier): Color`
  - `FerroColors.thermalRamp(t: Float): Color` (obsidian/titanium → amber → vermilion → hot highlight)
  - `FerroColors.spectrogramColor(t: Float): Color`
- **Figma MCP Mapping Rule:** When creating Figma Variables or translating a Figma frame to Compose, always map hex fills to the closest `FerroColors.*` token and map text styles to `FerroType.*` (never scatter raw inline hex codes for brand/ink/border colors).

---

## 2. Component Library

### Where Components Are Defined
- Reusable UI & instrument components: `app/src/main/java/com/ferro/detector/ui/components/`
- Full-screen feature views: `app/src/main/java/com/ferro/detector/ui/screens/`

### Component Inventory
| File | Composable / Modifier | Purpose |
| :--- | :--- | :--- |
| `MachinedSurfaces.kt` | `Modifier.machinedCard(...)`, `Modifier.instrumentWell(...)` | Signature card bevel & recessed viewport styling |
| `ChromeBars.kt` | `FerroTopRail`, `FerroBottomDock` | Top hardware rail (`FERRO MK·IV`, `LIVE/SIM`, Audio, Haptics) & floating bottom dock |
| `PrecisionRadialGauge.kt` | `PrecisionRadialGauge` | 260° damped radial gauge with 80 ticks, azimuth notch, peak-hold marker & hero `Δ` readout |
| `TriAxisBarStrip.kt` | `TriAxisBarStrip` | Zero-centered bipolar deviation bars for `X`, `Y`, `Z` |
| `OscilloscopeCard.kt` | `OscilloscopeCard` | Real-time smoothed waveform trace + graticule + bottom thermal ribbon |
| `DipoleOrb3D.kt` | `DipoleOrb3D` | 3D perspective-projected magnetic vector sphere |
| `PlanarTargetScope.kt` | `PlanarTargetScope` | Planar `X/Y` Leica-style target lock crosshair |
| `WaterfallSpectrogram.kt` | `MultiChannelWaterfall`, `IntensityHistogramCard` | 4-band thermal spectrogram & signal distribution histogram |
| `FigureEightGuide.kt` | `FigureEightCalibrationCanvas` | Animated lemniscate (`∞`) calibration guide |

### Architecture & Documentation
- Pure **stateless Jetpack Compose functions** (state hoisted to `FerroViewModel` via `StateFlow<FerroUiState>`).
- Custom telemetry visuals use Compose `Canvas` with spring-damped `animateFloatAsState` physics.
- **No Storybook** is used; instead, Compose `@Preview` functions live in `app/src/main/java/com/ferro/detector/MainActivity.kt`:
  - `ScanTargetLockPreview`
  - `VectorDipolePreview`
  - `ScopeSpectrogramPreview`
  - `LogArchivePreview`

---

## 3. Frameworks & Libraries

Configured in `build.gradle.kts`, `settings.gradle.kts`, and `app/build.gradle.kts`:
- **UI Framework:** Jetpack Compose (`androidx.compose:compose-bom:2026.03.01`) + Material 3 (`material3`)
- **Language / Compiler:** Kotlin + Compose Compiler Plugin (`org.jetbrains.kotlin.plugin.compose:2.2.10`), Java 17 target
- **Android SDK:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`
- **Core Libraries:** `core-ktx`, `lifecycle-runtime-ktx`, `lifecycle-runtime-compose`, `lifecycle-viewmodel-compose`, `activity-compose`, `foundation`, `animation`
- **Build System:** Gradle 9.1.0 + Android Gradle Plugin `9.0.1` (`gradle/wrapper/gradle-wrapper.properties`)
- **State / Persistence:** Kotlin `StateFlow` + `SharedPreferences` JSON serialization (`AnomalyLogRepository.kt`)

---

## 4. Asset Management

- **Vector Drawables:** Stored in `app/src/main/res/drawable/` (e.g., `ic_launcher_ferro.xml` — custom obsidian aperture vector launcher icon).
- **Audio:** **Zero binary audio assets** — all Geiger clicks, theremin tones, and sonar pings are procedurally synthesized in PCM via `AudioTrack` inside `app/src/main/java/com/ferro/detector/audio/FerroAcousticEngine.kt`.
- **No remote CDNs, videos, or raster PNGs** are bundled; all instrument graphics are resolution-independent Compose `Canvas` drawings and vector XML.
- **Strings / Theme XML:** `app/src/main/res/values/strings.xml` and `themes.xml`.

---

## 5. Icon System

- **Library:** Material Icons (`androidx.compose.material:material-icons-extended`)
- **Import Convention:** Always use `Icons.AutoMirrored.*` for directional/volume icons to avoid deprecation warnings:
  ```kotlin
  import androidx.compose.material.icons.automirrored.outlined.VolumeOff
  import androidx.compose.material.icons.automirrored.outlined.VolumeUp
  import androidx.compose.material.icons.outlined.GraphicEq
  import androidx.compose.material.icons.outlined.Radar
  import androidx.compose.material.icons.outlined.Vibration
  import androidx.compose.material.icons.rounded.BookmarkAdd
  import androidx.compose.material.icons.rounded.Explore
  ```
- **Style Convention:** `Outlined` for passive/rail utility icons (`16.dp`–`18.dp`), `Rounded` for primary instrument actions and active controls. No custom icon font files are used.

---

## 6. Styling Approach & Interaction Defaults

### Surface Modifiers (Compose equivalent of CSS utility classes)
Instead of CSS/Tailwind, reusable `Modifier` extensions in `MachinedSurfaces.kt` enforce visual consistency:
```kotlin
// Elevated anodized panel with 0.75dp top specular catch-light
Box(modifier = Modifier.machinedCard(cornerRadius = 18.dp))

// Recessed oscilloscope / spectrogram viewport
Canvas(modifier = Modifier.instrumentWell(cornerRadius = 12.dp))
```

### Layout & Responsiveness
- **Edge-to-Edge:** `enableEdgeToEdge(...)` with transparent dark system bars in `MainActivity.kt`, paired with `statusBarsPadding()` and `navigationBarsPadding()`.
- **Portrait Instrument Layout:** Locked to portrait (`android:screenOrientation="portrait"` in `AndroidManifest.xml`).
- **Fluid Sizing:** Horizontal outer padding is `16.dp` (`20.dp` for the floating dock). Hero visuals use `fillMaxWidth().aspectRatio(...)` (`1.06f` for `PrecisionRadialGauge`, `1.08f` for `DipoleOrb3D`) so gauges scale proportionally across phone widths.
- **Scroll Safety:** Every screen uses `verticalScroll(rememberScrollState())` with a `92.dp` bottom spacer to clear the floating `FerroBottomDock`.
- **Spacing Scale:** `4.dp` micro · `6.dp–8.dp` tight inline · `10.dp–12.dp` card gap · `14.dp–16.dp` internal card / screen padding · `18.dp–24.dp` corner radii (`100.dp` for status pills).

### Gesture, Haptic & Feedback Defaults
- **All optional feedback / gestures default to OFF** in `FerroUiState` (`app/src/main/java/com/ferro/detector/data/FerroModels.kt`):
  - `hapticsEnabled: Boolean = false` (all tactile vibration feedback disabled by default)
  - `audioMode: AudioMode = AudioMode.MUTE` (all procedural audio feedback muted by default)
  - `showCalibrationSheet: Boolean = false` (calibration overlay collapsed by default)
- Users opt in explicitly via the top rail buttons or the `LOG` tuning card.
- When designing Figma prototypes, keep interactive motion restrained, damped, and non-blocking (no swipe-to-delete or hidden gesture-only controls; prefer explicit visible taps).

---

## 7. Project Structure

```text
FerroDetector/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── DESIGN_SYSTEM_RULES.md
├── README.md
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/
        │   ├── drawable/ic_launcher_ferro.xml
        │   └── values/{strings,themes}.xml
        └── java/com/ferro/detector/
            ├── MainActivity.kt              # Edge-to-edge host, FerroInstrumentShell & @Previews
            ├── FerroViewModel.kt            # StateFlow orchestrator, EMA filter, stats & logs
            ├── data/
            │   ├── FerroModels.kt           # DetectionMode, AudioMode, SignalTier, FerroUiState
            │   └── AnomalyLogRepository.kt  # SharedPreferences JSON persistence
            ├── sensor/
            │   └── MagnetometerDataSource.kt # Hardware TYPE_MAGNETIC_FIELD + SIM sweep generator
            ├── audio/
            │   └── FerroAcousticEngine.kt   # Procedural AudioTrack synth + VibrationEffect haptics
            └── ui/
                ├── theme/
                │   └── FerroTheme.kt        # FerroColors, FerroType, thermal ramps, MaterialTheme
                ├── components/
                │   ├── MachinedSurfaces.kt  # machinedCard(), instrumentWell()
                │   ├── ChromeBars.kt        # FerroTopRail, FerroBottomDock
                │   ├── PrecisionRadialGauge.kt
                │   ├── TriAxisBarStrip.kt
                │   ├── OscilloscopeCard.kt
                │   ├── DipoleOrb3D.kt
                │   ├── PlanarTargetScope.kt
                │   ├── WaterfallSpectrogram.kt
                │   └── FigureEightGuide.kt
                └── screens/
                    ├── ScanScreen.kt
                    ├── VectorScreen.kt
                    ├── ScopeScreen.kt
                    └── LogScreen.kt
```

### Integration Rules for Figma → Compose
1. Keep **single-source tokens** in `FerroTheme.kt`; add new tokens there rather than hardcoding colors in screens.
2. Wrap elevated cards with `.machinedCard(...)` and recessed data visualizations with `.instrumentWell(...)`.
3. Keep all numeric telemetry in `tnum` monospace styles (`FerroType.HeroNumber`, `TelemetryLarge`, `TelemetrySmall`).
4. Respect the restrained obsidian palette: reserve `FerroColors.Vermilion` for active signal/peak/primary emphasis and `FerroColors.EmeraldLed` strictly for tiny hardware LEDs.
5. Keep all optional gestures, audio, and haptics **OFF by default** in `FerroUiState`.
