package com.ferro.detector.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferro.detector.data.AppTab
import com.ferro.detector.data.AudioMode
import com.ferro.detector.ui.theme.FerroTheme
import com.ferro.detector.ui.theme.FerroType

@Composable
fun FerroTopRail(
    isLiveHardware: Boolean,
    hasHardwareSensor: Boolean,
    audioMode: AudioMode,
    hapticsEnabled: Boolean,
    onToggleSource: () -> Unit,
    onCycleAudio: () -> Unit,
    onToggleHaptics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = FerroTheme.colors
    val infinite = rememberInfiniteTransition(label = "live_led")
    val pulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse),
        label = "led_pulse"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Minimal porcelain/glass brand stamp + pulsing live pill
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "FERRO",
                style = FerroType.Wordmark.copy(color = p.inkPrimary)
            )
            Spacer(modifier = Modifier.width(10.dp))
            val ledColor = if (isLiveHardware && hasHardwareSensor) p.accent else p.accentWarm
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .tactileClickable(onClick = onToggleSource)
                    .machinedCard(cornerRadius = 100.dp, elevation = 5.dp)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .graphicsLayer { alpha = pulse }
                        .background(ledColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isLiveHardware && hasHardwareSensor) "LIVE" else "SIM",
                    style = FerroType.MicroLabel.copy(
                        color = p.inkSecondary,
                        fontSize = 9.sp,
                        letterSpacing = 1.4.sp
                    )
                )
            }
        }

        // Tactile circular frosted glass audio & haptic buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassCircleButton(
                icon = if (audioMode == AudioMode.MUTE) Icons.AutoMirrored.Outlined.VolumeOff else Icons.AutoMirrored.Outlined.VolumeUp,
                active = audioMode != AudioMode.MUTE,
                contentDescription = "Audio feedback",
                onClick = onCycleAudio
            )
            GlassCircleButton(
                icon = Icons.Outlined.Vibration,
                active = hapticsEnabled,
                contentDescription = "Haptics",
                onClick = onToggleHaptics
            )
        }
    }
}

@Composable
private fun GlassCircleButton(
    icon: ImageVector,
    active: Boolean,
    contentDescription: String,
    onClick: () -> Unit
) {
    val p = FerroTheme.colors
    val tint by animateColorAsState(
        targetValue = if (active) p.inkPrimary else p.inkMuted,
        animationSpec = tween(220),
        label = "rail_tint"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(36.dp)
            .tactileClickable(pressedScale = 0.90f, onClick = onClick)
            .machinedCard(cornerRadius = 100.dp, elevation = if (active) 7.dp else 3.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(17.dp)
        )
        if (active) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 4.dp)
                    .size(3.5.dp)
                    .background(p.accent, CircleShape)
            )
        }
    }
}

/**
 * Signature Floating Liquid-Glass Capsule Dock with a raised, glossy refractive lens bubble
 * that slides smoothly with spring physics directly over the active icon.
 */
@Composable
fun FerroBottomDock(
    activeTab: AppTab,
    logCount: Int,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = FerroTheme.colors
    val tabs = AppTab.entries
    val selectedIndex = tabs.indexOf(activeTab).coerceAtLeast(0)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 26.dp, vertical = 12.dp)
            .height(64.dp)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(100.dp),
                ambientColor = p.glassShadow,
                spotColor = p.glassShadow
            )
            .clip(RoundedCornerShape(100.dp))
            .background(Brush.verticalGradient(listOf(p.dockTop, p.dockBottom)))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(listOf(p.glassEdgeTop, p.glassEdgeBottom)),
                shape = RoundedCornerShape(100.dp)
            )
            .padding(horizontal = 6.dp, vertical = 5.dp)
    ) {
        val slotWidth = maxWidth / tabs.size
        val lensOffset by animateDpAsState(
            targetValue = slotWidth * selectedIndex,
            animationSpec = spring(dampingRatio = 0.66f, stiffness = 360f),
            label = "lens_slide"
        )

        // Raised glossy liquid-glass lens bubble sliding behind active icon
        Box(
            modifier = Modifier
                .offset(x = lensOffset)
                .width(slotWidth)
                .fillMaxHeight()
                .padding(horizontal = 2.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = p.lensShadow,
                    spotColor = p.lensShadow
                )
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(p.lensTop, p.lensMid, p.lensBottom)
                    )
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(
                        listOf(p.lensRim, p.lensRim.copy(alpha = 0.25f), p.lensRim.copy(alpha = 0.7f))
                    ),
                    shape = CircleShape
                )
        ) {
            // Subtle curved specular glass highlight on top crest of the lens
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 5.dp)
                    .fillMaxWidth(0.56f)
                    .height(10.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = if (p.isDark) 0.28f else 0.78f), Color.Transparent)
                        ),
                        shape = RoundedCornerShape(100.dp)
                    )
            )
        }

        // Icon Row sitting crisp inside the dock
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { _, tab ->
                val selected = tab == activeTab
                val icon = when (tab) {
                    AppTab.SCAN -> Icons.Outlined.Speed
                    AppTab.VECTOR -> Icons.Rounded.Explore
                    AppTab.SCOPE -> Icons.Outlined.GraphicEq
                    AppTab.LOG -> Icons.Outlined.Tune
                }
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.12f else 0.94f,
                    animationSpec = spring(dampingRatio = 0.58f, stiffness = 420f),
                    label = "icon_scale"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (selected) p.inkPrimary else p.inkMuted,
                    animationSpec = tween(220),
                    label = "icon_tint"
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .tactileClickable(pressedScale = 0.88f) { onSelectTab(tab) }
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                        tint = iconTint,
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                    )
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 7.dp)
                                .size(4.dp)
                                .background(p.accent, CircleShape)
                        )
                    } else if (tab == AppTab.LOG && logCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 12.dp, end = 16.dp)
                                .size(4.dp)
                                .background(p.accentWarm, CircleShape)
                        )
                    }
                }
            }
        }
    }
}
