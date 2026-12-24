package com.ferro.detector.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferro.detector.data.AppTab
import com.ferro.detector.data.AudioMode
import com.ferro.detector.ui.theme.FerroColors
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Brand Identity: Leica-style restrained wordmark + MK·IV stamp
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(FerroColors.Vermilion, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "FERRO",
                style = FerroType.Wordmark.copy(color = FerroColors.InkPrimary)
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = "MK·IV",
                style = FerroType.MicroLabel.copy(
                    color = FerroColors.InkGhost,
                    fontSize = 8.5.sp,
                    letterSpacing = 1.4.sp
                ),
                modifier = Modifier
                    .border(0.6.dp, FerroColors.Hairline, RoundedCornerShape(4.dp))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            )
        }

        // Right Hardware Controls
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val ledColor = if (isLiveHardware && hasHardwareSensor) FerroColors.EmeraldLed else FerroColors.Amber
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(Color(0xFF12151C))
                    .border(0.75.dp, FerroColors.Hairline, RoundedCornerShape(100.dp))
                    .clickable(onClick = onToggleSource)
                    .padding(horizontal = 9.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(ledColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (isLiveHardware && hasHardwareSensor) "LIVE" else "SIM",
                    style = FerroType.MicroLabel.copy(
                        color = FerroColors.InkSecondary,
                        fontSize = 8.5.sp,
                        letterSpacing = 1.4.sp
                    )
                )
            }

            SmallRailIconButton(
                icon = if (audioMode == AudioMode.MUTE) Icons.AutoMirrored.Outlined.VolumeOff else Icons.AutoMirrored.Outlined.VolumeUp,
                active = audioMode != AudioMode.MUTE,
                contentDescription = "Audio feedback",
                onClick = onCycleAudio
            )
            SmallRailIconButton(
                icon = Icons.Outlined.Vibration,
                active = hapticsEnabled,
                contentDescription = "Haptics",
                onClick = onToggleHaptics
            )
        }
    }
}

@Composable
private fun SmallRailIconButton(
    icon: ImageVector,
    active: Boolean,
    contentDescription: String,
    onClick: () -> Unit
) {
    val tint by animateColorAsState(
        targetValue = if (active) FerroColors.InkPrimary else FerroColors.InkMuted,
        animationSpec = tween(180),
        label = "rail_tint"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(if (active) Color(0xFF191D26) else Color(0xFF0E1016))
            .border(
                width = 0.75.dp,
                color = if (active) FerroColors.SpecularEdge else FerroColors.Hairline,
                shape = CircleShape
            )
            .clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun FerroBottomDock(
    activeTab: AppTab,
    logCount: Int,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .machinedCard(
                cornerRadius = 24.dp,
                topColor = Color(0xF0151821),
                bottomColor = Color(0xF50B0D12),
                borderTop = FerroColors.SpecularEdge,
                borderBottom = FerroColors.Hairline
            )
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val icon = when (tab) {
                AppTab.SCAN -> Icons.Outlined.Radar
                AppTab.VECTOR -> Icons.Rounded.Explore
                AppTab.SCOPE -> Icons.Outlined.GraphicEq
                AppTab.LOG -> Icons.Rounded.BookmarkBorder
            }
            val fg by animateColorAsState(
                targetValue = if (selected) FerroColors.InkPrimary else FerroColors.InkMuted,
                animationSpec = tween(180),
                label = "tab_fg"
            )
            val labelText = if (tab == AppTab.LOG && logCount > 0) "LOG·$logCount" else tab.label

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (selected) Color(0xFF1F2430) else Color.Transparent)
                    .border(
                        width = if (selected) 0.75.dp else 0.dp,
                        color = if (selected) FerroColors.SpecularEdge else Color.Transparent,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable { onSelectTab(tab) }
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                        tint = fg,
                        modifier = Modifier.size(18.dp)
                    )
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .background(FerroColors.Vermilion, CircleShape)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = labelText,
                    style = FerroType.MicroLabel.copy(
                        color = fg,
                        fontSize = 8.5.sp,
                        letterSpacing = 1.2.sp
                    )
                )
            }
        }
    }
}
