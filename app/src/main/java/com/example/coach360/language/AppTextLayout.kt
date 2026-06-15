package com.example.coach360.language

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

@Composable
fun AppTextLayout(content: @Composable () -> Unit) {
    // 1. Detect if we should read Right-To-Left
    val direction = if (LanguageManager.isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    // 2. Force a fixed font scale of 1.0f (disable system font scaling to prevent UI breaking)
    val currentDensity = LocalDensity.current
    val customDensity = Density(
        density = currentDensity.density,
        fontScale = 1.0f
    )

    // 3. Force the entire app layout direction and custom density!
    CompositionLocalProvider(
        LocalLayoutDirection provides direction,
        LocalDensity provides customDensity
    ) {
        MaterialTheme {
            content()
        }
    }
}
