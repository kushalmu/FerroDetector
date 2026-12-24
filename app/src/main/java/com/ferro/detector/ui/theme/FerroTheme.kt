package com.ferro.detector.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ferro.detector.data.AppTheme
import com.ferro.detector.data.SignalTier

/**
 * Multi-theme Liquid-Glass Design Token Palette.
 * Supports smooth animated transitions between:
 *  - ALABASTER (Porcelain daylight glass + muted terracotta)
 *  - SMOKED    (Twilight graphite glass + warm coral)
 *  - GLACIER   (Mist-silver spatial glass + cerulean-teal)
 */
@Immutable
data class FerroPalette(
    val theme: AppTheme,
    val isDark: Boolean,

    // Canvas background gradient
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,

    // Ambient soft drifting light orbs behind frosted glass
    val orbA: Color,
    val orbB: Color,
    val orbC: Color,

    // Frosted Glass Surfaces
    val glassTop: Color,
    val glassBottom: Color,
    val glassEdgeTop: Color,
    val glassEdgeBottom: Color,
    val glassShadow: Color,

    // Dock & Liquid Lens Bubble
    val dockTop: Color,
    val dockBottom: Color,
    val lensTop: Color,
    val lensMid: Color,
    val lensBottom: Color,
    val lensRim: Color,
    val lensShadow: Color,

    // Recessed Instrument Well (oscilloscope, spectrogram)
    val wellTop: Color,
    val wellBottom: Color,
    val wellEdge: Color,
    val gridLine: Color,

    // Dial Dome
    val dialHighlight: Color,
    val dialMid: Color,
    val dialEdge: Color,
    val dialTrack: Color,
    val dialTickMuted: Color,
    val dialTickMajor: Color,

    // Ink Ramp
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val inkGhost: Color,

    // Accents
    val accent: Color,
    val accentSoft: Color,
    val accentWarm: Color,
    val accentCritical: Color,
    val primaryButtonTop: Color,
    val primaryButtonBottom: Color,
    val primaryButtonInk: Color,
    val emeraldLed: Color,

    // Axis Colors (muted, tasteful)
    val axisX: Color,
    val axisY: Color,
    val axisZ: Color
) {
    fun colorForTier(tier: SignalTier): Color = when (tier) {
        SignalTier.AMBIENT -> inkSecondary
        SignalTier.TRACE -> accentWarm
        SignalTier.FERROUS -> accent
        SignalTier.CRITICAL -> accentCritical
    }

    fun thermalRamp(t: Float): Color {
        val c = t.coerceIn(0f, 1f)
        return when {
            c < 0.30f -> lerpColor(inkMuted, accentWarm, c / 0.30f)
            c < 0.72f -> lerpColor(accentWarm, accent, (c - 0.30f) / 0.42f)
            else -> lerpColor(accent, accentCritical, (c - 0.72f) / 0.28f)
        }
    }

    fun spectrogramColor(t: Float): Color {
        val c = t.coerceIn(0f, 1f)
        return when {
            c < 0.22f -> lerpColor(wellTop, inkGhost.copy(alpha = 0.65f), c / 0.22f)
            c < 0.50f -> lerpColor(inkGhost.copy(alpha = 0.65f), accentWarm, (c - 0.22f) / 0.28f)
            c < 0.82f -> lerpColor(accentWarm, accent, (c - 0.50f) / 0.32f)
            else -> lerpColor(accent, accentCritical, (c - 0.82f) / 0.18f)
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

val AlabasterPalette = FerroPalette(
    theme = AppTheme.ALABASTER,
    isDark = false,
    bgTop = Color(0xFFF3F4F6),
    bgMid = Color(0xFFE9EBEF),
    bgBottom = Color(0xFFE3E5EA),
    orbA = Color(0xFFFFFFFF),
    orbB = Color(0x66E4D1C2),
    orbC = Color(0x55CDD9E8),
    glassTop = Color(0xCCFFFFFF),
    glassBottom = Color(0x88F4F5F8),
    glassEdgeTop = Color(0xF8FFFFFF),
    glassEdgeBottom = Color(0x45B0B8C7),
    glassShadow = Color(0x221B2232),
    dockTop = Color(0xEFFFFFFF),
    dockBottom = Color(0xCCF1F2F6),
    lensTop = Color(0xF2FFFFFF),
    lensMid = Color(0xC2DFE2E8),
    lensBottom = Color(0xD8CACFD8),
    lensRim = Color(0xFFFFFFFF),
    lensShadow = Color(0x36161B26),
    wellTop = Color(0x52D6DAE2),
    wellBottom = Color(0x88F4F5F8),
    wellEdge = Color(0xA8FFFFFF),
    gridLine = Color(0x1F5E6878),
    dialHighlight = Color(0xFAFFFFFF),
    dialMid = Color(0xCCF1F2F6),
    dialEdge = Color(0xB8DEE1E8),
    dialTrack = Color(0x3A9AA3B2),
    dialTickMuted = Color(0x4D7A8392),
    dialTickMajor = Color(0xAA4D5564),
    inkPrimary = Color(0xFF191C24),
    inkSecondary = Color(0xFF525A68),
    inkMuted = Color(0xFF7B8391),
    inkGhost = Color(0xFFA7AFBC),
    accent = Color(0xFFD9633B),
    accentSoft = Color(0x1FD9633B),
    accentWarm = Color(0xFFE09F4B),
    accentCritical = Color(0xFFCC3B2E),
    primaryButtonTop = Color(0xFF282C36),
    primaryButtonBottom = Color(0xFF171A21),
    primaryButtonInk = Color(0xFFF6F7F9),
    emeraldLed = Color(0xFF28A776),
    axisX = Color(0xFFD9633B),
    axisY = Color(0xFFD9963A),
    axisZ = Color(0xFF4D7FB8)
)

val SmokedPalette = FerroPalette(
    theme = AppTheme.SMOKED,
    isDark = true,
    bgTop = Color(0xFF262B35),
    bgMid = Color(0xFF1C2028),
    bgBottom = Color(0xFF161920),
    orbA = Color(0x3AD6A67D),
    orbB = Color(0x327B93B8),
    orbC = Color(0x2CD67056),
    glassTop = Color(0x20FFFFFF),
    glassBottom = Color(0x0BFFFFFF),
    glassEdgeTop = Color(0x38FFFFFF),
    glassEdgeBottom = Color(0x12000000),
    glassShadow = Color(0x68000000),
    dockTop = Color(0x28FFFFFF),
    dockBottom = Color(0x10FFFFFF),
    lensTop = Color(0x52FFFFFF),
    lensMid = Color(0x2AAAB4C6),
    lensBottom = Color(0x3A4E576A),
    lensRim = Color(0x62FFFFFF),
    lensShadow = Color(0x88000000),
    wellTop = Color(0x6A090B10),
    wellBottom = Color(0x42181C24),
    wellEdge = Color(0x1AFFFFFF),
    gridLine = Color(0x15FFFFFF),
    dialHighlight = Color(0x2EFFFFFF),
    dialMid = Color(0x8A2B313D),
    dialEdge = Color(0xAA161A22),
    dialTrack = Color(0x22FFFFFF),
    dialTickMuted = Color(0x35AAB2C2),
    dialTickMajor = Color(0x90CBD2DF),
    inkPrimary = Color(0xFFF3F5F9),
    inkSecondary = Color(0xFFB3BCCB),
    inkMuted = Color(0xFF7E8799),
    inkGhost = Color(0xFF4A5263),
    accent = Color(0xFFF08A65),
    accentSoft = Color(0x2BF08A65),
    accentWarm = Color(0xFFE8B468),
    accentCritical = Color(0xFFFF5C4D),
    primaryButtonTop = Color(0xFFE67E56),
    primaryButtonBottom = Color(0xFFC25435),
    primaryButtonInk = Color(0xFFFFFFFF),
    emeraldLed = Color(0xFF34D399),
    axisX = Color(0xFFF08A65),
    axisY = Color(0xFFE8B468),
    axisZ = Color(0xFF7FB2F0)
)

val GlacierPalette = FerroPalette(
    theme = AppTheme.GLACIER,
    isDark = false,
    bgTop = Color(0xFFEDF2F7),
    bgMid = Color(0xFFE2E9F1),
    bgBottom = Color(0xFFDCE5EE),
    orbA = Color(0xF0FFFFFF),
    orbB = Color(0x60A6CBE0),
    orbC = Color(0x4ADFCBC4),
    glassTop = Color(0xC8FFFFFF),
    glassBottom = Color(0x7FE8F1F8),
    glassEdgeTop = Color(0xF8FFFFFF),
    glassEdgeBottom = Color(0x4592ADC4),
    glassShadow = Color(0x2018334E),
    dockTop = Color(0xEAFFFFFF),
    dockBottom = Color(0xC4E7F0F8),
    lensTop = Color(0xF4FFFFFF),
    lensMid = Color(0xC2C8DCEE),
    lensBottom = Color(0xD6A8C2D8),
    lensRim = Color(0xFFFFFFFF),
    lensShadow = Color(0x3614304C),
    wellTop = Color(0x48C2D2E2),
    wellBottom = Color(0x88EEF4FA),
    wellEdge = Color(0xB8FFFFFF),
    gridLine = Color(0x1D486A8C),
    dialHighlight = Color(0xFCFFFFFF),
    dialMid = Color(0xCBE7EFF7),
    dialEdge = Color(0xB8CBDAE8),
    dialTrack = Color(0x347090B0),
    dialTickMuted = Color(0x4D5B7894),
    dialTickMajor = Color(0xAA2F4C68),
    inkPrimary = Color(0xFF142230),
    inkSecondary = Color(0xFF476078),
    inkMuted = Color(0xFF6B849B),
    inkGhost = Color(0xFF9EB4C8),
    accent = Color(0xFF2F7D95),
    accentSoft = Color(0x1E2F7D95),
    accentWarm = Color(0xFF5B9EB0),
    accentCritical = Color(0xFFD66A56),
    primaryButtonTop = Color(0xFF2E748A),
    primaryButtonBottom = Color(0xFF1C4E5F),
    primaryButtonInk = Color(0xFFF3F9FC),
    emeraldLed = Color(0xFF22A08A),
    axisX = Color(0xFFD47460),
    axisY = Color(0xFF5B9EB0),
    axisZ = Color(0xFF2F7D95)
)

fun paletteFor(theme: AppTheme): FerroPalette = when (theme) {
    AppTheme.ALABASTER -> AlabasterPalette
    AppTheme.SMOKED -> SmokedPalette
    AppTheme.GLACIER -> GlacierPalette
}

val LocalFerroPalette = staticCompositionLocalOf { AlabasterPalette }

object FerroTheme {
    val colors: FerroPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalFerroPalette.current
}

object FerroType {
    val HeroNumber = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraLight,
        fontSize = 54.sp,
        lineHeight = 56.sp,
        letterSpacing = (-2.0).sp,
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
        letterSpacing = 0.1.sp,
        fontFeatureSettings = "tnum"
    )
    val MicroLabel = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 9.5.sp,
        lineHeight = 12.sp,
        letterSpacing = 1.5.sp
    )
    val Wordmark = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        letterSpacing = 4.6.sp
    )
}

