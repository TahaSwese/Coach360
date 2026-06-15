package com.example.coach360.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit

object ThemeManager {
    private const val PREFS_NAME = "theme_prefs"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_IS_DARK = "is_dark"

    var themeMode by mutableStateOf("system")
        private set

    var isDarkMode by mutableStateOf(false)
        private set

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.contains(KEY_THEME_MODE)) {
            themeMode = prefs.getString(KEY_THEME_MODE, "system") ?: "system"
        } else if (prefs.contains(KEY_IS_DARK)) {
            val wasDark = prefs.getBoolean(KEY_IS_DARK, false)
            themeMode = if (wasDark) "dark" else "light"
        } else {
            themeMode = "system"
        }
        updateIsDarkMode(context)
    }

    fun setThemeMode(context: Context, mode: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(KEY_THEME_MODE, mode) }
        themeMode = mode
        updateIsDarkMode(context)
    }

    fun updateIsDarkMode(context: Context) {
        isDarkMode = when (themeMode) {
            "light" -> false
            "dark" -> true
            else -> { // "system"
                val currentNightMode = context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
                currentNightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES
            }
        }
    }
}