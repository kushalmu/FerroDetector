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
import com.ferro.detector.ui.theme.FerroTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FigureEightCalibrationCanvas(modifier: Modifier = Modifier) {
    val p = FerroTheme.colors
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
            .height(106.dp)
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rx = size.width * 0.34f
        val ry = size.height * 0.38f

        fun pointAt(t: Double): Offset {
            val denom = 1.0 + sin(t) * sin(t)
            return Offset(
                cx + (rx * cos(t) / denom).toFloat(),
                cy + (ry * sin(t) * cos(t) / denom).toFloat()
            )
        }

        val track = Path()
        for (i in 0..120) {
            val pt = pointAt((i.toDouble() / 120.0) * 2.0 * PI)
            if (i == 0) track.moveTo(pt.x, pt.y) else track.lineTo(pt.x, pt.y)
        }
        drawPath(track, p.dialTrack, style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round))

        val trail = Path()
        for (i in 0..28) {
            val pt = pointAt(phase.toDouble() - (i.toDouble() / 28.0) * 1.15)
            if (i == 0) trail.moveTo(pt.x, pt.y) else trail.lineTo(pt.x, pt.y)
        }
        drawPath(
            trail,
            Brush.linearGradient(listOf(p.accent, p.accentWarm.copy(alpha = 0.08f))),
            style = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
        )

        val head = pointAt(phase.toDouble())
        drawCircle(
            Brush.radialGradient(listOf(p.accent.copy(alpha = 0.55f), Color.Transparent), head, 15.dp.toPx()),
            15.dp.toPx(),
            head
        )
        drawCircle(Color.White, 3.5.dp.toPx(), head)
        drawCircle(p.accent, 3.5.dp.toPx(), head, style = Stroke(1.2.dp.toPx()))
    }
}
