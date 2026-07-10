package com.example.coach360.ui.gyms

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.coach360.R
import com.example.coach360.base.BaseActivity
import com.example.coach360.language.AppTextLayout
import com.example.coach360.components.GymsScreenContent

@Suppress("DEPRECATION")
class GymsActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AppTextLayout {
                GymsScreenContent(onBack = {
                    finish()
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                })
            }
        }
    }
}