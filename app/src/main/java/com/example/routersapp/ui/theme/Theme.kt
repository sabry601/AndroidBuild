package com.example.routersapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = AuroraCyan,
    onPrimary = Color.Black,
    secondary = AuroraMint,
    onSecondary = Color.Black,
    tertiary = AuroraViolet,
    background = AuroraVoid,
    onBackground = AuroraTextPrimary,
    surface = AuroraSurface,
    onSurface = AuroraTextPrimary,
    surfaceVariant = AuroraSurfaceElevated,
    onSurfaceVariant = AuroraTextSecondary,
    error = AuroraError,
    onError = Color.White
)

@Composable
fun RoutersAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
