package com.example.coach360.animation

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.coach360.R
import com.example.coach360.ui.WelcomeOne

class Intro : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.intro)

        // 1. Find the invisible proxy View using its ID
        val clickableAreaProxy = findViewById<View>(R.id.button_click_proxy)

        // 2. Set the on-click listener on that proxy
        clickableAreaProxy.setOnClickListener {
            // This code will only run when the user taps inside the proxy area

            val intent = Intent(this, WelcomeOne::class.java)
            startActivity(intent)
            finish()
        }
    }
}