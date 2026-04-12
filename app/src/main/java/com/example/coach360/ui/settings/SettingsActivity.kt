package com.example.coach360.ui.settings

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.coach360.ui.components.Poppins
import com.example.coach360.utils.CloudSyncManager
import com.example.coach360.utils.UserData
import com.example.coach360.utils.UserStore
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val userStore = UserStore(this)
        @Suppress("DEPRECATION")

        setContent {
            SettingsScreen(
                onBack = {
                    finish()
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                },
                onProfileClick = {
                    startActivity(Intent(this, EditProfileActivity::class.java))
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                },
                onNotificationClick = {
                    startActivity(Intent(this, NotificationsActivity::class.java))
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                },
                onSignOutClick = {
                    val auth = FirebaseAuth.getInstance()
                    val uid = auth.currentUser?.uid

                    val signOutAction = {
                        lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {

                            // Wipe local DB
                            val db = com.example.coach360.database.AppDatabase.getDatabase(this@SettingsActivity)
                            val sqliteDb = db.openHelper.writableDatabase
                            sqliteDb.execSQL("DELETE FROM daily_logs")
                            sqliteDb.execSQL("DELETE FROM food_logs")
                            sqliteDb.execSQL("DELETE FROM favorite_exercises")
                            sqliteDb.execSQL("DELETE FROM chef_archives")
                            sqliteDb.execSQL("DELETE FROM progress_photos")
                            sqliteDb.execSQL("UPDATE foods SET isFavorite = 0")
                            sqliteDb.execSQL("DELETE FROM foods WHERE isCustom = 1")

                            userStore.updateUserData { UserData() } // Wipe local memory
                            auth.signOut() // Sign out

                            // Navigate to Auth Screen
                            launch(kotlinx.coroutines.Dispatchers.Main) {
                                val intent = Intent(this@SettingsActivity, com.example.coach360.ui.auth.AuthActivity::class.java)
                                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                startActivity(intent)
                                overridePendingTransition(0, 0)
                                finish()
                            }
                        }
                    }

                    if (uid != null) {
                        FirebaseFirestore.getInstance().collection("Users").document(uid)
                            .update("isOnline", false)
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

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun SettingsScreen(
        onBack: () -> Unit,
        onProfileClick: () -> Unit,
        onNotificationClick: () -> Unit,
        onSignOutClick: () -> Unit
    ) {
        val context = LocalContext.current
        var showSignOutDialog by remember { mutableStateOf(false) }
        var isSigningOut by remember { mutableStateOf(false) } // TRACKS LOADING STATE

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Settings", fontFamily = Poppins, fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
            },
            containerColor = Color(0xFFF8F9FA)
        ) { padding ->
            Column(
                modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp)
            ) {
                Text("Account", color = Color.Black, fontSize = 16.sp, fontFamily = Poppins, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 12.dp))
                SettingsItem("Personal Information", "Edit Profile", Icons.Default.Person, onProfileClick)
                Spacer(modifier = Modifier.height(16.dp))

                Text("General", color = Color.Black, fontSize = 16.sp, fontFamily = Poppins, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 12.dp))
                SettingsItem("Notifications", "Reminders & Alerts", Icons.Default.Notifications, onNotificationClick)
                Spacer(modifier = Modifier.height(10.dp))
                SettingsItem("Languages", "Change App Display Language", Icons.Default.FormatColorText, onClick = { Toast.makeText(context, "Arabic coming soon!", Toast.LENGTH_SHORT).show() })

                Spacer(modifier = Modifier.height(32.dp))

                // SIGN OUT BUTTON
                Button(
                    onClick = { showSignOutDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEBEE)),
                    modifier = Modifier.fillMaxWidth().height(60.dp),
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
                            isSigningOut = true // Triggers spinner
                            onSignOutClick()    // Starts background process
                        },
                        enabled = !isSigningOut, // Prevents double-clicking!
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
                    if (!isSigningOut) {
                        TextButton(onClick = { showSignOutDialog = false }) {
                            Text("No", color = Color.Gray, fontFamily = Poppins)
                        }
                    }
                }
            )
        }
    }

    @Composable
    fun SettingsItem(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
        Surface(onClick = onClick, shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth().height(80.dp)) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFE3F2FD))) {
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
}