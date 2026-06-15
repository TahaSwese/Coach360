package com.example.coach360.language

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit

object LanguageManager {
    private const val PREFS_NAME = "lang_prefs"
    private const val KEY_LANG_MODE = "lang_mode"
    private const val KEY_IS_ARABIC = "is_arabic"

    // Lightning-fast Compose State
    var langMode by mutableStateOf("system")
        private set

    var isArabic by mutableStateOf(false)
        private set

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.contains(KEY_LANG_MODE)) {
            langMode = prefs.getString(KEY_LANG_MODE, "system") ?: "system"
        } else if (prefs.contains(KEY_IS_ARABIC)) {
            val wasArabic = prefs.getBoolean(KEY_IS_ARABIC, false)
            langMode = if (wasArabic) "ar" else "en"
        } else {
            langMode = "system"
        }
        updateIsArabic()
    }

    fun setLanguageMode(context: Context, mode: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(KEY_LANG_MODE, mode) }
        langMode = mode
        updateIsArabic()
    }

    fun updateIsArabic() {
        isArabic = when (langMode) {
            "en" -> false
            "ar" -> true
            else -> { // "system"
                val systemLocale = android.content.res.Resources.getSystem().configuration.locales.get(0)
                systemLocale.language.startsWith("ar")
            }
        }
    }
}
