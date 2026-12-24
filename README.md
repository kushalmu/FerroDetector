# Ferro

An Android magnetometer and ferromagnetic metal detector built with Kotlin and Jetpack Compose.

## Download

Grab the latest APK from [Releases](https://github.com/kushalmu/FerroDetector/releases/latest) (`Ferro-v3.0.0.apk`).

- Minimum Android version: Android 8.0 (API 26)
- Debug-signed APK; allow *Install unknown apps* if sideloading manually.

## Features

- **Scan** — 260° radial gauge with damped needle, zero/tare baseline offset, peak-hold marker, tri-axis (`X`, `Y`, `Z`) delta bars, live waveform, and one-tap anomaly snapshots.
- **Vector** — 3D projected dipole vector view showing field direction, azimuth, inclination (dip angle), and planar `X/Y` target scope.
- **Scope** — Selectable timebase (`5s` / `10s` / `20s`), session `MIN` / `AVG` / `MAX` / `RMS` stats, 4-channel intensity spectrogram, and signal distribution histogram.
- **Log & Settings** — Persistent anomaly log with sparklines, three selectable themes (**Alabaster**, **Titanium**, **Glacier**), acoustic feedback modes (`Geiger`, `Tone`, `Sonar`, `Mute`), gain/damping sliders, and a figure-8 sensor calibration guide.
- **Sensor source toggle** — Tap the small pulsing indicator dot beside `FERRO` in the top bar to switch between the device magnetometer and the built-in dipole simulator.

## Engineering Challenges & Solutions

Real non-UI issues encountered while building this app and how they were resolved:

### 1. Raw magnetometer jitter and Earth's baseline offset
- **Problem:** Android's `TYPE_MAGNETIC_FIELD` stream emits noisy readings riding on top of Earth's ~25–65 µT ambient field, making raw magnitudes jump erratically and hiding small ferromagnetic shifts.
- **Solution:** Implemented a configurable low-pass exponential moving average (EMA) filter in `FerroViewModel.kt`, a rolling 24-sample RMS noise floor calculation, and a one-tap zero/tare baseline snapshot so the app displays signed delta (`Δ`) relative to the local environment instead of raw magnitude alone.

### 2. Zero-asset audio latency and lifecycle leaks
- **Problem:** Bundling MP3/WAV samples bloats the APK and introduces playback latency when trigger cadence ramps up near a metal target. Forgetting to silence audio on backgrounding also keeps the speaker active when switching apps.
- **Solution:** Built `FerroAcousticEngine.kt` using a dedicated `AudioTrack` PCM streaming thread generating Geiger clicks, harmonic pitch waves, and sonar pings in 25 ms chunks with zero external audio assets. Audio and haptics are muted automatically in `onPause()` and released cleanly in `onCleared()`.

### 3. Missing hardware magnetometer on emulators and some devices
- **Problem:** Emulators and budget Android devices can lack a calibrated `Sensor.TYPE_MAGNETIC_FIELD` sensor, causing crashes or a frozen screen.
- **Solution:** Added automatic fallback to `Sensor.TYPE_MAGNETIC_FIELD_UNCALIBRATED` in `MagnetometerDataSource.kt`, and when neither sensor exists (or when toggled manually), the app streams a multi-Gaussian dipole simulation so every view and audio mode remains testable.

### 4. Settings lost on cold restart
- **Problem:** Theme, audio profile, haptics, detection mode, gain, and damping reset to defaults every time the process was killed and reopened.
- **Solution:** Added `FerroSettingsRepository.kt` backed by `SharedPreferences`, writing changes immediately and hydrating `FerroUiState` before the first frame renders.

### 5. Gradle wrapper download timeout during offline builds
- **Problem:** Running `./gradlew assembleDebug` failed with a `SocketTimeoutException` while trying to re-fetch `gradle-9.1.0-bin.zip` from `services.gradle.org`.
- **Solution:** Built offline against the locally cached Gradle 9.1.0 distribution (`--offline --no-daemon`), cutting build times to ~20–55 seconds with zero network dependency.

### 6. System bar contrast across light and dark finishes
- **Problem:** Static dark status/navigation bar flags made system icons unreadable on light themes.
- **Solution:** Updated `MainActivity.kt` to invoke `enableEdgeToEdge` reactively inside `LaunchedEffect(state.theme)` with `SystemBarStyle.light` or `SystemBarStyle.dark` based on the active palette.

### 7. Deprecated Material icons
- **Problem:** Kotlin compilation flagged `Icons.Outlined.VolumeUp` and `Icons.Outlined.VolumeOff` as deprecated in the Compose 2026 BOM.
- **Solution:** Migrated to `Icons.AutoMirrored.Outlined.VolumeUp` and `Icons.AutoMirrored.Outlined.VolumeOff` to keep builds warning-free.

## Physics Limitation

Smartphone magnetometers detect **ferromagnetic materials** (iron, steel, magnets, rebar, drywall nails/screws) and strong electromagnetic fields. Non-ferrous metals such as gold, silver, or copper do not generate measurable static magnetic distortion.

## Build From Source

```bash
git clone https://github.com/kushalmu/FerroDetector.git
cd FerroDetector
./gradlew assembleDebug
```

Requirements: JDK 17+, Android SDK 36, Gradle 9.1+.

## Project Structure

```text
app/src/main/java/com/ferro/detector/
├── MainActivity.kt              # Edge-to-edge host, theme sync, Compose previews
├── FerroViewModel.kt            # StateFlow, EMA filter, stats, persistence wiring
├── data/
│   ├── FerroModels.kt           # State, modes, themes, signal tiers
│   ├── FerroSettingsRepository.kt
│   └── AnomalyLogRepository.kt
├── sensor/
│   └── MagnetometerDataSource.kt
├── audio/
│   └── FerroAcousticEngine.kt   # AudioTrack PCM synth + VibrationEffect haptics
└── ui/
    ├── theme/FerroTheme.kt
    ├── components/
    └── screens/
```
