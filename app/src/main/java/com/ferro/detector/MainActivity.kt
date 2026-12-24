package com.ferro.detector

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ferro.detector.data.AnomalyLogRepository
import com.ferro.detector.data.AppTab
import com.ferro.detector.data.AudioMode
import com.ferro.detector.data.DetectionMode
import com.ferro.detector.data.FerroUiState
import com.ferro.detector.sensor.MagnetometerDataSource
import com.ferro.detector.ui.components.FerroBottomDock
import com.ferro.detector.ui.components.FerroTopRail
import com.ferro.detector.ui.screens.LogScreen
import com.ferro.detector.ui.screens.ScopeScreen
import com.ferro.detector.ui.screens.ScanScreen
import com.ferro.detector.ui.screens.VectorScreen
import com.ferro.detector.ui.theme.FerroColors
import com.ferro.detector.ui.theme.FerroTheme

class MainActivity : ComponentActivity() {
    private val viewModel: FerroViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            FerroTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                FerroInstrumentShell(
                    state = state,
                    onSelectTab = viewModel::selectTab,
                    onSelectMode = viewModel::selectMode,
                    onToggleSource = viewModel::toggleSource,
                    onCycleAudio = viewModel::cycleAudioMode,
                    onSetAudioMode = viewModel::setAudioMode,
                    onToggleHaptics = viewModel::toggleHaptics,
                    onTare = viewModel::tareBaseline,
                    onToggleFreeze = viewModel::toggleFreeze,
                    onClearPeak = viewModel::clearPeak,
                    onPinAnomaly = viewModel::pinCurrentAnomaly,
                    onSetTimebase = viewModel::setTimebase,
                    onSetSensitivity = viewModel::setSensitivity,
                    onSetDamping = viewModel::setDamping,
                    onToggleCalibrationGuide = { viewModel.setCalibrationSheetVisible(!state.showCalibrationSheet) },
                    onDeleteLog = viewModel::deleteLog
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }

    override fun onPause() {
        viewModel.onPause()
        super.onPause()
    }
}

@Composable
fun FerroInstrumentShell(
    state: FerroUiState,
    onSelectTab: (AppTab) -> Unit = {},
    onSelectMode: (DetectionMode) -> Unit = {},
    onToggleSource: () -> Unit = {},
    onCycleAudio: () -> Unit = {},
    onSetAudioMode: (AudioMode) -> Unit = {},
    onToggleHaptics: () -> Unit = {},
    onTare: () -> Unit = {},
    onToggleFreeze: () -> Unit = {},
    onClearPeak: () -> Unit = {},
    onPinAnomaly: () -> Unit = {},
    onSetTimebase: (Int) -> Unit = {},
    onSetSensitivity: (Float) -> Unit = {},
    onSetDamping: (Float) -> Unit = {},
    onToggleCalibrationGuide: () -> Unit = {},
    onDeleteLog: (String) -> Unit = {}
) {
    // Ultra-subtle ambient background warmth reacting gently to high magnetic energy
    val ambientTint = FerroColors.thermalRamp(state.normalizedIntensity)
        .copy(alpha = 0.03f + state.normalizedIntensity * 0.06f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0C0E14), FerroColors.Obsidian, FerroColors.Void)
                )
            )
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(ambientTint, Color.Transparent),
                    radius = 900f
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            FerroTopRail(
                isLiveHardware = state.isLiveHardware,
                hasHardwareSensor = state.hasHardwareSensor,
                audioMode = state.audioMode,
                hapticsEnabled = state.hapticsEnabled,
                onToggleSource = onToggleSource,
                onCycleAudio = onCycleAudio,
                onToggleHaptics = onToggleHaptics
            )

            Crossfade(
                targetState = state.activeTab,
                animationSpec = tween(220),
                label = "tab_crossfade",
                modifier = Modifier.weight(1f)
            ) { tab ->
                when (tab) {
                    AppTab.SCAN -> ScanScreen(
                        state = state,
                        onSelectMode = onSelectMode,
                        onTare = onTare,
                        onToggleFreeze = onToggleFreeze,
                        onClearPeak = onClearPeak,
                        onPinAnomaly = onPinAnomaly
                    )
                    AppTab.VECTOR -> VectorScreen(state = state)
                    AppTab.SCOPE -> ScopeScreen(
                        state = state,
                        onSetTimebase = onSetTimebase
                    )
                    AppTab.LOG -> LogScreen(
                        state = state,
                        onSetAudioMode = onSetAudioMode,
                        onSetSensitivity = onSetSensitivity,
                        onSetDamping = onSetDamping,
                        onToggleCalibrationGuide = onToggleCalibrationGuide,
                        onPinAnomaly = onPinAnomaly,
                        onDeleteLog = onDeleteLog
                    )
                }
            }
        }

        FerroBottomDock(
            activeTab = state.activeTab,
            logCount = state.logs.size,
            onSelectTab = onSelectTab,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )
    }
}

