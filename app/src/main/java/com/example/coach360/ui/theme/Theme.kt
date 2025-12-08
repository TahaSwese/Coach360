package com.example.coach360.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Define simple colors matching your previous XML
val BluePrimary = Color(0xFF1976D2)
val White = Color(0xFFFFFFFF)
val Black = Color(0xFF000000)


private val LightColorScheme = lightColorScheme(
    primary = BluePrimary,
    onPrimary = White,
    secondary = Color(0xFF03DAC5),
    surface = White,
    background = Color(0xFFF2F6F7) // Light gray/blue bg like your drawable
)

private val DarkColorScheme = darkColorScheme(
    primary = BluePrimary,
    onPrimary = White,
    background = Color(0xFF121212)
)

@Composable
fun Coach360Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            // This makes the top status bar (battery, wifi) blend in
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(), // Standard Font settings
        content = content
    )
}