package com.astroveda.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AstroVedaDarkColorScheme = darkColorScheme(
    primary = Gold,
    secondary = Lavender,
    background = Night,
    surface = Panel,
    onPrimary = Night,
    onBackground = White,
    onSurface = White
)

@Composable
fun AstroVedaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AstroVedaDarkColorScheme,
        typography = AstroVedaTypography,
        content = content
    )
}
