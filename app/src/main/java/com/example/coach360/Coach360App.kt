package com.example.coach360

import android.app.Application
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.cloudinary.android.MediaManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.database.ValueEventListener

class Coach360App : Application(), LifecycleEventObserver {
    private var connectedListener: ValueEventListener? = null
    private var connectedRef: com.google.firebase.database.DatabaseReference? = null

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

    // This fires every time the app opens or closes
    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val database = FirebaseDatabase.getInstance()
        val userStatusRef = database.getReference("status/$uid")

        when (event) {
            Lifecycle.Event.ON_START -> {
                connectedRef?.let { ref -> connectedListener?.let { ref.removeEventListener(it) } }

                connectedRef = database.getReference(".info/connected")
                connectedListener = object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val connected = snapshot.getValue(Boolean::class.java) ?: false
                        if (connected) {
                            userStatusRef.onDisconnect().setValue(false)
                            userStatusRef.setValue(true)
                        }
                    }
                    override fun onCancelled(error: DatabaseError) {}
                }
                connectedRef!!.addValueEventListener(connectedListener!!)
            }

            Lifecycle.Event.ON_STOP -> {
                // Clean up the listener so it doesn't fire for a stale UID
                connectedRef?.let { ref -> connectedListener?.let { ref.removeEventListener(it) } }
                connectedListener = null
                connectedRef = null
                userStatusRef.setValue(false)
            }
            else -> {}
        }
    }
}