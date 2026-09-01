package com.sidmansolution.probashirhisab.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Light palette (from demo.html :root) ──
object LightColors {
    val Primary = Color(0xFF1565C0)
    val PrimaryDark = Color(0xFF0D47A1)
    val PrimaryLight = Color(0xFF1976D2)
    val Accent = Color(0xFF00ACC1)
    val Accent2 = Color(0xFF26C6DA)
    val Green = Color(0xFF00C853)
    val GreenD = Color(0xFF00953E)
    val GreenBg = Color(0xFFE8F5E9)
    val Red = Color(0xFFF44336)
    val RedD = Color(0xFFC62828)
    val RedBg = Color(0xFFFFEBEE)
    val Gold = Color(0xFFFFB300)
    val GoldBg = Color(0xFFFFF8E1)
    val BlueBg = Color(0xFFE3F2FD)
    val Bg = Color(0xFFF0F4F8)
    val Surface = Color(0xFFFFFFFF)
    val Surface2 = Color(0xFFF7FAFF)
    val Border = Color(0xFFE0E8F0)
    val Text = Color(0xFF1A2340)
    val Text2 = Color(0xFF546E8A)
    val Text3 = Color(0xFF90A4AE)
    val ToastBg = Color(0xFF1A2340)
}

// ── Dark palette (from demo.html [data-theme="dark"]) ──
object DarkColors {
    val Primary = Color(0xFF2196F3)
    val PrimaryDark = Color(0xFF1565C0)
    val PrimaryLight = Color(0xFF42A5F5)
    val Accent = Color(0xFF26C6DA)
    val Green = Color(0xFF00E676)
    val GreenD = Color(0xFF00C853)
    val GreenBg = Color(0xFF0A2E1A)
    val Red = Color(0xFFFF5252)
    val RedD = Color(0xFFF44336)
    val RedBg = Color(0xFF2D0A0A)
    val Gold = Color(0xFFFFD740)
    val GoldBg = Color(0xFF2A1F00)
    val BlueBg = Color(0xFF0A1A2E)
    val Bg = Color(0xFF0F1923)
    val Surface = Color(0xFF162030)
    val Surface2 = Color(0xFF1A2840)
    val Border = Color(0xFF1E3050)
    val Text = Color(0xFFE8F4FF)
    val Text2 = Color(0xFF7AADCC)
    val Text3 = Color(0xFF3A5E7A)
    val ToastBg = Color(0xFF1A2340)
}

/** Palette passed down through CompositionLocal so every screen matches the demo exactly. */
data class AppPalette(
    val primary: Color, val primaryDark: Color, val primaryLight: Color,
    val accent: Color,
    val green: Color, val greenD: Color, val greenBg: Color,
    val red: Color, val redD: Color, val redBg: Color,
    val gold: Color, val goldBg: Color,
    val blueBg: Color,
    val bg: Color, val surface: Color, val surface2: Color, val border: Color,
    val text: Color, val text2: Color, val text3: Color,
    val toastBg: Color
)

val LightPalette = AppPalette(
    primary = LightColors.Primary, primaryDark = LightColors.PrimaryDark, primaryLight = LightColors.PrimaryLight,
    accent = LightColors.Accent, green = LightColors.Green, greenD = LightColors.GreenD, greenBg = LightColors.GreenBg,
    red = LightColors.Red, redD = LightColors.RedD, redBg = LightColors.RedBg,
    gold = LightColors.Gold, goldBg = LightColors.GoldBg, blueBg = LightColors.BlueBg,
    bg = LightColors.Bg, surface = LightColors.Surface, surface2 = LightColors.Surface2,
    border = LightColors.Border, text = LightColors.Text, text2 = LightColors.Text2,
    text3 = LightColors.Text3, toastBg = LightColors.ToastBg
)

val DarkPalette = AppPalette(
    primary = DarkColors.Primary, primaryDark = DarkColors.PrimaryDark, primaryLight = DarkColors.PrimaryLight,
    accent = DarkColors.Accent, green = DarkColors.Green, greenD = DarkColors.GreenD, greenBg = DarkColors.GreenBg,
    red = DarkColors.Red, redD = DarkColors.RedD, redBg = DarkColors.RedBg,
    gold = DarkColors.Gold, goldBg = DarkColors.GoldBg, blueBg = DarkColors.BlueBg,
    bg = DarkColors.Bg, surface = DarkColors.Surface, surface2 = DarkColors.Surface2,
    border = DarkColors.Border, text = DarkColors.Text, text2 = DarkColors.Text2,
    text3 = DarkColors.Text3, toastBg = DarkColors.ToastBg
)

private val LightScheme = lightColorScheme(
    primary = LightColors.Primary,
    onPrimary = Color.White,
    primaryContainer = LightColors.BlueBg,
    onPrimaryContainer = LightColors.PrimaryDark,
    secondary = LightColors.Accent,
    background = LightColors.Bg,
    onBackground = LightColors.Text,
    surface = LightColors.Surface,
    onSurface = LightColors.Text,
    surfaceVariant = LightColors.Surface2,
    onSurfaceVariant = LightColors.Text2,
    outline = LightColors.Border,
    error = LightColors.RedD
)

private val DarkScheme = darkColorScheme(
    primary = DarkColors.Primary,
    onPrimary = Color.White,
    primaryContainer = DarkColors.BlueBg,
    onPrimaryContainer = DarkColors.PrimaryLight,
    secondary = DarkColors.Accent,
    background = DarkColors.Bg,
    onBackground = DarkColors.Text,
    surface = DarkColors.Surface,
    onSurface = DarkColors.Text,
    surfaceVariant = DarkColors.Surface2,
    onSurfaceVariant = DarkColors.Text2,
    outline = DarkColors.Border,
    error = DarkColors.RedD
)

@Composable
fun ProbashirHisabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = AppTypography(darkTheme),
        content = content
    )
}
