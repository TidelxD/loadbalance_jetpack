package com.example.loadbalancing.presentation.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AcademicColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF0F3D73),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = Color(0xFF0B2748),
    secondary = Color(0xFF2F6F5E),
    onSecondary = Color.White,
    background = Color(0xFFF6F8FB),
    onBackground = Color(0xFF172033),
    surface = Color.White,
    onSurface = Color(0xFF172033),
    surfaceVariant = Color(0xFFE7ECF3),
    onSurfaceVariant = Color(0xFF445064),
    outline = Color(0xFFC7D0DD)
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AcademicColorScheme,
        content = content
    )
}
