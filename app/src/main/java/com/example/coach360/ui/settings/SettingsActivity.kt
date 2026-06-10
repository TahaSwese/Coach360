package com.example.coach360.ui.settings

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.example.coach360.base.BaseActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import com.example.coach360.R
import com.example.coach360.language.AppTextLayout
import com.example.coach360.ui.auth.AuthActivity
import com.example.coach360.ui.about.AboutActivity
import com.example.coach360.ui.components.SettingsScreen
import com.example.coach360.ui.components.isInternetAvailable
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
            AppTextLayout {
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
                    onAboutClick = {
                        startActivity(Intent(this, AboutActivity::class.java))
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
                                    // SUCCESS: Data is safely in the cloud
                                    val db =
                                        com.example.coach360.database.AppDatabase.getDatabase(this@SettingsActivity)
                                    val sqliteDb = db.openHelper.writableDatabase
                                    sqliteDb.execSQL("DELETE FROM daily_logs")
                                    sqliteDb.execSQL("DELETE FROM food_logs")
                                    sqliteDb.execSQL("DELETE FROM favorite_exercises")
                                    sqliteDb.execSQL("DELETE FROM chef_archives")
                                    sqliteDb.execSQL("DELETE FROM progress_photos")
                                    sqliteDb.execSQL("DELETE FROM inbody_records")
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
                                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

                                        val options = android.app.ActivityOptions.makeCustomAnimation(
                                            this@SettingsActivity,
                                            R.anim.fade_in,
                                            R.anim.fade_out
                                        )
                                        startActivity(intent, options.toBundle())
                                        finish()
                                    }
                                } catch (_: Exception) {
                                    // FAILED / DISCONNECTED: Abort Sign Out
                                    // Local SQLite DB deletion is skipped, so data is saved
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
                            // Tell RTDB we are offline when we log out and clear the FCM token
                            val rtdb = com.google.firebase.database.FirebaseDatabase.getInstance()
                            rtdb.getReference("status/$uid").setValue(false)
                            rtdb.getReference("users/$uid/fcmToken").removeValue().addOnCompleteListener {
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
}