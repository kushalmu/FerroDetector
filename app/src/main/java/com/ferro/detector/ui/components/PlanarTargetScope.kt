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
import com.ferro.detector.ui.theme.FerroTheme
import com.ferro.detector.ui.theme.FerroType
import kotlin.math.sqrt

@Composable
fun PlanarTargetScope(
    deltaX: Float,
    deltaY: Float,
    intensity: Float,
    scaleMax: Float,
    modifier: Modifier = Modifier
) {
    val p = FerroTheme.colors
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
            .machinedCard(cornerRadius = 22.dp, elevation = 10.dp)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("PLANAR X/Y LOCK", style = FerroType.MicroLabel.copy(color = p.inkSecondary))
            Text(
                text = "X %+.1f   Y %+.1f µT".format(deltaX, deltaY),
                style = FerroType.MicroLabel.copy(color = p.inkMuted, fontSize = 8.5.sp, letterSpacing = 1.0.sp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .instrumentWell(cornerRadius = 14.dp)
        ) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension * 0.42f

            listOf(1.0f, 0.66f, 0.33f).forEach { frac ->
                drawCircle(p.gridLine, r * frac, c, style = Stroke(0.9.dp.toPx()))
            }
            drawLine(p.gridLine, Offset(c.x - r * 1.2f, c.y), Offset(c.x + r * 1.2f, c.y), 0.9.dp.toPx())
            drawLine(p.gridLine, Offset(c.x, c.y - r * 1.2f), Offset(c.x, c.y + r * 1.2f), 0.9.dp.toPx())

            val target = Offset(c.x + ax * r, c.y + ay * r)
            val col = p.thermalRamp(intensity)

            drawLine(col.copy(alpha = 0.52f), c, target, 1.3.dp.toPx())
            drawCircle(
                brush = Brush.radialGradient(listOf(col.copy(alpha = 0.35f), Color.Transparent), target, 22.dp.toPx()),
                radius = 22.dp.toPx(),
                center = target
            )
            drawCircle(col, 9.dp.toPx(), target, style = Stroke(1.5.dp.toPx()))
            drawCircle(p.dialHighlight, 3.dp.toPx(), target)
        }
    }
}
