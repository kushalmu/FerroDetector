package com.ferro.detector.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.ferro.detector.ui.theme.FerroColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated lemniscate (figure-8) path showing users how to calibrate the 3-axis magnetometer.
 */
@Composable
fun FigureEightCalibrationCanvas(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "fig8")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "fig8_phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rx = size.width * 0.34f
        val ry = size.height * 0.38f

        fun pointAt(t: Double): Offset {
            val denom = 1.0 + sin(t) * sin(t)
            val x = cx + (rx * cos(t) / denom).toFloat()
            val y = cy + (ry * sin(t) * cos(t) / denom).toFloat()
            return Offset(x, y)
        }

        val track = Path()
        val steps = 120
        for (i in 0..steps) {
            val t = (i.toDouble() / steps) * 2.0 * PI
            val p = pointAt(t)
            if (i == 0) track.moveTo(p.x, p.y) else track.lineTo(p.x, p.y)
        }
        drawPath(
            path = track,
            color = FerroColors.Hairline,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Glowing trailing arc
        val trail = Path()
        val trailSteps = 28
        for (i in 0..trailSteps) {
            val t = phase.toDouble() - (i.toDouble() / trailSteps) * 1.15
            val p = pointAt(t)
            if (i == 0) trail.moveTo(p.x, p.y) else trail.lineTo(p.x, p.y)
        }
        drawPath(
            path = trail,
            brush = Brush.linearGradient(
                listOf(FerroColors.Vermilion, FerroColors.Amber.copy(alpha = 0.08f))
            ),
            style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
        )

        val head = pointAt(phase.toDouble())
        drawCircle(
            brush = Brush.radialGradient(
                listOf(FerroColors.Vermilion.copy(alpha = 0.7f), Color.Transparent),
                center = head,
                radius = 16.dp.toPx()
            ),
            radius = 16.dp.toPx(),
            center = head
        )
        drawCircle(color = Color.White, radius = 3.5.dp.toPx(), center = head)
    }
}
