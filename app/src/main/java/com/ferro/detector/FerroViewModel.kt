package com.ferro.detector

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ferro.detector.audio.FerroAcousticEngine
import com.ferro.detector.data.AnomalyLogEntry
import com.ferro.detector.data.AnomalyLogRepository
import com.ferro.detector.data.AppTab
import com.ferro.detector.data.AppTheme
import com.ferro.detector.data.AudioMode
import com.ferro.detector.data.DetectionMode
import com.ferro.detector.data.FerroSettingsRepository
import com.ferro.detector.data.FerroUiState
import com.ferro.detector.data.MagneticSample
import com.ferro.detector.sensor.MagnetometerDataSource
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.abs
import kotlin.math.sqrt

class FerroViewModel(application: Application) : AndroidViewModel(application) {
    private val dataSource = MagnetometerDataSource(application)
    private val logRepo = AnomalyLogRepository(application)
    private val settingsRepo = FerroSettingsRepository(application)
    private val acousticEngine = FerroAcousticEngine(application)
    private val initialSettings = settingsRepo.load()

    private val historyCapacity = 160
    private val magBuffer = ArrayDeque<Float>(historyCapacity)
    private val dxBuffer = ArrayDeque<Float>(historyCapacity)
    private val dyBuffer = ArrayDeque<Float>(historyCapacity)
    private val dzBuffer = ArrayDeque<Float>(historyCapacity)
    private val histogramCounts = FloatArray(16)

    private var filteredX = 0f
    private var filteredY = 0f
    private var filteredZ = 0f
    private var initializedFilter = false
    private var sessionSum = 0.0
    private var sessionCount = 0L
    private var sensorJob: Job? = null

    private val _uiState = MutableStateFlow(
        FerroUiState(
            theme = initialSettings.theme,
            mode = initialSettings.mode,
            audioMode = initialSettings.audioMode,
            hapticsEnabled = initialSettings.hapticsEnabled,
            sensitivity = initialSettings.sensitivity,
            damping = initialSettings.damping,
            timebaseSeconds = initialSettings.timebaseSeconds,
            hasHardwareSensor = dataSource.hasHardwareSensor,
            isLiveHardware = dataSource.hasHardwareSensor && initialSettings.preferLiveHardware,
            logs = logRepo.loadLogs(),
            historyMag = List(64) { 45.7f },
            historyDeltaX = List(64) { 0f },
            historyDeltaY = List(64) { 0f },
            historyDeltaZ = List(64) { 0f }
        )
    )
    val uiState: StateFlow<FerroUiState> = _uiState.asStateFlow()

    init {
        acousticEngine.start()
        restartSensorStream(useLive = dataSource.hasHardwareSensor && initialSettings.preferLiveHardware)
    }

    fun onResume() {
        acousticEngine.start()
        if (sensorJob == null || sensorJob?.isActive != true) {
            restartSensorStream(_uiState.value.isLiveHardware)
        }
    }

    fun onPause() {
        acousticEngine.update(0f, AudioMode.MUTE, false)
        sensorJob?.cancel()
        sensorJob = null
    }

