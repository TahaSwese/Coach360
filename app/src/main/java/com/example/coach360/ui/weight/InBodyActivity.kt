package com.example.coach360.ui.weight

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import com.example.coach360.ui.components.InBodyScreenContent

class InBodyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                InBodyScreenContent(onBack = { finish() })
            }
        }
    }
}