package com.ferro.detector

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ferro.detector.data.AnomalyLogRepository
import com.ferro.detector.data.AppTab
import com.ferro.detector.data.AppTheme
import com.ferro.detector.data.AudioMode
import com.ferro.detector.data.DetectionMode
import com.ferro.detector.data.FerroUiState
import com.ferro.detector.sensor.MagnetometerDataSource
import com.ferro.detector.ui.components.AmbientOrbsBackdrop
import com.ferro.detector.ui.components.FerroBottomDock
import com.ferro.detector.ui.components.FerroTopRail
import com.ferro.detector.ui.screens.LogScreen
import com.ferro.detector.ui.screens.ScanScreen
import com.ferro.detector.ui.screens.ScopeScreen
import com.ferro.detector.ui.screens.VectorScreen
import com.ferro.detector.ui.theme.FerroTheme

class MainActivity : ComponentActivity() {
    private val viewModel: FerroViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            // Dynamically switch Android status/nav bar icon contrast for light vs smoked glass
            LaunchedEffect(state.theme) {
                val style = if (state.theme.isDark) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            FerroTheme(appTheme = state.theme) {
                FerroInstrumentShell(
                    state = state,
                    onSelectTab = viewModel::selectTab,
                    onSelectTheme = viewModel::selectTheme,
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
    onSelectTheme: (AppTheme) -> Unit = {},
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
    val p = FerroTheme.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(p.bgTop, p.bgMid, p.bgBottom)))
    ) {
        // Soft slowly drifting ambient light orbs behind frosted glass surfaces
        AmbientOrbsBackdrop(intensity = state.normalizedIntensity)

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

            // Silky fade + subtle vertical slide transition between instrument screens
            AnimatedContent(
                targetState = state.activeTab,
                transitionSpec = {
                    (fadeIn(tween(240)) + slideInVertically(tween(280)) { it / 28 }) togetherWith
                        (fadeOut(tween(170)) + slideOutVertically(tween(200)) { -it / 36 })
                },
                label = "tab_content",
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
                        onSelectTheme = onSelectTheme,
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

private fun samplePreviewState(tab: AppTab, theme: AppTheme): FerroUiState {
    val (mag, xyz) = MagnetometerDataSource.buildPreviewHistory(size = 120, peakAmp = 88f)
    return FerroUiState(
        activeTab = tab,
        theme = theme,
        isLiveHardware = true,
        hasHardwareSensor = true,
        audioMode = AudioMode.GEIGER,
        x = 42.4f,
        y = -52.8f,
        z = 96.2f,
        magnitude = 117.8f,
        baselineUt = 45.7f,
        baselineX = 12.4f,
        baselineY = -24.1f,
        baselineZ = 36.8f,
        peakUt = 148.6f,
        peakDeltaUt = 94.2f,
        noiseFloorRms = 0.24f,
        minSessionUt = 43.2f,
        maxSessionUt = 148.6f,
        avgSessionUt = 66.4f,
        historyMag = mag,
        historyDeltaX = xyz.first,
        historyDeltaY = xyz.second,
        historyDeltaZ = xyz.third,
        histogramBins = listOf(0.95f, 0.72f, 0.56f, 0.41f, 0.34f, 0.28f, 0.38f, 0.52f, 0.64f, 0.45f, 0.31f, 0.22f, 0.16f, 0.12f, 0.08f, 0.05f),
        logs = AnomalyLogRepository.defaultSampleLogs()
    )
}

@Preview(name = "Alabaster Glass", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun AlabasterScanPreview() {
    FerroTheme(appTheme = AppTheme.ALABASTER) {
        FerroInstrumentShell(state = samplePreviewState(AppTab.SCAN, AppTheme.ALABASTER))
    }
}

@Preview(name = "Smoked Titanium", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun SmokedScanPreview() {
    FerroTheme(appTheme = AppTheme.SMOKED) {
        FerroInstrumentShell(state = samplePreviewState(AppTab.SCAN, AppTheme.SMOKED))
    }
}

@Preview(name = "Glacier Silver", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun GlacierScanPreview() {
    FerroTheme(appTheme = AppTheme.GLACIER) {
        FerroInstrumentShell(state = samplePreviewState(AppTab.SCAN, AppTheme.GLACIER))
    }
}
