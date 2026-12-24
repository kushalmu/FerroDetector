package com.ferro.detector.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import com.ferro.detector.ui.theme.FerroColors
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .machinedCard(cornerRadius = 16.dp)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AxisBipolarCell(
            axis = "X",
            delta = deltaX,
            scaleMax = scaleMax * 0.7f,
            accent = FerroColors.AxisX,
            modifier = Modifier.weight(1f)
        )
        AxisBipolarCell(
            axis = "Y",
            delta = deltaY,
            scaleMax = scaleMax * 0.7f,
            accent = FerroColors.AxisY,
            modifier = Modifier.weight(1f)
        )
        AxisBipolarCell(
            axis = "Z",
            delta = deltaZ,
            scaleMax = scaleMax * 0.7f,
            accent = FerroColors.AxisZ,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AxisBipolarCell(
    axis: String,
    delta: Float,
    scaleMax: Float,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = axis,
                    style = FerroType.MicroLabel.copy(color = accent, fontSize = 10.sp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "AXIS",
                    style = FerroType.MicroLabel.copy(color = FerroColors.InkGhost, fontSize = 7.5.sp)
                )
            }
            Text(
                text = "%+.1f".format(delta),
                style = FerroType.TelemetrySmall.copy(
                    color = FerroColors.InkPrimary,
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
                color = Color(0xFF1A1F28),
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
            // Zero center detent tick
            drawLine(
                color = FerroColors.InkSecondary.copy(alpha = 0.7f),
                start = Offset(midX, -1.5.dp.toPx()),
                end = Offset(midX, size.height + 1.5.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}
