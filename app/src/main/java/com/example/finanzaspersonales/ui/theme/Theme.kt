package com.example.finanzaspersonales.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FinanceColors = lightColorScheme(
    primary = Fern, onPrimary = Color.White, primaryContainer = Moss, onPrimaryContainer = Pine,
    secondaryContainer = Moss, onSecondaryContainer = Pine,
    background = Paper, onBackground = Ink, surface = Color.White, onSurface = Ink,
    surfaceVariant = Paper, onSurfaceVariant = Muted, outline = Muted,
    error = Brick, errorContainer = Blush
)

@Composable
fun FinanceTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = FinanceColors, typography = FinanceTypography, content = content)
}
