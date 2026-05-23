package com.example.coach360.ui.settings

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.widget.Toast
import com.example.coach360.base.BaseActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.coach360.R
import com.example.coach360.ui.auth.AuthActivity
import com.example.coach360.ui.components.AppTopBar
import com.example.coach360.ui.components.Tajawal
import com.example.coach360.ui.components.Poppins
import com.example.coach360.utils.app.UserData
import com.example.coach360.utils.app.UserStore
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.File

class SettingsActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val userStore = UserStore(this)
        @Suppress("DEPRECATION")
        setContent {
            MaterialTheme {
                SettingsScreen(
                    onBack = {
                        finish()
                        overridePendingTransition(R.anim.stay_still, R.anim.slide_out_right)
                    },
                    onProfileClick = {
                        startActivity(Intent(this, EditProfileActivity::class.java))
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    },
                    onNotificationClick = {
                        startActivity(Intent(this, NotificationsActivity::class.java))
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    },
                    onSignOutClick = { onFailure ->
                        val auth = FirebaseAuth.getInstance()
                        val uid = auth.currentUser?.uid

                        val signOutAction = {
                            lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                try {
                                    // 1. Start the sync process asynchronously
                                    val syncJob = async {
                                        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                                            .waitForPendingWrites()
                                            .await()
                                    }

                                    // 2. The "Watchdog": Monitor connection while syncing
                                    while (syncJob.isActive) {
                                        if (!isInternetAvailable(this@SettingsActivity)) {
                                            // If internet drops completely, cancel the sync immediately
                                            syncJob.cancel(
                                                java.util.concurrent.CancellationException(
                                                    "Connection lost"
                                                )
                                            )
                                            break
                                        }
                                        delay(1000) // Check every 1 second
                                    }

                                    // 3. Wait for the sync to complete.
                                    // If the Watchdog canceled it, this will throw an exception and jump to catch block.
                                    syncJob.await()

                                    // ==========================================
                                    // SUCCESS: Data is safely in the cloud
                                    // ==========================================

                                    val db =
                                        com.example.coach360.database.AppDatabase.getDatabase(this@SettingsActivity)
                                    val sqliteDb = db.openHelper.writableDatabase
                                    sqliteDb.execSQL("DELETE FROM daily_logs")
                                    sqliteDb.execSQL("DELETE FROM food_logs")
                                    sqliteDb.execSQL("DELETE FROM favorite_exercises")
                                    sqliteDb.execSQL("DELETE FROM chef_archives")
                                    sqliteDb.execSQL("DELETE FROM progress_photos")
                                    sqliteDb.execSQL("UPDATE foods SET isFavorite = 0")
                                    sqliteDb.execSQL("DELETE FROM foods WHERE isCustom = 1")

                                    // Wipe the ExoPlayer offline video cache!
                                    try {
                                        val videoCacheDir = File(
                                            this@SettingsActivity.cacheDir,
                                            "video_cache"
                                        )
                                        if (videoCacheDir.exists()) {
                                            videoCacheDir.deleteRecursively()
                                        }
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }

                                    userStore.updateUserData { UserData() } // Wipe local memory
                                    auth.signOut() // Sign out

                                    // Navigate to Auth Screen
                                    launch(kotlinx.coroutines.Dispatchers.Main) {
                                        val intent = Intent(
                                            this@SettingsActivity,
                                            AuthActivity::class.java
                                        )
                                        intent.flags =
                                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                        startActivity(intent)
                                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                                        finish()
                                    }

                                } catch (_: Exception) {
                                    // ==========================================
                                    // FAILED / DISCONNECTED: Abort Sign Out
                                    // Local SQLite DB deletion is skipped, so data is saved!
                                    // ==========================================
                                    launch(kotlinx.coroutines.Dispatchers.Main) {
                                        onFailure() // Re-enables the UI and stops the loading spinner
                                        Toast.makeText(
                                            this@SettingsActivity,
                                            "Sync aborted! Connection lost. Your data is safely saved on this device.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            }
                        }

                        if (uid != null) {
                            // Tell RTDB we are offline when we log out
                            com.google.firebase.database.FirebaseDatabase.getInstance()
                                .getReference("status/$uid")
                                .setValue(false)
                                .addOnCompleteListener {
                                    signOutAction()
                                }
                        } else {
                            signOutAction()
                        }
                    }
                )
            }
        }
    }

    @Suppress("DEPRECATION")
    override fun finish() {
        super.finish()
        overridePendingTransition(R.anim.stay_still, R.anim.slide_out_right)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun SettingsScreen(
        onBack: () -> Unit,
        onProfileClick: () -> Unit,
        onNotificationClick: () -> Unit,
        onSignOutClick: (onFailure: () -> Unit) -> Unit // Update parameter to accept callback
    ) {
        val context = LocalContext.current
        var showSignOutDialog by remember { mutableStateOf(false) }
        var showNoInternetDialog by remember { mutableStateOf(false) }
        var isSigningOut by remember { mutableStateOf(false) }

        Scaffold(
            topBar = {
                AppTopBar(title = "Settings", onBack = onBack)
            },
            containerColor = Color(0xFFF8F9FA)
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Text("Account", color = Color.Black, fontSize = 16.sp, fontFamily = Poppins, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                SettingsItem("Your Profile", "Edit Profile", Icons.Default.Person, onProfileClick)
                Spacer(modifier = Modifier.height(16.dp))

                Text("General", color = Color.Black, fontSize = 16.sp, fontFamily = Poppins, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                SettingsItem("Notifications", "Reminders & Alerts", Icons.Default.Notifications, onNotificationClick)
                Spacer(modifier = Modifier.height(10.dp))
                SettingsItem("Languages", "Change App Display Language", Icons.Default.FormatColorText, onClick = { Toast.makeText(context, "Arabic coming soon!", Toast.LENGTH_SHORT).show() })

                Spacer(modifier = Modifier.height(32.dp))

                // SIGN OUT BUTTON
                Button(
                    onClick = { showSignOutDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEBEE)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign Out", tint = Color(0xFFD32F2F))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Sign Out", color = Color(0xFFD32F2F), fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = Poppins)
                }
            }
        }

        // CONFIRMATION DIALOG WITH LOADING
        if (showSignOutDialog) {
            AlertDialog(
                onDismissRequest = { if (!isSigningOut) showSignOutDialog = false },
                title = { Text("Sign Out", fontFamily = Poppins, fontWeight = FontWeight.Bold) },
                text = { Text("Are you sure you want to sign out?", fontFamily = Poppins) },
                confirmButton = {
                    Button(
                        onClick = {
                            if (!isInternetAvailable(context)) {
                                // 1. Hide the sign-out dialog
                                showSignOutDialog = false
                                // 2. Show the no internet dialog
                                showNoInternetDialog = true
                            } else {
                                isSigningOut = true
                                // We pass the callback to reset the UI if it fails!
                                onSignOutClick {
                                    isSigningOut = false
                                    showSignOutDialog = false
                                }
                            }
                        },
                        enabled = !isSigningOut,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                    ) {
                        if (isSigningOut) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Yes", fontFamily = Poppins)
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSignOutDialog = false }, enabled = !isSigningOut) {
                        Text("Cancel", fontFamily = Poppins)
                    }
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            )
        }
        // NO INTERNET DIALOG
        if (showNoInternetDialog) {
            AlertDialog(
                onDismissRequest = { showNoInternetDialog = false },
                title = { Text("لا يوجد اتصال", fontFamily = Tajawal, fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "لا يمكنك تسجيل الخروج\nيجب ان يكون لديك اتصال بالانترنت لتتمكن من تسجيل الخروج وحفظ بياناتك",
                        fontFamily = Tajawal,
                        fontWeight = FontWeight.Bold
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = { showNoInternetDialog = false }
                    ) {
                        Text("موافق", fontFamily = Tajawal, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            )
        }
    }

    @Composable
    fun SettingsItem(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
        Surface(onClick = onClick, shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp, modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE3F2FD))) {
                    Icon(icon, contentDescription = null, tint = Color(0xFF1976D2))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = Poppins)
                    Text(subtitle, fontSize = 12.sp, color = Color.Gray, fontFamily = Poppins)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
            }
        }
    }
    fun isInternetAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false
        return when {
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }
}