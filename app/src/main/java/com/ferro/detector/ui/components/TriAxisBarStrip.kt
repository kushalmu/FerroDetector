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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferro.detector.ui.theme.FerroTheme
import com.ferro.detector.ui.theme.FerroType
import kotlin.math.abs

@Composable
fun TriAxisBarStrip(
    deltaX: Float,
    deltaY: Float,
    deltaZ: Float,
    scaleMax: Float,
    modifier: Modifier = Modifier
) {
    val p = FerroTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AxisBipolarPill("X", deltaX, scaleMax * 0.7f, p.axisX, Modifier.weight(1f))
        AxisBipolarPill("Y", deltaY, scaleMax * 0.7f, p.axisY, Modifier.weight(1f))
        AxisBipolarPill("Z", deltaZ, scaleMax * 0.7f, p.axisZ, Modifier.weight(1f))
    }
}

@Composable
private fun AxisBipolarPill(
    axis: String,
    delta: Float,
    scaleMax: Float,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val p = FerroTheme.colors
    Column(
        modifier = modifier
            .machinedCard(cornerRadius = 18.dp, elevation = 8.dp)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = axis,
                style = FerroType.MicroLabel.copy(color = accent, fontSize = 10.sp)
            )
            Text(
                text = "%+.1f".format(delta),
                style = FerroType.TelemetrySmall.copy(
                    color = p.inkPrimary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
        ) {
            val midX = size.width / 2f
            drawRoundRect(
                color = p.dialTrack,
                size = size,
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            val norm = (delta / scaleMax.coerceAtLeast(10f)).coerceIn(-1f, 1f)
            val barLen = abs(norm) * (size.width / 2f)
            if (barLen > 1f) {
                val left = if (norm >= 0f) midX else midX - barLen
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(left, 0f),
                    size = Size(barLen, size.height),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
            }
            drawLine(
                color = p.inkMuted.copy(alpha = 0.7f),
                start = Offset(midX, -1.5.dp.toPx()),
                end = Offset(midX, size.height + 1.5.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}
