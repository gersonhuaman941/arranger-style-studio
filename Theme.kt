package com.gerson.arrangerstylestudio.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StudioColors = darkColorScheme(
    primary = Color(0xFF19D5E5),
    onPrimary = Color(0xFF00232A),
    secondary = Color(0xFF8CA9C5),
    background = Color(0xFF07111F),
    surface = Color(0xFF101D2D),
    surfaceVariant = Color(0xFF1B2B40),
    onBackground = Color(0xFFF2F6FC),
    onSurface = Color(0xFFF2F6FC),
    onSurfaceVariant = Color(0xFFB7C5D5)
)

@Composable
fun ArrangerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = StudioColors, content = content)
}
