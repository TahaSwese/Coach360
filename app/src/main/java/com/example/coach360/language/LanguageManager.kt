package com.example.coach360.language

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit

object LanguageManager {
    private const val PREFS_NAME = "lang_prefs"
    private const val KEY_IS_ARABIC = "is_arabic"

    // Lightning-fast Compose State
    var isArabic by mutableStateOf(false)
        private set

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        isArabic = prefs.getBoolean(KEY_IS_ARABIC, false) // Default to English
    }

    fun toggleLanguage(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val newLang = !isArabic
        prefs.edit { putBoolean(KEY_IS_ARABIC, newLang) }
        isArabic = newLang
    }
}
