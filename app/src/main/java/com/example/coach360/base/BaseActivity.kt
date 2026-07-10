package com.example.coach360.base

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.coach360.language.AppTextLayout
import com.example.coach360.language.LanguageManager
import com.example.coach360.language.appstrings
import com.example.coach360.theme.ThemeManager
import com.example.coach360.ui.auth.AuthActivity
import com.example.coach360.components.Tajawal
import androidx.lifecycle.lifecycleScope
import com.example.coach360.components.V0Emerald
import com.example.coach360.components.V0TextDark
import com.example.coach360.components.V0TextGray
import com.example.coach360.ui.chat.CallActivity
import com.example.coach360.utils.app.SessionManager
import com.example.coach360.utils.app.UserData
import com.example.coach360.utils.app.UserStore
import com.example.coach360.utils.calls.CallManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

open class BaseActivity : ComponentActivity() {

    private var sessionJob: Job? = null
    private var callSyncJob: Job? = null

    override fun onStart() {
        super.onStart()
        // Listen for incoming calls in foreground to open CallActivity instantly without relying on FCM
        if (this !is CallActivity) {
            callSyncJob = lifecycleScope.launch {
                CallManager.incomingCall.collect { call ->
                    if (call != null && call.status == "ringing") {
                        val intent = Intent(this@BaseActivity, CallActivity::class.java).apply {
                            putExtra("CALLER_NAME", call.callerName)
                            putExtra("CALLER_IMAGE", call.callerImage)
                            putExtra("ROOM_NAME", call.roomName)
                            putExtra("CALLER_ID", call.callerId)
                            putExtra("ACTION", "INCOMING")
                            putExtra("IS_VIDEO_CALL", call.isVideoCall)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }
                        startActivity(intent)
                    }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        callSyncJob?.cancel()
        callSyncJob = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ensure language and theme configurations match the current setting/system settings
        ThemeManager.updateIsDarkMode(this)
        LanguageManager.updateIsArabic()

        // Request Android 13+ Notification Permission
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }
        // Full Screen for all activities
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.statusBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        ThemeManager.updateIsDarkMode(this)
        LanguageManager.updateIsArabic()
    }

    override fun onResume() {
        super.onResume()
        // Start collecting session state on main thread — fires instantly when kicked
        sessionJob = CoroutineScope(Dispatchers.Main).launch {
            SessionManager.isSessionExpired.collect { isExpired ->
                if (isExpired) {
                    showSessionExpiredDialog()
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        sessionJob?.cancel()
        sessionJob = null
    }

    private fun showSessionExpiredDialog() {
        if (isFinishing || isDestroyed) return
        runOnUiThread {
            val composeView = ComposeView(this).apply {
                setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
                setContent {
                    AppTextLayout {
                        Dialog(onDismissRequest = {}) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(0.95f).wrapContentHeight(),
                                    shape = RoundedCornerShape(20.dp),
                                    color = _root_ide_package_.com.example.coach360.components.V0Surface
                                ) {
                                    Column(modifier = Modifier.padding(20.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Default.Lock,
                                                null,
                                                tint = Color.Red,
                                                modifier = Modifier.size(24.dp)
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                appstrings.sessionExpiredTitle,
                                                fontFamily = Tajawal,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 22.sp,
                                                color = V0TextDark
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            appstrings.sessionExpiredMsg,
                                            fontSize = 14.sp,
                                            fontFamily = Tajawal,
                                            color = V0TextGray
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        TextButton(
                                            onClick = {
                                                val auth = FirebaseAuth.getInstance()
                                                val uid = auth.currentUser?.uid
                                                if (uid != null) {
                                                    FirebaseDatabase.getInstance()
                                                        .getReference("users/$uid/fcmToken")
                                                        .removeValue()
                                                }
                                                auth.signOut()
                                                val userStore = UserStore(this@BaseActivity)
                                                CoroutineScope(Dispatchers.IO).launch {
                                                    userStore.updateUserData { UserData() }
                                                }
                                                SessionManager.reset()
                                                val intent = Intent(
                                                    this@BaseActivity,
                                                    AuthActivity::class.java
                                                )
                                                intent.flags =
                                                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                                startActivity(intent)
                                                finish()
                                            },
                                            modifier = Modifier.align(Alignment.Start)
                                        ) {
                                            Text(
                                                appstrings.sessionExpiredOk,
                                                color = V0Emerald,
                                                fontFamily = Tajawal,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            // Add as overlay on top of existing UI — does NOT replace setContent
            window.addContentView(
                composeView,
                android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
        }
    }
}