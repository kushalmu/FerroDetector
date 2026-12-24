package com.ferro.detector.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferro.detector.data.DetectionMode
import com.ferro.detector.data.FerroUiState
import com.ferro.detector.ui.components.OscilloscopeCard
import com.ferro.detector.ui.components.PrecisionRadialGauge
import com.ferro.detector.ui.components.TriAxisBarStrip
import com.ferro.detector.ui.components.machinedCard
import com.ferro.detector.ui.theme.FerroColors
import com.ferro.detector.ui.theme.FerroType

@Composable
fun ScanScreen(
    state: FerroUiState,
    onSelectMode: (DetectionMode) -> Unit,
    onTare: () -> Unit,
    onToggleFreeze: () -> Unit,
    onClearPeak: () -> Unit,
    onPinAnomaly: () -> Unit,
    modifier: Modifier = Modifier
) {
    val justPinned = (System.currentTimeMillis() - state.lastPinFeedbackMs) < 1400L

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(2.dp))

        // Crown Jewel Precision Radial Gauge
        PrecisionRadialGauge(
            intensity = state.normalizedIntensity,
            peakDeltaUt = state.peakDeltaUt,
            signedDeltaUt = state.signedDelta,
            magnitudeUt = state.magnitude,
            baselineUt = state.baselineUt,
            azimuthDeg = state.azimuthDeg,
            mode = state.mode,
            tier = state.signalTier,
            isFrozen = state.isFrozen,
            onClearPeak = onClearPeak
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Machined Mode Selector Strip
        ModeSegmentedBar(
            selected = state.mode,
            onSelect = onSelectMode
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Bipolar Tri-Axis Vector Bars
        TriAxisBarStrip(
            deltaX = state.deltaX,
            deltaY = state.deltaY,
            deltaZ = state.deltaZ,
            scaleMax = state.mode.scaleMax
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Live Scrolling Oscilloscope + Thermal Ribbon
        OscilloscopeCard(
            samples = state.historyMag.takeLast(96),
            baselineUt = state.baselineUt,
            scaleMax = state.mode.scaleMax,
            noiseRms = state.noiseFloorRms,
            height = 104.dp,
            headerLabel = "LIVE FLUX TRACE",
            rightBadge = state.audioMode.label
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Tactile 3-Button Instrument Control Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InstrumentActionButton(
                label = "ZERO",
                sublabel = "TARE",
                icon = Icons.Rounded.MyLocation,
                emphasized = false,
                active = false,
                onClick = onTare,
                modifier = Modifier.weight(1f)
            )
            InstrumentActionButton(
                label = if (state.isFrozen) "RESUME" else "HOLD",
                sublabel = if (state.isFrozen) "FROZEN" else "FREEZE",
                icon = if (state.isFrozen) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                emphasized = false,
                active = state.isFrozen,
                onClick = onToggleFreeze,
                modifier = Modifier.weight(1f)
            )
            InstrumentActionButton(
                label = if (justPinned) "SAVED" else "LOG PIN",
                sublabel = if (justPinned) "ARCHIVED" else "SNAPSHOT",
                icon = if (justPinned) Icons.Rounded.Check else Icons.Rounded.BookmarkAdd,
                emphasized = true,
                active = justPinned,
                onClick = onPinAnomaly,
                modifier = Modifier.weight(1.18f)
            )
        }

        Spacer(modifier = Modifier.height(92.dp))
    }
}

@Composable
private fun ModeSegmentedBar(
    selected: DetectionMode,
    onSelect: (DetectionMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .machinedCard(cornerRadius = 14.dp, topColor = Color(0xFF101319), bottomColor = Color(0xFF0B0D12))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        DetectionMode.entries.forEach { mode ->
            val isSelected = mode == selected
            val fg by animateColorAsState(
                targetValue = if (isSelected) FerroColors.InkPrimary else FerroColors.InkMuted,
                animationSpec = tween(180),
                label = "mode_fg"
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSelected) Color(0xFF1D222D) else Color.Transparent
                    )
                    .border(
                        width = if (isSelected) 0.75.dp else 0.dp,
                        color = if (isSelected) FerroColors.SpecularEdge else Color.Transparent,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelect(mode) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(4.5.dp)
                                .background(FerroColors.Vermilion, RoundedCornerShape(100.dp))
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                    }
                    Text(
                        text = mode.label,
                        style = FerroType.MicroLabel.copy(
                            color = fg,
                            fontSize = 9.sp,
                            letterSpacing = 1.4.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun InstrumentActionButton(
    label: String,
    sublabel: String,
    icon: ImageVector,
    emphasized: Boolean,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    val bgBrush = when {
        emphasized && !active -> Brush.verticalGradient(listOf(Color(0xFF2B1714), Color(0xFF190E0C)))
        active -> Brush.verticalGradient(listOf(Color(0xFF251E12), Color(0xFF15110B)))
        else -> Brush.verticalGradient(listOf(Color(0xFF171B24), Color(0xFF101319)))
    }
    val borderColor = when {
        emphasized && !active -> FerroColors.Vermilion.copy(alpha = 0.55f)
        active -> FerroColors.Amber.copy(alpha = 0.65f)
        else -> FerroColors.SpecularEdge.copy(alpha = 0.75f)
    }
    val iconTint = when {
        emphasized && !active -> FerroColors.Vermilion
        active -> FerroColors.Amber
        else -> FerroColors.InkPrimary
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(54.dp)
            .clip(shape)
            .background(bgBrush, shape)
            .border(0.85.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = label,
                style = FerroType.MicroLabel.copy(
                    color = if (emphasized && !active) Color(0xFFFFDDD6) else FerroColors.InkPrimary,
                    fontSize = 9.5.sp,
                    letterSpacing = 1.3.sp
                )
            )
            Text(
                text = sublabel,
                style = FerroType.MicroLabel.copy(
                    color = FerroColors.InkMuted,
                    fontSize = 7.5.sp,
                    letterSpacing = 1.1.sp
                )
            )
        }
    }
}
