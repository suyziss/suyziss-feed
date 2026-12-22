package com.suyziss.feed.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.suyziss.feed.domain.model.AppTheme

object SuyzissColors {
    val Coral = Color(0xFFFF315B)
    val CoralBright = Color(0xFFFF4B72)
    val CoralSoft = Color(0x1FFF315B)
    val SignalBlue = Color(0xFF168BFF)
    val Emerald = Color(0xFF00B894)
    val Amber = Color(0xFFFF9F1A)

    // Light palette — warm editorial white with crisp contrast
    val LightBg = Color(0xFFF6F5F1)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceVariant = Color(0xFFECEAE4)
    val LightInk = Color(0xFF111114)
    val LightInkMuted = Color(0xFF666672)
    val LightBorder = Color(0xFFE4E1DA)

    // Dark palette — obsidian graphite with soft contrast
    val DarkBg = Color(0xFF0A0A0D)
    val DarkSurface = Color(0xFF141419)
    val DarkSurfaceVariant = Color(0xFF1F1F27)
    val DarkInk = Color(0xFFF6F6F9)
    val DarkInkMuted = Color(0xFF9898A6)
    val DarkBorder = Color(0xFF262630)
}

private val LightScheme = lightColorScheme(
    primary = SuyzissColors.Coral,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5EB),
    onPrimaryContainer = Color(0xFF5C0018),
    secondary = SuyzissColors.SignalBlue,
    onSecondary = Color.White,
    background = SuyzissColors.LightBg,
    onBackground = SuyzissColors.LightInk,
    surface = SuyzissColors.LightSurface,
    onSurface = SuyzissColors.LightInk,
    surfaceVariant = SuyzissColors.LightSurfaceVariant,
    onSurfaceVariant = SuyzissColors.LightInkMuted,
    outlineVariant = SuyzissColors.LightBorder
)

private val DarkScheme = darkColorScheme(
    primary = SuyzissColors.CoralBright,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF471220),
    onPrimaryContainer = Color(0xFFFFD9E1),
    secondary = SuyzissColors.SignalBlue,
    onSecondary = Color.White,
    background = SuyzissColors.DarkBg,
    onBackground = SuyzissColors.DarkInk,
    surface = SuyzissColors.DarkSurface,
    onSurface = SuyzissColors.DarkInk,
    surfaceVariant = SuyzissColors.DarkSurfaceVariant,
    onSurfaceVariant = SuyzissColors.DarkInkMuted,
    outlineVariant = SuyzissColors.DarkBorder
)

private val SuyzissTypography = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.8).sp),
    headlineSmall = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontSize = 19.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun SuyzissTheme(
    appTheme: AppTheme,
    content: @Composable () -> Unit
) {
    val isDark = when (appTheme) {
        AppTheme.System -> isSystemInDarkTheme()
        AppTheme.Light -> false
        AppTheme.Dark -> true
    }
    MaterialTheme(
        colorScheme = if (isDark) DarkScheme else LightScheme,
        typography = SuyzissTypography,
        content = content
    )
}
