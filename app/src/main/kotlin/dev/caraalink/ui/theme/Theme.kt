package dev.caraalink.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.caraalink.connection.AppThemeMode

object ErtigaPalette {
    val PrimaryLight = Color(0xFF2563EB)
    val PrimaryDark = Color(0xFF3B82F6)
    val PrimaryPressed = Color(0xFF1D4ED8)
    val Accent = Color(0xFF0EA5E9)

    val BackgroundLight = Color(0xFFF5F7FA)
    val SurfaceLight = Color(0xFFFFFFFF)
    val SurfaceSubtleLight = Color(0xFFEDF1F5)
    val BorderLight = Color(0xFFDDE3EB)
    val TextPrimaryLight = Color(0xFF0F172A)
    val TextSecondaryLight = Color(0xFF64748B)

    val BackgroundDark = Color(0xFF0D1117)
    val SurfaceDark = Color(0xFF161B22)
    val SurfaceSubtleDark = Color(0xFF21262D)
    val BorderDark = Color(0xFF30363D)
    val TextPrimaryDark = Color(0xFFF0F6FC)
    val TextSecondaryDark = Color(0xFF8B949E)

    val Success = Color(0xFF10B981)
    val Warning = Color(0xFFF59E0B)
    val Error = Color(0xFFEF4444)
}

@Immutable
data class ErtigaColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceSubtle: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val primary: Color,
    val primaryDark: Color,
    val accent: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
)

private val LightErtigaColors = ErtigaColors(
    isDark = false,
    background = ErtigaPalette.BackgroundLight,
    surface = ErtigaPalette.SurfaceLight,
    surfaceSubtle = ErtigaPalette.SurfaceSubtleLight,
    border = ErtigaPalette.BorderLight,
    textPrimary = ErtigaPalette.TextPrimaryLight,
    textSecondary = ErtigaPalette.TextSecondaryLight,
    primary = ErtigaPalette.PrimaryLight,
    primaryDark = ErtigaPalette.PrimaryPressed,
    accent = ErtigaPalette.Accent,
    success = ErtigaPalette.Success,
    warning = ErtigaPalette.Warning,
    error = ErtigaPalette.Error,
)

private val DarkErtigaColors = ErtigaColors(
    isDark = true,
    background = ErtigaPalette.BackgroundDark,
    surface = ErtigaPalette.SurfaceDark,
    surfaceSubtle = ErtigaPalette.SurfaceSubtleDark,
    border = ErtigaPalette.BorderDark,
    textPrimary = ErtigaPalette.TextPrimaryDark,
    textSecondary = ErtigaPalette.TextSecondaryDark,
    primary = ErtigaPalette.PrimaryDark,
    primaryDark = ErtigaPalette.PrimaryLight,
    accent = ErtigaPalette.Accent,
    success = ErtigaPalette.Success,
    warning = ErtigaPalette.Warning,
    error = ErtigaPalette.Error,
)

val LocalErtigaColors = staticCompositionLocalOf { DarkErtigaColors }

private val LightMaterialScheme = lightColorScheme(
    primary = ErtigaPalette.PrimaryLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = ErtigaPalette.PrimaryPressed,
    secondary = ErtigaPalette.Accent,
    onSecondary = Color.White,
    background = ErtigaPalette.BackgroundLight,
    onBackground = ErtigaPalette.TextPrimaryLight,
    surface = ErtigaPalette.SurfaceLight,
    onSurface = ErtigaPalette.TextPrimaryLight,
    surfaceVariant = ErtigaPalette.SurfaceSubtleLight,
    onSurfaceVariant = ErtigaPalette.TextSecondaryLight,
    outline = ErtigaPalette.BorderLight,
    error = ErtigaPalette.Error,
    onError = Color.White,
)

private val DarkMaterialScheme = darkColorScheme(
    primary = ErtigaPalette.PrimaryDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF172554),
    onPrimaryContainer = Color(0xFFBFDBFE),
    secondary = ErtigaPalette.Accent,
    onSecondary = Color(0xFF001F2E),
    background = ErtigaPalette.BackgroundDark,
    onBackground = ErtigaPalette.TextPrimaryDark,
    surface = ErtigaPalette.SurfaceDark,
    onSurface = ErtigaPalette.TextPrimaryDark,
    surfaceVariant = ErtigaPalette.SurfaceSubtleDark,
    onSurfaceVariant = ErtigaPalette.TextSecondaryDark,
    outline = ErtigaPalette.BorderDark,
    error = ErtigaPalette.Error,
    onError = Color.White,
)

private val ErtigaTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.4).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.6.sp,
    ),
)

/** Compatibility tokens retained only for legacy DashParts helpers. */
object Dash {
    val Background = ErtigaPalette.BackgroundDark
    val Tile = ErtigaPalette.SurfaceDark
    val TileBorder = ErtigaPalette.BorderDark
    val Track = ErtigaPalette.SurfaceSubtleDark
    val Teal = ErtigaPalette.PrimaryDark
    val Cyan = ErtigaPalette.Accent
    val Amber = ErtigaPalette.Warning
    val Orange = ErtigaPalette.Warning
    val Text = ErtigaPalette.TextPrimaryDark
    val Muted = ErtigaPalette.TextSecondaryDark
    val GlowTeal = Color(0xFF172554)
    val GlowAmber = Color(0xFF2A1D0A)
    val GlowIdle = Color(0xFF131922)
}

@Composable
fun ErtigaConnectTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    val colors = if (darkTheme) DarkErtigaColors else LightErtigaColors
    val scheme = if (darkTheme) DarkMaterialScheme else LightMaterialScheme

    CompositionLocalProvider(LocalErtigaColors provides colors) {
        MaterialTheme(
            colorScheme = scheme,
            typography = ErtigaTypography,
            content = content,
        )
    }
}

@Composable
fun AaBridgeTheme(content: @Composable () -> Unit) {
    ErtigaConnectTheme(themeMode = AppThemeMode.SYSTEM, content = content)
}
