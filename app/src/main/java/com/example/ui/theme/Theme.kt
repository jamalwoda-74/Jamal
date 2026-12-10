package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = Color.White,
    primaryContainer = ForestContainer,
    onPrimaryContainer = ForestPrimary,
    secondary = GoldAccent,
    onSecondary = Color.White,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = Color(0xFF4A3300),
    tertiary = Color(0xFF3A5A40),
    onTertiary = Color.White,
    background = IvoryBackground,
    onBackground = InkPrimary,
    surface = PaperSurface,
    onSurface = InkPrimary,
    surfaceVariant = PaperSurfaceAlt,
    onSurfaceVariant = InkSecondary,
    outline = PaperBorder,
    outlineVariant = Color(0xFFE4E0D5),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF410E0B)
)

private val DarkColorScheme = darkColorScheme(
    primary = ForestPrimaryDark,
    onPrimary = Color(0xFF0A2619),
    primaryContainer = ForestContainerDark,
    onPrimaryContainer = ForestContainer,
    secondary = GoldAccentDark,
    onSecondary = Color(0xFF2B1F00),
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = GoldContainer,
    tertiary = Color(0xFFA3B18A),
    onTertiary = Color(0xFF152010),
    background = CharcoalBackground,
    onBackground = InkPrimaryDark,
    surface = DarkSurface,
    onSurface = InkPrimaryDark,
    surfaceVariant = DarkSurfaceAlt,
    onSurfaceVariant = InkSecondaryDark,
    outline = DarkBorder,
    outlineVariant = Color(0xFF28352F),
    error = ErrorRedDark,
    onError = Color(0xFF601410),
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFF9DEDC)
)

@Composable
fun CarlogTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = CarlogTypography,
        content = content
    )
}
