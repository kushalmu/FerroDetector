package com.ferro.detector.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferro.detector.data.FerroUiState
import com.ferro.detector.ui.components.IntensityHistogramCard
import com.ferro.detector.ui.components.MultiChannelWaterfall
import com.ferro.detector.ui.components.OscilloscopeCard
import com.ferro.detector.ui.components.machinedCard
import com.ferro.detector.ui.theme.FerroColors
import com.ferro.detector.ui.theme.FerroType

@Composable
fun ScopeScreen(
    state: FerroUiState,
    onSetTimebase: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val sampleWindow = when (state.timebaseSeconds) {
        5 -> 60
        10 -> 110
        else -> 160
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Timebase control header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "SIGNAL ANALYZER",
                    style = FerroType.MicroLabel.copy(color = FerroColors.InkPrimary, fontSize = 10.5.sp)
                )
                Text(
                    text = "MULTI-AXIS TIME & SPECTRUM",
                    style = FerroType.MicroLabel.copy(color = FerroColors.InkMuted, fontSize = 8.sp)
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .machinedCard(cornerRadius = 10.dp)
                    .padding(3.dp)
            ) {
                listOf(5, 10, 20).forEach { sec ->
                    val active = state.timebaseSeconds == sec
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (active) Color(0xFF232936) else Color.Transparent)
                            .border(
                                width = if (active) 0.75.dp else 0.dp,
                                color = if (active) FerroColors.SpecularEdge else Color.Transparent,
                                shape = RoundedCornerShape(7.dp)
                            )
                            .clickable { onSetTimebase(sec) }
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${sec}S",
                            style = FerroType.MicroLabel.copy(
                                color = if (active) FerroColors.InkPrimary else FerroColors.InkMuted,
                                fontSize = 8.5.sp
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Primary Full-Height Oscilloscope
        OscilloscopeCard(
            samples = state.historyMag.takeLast(sampleWindow),
            baselineUt = state.baselineUt,
            scaleMax = state.mode.scaleMax,
            noiseRms = state.noiseFloorRms,
            height = 176.dp,
            headerLabel = "TOTAL FLUX |B|  ·  ${state.timebaseSeconds}S WINDOW",
            rightBadge = state.mode.label
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Precision Session Telemetry Quad
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .machinedCard(cornerRadius = 16.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ScopeStatCol("MIN", "%.1f".format(state.minSessionUt), FerroColors.InkSecondary)
            ScopeStatCol("AVG", "%.1f".format(state.avgSessionUt), FerroColors.InkPrimary)
            ScopeStatCol("MAX", "%.1f".format(state.maxSessionUt), FerroColors.Vermilion)
            ScopeStatCol("RMS", "%.2f".format(state.noiseFloorRms), FerroColors.Amber)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 4-Channel Thermal Spectrogram Waterfall
        MultiChannelWaterfall(
            historyMag = state.historyMag.takeLast(sampleWindow),
            historyDx = state.historyDeltaX.takeLast(sampleWindow),
            historyDy = state.historyDeltaY.takeLast(sampleWindow),
            historyDz = state.historyDeltaZ.takeLast(sampleWindow),
            baselineUt = state.baselineUt,
            scaleMax = state.mode.scaleMax
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Signal Intensity Distribution Histogram
        IntensityHistogramCard(
            bins = state.histogramBins,
            scaleMax = state.mode.scaleMax
        )

        Spacer(modifier = Modifier.height(92.dp))
    }
}

@Composable
private fun ScopeStatCol(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = FerroType.MicroLabel.copy(color = FerroColors.InkMuted, fontSize = 8.sp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            style = FerroType.TelemetrySmall.copy(color = valueColor, fontSize = 14.sp)
        )
        Text(
            text = "µT",
            style = FerroType.MicroLabel.copy(color = FerroColors.InkGhost, fontSize = 7.5.sp)
        )
    }
}
