package com.ferro.detector.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferro.detector.data.DetectionMode
import com.ferro.detector.data.SignalTier
import com.ferro.detector.ui.theme.FerroColors
import com.ferro.detector.ui.theme.FerroType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PrecisionRadialGauge(
    intensity: Float,
    peakDeltaUt: Float,
    signedDeltaUt: Float,
    magnitudeUt: Float,
    baselineUt: Float,
    azimuthDeg: Float,
    mode: DetectionMode,
    tier: SignalTier,
    isFrozen: Boolean,
    onClearPeak: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedIntensity by animateFloatAsState(
        targetValue = intensity.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "gauge_intensity"
    )
    val peakNorm = (peakDeltaUt / mode.scaleMax).coerceIn(0f, 1f)
    val animatedPeak by animateFloatAsState(
        targetValue = peakNorm,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow),
        label = "gauge_peak"
    )
    val animatedAzimuth by animateFloatAsState(
        targetValue = azimuthDeg,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
        label = "gauge_az"
    )
    val tierColor by animateColorAsState(
        targetValue = if (isFrozen) FerroColors.Amber else FerroColors.colorForTier(tier),
        animationSpec = tween(220),
        label = "tier_color"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.06f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minDim = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f + minDim * 0.025f)
            val outerRadius = minDim * 0.46f
            val arcRadius = minDim * 0.395f
            val tickOuter = minDim * 0.448f
            val tickInnerMinor = minDim * 0.428f
            val tickInnerMajor = minDim * 0.415f
            val innerReticleRadius = minDim * 0.325f

            val startAngle = 140f
            val sweepTotal = 260f

            // Subtle optical ambient halo strictly tied to live anomaly energy
            if (animatedIntensity > 0.06f) {
                val bloomAlpha = (animatedIntensity * 0.16f).coerceAtMost(0.18f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tierColor.copy(alpha = bloomAlpha), Color.Transparent),
                        center = center,
                        radius = outerRadius * 1.15f
                    ),
                    radius = outerRadius * 1.15f,
                    center = center
                )
            }

            // Recessed dial face with delicate machined radial falloff
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF13161E), Color(0xFF090B0F), Color(0xFF060709)),
                    center = Offset(center.x, center.y - outerRadius * 0.25f),
                    radius = outerRadius * 1.25f
                ),
                radius = outerRadius,
                center = center
            )

            // Machined outer bezel ring with top specular highlight
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF39414E), Color(0xFF1A1E26), Color(0xFF0E1015)),
                    startY = center.y - outerRadius,
                    endY = center.y + outerRadius
                ),
                radius = outerRadius,
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )

            // Secondary recessed inner ring
            drawCircle(
                color = FerroColors.Hairline,
                radius = innerReticleRadius,
                center = center,
                style = Stroke(width = 0.75.dp.toPx())
            )

            // Subtle compass cardinal notch on inner reticle showing magnetic azimuth
            val azRad = (animatedAzimuth - 90f) * (PI / 180.0)
            val azTip = Offset(
                center.x + (innerReticleRadius + 3.dp.toPx()) * cos(azRad).toFloat(),
                center.y + (innerReticleRadius + 3.dp.toPx()) * sin(azRad).toFloat()
            )
            val azLeft = Offset(
                center.x + (innerReticleRadius - 6.dp.toPx()) * cos(azRad - 0.045).toFloat(),
                center.y + (innerReticleRadius - 6.dp.toPx()) * sin(azRad - 0.045).toFloat()
            )
            val azRight = Offset(
                center.x + (innerReticleRadius - 6.dp.toPx()) * cos(azRad + 0.045).toFloat(),
                center.y + (innerReticleRadius - 6.dp.toPx()) * sin(azRad + 0.045).toFloat()
            )
            drawPath(
                path = Path().apply {
                    moveTo(azTip.x, azTip.y)
                    lineTo(azLeft.x, azLeft.y)
                    lineTo(azRight.x, azRight.y)
                    close()
                },
                color = tierColor.copy(alpha = 0.85f)
            )

            // Fine hairline micro-crosshair inside dial (very understated)
            val crossLen = innerReticleRadius * 0.10f
            drawLine(
                color = FerroColors.InkGhost,
                start = Offset(center.x - innerReticleRadius, center.y),
                end = Offset(center.x - innerReticleRadius + crossLen, center.y),
                strokeWidth = 0.8.dp.toPx()
            )
            drawLine(
                color = FerroColors.InkGhost,
                start = Offset(center.x + innerReticleRadius - crossLen, center.y),
                end = Offset(center.x + innerReticleRadius, center.y),
                strokeWidth = 0.8.dp.toPx()
            )

            // Track background arc
            val arcSize = Size(arcRadius * 2f, arcRadius * 2f)
            val arcTopLeft = Offset(center.x - arcRadius, center.y - arcRadius)
            drawArc(
                color = Color(0xFF1A1F28),
                startAngle = startAngle,
                sweepAngle = sweepTotal,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Butt)
            )

            // Subtle threshold zone markers along the inner rim of the track
            val traceFrac = (mode.thresholdTrace / mode.scaleMax).coerceIn(0f, 1f)
            val activeFrac = (mode.thresholdActive / mode.scaleMax).coerceIn(0f, 1f)
            val highFrac = (mode.thresholdHigh / mode.scaleMax).coerceIn(0f, 1f)

            drawArc(
                color = FerroColors.Amber.copy(alpha = 0.35f),
                startAngle = startAngle + sweepTotal * traceFrac,
                sweepAngle = sweepTotal * (activeFrac - traceFrac),
                useCenter = false,
                topLeft = Offset(center.x - (arcRadius - 6.dp.toPx()), center.y - (arcRadius - 6.dp.toPx())),
                size = Size((arcRadius - 6.dp.toPx()) * 2f, (arcRadius - 6.dp.toPx()) * 2f),
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawArc(
                color = FerroColors.Vermilion.copy(alpha = 0.45f),
                startAngle = startAngle + sweepTotal * activeFrac,
                sweepAngle = sweepTotal * (highFrac - activeFrac),
                useCenter = false,
                topLeft = Offset(center.x - (arcRadius - 6.dp.toPx()), center.y - (arcRadius - 6.dp.toPx())),
                size = Size((arcRadius - 6.dp.toPx()) * 2f, (arcRadius - 6.dp.toPx()) * 2f),
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawArc(
                color = FerroColors.Crimson.copy(alpha = 0.55f),
                startAngle = startAngle + sweepTotal * highFrac,
                sweepAngle = sweepTotal * (1f - highFrac),
                useCenter = false,
                topLeft = Offset(center.x - (arcRadius - 6.dp.toPx()), center.y - (arcRadius - 6.dp.toPx())),
                size = Size((arcRadius - 6.dp.toPx()) * 2f, (arcRadius - 6.dp.toPx()) * 2f),
                style = Stroke(width = 1.6.dp.toPx())
            )

            // Active signal sweep arc rendered with segmented thermal precision gradient
            val activeSteps = (animatedIntensity * 72).toInt().coerceAtLeast(1)
            if (animatedIntensity > 0.005f) {
                val segSweep = (sweepTotal * animatedIntensity) / activeSteps
                for (i in 0 until activeSteps) {
                    val frac = i.toFloat() / 72f
                    val col = FerroColors.thermalRamp(frac)
                    drawArc(
                        color = col,
                        startAngle = startAngle + i * segSweep,
                        sweepAngle = segSweep + 0.6f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Butt)
                    )
                }
            }

            // 96 precision machined radial tick marks
            val totalTicks = 80
            for (i in 0..totalTicks) {
                val frac = i.toFloat() / totalTicks
                val deg = startAngle + frac * sweepTotal
                val rad = deg * (PI / 180.0)
                val isMajor = i % 10 == 0
                val isMid = i % 5 == 0
                val lit = frac <= animatedIntensity + 0.002f

                val innerR = when {
                    isMajor -> tickInnerMajor
                    isMid -> tickInnerMajor + 4.dp.toPx()
                    else -> tickInnerMinor
                }
                val startPt = Offset(center.x + innerR * cos(rad).toFloat(), center.y + innerR * sin(rad).toFloat())
                val endPt = Offset(center.x + tickOuter * cos(rad).toFloat(), center.y + tickOuter * sin(rad).toFloat())

                val color = when {
                    lit -> FerroColors.thermalRamp(frac)
                    isMajor -> Color(0xFF4A5363)
                    isMid -> Color(0xFF2D3440)
                    else -> Color(0xFF1D222C)
                }
                drawLine(
                    color = color,
                    start = startPt,
                    end = endPt,
                    strokeWidth = if (isMajor) 1.5.dp.toPx() else 0.85.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Floating Peak-Hold marker chevron
            if (animatedPeak > 0.02f) {
                val peakDeg = startAngle + animatedPeak * sweepTotal
                val peakRad = peakDeg * (PI / 180.0)
                val pTip = Offset(
                    center.x + (arcRadius - 9.dp.toPx()) * cos(peakRad).toFloat(),
                    center.y + (arcRadius - 9.dp.toPx()) * sin(peakRad).toFloat()
                )
                val pOuterL = Offset(
                    center.x + (arcRadius + 7.dp.toPx()) * cos(peakRad - 0.022).toFloat(),
                    center.y + (arcRadius + 7.dp.toPx()) * sin(peakRad - 0.022).toFloat()
                )
                val pOuterR = Offset(
                    center.x + (arcRadius + 7.dp.toPx()) * cos(peakRad + 0.022).toFloat(),
                    center.y + (arcRadius + 7.dp.toPx()) * sin(peakRad + 0.022).toFloat()
                )
                drawLine(
                    color = FerroColors.Vermilion,
                    start = pTip,
                    end = Offset((pOuterL.x + pOuterR.x) / 2f, (pOuterL.y + pOuterR.y) / 2f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = FerroColors.Vermilion,
                    radius = 2.4.dp.toPx(),
                    center = Offset(
                        center.x + (arcRadius + 8.dp.toPx()) * cos(peakRad).toFloat(),
                        center.y + (arcRadius + 8.dp.toPx()) * sin(peakRad).toFloat()
                    )
                )
            }

            // Leading indicator precision needle pip + subtle optical bloom
            val tipDeg = startAngle + animatedIntensity * sweepTotal
            val tipRad = tipDeg * (PI / 180.0)
            val tipCenter = Offset(
                center.x + arcRadius * cos(tipRad).toFloat(),
                center.y + arcRadius * sin(tipRad).toFloat()
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tierColor.copy(alpha = 0.7f), Color.Transparent),
                    center = tipCenter,
                    radius = 16.dp.toPx()
                ),
                radius = 16.dp.toPx(),
                center = tipCenter
            )
            drawCircle(
                color = Color.White,
                radius = 3.2.dp.toPx(),
                center = tipCenter
            )
            drawCircle(
                color = tierColor,
                radius = 5.dp.toPx(),
                center = tipCenter,
                style = Stroke(width = 1.4.dp.toPx())
            )
        }

        // Center sculptural telemetry stack
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 18.dp)
        ) {
            // Status Pill with micro LED
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(tierColor.copy(alpha = 0.11f))
                    .border(0.75.dp, tierColor.copy(alpha = 0.35f), RoundedCornerShape(100.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(tierColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isFrozen) "HOLD" else tier.label,
                    style = FerroType.MicroLabel.copy(color = tierColor, letterSpacing = 1.8.sp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Primary Hero Readout (Delta relative to ambient zero)
            val sign = if (signedDeltaUt >= 0f) "+" else "−"
            val absVal = kotlin.math.abs(signedDeltaUt)
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Δ$sign",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Light,
                    fontFamily = FontFamily.Monospace,
                    color = FerroColors.InkMuted,
                    modifier = Modifier.padding(bottom = 12.dp, end = 3.dp)
                )
                Text(
                    text = "%.1f".format(absVal),
                    style = FerroType.HeroNumber.copy(color = FerroColors.InkPrimary)
                )
            }

            Text(
                text = "MICROTESLA  ·  µT",
                style = FerroType.MicroLabel.copy(
                    color = FerroColors.InkMuted,
                    fontSize = 9.sp,
                    letterSpacing = 2.0.sp
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Total |B| and Baseline Reference Strip
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniDialStat(label = "TOTAL |B|", value = "%.1f".format(magnitudeUt))
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(18.dp)
                        .background(FerroColors.Hairline)
                )
                MiniDialStat(label = "BASE", value = "%.1f".format(baselineUt))
            }
        }

        // Bottom Peak Hold Chip nestled cleanly in the 100° dial opening
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp)
                .clip(RoundedCornerShape(100.dp))
                .background(Color(0xFF12151C))
                .border(0.75.dp, FerroColors.SpecularEdge.copy(alpha = 0.7f), RoundedCornerShape(100.dp))
                .clickable(onClick = onClearPeak)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = "PEAK",
                style = FerroType.MicroLabel.copy(color = FerroColors.InkMuted, fontSize = 8.5.sp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "%.1f µT".format(peakDeltaUt),
                style = FerroType.TelemetrySmall.copy(
                    color = if (peakDeltaUt >= mode.thresholdActive) FerroColors.Vermilion else FerroColors.InkPrimary,
                    fontWeight = FontWeight.Medium
                )
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "CLR",
                style = FerroType.MicroLabel.copy(color = FerroColors.InkGhost, fontSize = 8.sp)
            )
        }
    }
}

@Composable
private fun MiniDialStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = FerroType.MicroLabel.copy(color = FerroColors.InkMuted, fontSize = 8.sp, letterSpacing = 1.4.sp)
        )
        Text(
            text = value,
            style = FerroType.TelemetrySmall.copy(
                color = FerroColors.InkSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        )
    }
}
