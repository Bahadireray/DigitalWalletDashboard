package com.example.digitalwalletdashboard.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF22314B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE7FF),
    onPrimaryContainer = Color(0xFF0E1A2B),
    secondary = Color(0xFF526070),
    tertiary = Color(0xFF007A73),
    background = Color(0xFFF4F6FA),
    onBackground = Color(0xFF0E1A2B),
    surface = Color.White,
    onSurface = Color(0xFF0E1A2B),
    surfaceVariant = Color(0xFFE4E9F1),
    onSurfaceVariant = Color(0xFF556579),
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB7C7EA),
    onPrimary = Color(0xFF182A43),
    primaryContainer = Color(0xFF2B3D5E),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFC4CDE0),
    tertiary = Color(0xFF7EDBD4),
    background = Color(0xFF0E1A2B),
    onBackground = Color.White,
    surface = Color(0xFF182A43),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF22314B),
    onSurfaceVariant = Color(0xFFB8C3D6),
    error = Color(0xFFFFB4AB)
)

@Composable
fun DigitalWalletDashboardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme: ColorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
