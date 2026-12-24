package com.ferro.detector.data

import androidx.compose.runtime.Immutable

enum class DetectionMode(
    val label: String,
    val fullName: String,
    val thresholdTrace: Float,
    val thresholdActive: Float,
    val thresholdHigh: Float,
    val scaleMax: Float,
    val description: String
) {
    FERROUS(
        label = "FERROUS",
        fullName = "Ferrous Metal",
        thresholdTrace = 8f,
        thresholdActive = 22f,
        thresholdHigh = 65f,
        scaleMax = 180f,
        description = "Iron, steel, magnets & buried rebar"
    ),
    STUD(
        label = "STUD",
        fullName = "Nail / Stud",
        thresholdTrace = 4f,
        thresholdActive = 12f,
        thresholdHigh = 38f,
        scaleMax = 100f,
        description = "Fine sensitivity for drywall nails & screws"
    ),
    EM_FIELD(
        label = "EM FIELD",
        fullName = "AC / Live Wire",
        thresholdTrace = 14f,
        thresholdActive = 35f,
        thresholdHigh = 95f,
        scaleMax = 260f,
        description = "High-output cables, motors & speakers"
    )
}

enum class AudioMode(val label: String, val subtitle: String) {
    GEIGER("GEIGER", "Tactile click cadence"),
    THEREMIN("TONE", "Continuous harmonic pitch"),
    PULSE("SONAR", "Precision ping interval"),
    MUTE("MUTE", "Silent visual tracking")
}

enum class SignalTier(val label: String) {
    AMBIENT("NOMINAL"),
    TRACE("SIGNAL"),
    FERROUS("LOCK"),
    CRITICAL("SATURATE")
}

enum class AppTab(val label: String) {
    SCAN("SCAN"),
    VECTOR("VECTOR"),
    SCOPE("SCOPE"),
    LOG("LOG")
}

enum class AppTheme(val label: String, val subtitle: String, val isDark: Boolean) {
    ALABASTER("Alabaster", "Porcelain daylight glass", false),
    SMOKED("Titanium", "Smoked twilight glass", true),
    GLACIER("Glacier", "Cool mist spatial glass", false)
}

@Immutable
data class MagneticSample(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
    val magnitude: Float = 45f,
    val timestampMs: Long = 0L
)

@Immutable
data class AnomalyLogEntry(
    val id: String,
    val label: String,
    val note: String,
    val peakUt: Float,
    val deltaUt: Float,
    val x: Float,
    val y: Float,
    val z: Float,
    val mode: DetectionMode,
    val timestampMs: Long,
    val sparkline: List<Float>
)

@Immutable
data class FerroUiState(
    val activeTab: AppTab = AppTab.SCAN,
    val theme: AppTheme = AppTheme.ALABASTER,
    val mode: DetectionMode = DetectionMode.FERROUS,
    val audioMode: AudioMode = AudioMode.GEIGER,
    val hapticsEnabled: Boolean = true,
    val isLiveHardware: Boolean = true,
    val hasHardwareSensor: Boolean = true,
    val sensorAccuracy: Int = 3, // 0..3 matching SensorManager.SENSOR_STATUS_*
    val isFrozen: Boolean = false,
    val showCalibrationSheet: Boolean = false,
    val tarePulseToken: Int = 0,

    // Current filtered reading
    val x: Float = 12.4f,
    val y: Float = -24.1f,
    val z: Float = 36.8f,
    val magnitude: Float = 45.7f,
    val baselineUt: Float = 45.7f,
    val baselineX: Float = 12.4f,
    val baselineY: Float = -24.1f,
    val baselineZ: Float = 36.8f,
    val peakUt: Float = 45.7f,
    val peakDeltaUt: Float = 0f,

    // Signal stats
    val noiseFloorRms: Float = 0.24f,
    val minSessionUt: Float = 42.1f,
    val maxSessionUt: Float = 45.7f,
    val avgSessionUt: Float = 45.4f,
    val timebaseSeconds: Int = 10,

    // Tuning
    val sensitivity: Float = 1.0f, // 0.5x .. 2.5x
    val damping: Float = 0.24f,    // 0.08 (smooth) .. 0.65 (snappy)

    // History ring buffers (oldest -> newest)
    val historyMag: List<Float> = emptyList(),
    val historyDeltaX: List<Float> = emptyList(),
    val historyDeltaY: List<Float> = emptyList(),
    val historyDeltaZ: List<Float> = emptyList(),
    val histogramBins: List<Float> = List(16) { 0f },

    // Logs
    val logs: List<AnomalyLogEntry> = emptyList(),
    val lastPinFeedbackMs: Long = 0L
) {
    val deltaX: Float get() = x - baselineX
    val deltaY: Float get() = y - baselineY
    val deltaZ: Float get() = z - baselineZ
    val signedDelta: Float get() = (magnitude - baselineUt) * sensitivity
    val absDelta: Float get() = kotlin.math.abs(signedDelta)

    val normalizedIntensity: Float
        get() = (absDelta / mode.scaleMax).coerceIn(0f, 1f)

    val signalTier: SignalTier
        get() = when {
            absDelta >= mode.thresholdHigh -> SignalTier.CRITICAL
            absDelta >= mode.thresholdActive -> SignalTier.FERROUS
            absDelta >= mode.thresholdTrace -> SignalTier.TRACE
            else -> SignalTier.AMBIENT
        }

    val azimuthDeg: Float
        get() {
            val deg = Math.toDegrees(kotlin.math.atan2(deltaX.toDouble(), (-deltaY).toDouble())).toFloat()
            return if (deg < 0f) deg + 360f else deg
        }

    val inclinationDeg: Float
        get() {
            val planar = kotlin.math.sqrt(deltaX * deltaX + deltaY * deltaY)
            return Math.toDegrees(kotlin.math.atan2(deltaZ.toDouble(), planar.toDouble())).toFloat()
        }
}
