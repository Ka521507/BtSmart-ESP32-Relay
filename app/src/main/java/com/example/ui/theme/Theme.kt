
package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BtColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Color(0xFF002028),
    primaryContainer = Color(0xFF004D5B),
    onPrimaryContainer = Color(0xFFB5F4FF),

    secondary = NeonEmerald,
    onSecondary = Color(0xFF00220D),
    secondaryContainer = Color(0xFF005324),
    onSecondaryContainer = Color(0xFFB3FFC6),

    tertiary = NeonMagenta,
    onTertiary = Color(0xFF32003B),
    tertiaryContainer = Color(0xFF5E006F),
    onTertiaryContainer = Color(0xFFF9D8FF),

    background = BtBackground,
    onBackground = TextPrimary,

    surface = BtSurface,
    onSurface = TextPrimary,

    surfaceVariant = BtSurfaceVariant,
    onSurfaceVariant = TextSecondary,

    outline = BtCardBorder,
    error = NeonRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Always enforce our custom cyber robotics dark theme for consistency
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BtColorScheme,
        typography = Typography,
        content = content
    )
}
