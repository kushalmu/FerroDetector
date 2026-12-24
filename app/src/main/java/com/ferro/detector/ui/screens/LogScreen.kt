package com.ferro.detector.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferro.detector.data.AnomalyLogEntry
import com.ferro.detector.data.AudioMode
import com.ferro.detector.data.FerroUiState
import com.ferro.detector.ui.components.FigureEightCalibrationCanvas
import com.ferro.detector.ui.components.instrumentWell
import com.ferro.detector.ui.components.machinedCard
import com.ferro.detector.ui.theme.FerroColors
import com.ferro.detector.ui.theme.FerroType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LogScreen(
    state: FerroUiState,
    onSetAudioMode: (AudioMode) -> Unit,
    onSetSensitivity: (Float) -> Unit,
    onSetDamping: (Float) -> Unit,
    onToggleCalibrationGuide: () -> Unit,
    onPinAnomaly: () -> Unit,
    onDeleteLog: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Instrument Tuning & Audio Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .machinedCard(cornerRadius = 18.dp)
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
                        tint = FerroColors.Vermilion,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "INSTRUMENT TUNING",
                        style = FerroType.MicroLabel.copy(color = FerroColors.InkPrimary)
                    )
                }
                Text(
                    text = if (state.showCalibrationSheet) "HIDE CAL" else "CALIBRATE ∞",
                    style = FerroType.MicroLabel.copy(
                        color = FerroColors.Amber,
                        fontSize = 8.5.sp
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(FerroColors.AmberSoft)
                        .border(0.75.dp, FerroColors.Amber.copy(alpha = 0.4f), RoundedCornerShape(100.dp))
                        .clickable(onClick = onToggleCalibrationGuide)
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }

            AnimatedVisibility(visible = state.showCalibrationSheet) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .instrumentWell(cornerRadius = 12.dp)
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
                            color = if (state.sensorAccuracy >= 2) FerroColors.EmeraldLed else FerroColors.Amber,
                            fontSize = 8.5.sp
                        )
                    )
                    Text(
                        text = "Sweep the phone slowly in a figure-8 away from magnets.",
                        style = FerroType.TelemetrySmall.copy(
                            color = FerroColors.InkMuted,
                            fontSize = 10.5.sp
                        ),
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Audio profile segmented pills
            Text(
                text = "ACOUSTIC ENGINE",
                style = FerroType.MicroLabel.copy(color = FerroColors.InkMuted, fontSize = 8.sp)
            )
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
                            .height(32.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) Color(0xFF222733) else Color(0xFF0C0E13))
                            .border(
                                width = 0.75.dp,
                                color = if (selected) FerroColors.Vermilion.copy(alpha = 0.55f) else FerroColors.Hairline,
                                shape = RoundedCornerShape(9.dp)
                            )
                            .clickable { onSetAudioMode(mode) }
                    ) {
                        Text(
                            text = mode.label,
                            style = FerroType.MicroLabel.copy(
                                color = if (selected) FerroColors.InkPrimary else FerroColors.InkMuted,
                                fontSize = 8.sp,
                                letterSpacing = 1.1.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sensitivity Gain Slider
            TuningSliderRow(
                label = "GAIN",
                valueText = "%.1fx".format(state.sensitivity),
                value = state.sensitivity,
                range = 0.5f..2.5f,
                onValueChange = onSetSensitivity
            )
            Spacer(modifier = Modifier.height(4.dp))
            // Filter Damping Slider
            TuningSliderRow(
                label = "RESPONSE",
                valueText = if (state.damping < 0.2f) "SILKY" else if (state.damping < 0.42f) "BALANCED" else "RAW",
                value = state.damping,
                range = 0.08f..0.65f,
                onValueChange = onSetDamping
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Archive Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "FIELD LOG  ·  ${state.logs.size}",
                style = FerroType.MicroLabel.copy(color = FerroColors.InkSecondary, fontSize = 10.sp)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(Color(0xFF231614))
                    .border(0.75.dp, FerroColors.Vermilion.copy(alpha = 0.45f), RoundedCornerShape(100.dp))
                    .clickable(onClick = onPinAnomaly)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.BookmarkAdd,
                    contentDescription = "Pin current",
                    tint = FerroColors.Vermilion,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "PIN LIVE",
                    style = FerroType.MicroLabel.copy(color = Color(0xFFFFD8D0), fontSize = 8.5.sp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (state.logs.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .machinedCard(cornerRadius = 16.dp)
                    .padding(vertical = 32.dp)
            ) {
                Text(
                    text = "NO ANOMALIES RECORDED",
                    style = FerroType.MicroLabel.copy(color = FerroColors.InkGhost)
                )
            }
        } else {
            state.logs.forEach { entry ->
                AnomalyLogCard(
                    entry = entry,
                    onDelete = { onDeleteLog(entry.id) }
                )
                Spacer(modifier = Modifier.height(9.dp))
            }
        }

        Spacer(modifier = Modifier.height(92.dp))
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
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = FerroType.MicroLabel.copy(color = FerroColors.InkMuted, fontSize = 8.sp)
            )
            Text(
                text = valueText,
                style = FerroType.MicroLabel.copy(color = FerroColors.InkPrimary, fontSize = 8.5.sp)
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = FerroColors.InkPrimary,
                activeTrackColor = FerroColors.Vermilion,
                inactiveTrackColor = Color(0xFF1F2430)
            ),
            modifier = Modifier.height(28.dp)
        )
    }
}

@Composable
private fun AnomalyLogCard(
    entry: AnomalyLogEntry,
    onDelete: () -> Unit
) {
    val formatter = SimpleDateFormat("HH:mm  ·  d MMM", Locale.getDefault())
    val timeText = formatter.format(Date(entry.timestampMs))
    val intensity = (entry.deltaUt / entry.mode.scaleMax).coerceIn(0f, 1f)
    val accent = FerroColors.thermalRamp(intensity)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .machinedCard(cornerRadius = 16.dp)
            .padding(13.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(accent, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = entry.label,
                        style = FerroType.TelemetrySmall.copy(
                            color = FerroColors.InkPrimary,
                            fontSize = 13.sp
                        )
                    )
                    Text(
                        text = "${entry.mode.label}  ·  $timeText",
                        style = FerroType.MicroLabel.copy(
                            color = FerroColors.InkMuted,
                            fontSize = 8.sp,
                            letterSpacing = 1.1.sp
                        )
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Δ %.1f".format(entry.deltaUt),
                        style = FerroType.TelemetrySmall.copy(
                            color = accent,
                            fontSize = 13.sp
                        )
                    )
                    Text(
                        text = "PEAK %.0f µT".format(entry.peakUt),
                        style = FerroType.MicroLabel.copy(
                            color = FerroColors.InkGhost,
                            fontSize = 7.5.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete",
                    tint = FerroColors.InkGhost,
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDelete)
                )
            }
        }

        if (entry.sparkline.size >= 2) {
            Spacer(modifier = Modifier.height(9.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .instrumentWell(cornerRadius = 7.dp)
                    .padding(horizontal = 4.dp, vertical = 5.dp)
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
                drawPath(
                    path = path,
                    color = accent.copy(alpha = 0.85f),
                    style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                val lastY = size.height - ((entry.sparkline.last() - minV) / span) * size.height
                drawCircle(color = Color.White, radius = 2.dp.toPx(), center = Offset(size.width, lastY))
            }
        }

        if (entry.note.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = entry.note,
                style = FerroType.TelemetrySmall.copy(
                    color = FerroColors.InkSecondary,
                    fontSize = 10.5.sp
                )
            )
        }
    }
}
