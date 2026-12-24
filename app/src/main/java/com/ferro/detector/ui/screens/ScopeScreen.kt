package com.ferro.detector.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.getValue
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
import com.ferro.detector.ui.components.tactileClickable
import com.ferro.detector.ui.theme.FerroTheme
import com.ferro.detector.ui.theme.FerroType

@Composable
fun ScopeScreen(
    state: FerroUiState,
    onSetTimebase: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = FerroTheme.colors
    val sampleWindow = when (state.timebaseSeconds) {
        5 -> 60
        10 -> 110
        else -> 160
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("SIGNAL ANALYZER", style = FerroType.MicroLabel.copy(color = p.inkPrimary, fontSize = 10.5.sp))
                Text("MULTI-AXIS TIME & SPECTRUM", style = FerroType.MicroLabel.copy(color = p.inkMuted, fontSize = 8.sp))
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .machinedCard(cornerRadius = 100.dp, elevation = 5.dp)
                    .padding(4.dp)
            ) {
                listOf(5, 10, 20).forEach { sec ->
                    val active = state.timebaseSeconds == sec
                    val fg by animateColorAsState(if (active) p.inkPrimary else p.inkMuted, tween(180), label = "tb_fg")
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (active) p.lensMid.copy(alpha = 0.72f) else Color.Transparent)
                            .border(
                                width = if (active) 0.75.dp else 0.dp,
                                color = if (active) p.lensRim else Color.Transparent,
                                shape = RoundedCornerShape(100.dp)
                            )
                            .tactileClickable(pressedScale = 0.90f) { onSetTimebase(sec) }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("${sec}S", style = FerroType.MicroLabel.copy(color = fg, fontSize = 8.5.sp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OscilloscopeCard(
            samples = state.historyMag.takeLast(sampleWindow),
            baselineUt = state.baselineUt,
            scaleMax = state.mode.scaleMax,
            noiseRms = state.noiseFloorRms,
            height = 172.dp,
            headerLabel = "TOTAL FLUX |B|  ·  ${state.timebaseSeconds}S",
            rightBadge = state.mode.label
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .machinedCard(cornerRadius = 20.dp, elevation = 8.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ScopeStatCol("MIN", "%.1f".format(state.minSessionUt), p.inkSecondary)
            ScopeStatCol("AVG", "%.1f".format(state.avgSessionUt), p.inkPrimary)
            ScopeStatCol("MAX", "%.1f".format(state.maxSessionUt), p.accent)
            ScopeStatCol("RMS", "%.2f".format(state.noiseFloorRms), p.accentWarm)
        }

        Spacer(modifier = Modifier.height(12.dp))

        MultiChannelWaterfall(
            historyMag = state.historyMag.takeLast(sampleWindow),
            historyDx = state.historyDeltaX.takeLast(sampleWindow),
            historyDy = state.historyDeltaY.takeLast(sampleWindow),
            historyDz = state.historyDeltaZ.takeLast(sampleWindow),
            baselineUt = state.baselineUt,
            scaleMax = state.mode.scaleMax
        )

        Spacer(modifier = Modifier.height(12.dp))

        IntensityHistogramCard(bins = state.histogramBins, scaleMax = state.mode.scaleMax)

        Spacer(modifier = Modifier.height(104.dp))
    }
}

@Composable
private fun ScopeStatCol(label: String, value: String, valueColor: Color) {
    val p = FerroTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = FerroType.MicroLabel.copy(color = p.inkMuted, fontSize = 8.sp))
        Spacer(modifier = Modifier.height(3.dp))
        Text(value, style = FerroType.TelemetrySmall.copy(color = valueColor, fontSize = 14.sp))
        Text("µT", style = FerroType.MicroLabel.copy(color = p.inkGhost, fontSize = 7.5.sp))
    }
}
