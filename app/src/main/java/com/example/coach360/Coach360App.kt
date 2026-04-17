package com.example.coach360

import android.app.Application
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.cloudinary.android.MediaManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings

class Coach360App : Application(), LifecycleEventObserver {

    override fun onCreate() {
        super.onCreate()

        // --- INITIALIZE CLOUDINARY ---
        try {
            val config = mapOf("cloud_name" to "dx4rga1te")
            MediaManager.init(this, config)
        } catch (_: Exception) {
            // Prevents crash if init is called twice accidentally
        }

        // 1. Configure Firestore Offline Caching
        val settings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
            .build()
        FirebaseFirestore.getInstance().firestoreSettings = settings

        // 2. Attach App Lifecycle Observer
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    // THE MAGIC HAPPENS HERE: This fires every time the app opens or closes
    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val database = FirebaseDatabase.getInstance()
        val userStatusRef = database.getReference("status/$uid")

        when (event) {
            Lifecycle.Event.ON_START -> {
                // App is opened!
                // GUARANTEES the offline trigger is attached even if they logged in late!
                userStatusRef.onDisconnect().setValue(false)
                userStatusRef.setValue(true)
            }
            Lifecycle.Event.ON_STOP -> {
                // App is minimized or closed!
                userStatusRef.setValue(false)
            }
            else -> {}
        }
    }
}