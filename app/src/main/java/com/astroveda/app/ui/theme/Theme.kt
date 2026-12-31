
package com.astroveda.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val AstroVedaLightColorScheme = lightColorScheme(
    primary = Ink,
    onPrimary = White,

    primaryContainer = Tint,
    onPrimaryContainer = DeepOrange,

    secondary = Sunrise,
    onSecondary = Ink,

    secondaryContainer = Tint,
    onSecondaryContainer = DeepOrange,

    tertiary = Gold,
    onTertiary = White,

    background = White,
    onBackground = Ink,

    surface = White,
    onSurface = Ink,

    surfaceVariant = Tint,
    onSurfaceVariant = Muted,

    surfaceTint = White,

    surfaceContainerLowest = White,
    surfaceContainerLow = White,
    surfaceContainer = White,
    surfaceContainerHigh = White,
    surfaceContainerHighest = White,

    outline = Gold,
    outlineVariant = Hairline
)

@Composable
fun AstroVedaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AstroVedaLightColorScheme,
        typography = Typography,
        content = content
    )
}
