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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferro.detector.ui.theme.FerroColors
import com.ferro.detector.ui.theme.FerroType
import kotlin.math.abs

@Composable
fun OscilloscopeCard(
    samples: List<Float>,
    baselineUt: Float,
    scaleMax: Float,
    noiseRms: Float,
    height: Dp = 124.dp,
    headerLabel: String = "FLUX OSCILLOSCOPE",
    rightBadge: String = "60 HZ",
    showRibbon: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .machinedCard(cornerRadius = 18.dp)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = headerLabel,
                style = FerroType.MicroLabel.copy(color = FerroColors.InkSecondary)
            )
            Text(
                text = "RMS %.2f µT  ·  %s".format(noiseRms, rightBadge),
                style = FerroType.MicroLabel.copy(
                    color = FerroColors.InkMuted,
                    fontSize = 8.5.sp,
                    letterSpacing = 1.2.sp
                )
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .instrumentWell(cornerRadius = 12.dp)
        ) {
            val ribbonH = if (showRibbon) 10.dp.toPx() else 0f
            val plotH = size.height - ribbonH
            val padY = 12.dp.toPx()
            val usableH = (plotH - padY * 2f).coerceAtLeast(10f)

            // Fine scientific graticule
            val vCols = 8
            for (c in 1 until vCols) {
                val x = (size.width / vCols) * c
                drawLine(
                    color = FerroColors.GridLine,
                    start = Offset(x, 0f),
                    end = Offset(x, plotH),
                    strokeWidth = 0.75.dp.toPx()
                )
            }
            val hRows = 4
            for (r in 1 until hRows) {
                val y = (plotH / hRows) * r
                drawLine(
                    color = FerroColors.GridLine,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 0.75.dp.toPx()
                )
            }

            // Determine dynamic symmetric Y scale anchored around baseline
            val data = if (samples.size >= 2) samples else listOf(baselineUt, baselineUt)
            val maxObservedDelta = data.maxOfOrNull { abs(it - baselineUt) } ?: 0f
            val halfSpan = maxOf(scaleMax * 0.42f, maxObservedDelta * 1.18f, 18f)
            val minVal = baselineUt - halfSpan * 0.35f
            val maxVal = baselineUt + halfSpan

            fun mapY(v: Float): Float {
                val norm = ((v - minVal) / (maxVal - minVal).coerceAtLeast(1f)).coerceIn(0f, 1f)
                return plotH - padY - norm * usableH
            }

            // Dashed zero/baseline reference rule
            val baseY = mapY(baselineUt)
            drawLine(
                color = FerroColors.InkGhost,
                start = Offset(0f, baseY),
                end = Offset(size.width, baseY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            )

            // Build smooth polyline & area fill path
            val linePath = Path()
            val fillPath = Path()
            val stepX = size.width / (data.size - 1).coerceAtLeast(1)

            data.forEachIndexed { idx, v ->
                val x = idx * stepX
                val y = mapY(v)
                if (idx == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, plotH)
                    fillPath.lineTo(x, y)
                } else {
                    val prevX = (idx - 1) * stepX
                    val prevY = mapY(data[idx - 1])
                    val midX = (prevX + x) / 2f
                    linePath.cubicTo(midX, prevY, midX, y, x, y)
                    fillPath.cubicTo(midX, prevY, midX, y, x, y)
                }
            }
            fillPath.lineTo(size.width, plotH)
            fillPath.close()

            val lastDeltaNorm = (abs(data.last() - baselineUt) / scaleMax).coerceIn(0f, 1f)
            val strokeColor = FerroColors.thermalRamp(lastDeltaNorm)

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(strokeColor.copy(alpha = 0.28f), strokeColor.copy(alpha = 0.01f)),
                    startY = 0f,
                    endY = plotH
                )
            )

            drawPath(
                path = linePath,
                color = strokeColor,
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Live trace cursor dot on right edge
            val lastY = mapY(data.last())
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(strokeColor.copy(alpha = 0.7f), Color.Transparent),
                    center = Offset(size.width - 2.dp.toPx(), lastY),
                    radius = 10.dp.toPx()
                ),
                radius = 10.dp.toPx(),
                center = Offset(size.width - 2.dp.toPx(), lastY)
            )
            drawCircle(
                color = Color.White,
                radius = 2.6.dp.toPx(),
                center = Offset(size.width - 2.dp.toPx(), lastY)
            )

            // Bottom thermal waterfall intensity ribbon
            if (showRibbon) {
                val cellW = size.width / data.size.coerceAtLeast(1)
                data.forEachIndexed { idx, v ->
                    val norm = (abs(v - baselineUt) / scaleMax).coerceIn(0f, 1f)
                    drawRect(
                        color = FerroColors.spectrogramColor(norm),
                        topLeft = Offset(idx * cellW, plotH + 1.dp.toPx()),
                        size = Size(cellW + 0.8f, ribbonH - 1.dp.toPx())
                    )
                }
                drawLine(
                    color = FerroColors.Hairline,
                    start = Offset(0f, plotH),
                    end = Offset(size.width, plotH),
                    strokeWidth = 0.75.dp.toPx()
                )
            }
        }
    }
}
