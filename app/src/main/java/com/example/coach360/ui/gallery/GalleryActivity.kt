package com.example.coach360.ui.gallery

import android.os.Bundle
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.example.coach360.R
import com.example.coach360.base.BaseActivity
import com.example.coach360.ui.components.GalleryScreen

class GalleryActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this) {
            finish()
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        setContent {
            MaterialTheme {
                GalleryScreen(onBack = { onBackPressedDispatcher.onBackPressed() })
            }
        }
    }
}