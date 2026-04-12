package com.example.coach360

import android.app.Application
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import kotlinx.coroutines.*

class Coach360App : Application(), LifecycleEventObserver {

    private var isAppInForeground = false
    private var heartbeatJob: Job? = null
    private val appScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onCreate() {
        super.onCreate()

        val settings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
            .build()
        FirebaseFirestore.getInstance().firestoreSettings = settings

        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        when (event) {
            Lifecycle.Event.ON_START -> {
                isAppInForeground = true
                startHeartbeat()
            }
            Lifecycle.Event.ON_STOP -> {
                isAppInForeground = false
                stopHeartbeat()
            }
            else -> {}
        }
    }

    private fun startHeartbeat() {
        heartbeatJob?.cancel()
        if (isAppInForeground) {
            heartbeatJob = appScope.launch {
                while (isActive) {
                    updateOnlineStatus(true)
                    delay(15000)
                }
            }
        }
    }

    private fun stopHeartbeat() {
        heartbeatJob?.cancel()
        updateOnlineStatus(false)
    }

    private fun updateOnlineStatus(isOnline: Boolean) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val updateData = mapOf(
            "isOnline" to isOnline,
            "lastActive" to System.currentTimeMillis()
        )
        FirebaseFirestore.getInstance().collection("Users").document(uid).update(updateData)
    }
}