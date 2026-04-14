package com.taskviewer.myapplication.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FuturisticDarkScheme = darkColorScheme(
    primary = NeonOrange,
    onPrimary = DeepBlack,
    secondary = NeonGreen,
    onSecondary = DeepBlack,
    tertiary = AccentCyan,
    background = DeepBlack,
    surface = SurfaceDark,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    surfaceVariant = CardDark,
    outline = BorderGlow
)

@Composable
fun TaskViewerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FuturisticDarkScheme,
        typography = Typography,
        content = content
    )
}