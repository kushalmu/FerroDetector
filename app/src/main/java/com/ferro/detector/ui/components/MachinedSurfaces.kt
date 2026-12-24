package com.ferro.detector.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ferro.detector.ui.theme.FerroColors

/**
 * Machined anodized aluminum panel with top specular hairline catch-light
 * and subtle vertical tonal depth.
 */
fun Modifier.machinedCard(
    cornerRadius: Dp = 18.dp,
    topColor: Color = Color(0xFF14171F),
    bottomColor: Color = Color(0xFF0D0F14),
    borderTop: Color = FerroColors.SpecularEdge,
    borderBottom: Color = FerroColors.HairlineSubtle
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(listOf(topColor, bottomColor)),
            shape = shape
        )
        .border(
            width = 0.75.dp,
            brush = Brush.verticalGradient(listOf(borderTop, borderBottom)),
            shape = shape
        )
}

/**
 * Recessed instrument well (oscilloscope screen, waterfall viewport, telemetry bays).
 */
fun Modifier.instrumentWell(
    cornerRadius: Dp = 14.dp
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .clip(shape)
        .background(FerroColors.SurfaceRecessed, shape)
        .border(
            width = 0.75.dp,
            brush = Brush.verticalGradient(
                listOf(Color(0xFF0F1218), Color(0xFF232833))
            ),
            shape = shape
        )
}
