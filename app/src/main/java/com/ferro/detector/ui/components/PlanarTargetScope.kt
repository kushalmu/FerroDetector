package com.ferro.detector.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferro.detector.ui.theme.FerroColors
import com.ferro.detector.ui.theme.FerroType
import kotlin.math.sqrt

/**
 * Leica-inspired planar X/Y anomaly scope where a damped target reticle
 * drifts toward the magnetic source in horizontal space.
 */
@Composable
fun PlanarTargetScope(
    deltaX: Float,
    deltaY: Float,
    intensity: Float,
    scaleMax: Float,
    modifier: Modifier = Modifier
) {
    val maxRange = (scaleMax * 0.55f).coerceAtLeast(25f)
    val rawNx = (deltaX / maxRange).coerceIn(-1f, 1f)
    val rawNy = (-deltaY / maxRange).coerceIn(-1f, 1f)
    val mag = sqrt(rawNx * rawNx + rawNy * rawNy)
    val nx = if (mag > 1f) rawNx / mag else rawNx
    val ny = if (mag > 1f) rawNy / mag else rawNy

    val ax by animateFloatAsState(nx, spring(0.72f, Spring.StiffnessMediumLow), label = "tx")
    val ay by animateFloatAsState(ny, spring(0.72f, Spring.StiffnessMediumLow), label = "ty")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .machinedCard(cornerRadius = 18.dp)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PLANAR X/Y LOCK",
                style = FerroType.MicroLabel.copy(color = FerroColors.InkSecondary)
            )
            Text(
                text = "X %+.1f   Y %+.1f µT".format(deltaX, deltaY),
                style = FerroType.MicroLabel.copy(
                    color = FerroColors.InkMuted,
                    fontSize = 8.5.sp,
                    letterSpacing = 1.0.sp
                )
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(132.dp)
                    .instrumentWell(cornerRadius = 12.dp)
            ) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val r = size.minDimension * 0.42f

                // Concentric precision rings
                listOf(1.0f, 0.66f, 0.33f).forEach { frac ->
                    drawCircle(
                        color = FerroColors.GridLine.copy(alpha = 1f),
                        radius = r * frac,
                        center = c,
                        style = Stroke(width = 0.85.dp.toPx())
                    )
                }
                // Crosshair axes
                drawLine(FerroColors.Hairline, Offset(c.x - r * 1.15f, c.y), Offset(c.x + r * 1.15f, c.y), 0.8.dp.toPx())
                drawLine(FerroColors.Hairline, Offset(c.x, c.y - r * 1.15f), Offset(c.x, c.y + r * 1.15f), 0.8.dp.toPx())

                val target = Offset(c.x + ax * r, c.y + ay * r)
                val col = FerroColors.thermalRamp(intensity)

                // Vector tether line
                drawLine(
                    color = col.copy(alpha = 0.55f),
                    start = c,
                    end = target,
                    strokeWidth = 1.2.dp.toPx()
                )

                // Target bloom & machined lock ring
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(col.copy(alpha = 0.45f), Color.Transparent),
                        center = target,
                        radius = 22.dp.toPx()
                    ),
                    radius = 22.dp.toPx(),
                    center = target
                )
                drawCircle(
                    color = col,
                    radius = 9.dp.toPx(),
                    center = target,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawCircle(color = Color.White, radius = 2.6.dp.toPx(), center = target)
            }
        }
    }
}
