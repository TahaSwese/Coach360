package com.example.coach360.ui

import android.content.Intent  
import android.os.Bundle
import android.widget.Button
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.coach360.R

class WelcomeOne : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.welcome_one)


        val proceedButton = findViewById<Button>(R.id.proceedButton)
        proceedButton.setOnClickListener {
            val intent = Intent(this, WelcomeTwo::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_top, R.anim.slide_out_bottom)
        }

        val leaveButton = findViewById<Button>(R.id.leaveButton)
        leaveButton.setOnClickListener {
            showLeaveConfirmationDialog()
        }

        onBackPressedDispatcher.addCallback(this) {
            showLeaveConfirmationDialog()
        }
    }

    private fun showLeaveConfirmationDialog() {
        AlertDialog.Builder(this, R.style.AnimatedDialog)
            .setMessage("Are you sure you want to leave?")
            .setPositiveButton("Yes") { _, _ ->
                finishAffinity()
            }
            .setNegativeButton("No", null)
            .show()
    }
}