private fun samplePreviewState(tab: AppTab, activeSpike: Boolean = true): FerroUiState {
    val (mag, xyz) = MagnetometerDataSource.buildPreviewHistory(size = 120, peakAmp = if (activeSpike) 92f else 18f)
    return FerroUiState(
        activeTab = tab,
        isLiveHardware = true,
        hasHardwareSensor = true,
        audioMode = AudioMode.GEIGER,
        x = if (activeSpike) 46.8f else 14.2f,
        y = if (activeSpike) -58.4f else -25.0f,
        z = if (activeSpike) 108.6f else 39.2f,
        magnitude = if (activeSpike) 131.9f else 48.6f,
        baselineUt = 45.7f,
        baselineX = 12.4f,
        baselineY = -24.1f,
        baselineZ = 36.8f,
        peakUt = if (activeSpike) 148.6f else 56.2f,
        peakDeltaUt = if (activeSpike) 102.9f else 10.5f,
        noiseFloorRms = 0.28f,
        minSessionUt = 43.2f,
        maxSessionUt = 148.6f,
        avgSessionUt = 68.4f,
        historyMag = mag,
        historyDeltaX = xyz.first,
        historyDeltaY = xyz.second,
        historyDeltaZ = xyz.third,
        histogramBins = listOf(0.95f, 0.72f, 0.56f, 0.41f, 0.34f, 0.28f, 0.38f, 0.52f, 0.64f, 0.45f, 0.31f, 0.22f, 0.16f, 0.12f, 0.08f, 0.05f),
        logs = AnomalyLogRepository.defaultSampleLogs()
    )
}

@Preview(name = "Scan - Target Lock", showBackground = true, backgroundColor = 0xFF090A0E, widthDp = 412, heightDp = 915)
@Composable
fun ScanTargetLockPreview() {
    FerroTheme {
        FerroInstrumentShell(state = samplePreviewState(AppTab.SCAN, activeSpike = true))
    }
}

@Preview(name = "Vector 3D Dipole", showBackground = true, backgroundColor = 0xFF090A0E, widthDp = 412, heightDp = 915)
@Composable
fun VectorDipolePreview() {
    FerroTheme {
        FerroInstrumentShell(state = samplePreviewState(AppTab.VECTOR, activeSpike = true))
    }
}

@Preview(name = "Scope Spectrogram", showBackground = true, backgroundColor = 0xFF090A0E, widthDp = 412, heightDp = 915)
@Composable
fun ScopeSpectrogramPreview() {
    FerroTheme {
        FerroInstrumentShell(state = samplePreviewState(AppTab.SCOPE, activeSpike = true))
    }
}

@Preview(name = "Log & Calibration", showBackground = true, backgroundColor = 0xFF090A0E, widthDp = 412, heightDp = 915)
@Composable
fun LogArchivePreview() {
    FerroTheme {
        FerroInstrumentShell(state = samplePreviewState(AppTab.LOG, activeSpike = true).copy(showCalibrationSheet = true))
    }
}
