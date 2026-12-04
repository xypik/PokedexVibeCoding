package com.seintseintthu.pokedex.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PokedexColors = darkColorScheme(
    primary = Color(0xFF8AB4F8),
    secondary = Color(0xFF9CC9C4),
    background = Color(0xFF10141C),
    surface = Color(0xFF171D27),
    surfaceVariant = Color(0xFF222B38)
)

@Composable
fun PokedexTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = PokedexColors, content = content)
}
