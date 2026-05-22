package com.nammametro.sahaya.core.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = MetroPrimary,
    onPrimary = MetroOnPrimary,
    secondary = MetroSecondary,
    background = MetroBackground,
    surface = MetroSurface,
    onSurface = MetroOnSurface
)

@Composable
fun NammaMetroTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
