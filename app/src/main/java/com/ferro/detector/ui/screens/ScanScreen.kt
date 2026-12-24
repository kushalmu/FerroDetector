package com.ferro.detector.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferro.detector.data.DetectionMode
import com.ferro.detector.data.FerroUiState
import com.ferro.detector.ui.components.OscilloscopeCard
import com.ferro.detector.ui.components.PrecisionRadialGauge
import com.ferro.detector.ui.components.TriAxisBarStrip
import com.ferro.detector.ui.components.machinedCard
import com.ferro.detector.ui.components.tactileClickable
import com.ferro.detector.ui.theme.FerroTheme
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
            .padding(horizontal = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(2.dp))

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
            tarePulseToken = state.tarePulseToken,
            onClearPeak = onClearPeak
        )

        Spacer(modifier = Modifier.height(10.dp))

        SlidingModeSelector(
            selected = state.mode,
            onSelect = onSelectMode
        )

        Spacer(modifier = Modifier.height(12.dp))

        TriAxisBarStrip(
            deltaX = state.deltaX,
            deltaY = state.deltaY,
            deltaZ = state.deltaZ,
            scaleMax = state.mode.scaleMax
        )

        Spacer(modifier = Modifier.height(12.dp))

        OscilloscopeCard(
            samples = state.historyMag.takeLast(96),
            baselineUt = state.baselineUt,
            scaleMax = state.mode.scaleMax,
            noiseRms = state.noiseFloorRms,
            height = 104.dp,
            headerLabel = "LIVE FLUX TRACE",
            rightBadge = state.audioMode.label
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlassActionButton(
                label = "ZERO",
                icon = Icons.Rounded.MyLocation,
                emphasized = false,
                active = false,
                onClick = onTare,
                modifier = Modifier.weight(1f)
            )
            GlassActionButton(
                label = if (state.isFrozen) "RESUME" else "HOLD",
                icon = if (state.isFrozen) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                emphasized = false,
                active = state.isFrozen,
                onClick = onToggleFreeze,
                modifier = Modifier.weight(1f)
            )
            GlassActionButton(
                label = if (justPinned) "SAVED" else "PIN",
                icon = if (justPinned) Icons.Rounded.Check else Icons.Rounded.BookmarkAdd,
                emphasized = true,
                active = justPinned,
                onClick = onPinAnomaly,
                modifier = Modifier.weight(1.1f)
            )
        }

        Spacer(modifier = Modifier.height(104.dp))
    }
}

@Composable
private fun SlidingModeSelector(
    selected: DetectionMode,
    onSelect: (DetectionMode) -> Unit
) {
    val p = FerroTheme.colors
    val modes = DetectionMode.entries
    val idx = modes.indexOf(selected).coerceAtLeast(0)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .machinedCard(cornerRadius = 100.dp, elevation = 6.dp)
            .padding(4.dp)
    ) {
        val slotW = maxWidth / modes.size
        val pillX by animateDpAsState(
            targetValue = slotW * idx,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
            label = "mode_pill"
        )

        Box(
            modifier = Modifier
                .offset(x = pillX)
                .width(slotW)
                .fillMaxHeight()
                .shadow(5.dp, RoundedCornerShape(100.dp), ambientColor = p.lensShadow, spotColor = p.lensShadow)
                .clip(RoundedCornerShape(100.dp))
                .background(Brush.verticalGradient(listOf(p.lensTop, p.lensBottom)))
                .border(0.9.dp, p.lensRim, RoundedCornerShape(100.dp))
        )

        Row(modifier = Modifier.fillMaxSize()) {
            modes.forEach { mode ->
                val active = mode == selected
                val fg by animateColorAsState(
                    targetValue = if (active) p.inkPrimary else p.inkMuted,
                    animationSpec = tween(200),
                    label = "mode_fg"
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .tactileClickable(pressedScale = 0.94f) { onSelect(mode) }
                ) {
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
private fun GlassActionButton(
    label: String,
    icon: ImageVector,
    emphasized: Boolean,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = FerroTheme.colors
    val shape = RoundedCornerShape(18.dp)
    val contentTint = when {
        emphasized -> p.primaryButtonInk
        active -> p.accent
        else -> p.inkPrimary
    }

    val mod = if (emphasized) {
        modifier
            .height(50.dp)
            .tactileClickable(pressedScale = 0.92f, onClick = onClick)
            .shadow(10.dp, shape, ambientColor = p.glassShadow, spotColor = p.glassShadow)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(p.primaryButtonTop, p.primaryButtonBottom)))
            .border(0.9.dp, p.glassEdgeTop.copy(alpha = 0.35f), shape)
    } else {
        modifier
            .height(50.dp)
            .tactileClickable(pressedScale = 0.92f, onClick = onClick)
            .machinedCard(cornerRadius = 18.dp, elevation = 7.dp)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = mod.padding(horizontal = 10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentTint,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = FerroType.MicroLabel.copy(
                color = contentTint,
                fontSize = 9.5.sp,
                letterSpacing = 1.4.sp
            )
        )
    }
}
