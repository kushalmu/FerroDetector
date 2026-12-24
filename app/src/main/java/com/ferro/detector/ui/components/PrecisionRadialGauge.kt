package com.ferro.detector.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import com.ferro.detector.ui.theme.FerroTheme
import com.ferro.detector.ui.theme.FerroType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Sculptural Frosted Liquid-Glass Dome Dial.
 * Matches the porcelain/glass concept render: tapered physical needle passing beneath a
 * glossy domed glass center cap with specular crescent reflection, delicate ticks,
 * peak-hold marker, target-lock pulse ring, and tare shockwave animation.
 */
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
    tarePulseToken: Int,
    onClearPeak: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = FerroTheme.colors
    val animatedIntensity by animateFloatAsState(
        targetValue = intensity.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
        label = "gauge_intensity"
    )
    val peakNorm = (peakDeltaUt / mode.scaleMax).coerceIn(0f, 1f)
    val animatedPeak by animateFloatAsState(
        targetValue = peakNorm,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
        label = "gauge_peak"
    )
    val tierColor by animateColorAsState(
        targetValue = if (isFrozen) p.accentWarm else p.colorForTier(tier),
        animationSpec = tween(260),
        label = "tier_color"
    )

    // Tare shockwave pulse animation
    val tareRipple = remember { Animatable(0f) }
    LaunchedEffect(tarePulseToken) {
        if (tarePulseToken > 0) {
            tareRipple.snapTo(0f)
            tareRipple.animateTo(1f, tween(620, easing = LinearEasing))
        }
    }

    // Gentle lock ripple when metal is strongly detected
    val lockTransition = rememberInfiniteTransition(label = "lock_pulse")
    val lockWave by lockTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "lock_wave"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.04f)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outer sculpted frosted glass dial plate with soft floating shadow
        Box(
            modifier = Modifier
                .fillMaxSize(0.92f)
                .shadow(
                    elevation = 20.dp,
                    shape = CircleShape,
                    ambientColor = p.glassShadow,
                    spotColor = p.glassShadow
                )
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(p.dialHighlight, p.dialMid, p.dialEdge)
                    )
                )
                .border(
                    width = 1.4.dp,
                    brush = Brush.verticalGradient(listOf(p.glassEdgeTop, p.glassEdgeBottom)),
                    shape = CircleShape
                )
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val minDim = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRingR = minDim * 0.44f
            val arcR = minDim * 0.345f
            val tickOuter = minDim * 0.422f
            val tickInnerMinor = minDim * 0.398f
            val tickInnerMajor = minDim * 0.382f
            val domeR = minDim * 0.255f

            val startAngle = 140f
            val sweepTotal = 260f

            // Subtle expanding target lock ring
            if (animatedIntensity >= 0.25f && !isFrozen) {
                val r = outerRingR + lockWave * 16.dp.toPx()
                drawCircle(
                    color = p.accent.copy(alpha = (1f - lockWave) * 0.22f * animatedIntensity),
                    radius = r,
                    center = center,
                    style = Stroke(width = 1.6.dp.toPx())
                )
            }

            // Tare reset shockwave ring
            val tp = tareRipple.value
            if (tp > 0f && tp < 1f) {
                drawCircle(
                    color = p.accent.copy(alpha = (1f - tp) * 0.48f),
                    radius = domeR + (outerRingR - domeR) * tp * 1.15f,
                    center = center,
                    style = Stroke(width = (2.4f * (1f - tp)).dp.toPx())
                )
            }

            // Delicate outer bevel hairline
            drawCircle(
                color = p.gridLine,
                radius = outerRingR,
                center = center,
                style = Stroke(width = 0.85.dp.toPx())
            )

            // Recessed track arc
            val arcSize = Size(arcR * 2f, arcR * 2f)
            val arcTopLeft = Offset(center.x - arcR, center.y - arcR)
            drawArc(
                color = p.dialTrack,
                startAngle = startAngle,
                sweepAngle = sweepTotal,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            )

            // Active signal sweep arc
            if (animatedIntensity > 0.008f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(p.accentWarm, p.accent, p.accentCritical, p.accentWarm),
                        center = center
                    ),
                    startAngle = startAngle,
                    sweepAngle = sweepTotal * animatedIntensity,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // 80 precision radial ticks
            val totalTicks = 80
            for (i in 0..totalTicks) {
                val frac = i.toFloat() / totalTicks
                val deg = startAngle + frac * sweepTotal
                val rad = deg * (PI / 180.0)
                val isMajor = i % 10 == 0
                val isMid = i % 5 == 0
                val lit = frac <= animatedIntensity + 0.003f

                val innerR = when {
                    isMajor -> tickInnerMajor
                    isMid -> tickInnerMajor + 4.dp.toPx()
                    else -> tickInnerMinor
                }
                val startPt = Offset(center.x + innerR * cos(rad).toFloat(), center.y + innerR * sin(rad).toFloat())
                val endPt = Offset(center.x + tickOuter * cos(rad).toFloat(), center.y + tickOuter * sin(rad).toFloat())
                drawLine(
                    color = when {
                        lit -> p.thermalRamp(frac)
                        isMajor -> p.dialTickMajor
                        else -> p.dialTickMuted
                    },
                    start = startPt,
                    end = endPt,
                    strokeWidth = if (isMajor) 1.5.dp.toPx() else 0.85.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Physical tapered needle passing cleanly out from under the frosted dome cap
            val needleDeg = startAngle + animatedIntensity * sweepTotal
            val needleRad = needleDeg * (PI / 180.0)
            val ux = cos(needleRad).toFloat()
            val uy = sin(needleRad).toFloat()
            val px = -uy
            val py = ux

            val nStart = Offset(center.x + ux * (domeR * 0.78f), center.y + uy * (domeR * 0.78f))
            val nTip = Offset(center.x + ux * (tickInnerMajor + 5.dp.toPx()), center.y + uy * (tickInnerMajor + 5.dp.toPx()))

            // Soft diffused needle shadow
            drawLine(
                color = p.glassShadow.copy(alpha = 0.25f),
                start = Offset(nStart.x, nStart.y + 3.dp.toPx()),
                end = Offset(nTip.x, nTip.y + 3.dp.toPx()),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Tapered needle body
            val needlePath = Path().apply {
                moveTo(nTip.x, nTip.y)
                lineTo(nStart.x + px * 3.5.dp.toPx(), nStart.y + py * 3.5.dp.toPx())
                lineTo(nStart.x - px * 3.5.dp.toPx(), nStart.y - py * 3.5.dp.toPx())
                close()
            }
            drawPath(
                path = needlePath,
                brush = Brush.linearGradient(
                    colors = listOf(p.accent.copy(alpha = 0.22f), p.accent),
                    start = nStart,
                    end = nTip
                )
            )

            // Floating Peak-Hold marker dot
            if (animatedPeak > 0.02f) {
                val pRad = (startAngle + animatedPeak * sweepTotal) * (PI / 180.0)
                val pCenter = Offset(
                    center.x + (arcR + 10.dp.toPx()) * cos(pRad).toFloat(),
                    center.y + (arcR + 10.dp.toPx()) * sin(pRad).toFloat()
                )
                drawCircle(color = p.accent, radius = 3.2.dp.toPx(), center = pCenter)
            }

            // Frosted raised central dome cap sitting over the needle root
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(p.dialHighlight, p.dialMid, p.dialEdge.copy(alpha = 0.92f)),
                    center = Offset(center.x - domeR * 0.25f, center.y - domeR * 0.25f),
                    radius = domeR * 1.4f
                ),
                radius = domeR,
                center = center
            )
            drawCircle(
                brush = Brush.verticalGradient(
                    listOf(p.glassEdgeTop, p.glassEdgeBottom.copy(alpha = 0.5f), p.glassEdgeTop.copy(alpha = 0.6f))
                ),
                radius = domeR,
                center = center,
                style = Stroke(width = 1.4.dp.toPx())
            )
            // Curved glossy specular crescent on upper half of dome
            drawArc(
                color = Color.White.copy(alpha = if (p.isDark) 0.16f else 0.72f),
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(center.x - domeR * 0.80f, center.y - domeR * 0.82f),
                size = Size(domeR * 1.6f, domeR * 0.95f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Center sculptural readout inside the glossy dome
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 6.dp)
        ) {
            // Tier pill with smooth text swap
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(tierColor.copy(alpha = 0.12f))
                    .border(0.75.dp, tierColor.copy(alpha = 0.28f), RoundedCornerShape(100.dp))
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(tierColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(5.dp))
                AnimatedContent(
                    targetState = if (isFrozen) "HOLD" else tier.label,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "tier_label"
                ) { lbl ->
                    Text(
                        text = lbl,
                        style = FerroType.MicroLabel.copy(color = tierColor, fontSize = 8.5.sp, letterSpacing = 1.6.sp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val sign = if (signedDeltaUt >= 0f) "+" else "−"
            val absVal = kotlin.math.abs(signedDeltaUt)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = sign,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Light,
                    fontFamily = FontFamily.SansSerif,
                    color = p.inkMuted,
                    modifier = Modifier.padding(bottom = 8.dp, end = 2.dp)
                )
                Text(
                    text = "%.1f".format(absVal),
                    style = FerroType.HeroNumber.copy(color = p.inkPrimary)
                )
            }

            Text(
                text = "µT  ·  TOTAL %.0f".format(magnitudeUt),
                style = FerroType.MicroLabel.copy(color = p.inkMuted, fontSize = 8.5.sp, letterSpacing = 1.5.sp)
            )
        }

        // Floating Peak-Hold pill tucked cleanly in the bottom 100° opening
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp)
                .tactileClickable(pressedScale = 0.92f, onClick = onClearPeak)
                .machinedCard(cornerRadius = 100.dp, elevation = 6.dp)
                .padding(horizontal = 13.dp, vertical = 6.dp)
        ) {
            Text(
                text = "PEAK",
                style = FerroType.MicroLabel.copy(color = p.inkMuted, fontSize = 8.sp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "%.1f".format(peakDeltaUt),
                style = FerroType.TelemetrySmall.copy(
                    color = if (peakDeltaUt >= mode.thresholdActive) p.accent else p.inkPrimary,
                    fontWeight = FontWeight.Medium
                )
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "CLR",
                style = FerroType.MicroLabel.copy(color = p.inkGhost, fontSize = 7.5.sp)
            )
        }
    }
}
