package com.example.coach360.ui.auth

import android.content.Intent
import android.os.Bundle
import com.example.coach360.base.BaseActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import com.example.coach360.R
import com.example.coach360.language.AppTextLayout
import com.example.coach360.ui.components.RoleSetupScreen
import com.example.coach360.ui.welcome.WelcomeTwo
import com.example.coach360.utils.app.UserStore
import kotlinx.coroutines.launch
@Suppress("DEPRECATION")
class RoleSetupActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val userStore = UserStore(this)

        setContent {
            AppTextLayout {
                RoleSetupScreen(
                    onSetupComplete = { name, selectedRole ->
                        lifecycleScope.launch {
                            userStore.updateUserData { it.copy(username = name, role = selectedRole) }
                        }
                        val intent = Intent(this@RoleSetupActivity, WelcomeTwo::class.java)
                        startActivity(intent)
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                        finish()
                    }
                )
            }
        }
    }
}