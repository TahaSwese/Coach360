package com.example.coach360.ui.body

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import com.example.coach360.ui.components.AiWorkoutPlannerScreen

class AiWorkoutPlannerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AiWorkoutPlannerScreen(onBack = { finish() })
            }
        }
    }
}