package com.example.coach360.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object ThemeColors {

    val isDark: Boolean
        get() = ThemeManager.isDarkMode
    @Composable
    private fun getSmartColor(light: Color, dark: Color): Color {
        return animateColorAsState(
            targetValue = if (ThemeManager.isDarkMode) dark else light,
            animationSpec = tween(150),
            label = "ThemeColorTransition"
        ).value
    }

    // Backgrounds (Scaffolds, Columns)
    val Background @Composable get() = getSmartColor(light = Color(0xFFF8F9FA), dark = Color(0xFF121212))

    // Surfaces (Cards, Dialogs, TextFields)
    val Surface @Composable get() = getSmartColor(light = Color.White, dark = Color(0xFF1C1C1C))

    // Primary Text (Titles, Main info)
    val TextPrimary @Composable get() = getSmartColor(light = Color.Black, dark = Color.White)

    // Secondary Text (Subtitles, Gray text)
    val TextSecondary @Composable get() = getSmartColor(light = Color.Gray, dark = Color(0xFFDCDCDC))

    // Borders & Dividers
    val Border @Composable get() = getSmartColor(light = Color(0xFFE5E7EB), dark = Color(0xFF333333))

    // Specific
    val TextDarkGray @Composable get() = getSmartColor(light = Color.DarkGray, dark = Color(0xFFCCCCCC))

    val SettingIcons @Composable get() = getSmartColor(light = Color(0xFF1976D2), dark = Color(0xFF00396C))

    val Custom @Composable get() = getSmartColor(light = Color(0xFFDCDCDC), dark = Color(0xFF8F8F8F))
}