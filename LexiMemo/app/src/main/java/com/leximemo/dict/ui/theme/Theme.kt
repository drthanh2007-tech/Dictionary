package com.leximemo.dict.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TealPrimary = Color(0xFF0F5C5C)
val TealContainer = Color(0xFFD5EFEF)
val OnTealContainer = Color(0xFF063737)
val AmberAccent = Color(0xFFD98218)
val AmberContainer = Color(0xFFFFECD1)
val PaperBackground = Color(0xFFF8F7F4)
val CardSurface = Color(0xFFFFFFFF)
val SoftBorder = Color(0xFFE4E2DC)

private val LightColors = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = TealContainer,
    onPrimaryContainer = OnTealContainer,
    secondary = AmberAccent,
    onSecondary = Color.White,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = Color(0xFF4A2800),
    background = PaperBackground,
    onBackground = Color(0xFF1A1D1D),
    surface = CardSurface,
    onSurface = Color(0xFF1A1D1D),
    surfaceVariant = Color(0xFFECEAE4),
    onSurfaceVariant = Color(0xFF4B5252),
    outline = SoftBorder
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF6CD2D2),
    onPrimary = Color(0xFF003737),
    primaryContainer = Color(0xFF0A4747),
    onPrimaryContainer = Color(0xFFD5EFEF),
    secondary = Color(0xFFF4B259),
    onSecondary = Color(0xFF412400),
    background = Color(0xFF121616),
    onBackground = Color(0xFFE8ECEC),
    surface = Color(0xFF1A2020),
    onSurface = Color(0xFFE8ECEC),
    surfaceVariant = Color(0xFF252D2D),
    onSurfaceVariant = Color(0xFFB3BEBE)
)

@Composable
fun LexiMemoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
