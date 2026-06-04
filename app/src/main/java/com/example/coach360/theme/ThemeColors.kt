package com.example.coach360.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import com.example.coach360.theme.ThemeManager

object ThemeColors {
    val isDark @Composable get() = ThemeManager.isDarkMode.collectAsState().value

    // --- COLORS ---

    // Backgrounds (Scaffolds, Columns)
    val Background @Composable get() = if (isDark) Color(0xFF121212) else Color(0xFFF8F9FA)

    // Surfaces (Cards, Dialogs, TextFields)
    val Surface @Composable get() = if (isDark) Color(0xFF1E1E1E) else Color.White

    // Primary Text (Titles, Main info)
    val TextPrimary @Composable get() = if (isDark) Color.White else Color.Black

    // Secondary Text (Subtitles, Gray text)
    val TextSecondary @Composable get() = if (isDark) Color(0xFFAAAAAA) else Color.Gray

    // Borders & Dividers
    val Border @Composable get() = if (isDark) Color(0xFF333333) else Color(0xFFE5E7EB)

    // Specific Accent texts (Like DarkGray which needs to be lighter in dark mode)
    val TextDarkGray @Composable get() = if (isDark) Color(0xFFCCCCCC) else Color.DarkGray
}