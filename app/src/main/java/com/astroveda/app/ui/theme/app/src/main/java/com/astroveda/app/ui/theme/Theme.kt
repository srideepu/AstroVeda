
package com.astroveda.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AstroVedaLightColorScheme = lightColorScheme(
    primary = Gold,
    onPrimary = Color.White,

    secondary = DeepPurple,
    onSecondary = Color.White,

    tertiary = ChampagneGold,
    onTertiary = WarmBrown,

    background = Ivory,
    onBackground = WarmBrown,

    surface = CardWhite,
    onSurface = WarmBrown,

    surfaceVariant = PaleGold,
    onSurfaceVariant = SecondaryText,

    outline = SoftBorder
)

@Composable
fun AstroVedaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AstroVedaLightColorScheme,
        typography = AstroVedaTypography,
        content = content
    )
}
