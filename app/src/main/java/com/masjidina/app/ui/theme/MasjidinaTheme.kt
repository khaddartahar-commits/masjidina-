package com.masjidina.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

object MasjidinaColors {
    val SkyTop = Color(0xFF0A1628)
    val SkyMid = Color(0xFF173659)
    val SkyLow = Color(0xFF0C1E35)
    val SkyDeep = Color(0xFF050D19)
    val FooterBar = Color(0xFF040B14)

    val Gold = Color(0xFFF5DC49)
    val GoldSoft = Color(0x66F5DC49)
    val GoldGlow = Color(0x2EF5DC49)
    val Emerald = Color(0xFF22C55E)
    val EmeraldDark = Color(0xFF15803D)

    val SurfaceGlass = Color(0xFF132944)
    val SurfaceCard = Color(0xCC0E223A)
    val HighlightColumn = Color(0x4A9FB5CF)
    val DividerSubtle = Color(0x33B8CBE0)

    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFFBFD0E3)
    val TextMuted = Color(0xFF8AA2BE)
    val DangerRed = Color(0xFFEF4444)
}

private val DarkColors = darkColorScheme(
    primary = MasjidinaColors.Gold,
    onPrimary = Color(0xFF121826),
    secondary = MasjidinaColors.Emerald,
    onSecondary = Color(0xFF04140B),
    background = MasjidinaColors.SkyTop,
    onBackground = MasjidinaColors.TextPrimary,
    surface = MasjidinaColors.SurfaceGlass,
    onSurface = MasjidinaColors.TextPrimary,
    surfaceVariant = MasjidinaColors.SurfaceCard,
    onSurfaceVariant = MasjidinaColors.TextSecondary,
    error = MasjidinaColors.DangerRed
)

@Composable
fun MasjidinaTheme(content: @Composable () -> Unit) {
    // فرض الاتجاه من اليمين إلى اليسار دائماً بغض النظر عن لغة الجهاز.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = DarkColors,
            content = content
        )
    }
}
