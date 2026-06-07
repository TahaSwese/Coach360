package com.example.coach360.ui.body

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.coach360.language.AppTextLayout
import com.example.coach360.ui.components.AiWorkoutPlannerScreen

class AiWorkoutPlannerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTextLayout {
                AiWorkoutPlannerScreen(onBack = { finish() })
            }
        }
    }
}