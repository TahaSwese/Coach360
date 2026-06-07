package com.example.coach360.language

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

@Composable
fun AppTextLayout(content: @Composable () -> Unit) {
    // 1. Detect if we should read Right-To-Left
    val direction = if (LanguageManager.isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    // 2. Force the entire app to flip its physics based on the language!
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        MaterialTheme {
            content()
        }
    }
}
