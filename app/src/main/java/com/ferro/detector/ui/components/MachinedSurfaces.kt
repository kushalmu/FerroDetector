package com.ferro.detector.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ferro.detector.ui.theme.FerroTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Tactile physical press-scale spring modifier.
 * Every pill, button, and icon subtly compresses like a machined porcelain/glass key.
 */
@Composable
fun Modifier.tactileClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.94f,
    onClick: () -> Unit
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
        label = "tactile_scale"
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Signature Frosted Liquid-Glass Card with glossy top specular rim
 * and ultra-soft diffuse ambient occlusion shadow.
 */
@Composable
fun Modifier.machinedCard(
    cornerRadius: Dp = 20.dp,
    elevation: Dp = 10.dp
): Modifier {
    val p = FerroTheme.colors
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = p.glassShadow,
            spotColor = p.glassShadow,
            clip = false
        )
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(listOf(p.glassTop, p.glassBottom)),
            shape = shape
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(listOf(p.glassEdgeTop, p.glassEdgeBottom)),
            shape = shape
        )
}

/**
 * Recessed Frosted Glass Well (oscilloscope viewport, spectrogram bands, sparklines).
 */
@Composable
fun Modifier.instrumentWell(
    cornerRadius: Dp = 14.dp
): Modifier {
    val p = FerroTheme.colors
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(listOf(p.wellTop, p.wellBottom)),
            shape = shape
        )
        .border(
            width = 0.9.dp,
            brush = Brush.verticalGradient(listOf(p.wellEdge.copy(alpha = 0.45f), p.wellEdge)),
            shape = shape
        )
}

/**
 * Soft drifting ambient light pools sitting gently behind the frosted glass layers
 * so every translucent surface feels genuinely luminous and alive.
 */
@Composable
fun AmbientOrbsBackdrop(
    intensity: Float,
    modifier: Modifier = Modifier
) {
    val p = FerroTheme.colors
    val infinite = rememberInfiniteTransition(label = "ambient_orbs")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Restart),
        label = "orb_drift"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        val o1 = Offset(w * (0.20f + 0.08f * sin(drift)), h * (0.12f + 0.04f * cos(drift)))
        val o2 = Offset(w * (0.84f + 0.07f * cos(drift * 0.8f)), h * (0.34f + 0.06f * sin(drift)))
        val o3 = Offset(w * (0.24f + 0.09f * cos(drift * 1.1f)), h * (0.78f + 0.05f * sin(drift * 0.7f)))

        drawCircle(
            brush = Brush.radialGradient(listOf(p.orbA, Color.Transparent), o1, w * 0.75f),
            radius = w * 0.75f,
            center = o1
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(p.orbB, Color.Transparent), o2, w * 0.68f),
            radius = w * 0.68f,
            center = o2
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(p.orbC, Color.Transparent), o3, w * 0.72f),
            radius = w * 0.72f,
            center = o3
        )

        // Subtle reactive signal blush behind the hero dial on strong locks
        if (intensity > 0.12f) {
            val dialCenter = Offset(w * 0.5f, h * 0.30f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(p.accent.copy(alpha = (intensity * 0.14f).coerceAtMost(0.16f)), Color.Transparent),
                    dialCenter,
                    w * 0.62f
                ),
                radius = w * 0.62f,
                center = dialCenter
            )
        }
    }
}
