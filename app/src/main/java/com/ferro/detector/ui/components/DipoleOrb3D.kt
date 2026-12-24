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
import com.ferro.detector.ui.theme.FerroColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 3D Perspective-Projected Magnetic Dipole Sphere.
 * Visualizes the real-time (ΔX, ΔY, ΔZ) field vector pointing straight toward the anomaly.
 */
@Composable
fun DipoleOrb3D(
    deltaX: Float,
    deltaY: Float,
    deltaZ: Float,
    intensity: Float,
    modifier: Modifier = Modifier
) {
    val ax by animateFloatAsState(deltaX, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow), label = "vx")
    val ay by animateFloatAsState(deltaY, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow), label = "vy")
    val az by animateFloatAsState(deltaZ, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow), label = "vz")

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.08f)
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.40f

        // Camera tilt (looking slightly down at the equatorial plane)
        val tiltX = 0.42
        val cosT = cos(tiltX)
        val sinT = sin(tiltX)

        fun project(px: Double, py: Double, pz: Double): Pair<Offset, Double> {
            // Rotate around X axis by camera tilt
            val ry = py * cosT - pz * sinT
            val rz = py * sinT + pz * cosT
            val perspective = 3.2 / (3.2 - rz * 0.65)
            val sx = center.x + (px * radius * perspective).toFloat()
            val sy = center.y + (ry * radius * perspective).toFloat()
            return Offset(sx, sy) to rz
        }

        val glowColor = FerroColors.thermalRamp(intensity)

        // Subtle volumetric back glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = 0.08f + intensity * 0.14f), Color.Transparent),
                center = center,
                radius = radius * 1.4f
            ),
            radius = radius * 1.4f,
            center = center
        )

        // Sphere matte anodized shell
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF1A1F28), Color(0xFF0C0E13), Color(0xFF06070A)),
                center = Offset(center.x - radius * 0.25f, center.y - radius * 0.28f),
                radius = radius * 1.25f
            ),
            radius = radius,
            center = center
        )

        // Outer machined rim
        drawCircle(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF3E4656), Color(0xFF1A1E26), Color(0xFF101319))
            ),
            radius = radius,
            center = center,
            style = Stroke(width = 1.2.dp.toPx())
        )

        // Draw latitude rings (-45°, 0° equator, +45°)
        val latAngles = listOf(-45.0, 0.0, 45.0)
        latAngles.forEach { latDeg ->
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
                        isEquator && front -> Color(0xFF475061)
                        isEquator -> Color(0xFF1E232E)
                        front -> Color(0xFF282F3B)
                        else -> Color(0xFF141820)
                    },
                    start = p0,
                    end = p1,
                    strokeWidth = if (isEquator && front) 1.1.dp.toPx() else 0.7.dp.toPx()
                )
            }
        }

        // Draw 2 orthogonal meridian rings
        listOf(0.0, PI / 2.0).forEach { lon ->
            val segments = 64
            for (i in 0 until segments) {
                val a0 = (i.toDouble() / segments) * 2.0 * PI
                val a1 = ((i + 1).toDouble() / segments) * 2.0 * PI
                val (p0, z0) = project(cos(a0) * cos(lon), cos(a0) * sin(lon), sin(a0))
                val (p1, z1) = project(cos(a1) * cos(lon), cos(a1) * sin(lon), sin(a1))
                val front = (z0 + z1) * 0.5 >= 0.0
                drawLine(
                    color = if (front) Color(0xFF2A313E) else Color(0xFF13171E),
                    start = p0,
                    end = p1,
                    strokeWidth = 0.75.dp.toPx()
                )
            }
        }

        // Principal Axis Hairlines (X, Y, Z)
        val (nx, _) = project(0.95, 0.0, 0.0)
        val (ny, _) = project(0.0, -0.95, 0.0)
        val (nz, _) = project(0.0, 0.0, 0.95)
        val (origin, _) = project(0.0, 0.0, 0.0)
        drawLine(FerroColors.AxisX.copy(alpha = 0.25f), origin, nx, 0.8.dp.toPx())
        drawLine(FerroColors.AxisY.copy(alpha = 0.25f), origin, ny, 0.8.dp.toPx())
        drawLine(FerroColors.AxisZ.copy(alpha = 0.25f), origin, nz, 0.8.dp.toPx())

        // Normalize live magnetic delta vector
        val vecLen = sqrt(ax * ax + ay * ay + az * az).coerceAtLeast(0.001f)
        val displayLen = (0.34f + intensity * 0.62f).coerceIn(0.30f, 0.96f)
        val vx = (ax / vecLen) * displayLen
        val vy = (-ay / vecLen) * displayLen // invert screen Y to match physical top
        val vz = (az / vecLen) * displayLen

        val (tip, _) = project(vx.toDouble(), vy.toDouble(), vz.toDouble())
        val (shadow, _) = project(vx.toDouble(), vy.toDouble(), 0.0)
        val (antiTip, _) = project(-vx * 0.35, -vy * 0.35, -vz * 0.35)

        // Equatorial projection drop line (makes 3D depth unmistakable!)
        drawLine(
            color = glowColor.copy(alpha = 0.35f),
            start = origin,
            end = shadow,
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
        )
        drawLine(
            color = glowColor.copy(alpha = 0.35f),
            start = shadow,
            end = tip,
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
        )
        drawCircle(
            color = glowColor.copy(alpha = 0.5f),
            radius = 3.dp.toPx(),
            center = shadow
        )

        // South tail counterweight
        drawLine(
            color = FerroColors.Titanium.copy(alpha = 0.65f),
            start = origin,
            end = antiTip,
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Primary 3D dipole arrow shaft
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(FerroColors.InkPrimary.copy(alpha = 0.85f), glowColor),
                start = origin,
                end = tip
            ),
            start = origin,
            end = tip,
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Arrowhead cone
        val dirX = tip.x - origin.x
        val dirY = tip.y - origin.y
        val screenLen = sqrt(dirX * dirX + dirY * dirY).coerceAtLeast(1f)
        val ux = dirX / screenLen
        val uy = dirY / screenLen
        val px = -uy
        val py = ux
        val headLen = 12.dp.toPx()
        val headW = 5.5.dp.toPx()
        val arrowPath = Path().apply {
            moveTo(tip.x + ux * 2.dp.toPx(), tip.y + uy * 2.dp.toPx())
            lineTo(tip.x - ux * headLen + px * headW, tip.y - uy * headLen + py * headW)
            lineTo(tip.x - ux * headLen - px * headW, tip.y - uy * headLen - py * headW)
            close()
        }
        drawPath(arrowPath, color = glowColor)

        // Optical glow halo around arrow tip
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = 0.72f), Color.Transparent),
                center = tip,
                radius = 16.dp.toPx()
            ),
            radius = 16.dp.toPx(),
            center = tip
        )
        drawCircle(color = Color.White, radius = 2.5.dp.toPx(), center = tip)

        // Center gimbal jewel
        drawCircle(color = Color(0xFF1A1E28), radius = 6.dp.toPx(), center = origin)
        drawCircle(color = FerroColors.SpecularEdge, radius = 6.dp.toPx(), center = origin, style = Stroke(1.dp.toPx()))
        drawCircle(color = Color.White, radius = 2.dp.toPx(), center = origin)
    }
}
