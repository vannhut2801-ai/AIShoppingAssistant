package com.example.aishoppingassistant.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Purple200,
    onPrimary = OnSurface,
    primaryContainer = Purple700,
    secondary = Purple500,
    secondaryContainer = Purple700,
    background = DarkBackground,
    surface = DarkSurface,
    onBackground = DarkOnSurface,
    onSurface = DarkOnSurface,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceVariant = DarkSurface,
    error = Error,
    errorContainer = Color(0xFF4E2020),
    outline = Color(0xFF3A3A4A)
)

private val LightColorScheme = lightColorScheme(
    primary = Purple700,
    onPrimary = White,
    primaryContainer = Purple50,
    onPrimaryContainer = Purple700,
    secondary = Purple500,
    onSecondary = White,
    secondaryContainer = PurpleLight,
    onSecondaryContainer = Purple700,
    tertiary = OrangeBadge,
    onTertiary = White,
    background = Background,
    onBackground = OnSurface,
    surface = White,
    onSurface = OnSurface,
    onSurfaceVariant = OnSurfaceVariant,
    surfaceVariant = SurfaceGray,
    error = Error,
    onError = White,
    errorContainer = ErrorLight,
    onErrorContainer = Error,
    outline = Color(0xFFD0D0DD)
)

@Composable
fun AIShoppingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
