// Ubicación MVVM: app/src/main/java/com/univalle/organizadorplantas/ui/theme/Theme.kt
package com.univalle.organizadorplantas.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF102A13),
    primaryContainer = Color(0xFF214D26),
    onPrimaryContainer = Color(0xFFD3F5D3),
    secondary = Color(0xFFA5D6A7),
    onSecondary = Color(0xFF15331A),
    secondaryContainer = Color(0xFF2C4B30),
    onSecondaryContainer = Color(0xFFE0F5E0),
    tertiary = Color(0xFF80CBC4),
    onTertiary = Color(0xFF003731),
    tertiaryContainer = Color(0xFF174E49),
    onTertiaryContainer = Color(0xFFD0F5F0),
    onSurfaceVariant = Color(0xFFD0CBD4),
    outline = Color(0xFFB0A9B5),
    inverseSurface = Color(0xFFE6E0E9),
    inverseOnSurface = Color(0xFF29252E)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF256629),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6F2D5),
    onPrimaryContainer = Color(0xFF123C16),
    secondary = Color(0xFF326B38),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2DE),
    onSecondaryContainer = Color(0xFF193B1D),
    tertiary = Color(0xFF00685E),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCDEEE9),
    onTertiaryContainer = Color(0xFF003C36),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFF625D66),
    inverseSurface = Color(0xFF322F35),
    inverseOnSurface = Color(0xFFFCF5FD)
)

@Composable
fun OrganizadorPlantasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
