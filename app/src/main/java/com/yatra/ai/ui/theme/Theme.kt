package com.yatra.ai.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Color(0xFF174C3C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE8D5),
    onPrimaryContainer = Color(0xFF102F24),
    secondary = Color(0xFF795548),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF4C95D),
    onSecondaryContainer = Color(0xFF3A2804),
    tertiary = Color(0xFF795548),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE88848),
    onTertiaryContainer = Color(0xFF1D3011),
    background = Color(0xFFF7F4E9),
    onBackground = Color(0xFF19332B),
    surface = Color(0xFFF7F4E9),
    onSurface = Color(0xFF19332B),
    surfaceVariant = Color(0xFFE1E9DE),
    onSurfaceVariant = Color(0xFF414A42),
    outline = Color(0xFF73966B),
    surfaceContainer = Color(0xFFEEEFE6),
    surfaceContainerHighest = Color(0xFFDCE8D5)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF83C99A),
    onPrimary = Color(0xFF063827),
    primaryContainer = Color(0xFF19513D),
    onPrimaryContainer = Color(0xFFADF2D1),
    secondary = Color(0xFFF4CE72),
    onSecondary = Color(0xFF402B00),
    secondaryContainer = Color(0xFF5C4105),
    onSecondaryContainer = Color(0xFFF4C95D),
    tertiary = Color(0xFF91B9D4),
    onTertiary = Color(0xFF293817),
    tertiaryContainer = Color(0xFF40512E),
    onTertiaryContainer = Color(0xFFD8EAC0),
    background = Color(0xFF0C1D19),
    onBackground = Color(0xFFE7F1E8),
    surface = Color(0xFF142E27),
    onSurface = Color(0xFFE7F1E8),
    surfaceVariant = Color(0xFF3F4A41),
    onSurfaceVariant = Color(0xFFC0CCC0),
    outline = Color(0xFF89958A),
    surfaceContainer = Color(0xFF142E27),
    surfaceContainerHighest = Color(0xFF303A32)
)

private val YatraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun YatraAITheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = YatraTypography,
        shapes = YatraShapes,
        content = content
    )
}
