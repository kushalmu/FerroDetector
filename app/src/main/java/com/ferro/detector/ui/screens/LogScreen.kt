package com.ferro.detector.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferro.detector.data.AnomalyLogEntry
import com.ferro.detector.data.AppTheme
import com.ferro.detector.data.AudioMode
import com.ferro.detector.data.FerroUiState
import com.ferro.detector.ui.components.FigureEightCalibrationCanvas
import com.ferro.detector.ui.components.instrumentWell
import com.ferro.detector.ui.components.machinedCard
import com.ferro.detector.ui.components.tactileClickable
import com.ferro.detector.ui.theme.FerroTheme
import com.ferro.detector.ui.theme.FerroType
import com.ferro.detector.ui.theme.paletteFor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LogScreen(
    state: FerroUiState,
    onSelectTheme: (AppTheme) -> Unit,
    onSetAudioMode: (AudioMode) -> Unit,
    onSetSensitivity: (Float) -> Unit,
    onSetDamping: (Float) -> Unit,
    onToggleCalibrationGuide: () -> Unit,
    onPinAnomaly: () -> Unit,
    onDeleteLog: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = FerroTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Appearance / Liquid-Glass Theme Switcher Card (persisted across restarts)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .machinedCard(cornerRadius = 22.dp, elevation = 10.dp)
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = null,
                    tint = p.accent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("FINISH & GLASS", style = FerroType.MicroLabel.copy(color = p.inkPrimary))
                Spacer(modifier = Modifier.weight(1f))
                Text("SAVED", style = FerroType.MicroLabel.copy(color = p.inkGhost, fontSize = 8.sp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppTheme.entries.forEach { option ->
                    val swatch = paletteFor(option)
                    val selected = option == state.theme
                    val borderCol by animateColorAsState(
                        targetValue = if (selected) p.accent else p.glassEdgeBottom,
                        animationSpec = spring(),
                        label = "theme_border"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .tactileClickable(pressedScale = 0.93f) { onSelectTheme(option) }
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) p.lensMid.copy(alpha = 0.35f) else p.wellTop.copy(alpha = 0.5f))
                            .border(
                                width = if (selected) 1.5.dp else 0.8.dp,
                                color = borderCol,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(vertical = 10.dp, horizontal = 6.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .shadow(5.dp, CircleShape, ambientColor = p.glassShadow)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(swatch.bgTop, swatch.bgBottom)))
                                .border(1.2.dp, swatch.glassEdgeTop, CircleShape)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(swatch.accent, CircleShape)
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(9.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = option.label.uppercase(),
                            style = FerroType.MicroLabel.copy(
                                color = if (selected) p.inkPrimary else p.inkSecondary,
                                fontSize = 8.5.sp,
                                letterSpacing = 1.1.sp
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Instrument Tuning & Acoustic Engine Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .machinedCard(cornerRadius = 22.dp, elevation = 10.dp)
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = p.accent,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("INSTRUMENT TUNING", style = FerroType.MicroLabel.copy(color = p.inkPrimary))
                }
                Text(
                    text = if (state.showCalibrationSheet) "HIDE CAL" else "CALIBRATE ∞",
                    style = FerroType.MicroLabel.copy(color = p.accent, fontSize = 8.5.sp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(p.accentSoft)
                        .border(0.75.dp, p.accent.copy(alpha = 0.35f), RoundedCornerShape(100.dp))
                        .tactileClickable(pressedScale = 0.92f, onClick = onToggleCalibrationGuide)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            AnimatedVisibility(visible = state.showCalibrationSheet) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .instrumentWell(cornerRadius = 14.dp)
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FigureEightCalibrationCanvas()
                    Spacer(modifier = Modifier.height(6.dp))
                    val accText = when (state.sensorAccuracy) {
                        3 -> "ACCURACY: HIGH"
                        2 -> "ACCURACY: MEDIUM"
                        1 -> "ACCURACY: LOW — ROTATE"
                        else -> "UNCALIBRATED"
                    }
                    Text(
                        text = accText,
                        style = FerroType.MicroLabel.copy(
                            color = if (state.sensorAccuracy >= 2) p.emeraldLed else p.accentWarm,
                            fontSize = 8.5.sp
                        )
                    )
                    Text(
                        text = "Sweep the phone slowly in a figure-8 away from magnets.",
                        style = FerroType.TelemetrySmall.copy(color = p.inkMuted, fontSize = 10.5.sp),
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("ACOUSTIC ENGINE", style = FerroType.MicroLabel.copy(color = p.inkMuted, fontSize = 8.sp))
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AudioMode.entries.forEach { mode ->
                    val selected = mode == state.audioMode
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .tactileClickable(pressedScale = 0.92f) { onSetAudioMode(mode) }
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (selected) p.lensMid.copy(alpha = 0.65f) else p.wellTop)
                            .border(
                                width = if (selected) 1.dp else 0.7.dp,
                                color = if (selected) p.accent.copy(alpha = 0.6f) else p.glassEdgeBottom,
                                shape = RoundedCornerShape(100.dp)
                            )
                    ) {
                        Text(
                            text = mode.label,
                            style = FerroType.MicroLabel.copy(
                                color = if (selected) p.inkPrimary else p.inkMuted,
                                fontSize = 8.sp,
                                letterSpacing = 1.0.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            TuningSliderRow("GAIN", "%.1fx".format(state.sensitivity), state.sensitivity, 0.5f..2.5f, onSetSensitivity)
            Spacer(modifier = Modifier.height(4.dp))
            TuningSliderRow(
                label = "RESPONSE",
                valueText = if (state.damping < 0.2f) "SILKY" else if (state.damping < 0.42f) "BALANCED" else "RAW",
                value = state.damping,
                range = 0.08f..0.65f,
                onValueChange = onSetDamping
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("FIELD LOG  ·  ${state.logs.size}", style = FerroType.MicroLabel.copy(color = p.inkSecondary, fontSize = 10.sp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .tactileClickable(pressedScale = 0.92f, onClick = onPinAnomaly)
                    .clip(RoundedCornerShape(100.dp))
                    .background(Brush.verticalGradient(listOf(p.primaryButtonTop, p.primaryButtonBottom)))
                    .padding(horizontal = 11.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Rounded.BookmarkAdd, "Pin", tint = p.primaryButtonInk, modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("PIN LIVE", style = FerroType.MicroLabel.copy(color = p.primaryButtonInk, fontSize = 8.5.sp))
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (state.logs.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .machinedCard(cornerRadius = 18.dp, elevation = 6.dp)
                    .padding(vertical = 28.dp)
            ) {
                Text("NO ANOMALIES RECORDED", style = FerroType.MicroLabel.copy(color = p.inkGhost))
            }
        } else {
            state.logs.forEach { entry ->
                AnomalyLogCard(entry = entry, onDelete = { onDeleteLog(entry.id) })
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        Spacer(modifier = Modifier.height(104.dp))
    }
}

@Composable
private fun TuningSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val p = FerroTheme.colors
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = FerroType.MicroLabel.copy(color = p.inkMuted, fontSize = 8.sp))
            Text(valueText, style = FerroType.MicroLabel.copy(color = p.inkPrimary, fontSize = 8.5.sp))
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = p.inkPrimary,
                activeTrackColor = p.accent,
                inactiveTrackColor = p.dialTrack
            ),
            modifier = Modifier.height(28.dp)
        )
    }
}

@Composable
private fun AnomalyLogCard(entry: AnomalyLogEntry, onDelete: () -> Unit) {
    val p = FerroTheme.colors
    val formatter = SimpleDateFormat("HH:mm  ·  d MMM", Locale.getDefault())
    val timeText = formatter.format(Date(entry.timestampMs))
    val intensity = (entry.deltaUt / entry.mode.scaleMax).coerceIn(0f, 1f)
    val accent = p.thermalRamp(intensity)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .machinedCard(cornerRadius = 20.dp, elevation = 8.dp)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(modifier = Modifier.size(6.dp).background(accent, CircleShape))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(entry.label, style = FerroType.TelemetrySmall.copy(color = p.inkPrimary, fontSize = 13.sp))
                    Text(
                        "${entry.mode.label}  ·  $timeText",
                        style = FerroType.MicroLabel.copy(color = p.inkMuted, fontSize = 8.sp, letterSpacing = 1.1.sp)
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text("Δ %.1f".format(entry.deltaUt), style = FerroType.TelemetrySmall.copy(color = accent, fontSize = 13.sp))
                    Text("PEAK %.0f µT".format(entry.peakUt), style = FerroType.MicroLabel.copy(color = p.inkGhost, fontSize = 7.5.sp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete",
                    tint = p.inkMuted,
                    modifier = Modifier
                        .size(18.dp)
                        .tactileClickable(pressedScale = 0.85f, onClick = onDelete)
                )
            }
        }

        if (entry.sparkline.size >= 2) {
            Spacer(modifier = Modifier.height(9.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .instrumentWell(cornerRadius = 8.dp)
                    .padding(horizontal = 6.dp, vertical = 5.dp)
            ) {
                val minV = entry.sparkline.minOrNull() ?: 0f
                val maxV = entry.sparkline.maxOrNull() ?: 1f
                val span = (maxV - minV).coerceAtLeast(1f)
                val stepX = size.width / (entry.sparkline.size - 1).coerceAtLeast(1)
                val path = Path()
                entry.sparkline.forEachIndexed { idx, v ->
                    val x = idx * stepX
                    val y = size.height - ((v - minV) / span) * size.height
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, accent, style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                val lastY = size.height - ((entry.sparkline.last() - minV) / span) * size.height
                drawCircle(p.dialHighlight, 2.2.dp.toPx(), Offset(size.width, lastY))
            }
        }

        if (entry.note.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(entry.note, style = FerroType.TelemetrySmall.copy(color = p.inkSecondary, fontSize = 10.5.sp))
        }
    }
}
