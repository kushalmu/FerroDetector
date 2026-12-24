package com.ferro.detector.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferro.detector.ui.theme.FerroTheme
import com.ferro.detector.ui.theme.FerroType
import kotlin.math.abs

@Composable
fun MultiChannelWaterfall(
    historyMag: List<Float>,
    historyDx: List<Float>,
    historyDy: List<Float>,
    historyDz: List<Float>,
    baselineUt: Float,
    scaleMax: Float,
    modifier: Modifier = Modifier
) {
    val p = FerroTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .machinedCard(cornerRadius = 22.dp, elevation = 10.dp)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("THERMAL SPECTROGRAM", style = FerroType.MicroLabel.copy(color = p.inkSecondary))
            Text(
                text = "4-CHANNEL INTENSITY",
                style = FerroType.MicroLabel.copy(color = p.inkGhost, fontSize = 8.sp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        WaterfallStripRow("Δ|B|", historyMag.map { abs(it - baselineUt) }, scaleMax)
        Spacer(modifier = Modifier.height(6.dp))
        WaterfallStripRow("Δ X", historyDx.map { abs(it) }, scaleMax * 0.7f)
        Spacer(modifier = Modifier.height(6.dp))
        WaterfallStripRow("Δ Y", historyDy.map { abs(it) }, scaleMax * 0.7f)
        Spacer(modifier = Modifier.height(6.dp))
        WaterfallStripRow("Δ Z", historyDz.map { abs(it) }, scaleMax * 0.7f)
    }
}

@Composable
private fun WaterfallStripRow(label: String, values: List<Float>, scaleMax: Float) {
    val p = FerroTheme.colors
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = FerroType.MicroLabel.copy(color = p.inkMuted, fontSize = 8.5.sp),
            modifier = Modifier.padding(end = 8.dp)
        )
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(22.dp)
                .instrumentWell(cornerRadius = 7.dp)
        ) {
            val data = if (values.isNotEmpty()) values else listOf(0f)
            val cellW = size.width / data.size.coerceAtLeast(1)
            data.forEachIndexed { i, v ->
                val norm = (v / scaleMax.coerceAtLeast(1f)).coerceIn(0f, 1f)
                drawRect(
                    color = p.spectrogramColor(norm),
                    topLeft = Offset(i * cellW, 0f),
                    size = Size(cellW + 0.8f, size.height)
                )
            }
        }
    }
}

@Composable
fun IntensityHistogramCard(
    bins: List<Float>,
    scaleMax: Float,
    modifier: Modifier = Modifier
) {
    val p = FerroTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .machinedCard(cornerRadius = 22.dp, elevation = 10.dp)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("SIGNAL DISTRIBUTION", style = FerroType.MicroLabel.copy(color = p.inkSecondary))
            Text(
                text = "0 – ${scaleMax.toInt()} µT",
                style = FerroType.MicroLabel.copy(color = p.inkMuted, fontSize = 8.5.sp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .instrumentWell(cornerRadius = 12.dp)
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            val count = bins.size.coerceAtLeast(1)
            val gap = 4.dp.toPx()
            val barW = ((size.width - gap * (count - 1)) / count).coerceAtLeast(2f)
            bins.forEachIndexed { i, level ->
                val frac = i.toFloat() / (count - 1).coerceAtLeast(1)
                val barH = level.coerceIn(0.06f, 1f) * size.height
                drawRoundRect(
                    color = if (level < 0.08f) p.dialTrack else p.thermalRamp(frac),
                    topLeft = Offset(i * (barW + gap), size.height - barH),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                )
            }
        }
    }
}
