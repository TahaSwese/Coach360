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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.coach360.ui.auth.AuthActivity
import com.example.coach360.ui.components.Tajawal
import com.example.coach360.ui.components.V0Emerald
import com.example.coach360.utils.app.SessionManager
import com.example.coach360.utils.app.UserData
import com.example.coach360.utils.app.UserStore
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

//يورث للتطبيق كامل
open class BaseActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // HIDE STATUS BAR ACROSS THE ENTIRE APP
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.statusBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
    @Composable
    fun SessionExpiredHandler() {
        val isExpired by SessionManager.isSessionExpired.collectAsState()
        if (isExpired) {
            MaterialTheme {
                Dialog(onDismissRequest = {}) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth(0.95f)
                                .wrapContentHeight(),
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Lock, null, tint = Color.Red, modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("انتهت صلاحية الجلسة", fontFamily = Tajawal, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("تم رصد عملية تسجيل دخول اخرى", fontFamily = Tajawal, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                TextButton(
                                    onClick = {
                                        val auth = FirebaseAuth.getInstance()
                                        val uid = auth.currentUser?.uid
                                        if (uid != null) {
                                            com.google.firebase.database.FirebaseDatabase.getInstance()
                                                .getReference("users/$uid/fcmToken").removeValue()
                                        }
                                        auth.signOut()

                                        val userStore = UserStore(this@BaseActivity)
                                        CoroutineScope(Dispatchers.IO).launch {
                                            userStore.updateUserData { UserData() }
                                        }

                                        SessionManager.reset()

                                        val intent = Intent(this@BaseActivity, AuthActivity::class.java)
                                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                        startActivity(intent)
                                        finish()
                                    },
                                    modifier = Modifier.align(Alignment.Start)
                                ) {
                                    Text("موافق", color = V0Emerald, fontFamily = Tajawal, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}