@Composable
fun FerroTheme(
    appTheme: AppTheme = AppTheme.ALABASTER,
    content: @Composable () -> Unit
) {
    val target = paletteFor(appTheme)
    val anim = tween<Color>(durationMillis = 380)

    // Smooth liquid color morph across themes!
    val bgTop by animateColorAsState(target.bgTop, anim, label = "bgTop")
    val bgMid by animateColorAsState(target.bgMid, anim, label = "bgMid")
    val bgBottom by animateColorAsState(target.bgBottom, anim, label = "bgBottom")
    val glassTop by animateColorAsState(target.glassTop, anim, label = "glassTop")
    val glassBottom by animateColorAsState(target.glassBottom, anim, label = "glassBottom")
    val inkPrimary by animateColorAsState(target.inkPrimary, anim, label = "inkPrimary")
    val inkSecondary by animateColorAsState(target.inkSecondary, anim, label = "inkSecondary")
    val inkMuted by animateColorAsState(target.inkMuted, anim, label = "inkMuted")
    val accent by animateColorAsState(target.accent, anim, label = "accent")

    val animatedPalette = target.copy(
        bgTop = bgTop,
        bgMid = bgMid,
        bgBottom = bgBottom,
        glassTop = glassTop,
        glassBottom = glassBottom,
        inkPrimary = inkPrimary,
        inkSecondary = inkSecondary,
        inkMuted = inkMuted,
        accent = accent
    )

    val scheme = if (target.isDark) {
        darkColorScheme(
            primary = animatedPalette.accent,
            background = animatedPalette.bgMid,
            surface = animatedPalette.glassTop,
            onBackground = animatedPalette.inkPrimary,
            onSurface = animatedPalette.inkPrimary
        )
    } else {
        lightColorScheme(
            primary = animatedPalette.accent,
            background = animatedPalette.bgMid,
            surface = animatedPalette.glassTop,
            onBackground = animatedPalette.inkPrimary,
            onSurface = animatedPalette.inkPrimary
        )
    }

    CompositionLocalProvider(LocalFerroPalette provides animatedPalette) {
        MaterialTheme(
            colorScheme = scheme,
            typography = Typography(
                bodyLarge = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 14.sp,
                    color = animatedPalette.inkPrimary
                )
            ),
            content = content
        )
    }
}
