package com.ferro.detector.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.ferro.detector.ui.theme.FerroTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun DipoleOrb3D(
    deltaX: Float,
    deltaY: Float,
    deltaZ: Float,
    intensity: Float,
    modifier: Modifier = Modifier
) {
    val p = FerroTheme.colors
    val ax by animateFloatAsState(deltaX, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow), label = "vx")
    val ay by animateFloatAsState(deltaY, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow), label = "vy")
    val az by animateFloatAsState(deltaZ, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow), label = "vz")

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.08f)
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.41f
        val tiltX = 0.42
        val cosT = cos(tiltX)
        val sinT = sin(tiltX)

        fun project(px: Double, py: Double, pz: Double): Pair<Offset, Double> {
            val ry = py * cosT - pz * sinT
            val rz = py * sinT + pz * cosT
            val perspective = 3.2 / (3.2 - rz * 0.65)
            val sx = center.x + (px * radius * perspective).toFloat()
            val sy = center.y + (ry * radius * perspective).toFloat()
            return Offset(sx, sy) to rz
        }

        val glowColor = p.thermalRamp(intensity)

        // Sculptural glass sphere shell
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(p.dialHighlight, p.dialMid, p.dialEdge),
                center = Offset(center.x - radius * 0.25f, center.y - radius * 0.28f),
                radius = radius * 1.35f
            ),
            radius = radius,
            center = center
        )
        drawCircle(
            brush = Brush.verticalGradient(listOf(p.glassEdgeTop, p.glassEdgeBottom)),
            radius = radius,
            center = center,
            style = Stroke(width = 1.4.dp.toPx())
        )

        // Latitude rings
        listOf(-45.0, 0.0, 45.0).forEach { latDeg ->
            val lat = latDeg * PI / 180.0
            val ringR = cos(lat)
            val ringZ = sin(lat)
            val isEquator = latDeg == 0.0
            val segments = 64
            for (i in 0 until segments) {
                val a0 = (i.toDouble() / segments) * 2.0 * PI
                val a1 = ((i + 1).toDouble() / segments) * 2.0 * PI
                val (p0, z0) = project(ringR * cos(a0), ringR * sin(a0), ringZ)
                val (p1, z1) = project(ringR * cos(a1), ringR * sin(a1), ringZ)
                val front = (z0 + z1) * 0.5 >= 0.0
                drawLine(
                    color = when {
                        isEquator && front -> p.inkMuted.copy(alpha = 0.55f)
                        isEquator -> p.inkGhost.copy(alpha = 0.35f)
                        front -> p.inkGhost.copy(alpha = 0.45f)
                        else -> p.gridLine
                    },
                    start = p0,
                    end = p1,
                    strokeWidth = if (isEquator && front) 1.15.dp.toPx() else 0.7.dp.toPx()
                )
            }
        }

        // Meridians
        listOf(0.0, PI / 2.0).forEach { lon ->
            val segments = 64
            for (i in 0 until segments) {
                val a0 = (i.toDouble() / segments) * 2.0 * PI
                val a1 = ((i + 1).toDouble() / segments) * 2.0 * PI
                val (p0, z0) = project(cos(a0) * cos(lon), cos(a0) * sin(lon), sin(a0))
                val (p1, z1) = project(cos(a1) * cos(lon), cos(a1) * sin(lon), sin(a1))
                val front = (z0 + z1) * 0.5 >= 0.0
                drawLine(
                    color = if (front) p.inkGhost.copy(alpha = 0.42f) else p.gridLine,
                    start = p0,
                    end = p1,
                    strokeWidth = 0.75.dp.toPx()
                )
            }
        }

        val (origin, _) = project(0.0, 0.0, 0.0)
        val vecLen = sqrt(ax * ax + ay * ay + az * az).coerceAtLeast(0.001f)
        val displayLen = (0.34f + intensity * 0.62f).coerceIn(0.30f, 0.96f)
        val vx = (ax / vecLen) * displayLen
        val vy = (-ay / vecLen) * displayLen
        val vz = (az / vecLen) * displayLen

        val (tip, _) = project(vx.toDouble(), vy.toDouble(), vz.toDouble())
        val (shadow, _) = project(vx.toDouble(), vy.toDouble(), 0.0)
        val (antiTip, _) = project(-vx * 0.35, -vy * 0.35, -vz * 0.35)

        // Equatorial projection
        drawLine(glowColor.copy(alpha = 0.38f), origin, shadow, 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f))
        drawLine(glowColor.copy(alpha = 0.38f), shadow, tip, 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f))
        drawCircle(glowColor.copy(alpha = 0.45f), 3.dp.toPx(), shadow)

        drawLine(p.inkMuted.copy(alpha = 0.55f), origin, antiTip, 2.dp.toPx(), cap = StrokeCap.Round)
        drawLine(
            brush = Brush.linearGradient(listOf(p.inkSecondary, glowColor), origin, tip),
            start = origin,
            end = tip,
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )

        val dirX = tip.x - origin.x
        val dirY = tip.y - origin.y
        val screenLen = sqrt(dirX * dirX + dirY * dirY).coerceAtLeast(1f)
        val ux = dirX / screenLen
        val uy = dirY / screenLen
        val px = -uy
        val py = ux
        val arrowPath = Path().apply {
            moveTo(tip.x + ux * 2.dp.toPx(), tip.y + uy * 2.dp.toPx())
            lineTo(tip.x - ux * 12.dp.toPx() + px * 5.5.dp.toPx(), tip.y - uy * 12.dp.toPx() + py * 5.5.dp.toPx())
            lineTo(tip.x - ux * 12.dp.toPx() - px * 5.5.dp.toPx(), tip.y - uy * 12.dp.toPx() - py * 5.5.dp.toPx())
            close()
        }
        drawPath(arrowPath, color = glowColor)

        // Specular glass highlight arc on sphere upper-left
        drawArc(
            color = Color.White.copy(alpha = if (p.isDark) 0.16f else 0.58f),
            startAngle = 205f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(center.x - radius * 0.86f, center.y - radius * 0.86f),
            size = androidx.compose.ui.geometry.Size(radius * 1.72f, radius * 1.72f),
            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Center gimbal jewel
        drawCircle(p.dialHighlight, 6.dp.toPx(), origin)
        drawCircle(p.inkGhost, 6.dp.toPx(), origin, style = Stroke(1.dp.toPx()))
        drawCircle(p.accent, 2.4.dp.toPx(), origin)
    }
}