    override fun onCleared() {
        acousticEngine.stop()
        sensorJob?.cancel()
        super.onCleared()
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectTheme(theme: AppTheme) {
        settingsRepo.save(theme = theme)
        _uiState.update { it.copy(theme = theme) }
        acousticEngine.playTareClick()
    }

    fun selectMode(mode: DetectionMode) {
        acousticEngine.playTareClick()
        settingsRepo.save(mode = mode)
        _uiState.update { it.copy(mode = mode) }
    }

    fun cycleAudioMode() {
        val all = AudioMode.entries
        val next = all[(all.indexOf(_uiState.value.audioMode) + 1) % all.size]
        settingsRepo.save(audioMode = next)
        _uiState.update { it.copy(audioMode = next) }
        acousticEngine.playTareClick()
    }

    fun setAudioMode(mode: AudioMode) {
        settingsRepo.save(audioMode = mode)
        _uiState.update { it.copy(audioMode = mode) }
        acousticEngine.playTareClick()
    }

    fun toggleHaptics() {
        val next = !_uiState.value.hapticsEnabled
        settingsRepo.save(hapticsEnabled = next)
        _uiState.update { it.copy(hapticsEnabled = next) }
        if (next) acousticEngine.playTareClick()
    }

    fun toggleSource() {
        val state = _uiState.value
        val nextLive = if (!state.hasHardwareSensor) false else !state.isLiveHardware
        settingsRepo.save(preferLiveHardware = nextLive)
        initializedFilter = false
        magBuffer.clear()
        dxBuffer.clear()
        dyBuffer.clear()
        dzBuffer.clear()
        histogramCounts.fill(0f)
        sessionSum = 0.0
        sessionCount = 0L
        _uiState.update {
            it.copy(
                isLiveHardware = nextLive,
                isFrozen = false,
                peakUt = it.magnitude,
                peakDeltaUt = 0f,
                minSessionUt = it.magnitude,
                maxSessionUt = it.magnitude,
                avgSessionUt = it.magnitude
            )
        }
        acousticEngine.playTareClick()
        restartSensorStream(nextLive)
    }

    fun tareBaseline() {
        acousticEngine.playTareClick()
        _uiState.update { s ->
            s.copy(
                baselineUt = s.magnitude,
                baselineX = s.x,
                baselineY = s.y,
                baselineZ = s.z,
                peakUt = s.magnitude,
                peakDeltaUt = 0f,
                tarePulseToken = s.tarePulseToken + 1
            )
        }
    }

    fun clearPeak() {
        acousticEngine.playTareClick()
        _uiState.update { s ->
            s.copy(peakUt = s.magnitude, peakDeltaUt = s.absDelta)
        }
    }

    fun toggleFreeze() {
        acousticEngine.playTareClick()
        _uiState.update { s -> s.copy(isFrozen = !s.isFrozen) }
    }

    fun setTimebase(seconds: Int) {
        settingsRepo.save(timebaseSeconds = seconds)
        _uiState.update { it.copy(timebaseSeconds = seconds) }
    }

    fun setSensitivity(value: Float) {
        val clamped = value.coerceIn(0.5f, 2.5f)
        settingsRepo.save(sensitivity = clamped)
        _uiState.update { it.copy(sensitivity = clamped) }
    }

    fun setDamping(value: Float) {
        val clamped = value.coerceIn(0.08f, 0.70f)
        settingsRepo.save(damping = clamped)
        _uiState.update { it.copy(damping = clamped) }
    }

    fun setCalibrationSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showCalibrationSheet = visible) }
    }

    fun pinCurrentAnomaly() {
        val s = _uiState.value
        val spark = s.historyMag.takeLast(24).ifEmpty { listOf(s.magnitude) }
        val entryNumber = s.logs.size + 1
        val autoLabel = when (s.mode) {
            DetectionMode.FERROUS -> "Ferrous Target #$entryNumber"
            DetectionMode.STUD -> "Stud / Nail #$entryNumber"
            DetectionMode.EM_FIELD -> "EM Source #$entryNumber"
        }
        val entry = AnomalyLogEntry(
            id = UUID.randomUUID().toString(),
            label = autoLabel,
            note = "Δ ${if (s.signedDelta >= 0) "+" else ""}${"%.1f".format(s.signedDelta)} µT  ·  Az ${s.azimuthDeg.toInt()}°",
            peakUt = s.magnitude,
            deltaUt = s.absDelta,
            x = s.x,
            y = s.y,
            z = s.z,
            mode = s.mode,
            timestampMs = System.currentTimeMillis(),
            sparkline = spark
        )
        val updated = listOf(entry) + s.logs
        logRepo.saveLogs(updated)
        acousticEngine.playPinConfirm()
        _uiState.update { it.copy(logs = updated, lastPinFeedbackMs = System.currentTimeMillis()) }
    }

    fun deleteLog(id: String) {
        val updated = _uiState.value.logs.filterNot { it.id == id }
        logRepo.saveLogs(updated)
        _uiState.update { it.copy(logs = updated) }
    }

    fun renameLog(id: String, newLabel: String, newNote: String) {
        val updated = _uiState.value.logs.map { entry ->
            if (entry.id == id) entry.copy(label = newLabel.ifBlank { entry.label }, note = newNote) else entry
        }
        logRepo.saveLogs(updated)
        _uiState.update { it.copy(logs = updated) }
    }

    private fun restartSensorStream(useLive: Boolean) {
        sensorJob?.cancel()
        sensorJob = viewModelScope.launch {
            val flow = if (useLive && dataSource.hasHardwareSensor) {
                dataSource.observeHardware { accuracy ->
                    _uiState.update { it.copy(sensorAccuracy = accuracy) }
                }
            } else {
                dataSource.observeSimulation()
            }
            flow.collect { sample ->
                processSample(sample)
            }
        }
    }

    private fun processSample(sample: MagneticSample) {
        val current = _uiState.value
        if (current.isFrozen) {
            acousticEngine.update(0f, AudioMode.MUTE, false)
            return
        }

        val alpha = current.damping
        if (!initializedFilter) {
            filteredX = sample.x
            filteredY = sample.y
            filteredZ = sample.z
            initializedFilter = true
            _uiState.update {
                it.copy(
                    baselineUt = sample.magnitude,
                    baselineX = sample.x,
                    baselineY = sample.y,
                    baselineZ = sample.z,
                    minSessionUt = sample.magnitude,
                    maxSessionUt = sample.magnitude,
                    avgSessionUt = sample.magnitude,
                    peakUt = sample.magnitude
                )
            }
        } else {
            filteredX += alpha * (sample.x - filteredX)
            filteredY += alpha * (sample.y - filteredY)
            filteredZ += alpha * (sample.z - filteredZ)
        }

        val mag = sqrt(filteredX * filteredX + filteredY * filteredY + filteredZ * filteredZ)
        val dx = filteredX - current.baselineX
        val dy = filteredY - current.baselineY
        val dz = filteredZ - current.baselineZ
        val absDelta = abs((mag - current.baselineUt) * current.sensitivity)

        // Rolling buffers
        appendCapped(magBuffer, mag, historyCapacity)
        appendCapped(dxBuffer, dx, historyCapacity)
        appendCapped(dyBuffer, dy, historyCapacity)
        appendCapped(dzBuffer, dz, historyCapacity)

        // Session stats
        sessionSum += mag.toDouble()
        sessionCount++
        val avg = (sessionSum / sessionCount).toFloat()

        // RMS noise over recent 24 samples
        val tail = if (magBuffer.size >= 24) magBuffer.takeLast(24) else magBuffer.toList()
        val meanTail = tail.average().toFloat()
        val varSum = tail.fold(0f) { acc, v -> acc + (v - meanTail) * (v - meanTail) }
        val rms = sqrt(varSum / tail.size.coerceAtLeast(1))

        // Histogram bins (0..scaleMax)
        val binNorm = (absDelta / current.mode.scaleMax).coerceIn(0f, 0.999f)
        val binIdx = (binNorm * histogramCounts.size).toInt()
        for (i in histogramCounts.indices) {
            histogramCounts[i] = histogramCounts[i] * 0.985f
        }
        histogramCounts[binIdx] = (histogramCounts[binIdx] + 1f).coerceAtMost(40f)
        val maxBin = histogramCounts.maxOrNull()?.coerceAtLeast(1f) ?: 1f
        val normalizedBins = histogramCounts.map { (it / maxBin).coerceIn(0f, 1f) }

        val peakUt = maxOf(current.peakUt, mag)
        val peakDelta = maxOf(current.peakDeltaUt, absDelta)
        val intensity = (absDelta / current.mode.scaleMax).coerceIn(0f, 1f)

        acousticEngine.update(intensity, current.audioMode, current.hapticsEnabled)

        _uiState.update {
            it.copy(
                x = filteredX,
                y = filteredY,
                z = filteredZ,
                magnitude = mag,
                peakUt = peakUt,
                peakDeltaUt = peakDelta,
                minSessionUt = minOf(it.minSessionUt, mag),
                maxSessionUt = maxOf(it.maxSessionUt, mag),
                avgSessionUt = avg,
                noiseFloorRms = rms,
                historyMag = magBuffer.toList(),
                historyDeltaX = dxBuffer.toList(),
                historyDeltaY = dyBuffer.toList(),
                historyDeltaZ = dzBuffer.toList(),
                histogramBins = normalizedBins
            )
        }
    }

    private fun appendCapped(deque: ArrayDeque<Float>, value: Float, cap: Int) {
        if (deque.size >= cap) deque.removeFirst()
        deque.addLast(value)
    }
}
