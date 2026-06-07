package com.example.coach360.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.example.coach360.base.BaseActivity
import androidx.activity.compose.setContent
import com.example.coach360.R
import com.example.coach360.language.AppTextLayout
import com.example.coach360.ui.components.AuthScreen
import com.example.coach360.ui.dashboard.MainActivity
@Suppress("DEPRECATION")

class AuthActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //Catch the Kickout Intent and show Toast
        if (intent.getBooleanExtra("KICKED_OUT", false)) {
            Toast.makeText(this, "Another log in has been detected\nYou have Been Signed out.", Toast.LENGTH_LONG).show()
        }
        setContent {
            AppTextLayout {
                AuthScreen(
                    onNavigateToProfileSetup = {
                        // We will create RoleSetupActivity in the next step!
                        val intent = Intent(this, RoleSetupActivity::class.java)
                        startActivity(intent)
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                        finish()
                    },
                    onNavigateToMain = {
                        val intent = Intent(this, MainActivity::class.java)
                        startActivity(intent)
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                        finishAffinity() // Prevents the user from pressing 'Back' to return to Login
                    }
                )
            }
        }
    }
}