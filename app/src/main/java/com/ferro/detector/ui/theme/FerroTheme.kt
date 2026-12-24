package com.ferro.detector.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ferro.detector.data.SignalTier

/**
 * FERRO Obsidian Instrument Design Tokens
 * Inspired by Leica M-series machined bodies, Braun industrial grids, and aerospace telemetry.
 */
object FerroColors {
    // Architectural Obsidian Surfaces
    val Void = Color(0xFF060709)
    val Obsidian = Color(0xFF090A0E)
    val SurfaceCard = Color(0xFF101218)
    val SurfaceElevated = Color(0xFF151820)
    val SurfaceRecessed = Color(0xFF07080B)

    // Machined Hairline Borders (top specular highlight vs recessed edge)
    val SpecularEdge = Color(0xFF2B313C)
    val Hairline = Color(0xFF1D222B)
    val HairlineSubtle = Color(0xFF141820)
    val GridLine = Color(0xFF141922)

    // Typography Ink Ramp
    val InkPrimary = Color(0xFFF1F4F9)
    val InkSecondary = Color(0xFF98A2B3)
    val InkMuted = Color(0xFF5D6675)
    val InkGhost = Color(0xFF343B48)

    // Calibrated Signal Palette (NO cheap neon green)
    val Platinum = Color(0xFFC8D2E1)
    val Titanium = Color(0xFF7D899C)
    val Amber = Color(0xFFEBA83A)
    val AmberSoft = Color(0x33EBA83A)
    val Vermilion = Color(0xFFFF4D29)     // Signature Leica/Braun international signal orange-red
    val VermilionSoft = Color(0x33FF4D29)
    val Crimson = Color(0xFFFF2442)
    val EmeraldLed = Color(0xFF2AD69B)    // Strictly for tiny hardware status LED

    // Axis Instrumentation Colors (muted, technical)
    val AxisX = Color(0xFFFF6B4A)
    val AxisY = Color(0xFFEBA83A)
    val AxisZ = Color(0xFF6BA6FF)

    fun colorForTier(tier: SignalTier): Color = when (tier) {
        SignalTier.AMBIENT -> Platinum
        SignalTier.TRACE -> Amber
        SignalTier.FERROUS -> Vermilion
        SignalTier.CRITICAL -> Crimson
    }

    /**
     * Smooth thermal ramp for gauges, waterfalls, and field intensity ribbons.
     * 0.0 (obsidian/titanium) -> 0.35 (steel amber) -> 0.72 (signal vermilion) -> 1.0 (white-hot crimson)
     */
    fun thermalRamp(t: Float): Color {
        val c = t.coerceIn(0f, 1f)
        return when {
            c < 0.28f -> lerpColor(Color(0xFF394252), Color(0xFF8C9BAE), c / 0.28f)
            c < 0.56f -> lerpColor(Color(0xFF8C9BAE), Amber, (c - 0.28f) / 0.28f)
            c < 0.84f -> lerpColor(Amber, Vermilion, (c - 0.56f) / 0.28f)
            else -> lerpColor(Vermilion, Color(0xFFFFC1A6), (c - 0.84f) / 0.16f)
        }
    }

    fun spectrogramColor(t: Float): Color {
        val c = t.coerceIn(0f, 1f)
        return when {
            c < 0.20f -> lerpColor(Color(0xFF07080B), Color(0xFF1A202D), c / 0.20f)
            c < 0.45f -> lerpColor(Color(0xFF1A202D), Color(0xFF4A423A), (c - 0.20f) / 0.25f)
            c < 0.70f -> lerpColor(Color(0xFF4A423A), Amber, (c - 0.45f) / 0.25f)
            c < 0.90f -> lerpColor(Amber, Vermilion, (c - 0.70f) / 0.20f)
            else -> lerpColor(Vermilion, Color(0xFFFFE5D4), (c - 0.90f) / 0.10f)
        }
    }

    private fun lerpColor(a: Color, b: Color, f: Float): Color {
        val t = f.coerceIn(0f, 1f)
        return Color(
            red = a.red + (b.red - a.red) * t,
            green = a.green + (b.green - a.green) * t,
            blue = a.blue + (b.blue - a.blue) * t,
            alpha = a.alpha + (b.alpha - a.alpha) * t
        )
    }
}

object FerroType {
    val HeroNumber = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraLight,
        fontSize = 62.sp,
        lineHeight = 64.sp,
        letterSpacing = (-2.2).sp,
        fontFeatureSettings = "tnum"
    )
    val TelemetryLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.4).sp,
        fontFeatureSettings = "tnum"
    )
    val TelemetrySmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp,
        fontFeatureSettings = "tnum"
    )
    val MicroLabel = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 9.5.sp,
        lineHeight = 12.sp,
        letterSpacing = 1.6.sp
    )
    val Wordmark = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        letterSpacing = 4.2.sp
    )
}

private val FerroDarkScheme = darkColorScheme(
    primary = FerroColors.Vermilion,
    onPrimary = Color.White,
    secondary = FerroColors.Amber,
    background = FerroColors.Obsidian,
    onBackground = FerroColors.InkPrimary,
    surface = FerroColors.SurfaceCard,
    onSurface = FerroColors.InkPrimary,
    surfaceVariant = FerroColors.SurfaceElevated,
    onSurfaceVariant = FerroColors.InkSecondary,
    outline = FerroColors.Hairline
)

@Composable
fun FerroTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FerroDarkScheme,
        typography = Typography(
            bodyLarge = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 14.sp,
                color = FerroColors.InkPrimary
            ),
            labelMedium = FerroType.MicroLabel.copy(color = FerroColors.InkSecondary)
        ),
        content = content
    )
}
