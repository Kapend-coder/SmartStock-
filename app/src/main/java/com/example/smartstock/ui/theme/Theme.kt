package com.example.smartstock.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = BluePrimary,
    onPrimary = SurfaceLight,
    primaryContainer = BlueLight,
    onPrimaryContainer = BlueDark,
    secondary = TealGreen,
    onSecondary = SurfaceLight,
    secondaryContainer = TealLight,
    onSecondaryContainer = TealDark,
    tertiary = AmberWarning,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceLight,
    onSurface = TextPrimary,
    error = RedDanger,
    onError = SurfaceLight,
    errorContainer = RedLight,
    onErrorContainer = RedDanger
)

@Composable
fun SmartStockTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
