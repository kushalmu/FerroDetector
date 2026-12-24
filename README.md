# FERRO `MK·IV`

Precision magnetic field analyzer & metal detector for Android, built with **Kotlin + Jetpack Compose**.  
Designed around an **Anodized Aerospace Obsidian × Leica/Braun** instrument aesthetic.

---

## Download

Grab the latest installable APK from **[Releases](../../releases/latest)** (`Ferro-MKIV-v1.0.0.apk`).

> *Requires Android 8.0+ (API 26).* Enable *Install unknown apps* if sideloading manually.

---

## Instrument Views

| View | Description |
| :--- | :--- |
| **SCAN** | 260° damped radial arc gauge with 80 machined ticks, magnetic azimuth notch, threshold rim zones, floating Peak-Hold marker, hero `Δ` delta readout, `X/Y/Z` bipolar vector bars, live scrolling oscilloscope + thermal ribbon, and `ZERO/TARE` · `HOLD` · `LOG PIN` controls. |
| **VECTOR** | Real-time 3D perspective-projected magnetic dipole orb with depth-dimmed latitude/longitude rings, equatorial shadow drop line, azimuth/inclination telemetry, and a planar `X/Y` target lock scope. |
| **SCOPE** | Multi-timebase (`5S` / `10S` / `20S`) flux oscilloscope, `MIN / AVG / MAX / RMS` telemetry quad, 4-channel thermal spectrogram waterfall (`Δ|B|`, `ΔX`, `ΔY`, `ΔZ`), and live signal distribution histogram. |
| **LOG** | Persistent anomaly snapshot archive with sparklines, acoustic engine switcher (`GEIGER` / `TONE` / `SONAR` / `MUTE`), gain & damping tuning sliders, and an animated figure-8 (∞) calibration guide. |

---

## Highlights

- **Real Hardware + Simulator Toggle (`LIVE` / `SIM`):** Uses `Sensor.TYPE_MAGNETIC_FIELD` (with uncalibrated fallback) at `SENSOR_DELAY_GAME`. One tap toggles a realistic dipole simulation when testing without a magnet nearby.
- **Zero-Asset Procedural Audio Engine:** Low-latency `AudioTrack` PCM synthesis for Geiger clicks, continuous harmonic theremin pitch, and sonar pings, paired with intensity-scaled `VibrationEffect` haptics.
- **Tabular Monospace Readouts (`tnum`):** Zero horizontal jitter at 60Hz.
- **No Cheap Neon Clichés:** Obsidian surfaces, machined hairline specular borders, and a restrained platinum → steel amber → international vermilion → crimson thermal ramp.

---

## Build From Source

```bash
git clone https://github.com/kushalmu/FerroDetector.git
cd FerroDetector
./gradlew assembleDebug
```

Requirements: JDK 17+, Android SDK 36, Gradle 9.1+.

---

## Note on Physics

Smartphone magnetometers detect **ferromagnetic metals** (iron, steel, magnets, rebar, nails/studs) and strong electromagnetic fields. Non-ferrous metals such as gold, silver, or copper do not produce measurable static magnetic distortion.
