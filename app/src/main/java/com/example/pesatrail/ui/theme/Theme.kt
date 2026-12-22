package com.example.pesatrail.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun PesaTrailTheme(
    darkTheme: Boolean,
    accent: Color,
    secondary: Color,
    tertiary: Color,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) {
        darkColorScheme(
            primary = accent,
            secondary = secondary,
            tertiary = tertiary,
            background = Color(0xFF0C1110),
            surface = Color(0xFF151D1A),
            onPrimary = Color(0xFF0C1110),
            onSecondary = Color(0xFF0C1110),
            onTertiary = Color(0xFF0C1110),
            onBackground = Color(0xFFF4F7F1),
            onSurface = Color(0xFFF4F7F1),
            error = Color(0xFFFF7777)
        )
    } else {
        lightColorScheme(
            primary = accent,
            secondary = secondary,
            tertiary = tertiary,
            background = Color(0xFFF3F5F0),
            surface = Color.White,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onTertiary = Color.White,
            onBackground = Color(0xFF1B241E),
            onSurface = Color(0xFF1B241E),
            error = Color(0xFFB3261E)
        )
    }

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}