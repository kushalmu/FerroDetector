package com.ferro.detector.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferro.detector.data.FerroUiState
import com.ferro.detector.ui.components.DipoleOrb3D
import com.ferro.detector.ui.components.PlanarTargetScope
import com.ferro.detector.ui.components.TriAxisBarStrip
import com.ferro.detector.ui.components.machinedCard
import com.ferro.detector.ui.theme.FerroTheme
import com.ferro.detector.ui.theme.FerroType
import kotlin.math.sqrt

@Composable
fun VectorScreen(
    state: FerroUiState,
    modifier: Modifier = Modifier
) {
    val p = FerroTheme.colors
    val planarMag = sqrt(state.deltaX * state.deltaX + state.deltaY * state.deltaY)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .machinedCard(cornerRadius = 26.dp, elevation = 12.dp)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("3D DIPOLE VECTOR", style = FerroType.MicroLabel.copy(color = p.inkSecondary))
                Text(
                    text = "Δ|B| %.1f µT".format(state.absDelta),
                    style = FerroType.MicroLabel.copy(color = p.thermalRamp(state.normalizedIntensity), fontSize = 9.sp)
                )
            }

            DipoleOrb3D(
                deltaX = state.deltaX,
                deltaY = state.deltaY,
                deltaZ = state.deltaZ,
                intensity = state.normalizedIntensity,
                modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
            )

            Text(
                text = "N·+Y",
                style = FerroType.MicroLabel.copy(color = p.inkGhost, fontSize = 8.sp),
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 26.dp)
            )
            Text(
                text = "Z DIP %+.0f°".format(state.inclinationDeg),
                style = FerroType.MicroLabel.copy(color = p.inkMuted, fontSize = 8.sp),
                modifier = Modifier.align(Alignment.BottomStart)
            )
            Text(
                text = "PERSP 24°",
                style = FerroType.MicroLabel.copy(color = p.inkGhost, fontSize = 8.sp),
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VectorStatTile("AZIMUTH", "%03.0f°".format(state.azimuthDeg), "BEARING", Modifier.weight(1f))
            VectorStatTile("INCLINE", "%+.1f°".format(state.inclinationDeg), "DIP ANGLE", Modifier.weight(1f))
            VectorStatTile("PLANAR", "%.1f".format(planarMag), "µT XY", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(12.dp))

        PlanarTargetScope(
            deltaX = state.deltaX,
            deltaY = state.deltaY,
            intensity = state.normalizedIntensity,
            scaleMax = state.mode.scaleMax
        )

        Spacer(modifier = Modifier.height(12.dp))

        TriAxisBarStrip(state.deltaX, state.deltaY, state.deltaZ, state.mode.scaleMax)

        Spacer(modifier = Modifier.height(104.dp))
    }
}

@Composable
private fun VectorStatTile(label: String, value: String, unit: String, modifier: Modifier = Modifier) {
    val p = FerroTheme.colors
    Column(
        modifier = modifier
            .machinedCard(cornerRadius = 18.dp, elevation = 8.dp)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Text(label, style = FerroType.MicroLabel.copy(color = p.inkMuted, fontSize = 8.5.sp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = FerroType.TelemetryLarge.copy(color = p.inkPrimary))
        Spacer(modifier = Modifier.height(2.dp))
        Text(unit, style = FerroType.MicroLabel.copy(color = p.inkGhost, fontSize = 7.5.sp))
    }
}
