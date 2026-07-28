package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SolarpunkColorScheme = darkColorScheme(
    primary = SolarGold,
    onPrimary = Color.Black,
    primaryContainer = BrassDark,
    onPrimaryContainer = SolarGold,
    secondary = ChlorophyllGreen,
    onSecondary = Color.Black,
    secondaryContainer = ChlorophyllDark,
    onSecondaryContainer = Color.White,
    tertiary = StarCyan,
    onTertiary = Color.Black,
    background = SolarpunkDarkBg,
    onBackground = SolarpunkOnSurface,
    surface = SolarpunkSurface,
    onSurface = SolarpunkOnSurface,
    surfaceVariant = SolarpunkSurfaceVariant,
    onSurfaceVariant = SolarpunkOnSurface,
    outline = SolarpunkOutline,
    error = SunPlasmaOrange,
    onError = Color.White
)

@Composable
fun SolPenanceTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SolarpunkColorScheme,
        typography = Typography,
        content = content
    )
}
