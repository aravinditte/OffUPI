package com.offupi.app.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Color Palette: Black / Grey / White ─────────────────────
val Background      = Color(0xFF0A0A0F)
val Surface         = Color(0xFF14141C)
val CardBackground  = Color(0xFF1E1E2A)
val BorderColor     = Color(0xFF2A2A3A)
val TextPrimary     = Color(0xFFFFFFFF)
val TextSecondary   = Color(0xFF94A3B8)
val AccentBlue      = Color(0xFF3B82F6)
val AccentBlueDark  = Color(0xFF2563EB)
val SuccessGreen    = Color(0xFF22C55E)
val PendingAmber    = Color(0xFFF59E0B)
val FailureRed      = Color(0xFFEF4444)
val SurfaceLight    = Color(0xFF334155)

private val OffUPIColorScheme = darkColorScheme(
    primary = AccentBlue,
    onPrimary = Color.White,
    primaryContainer = AccentBlueDark,
    secondary = TextSecondary,
    onSecondary = Color.White,
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = CardBackground,
    onSurfaceVariant = TextSecondary,
    outline = BorderColor,
    error = FailureRed,
    onError = Color.White,
)

@Composable
fun OffUPITheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OffUPIColorScheme,
        typography = Typography(),
        content = content
    )
}
