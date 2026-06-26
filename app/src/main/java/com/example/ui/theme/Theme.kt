package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val TechColorScheme = darkColorScheme(
    primary = AccentColor,
    onPrimary = ConsoleBgColor,
    secondary = Surface2Color,
    onSecondary = TextColor,
    background = BgColor,
    onBackground = TextColor,
    surface = SurfaceColor,
    onSurface = TextColor,
    surfaceVariant = Surface2Color,
    onSurfaceVariant = TextMutedColor,
    outline = BorderColor,
    error = DangerColor
)

private val LightColorScheme = lightColorScheme(
    primary = AccentColor,
    onPrimary = BgColor,
    secondary = Surface2Color,
    onSecondary = ConsoleBgColor,
    background = BgColor, // Keep the dark, high-contrast style active across both modes for authentic tech styling
    onBackground = TextColor,
    surface = SurfaceColor,
    onSurface = TextColor,
    surfaceVariant = Surface2Color,
    onSurfaceVariant = TextMutedColor,
    outline = BorderColor,
    error = DangerColor
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Force our high-fidelity custom tech palette
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) TechColorScheme else TechColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
