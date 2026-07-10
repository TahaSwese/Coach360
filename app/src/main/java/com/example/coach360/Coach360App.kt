package com.example.coach360

import android.app.Application
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.cloudinary.android.MediaManager
import com.example.coach360.language.LanguageManager
import com.example.coach360.theme.ThemeManager
import com.example.coach360.utils.app.SessionManager
import com.example.coach360.utils.app.UserStore
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.database.ValueEventListener
import com.google.firebase.messaging.FirebaseMessaging

class Coach360App : Application(), LifecycleEventObserver {
    private var connectedListener: ValueEventListener? = null
    private var connectedRef: com.google.firebase.database.DatabaseReference? = null

    override fun onCreate() {
        super.onCreate()

        // INITIALIZE APP LANGUAGE
        LanguageManager.init(this)

        // INITIALIZE THEME MODE
        ThemeManager.init(this)

        // INITIALIZE CLOUDINARY
        try {
            val config = mapOf("cloud_name" to "dx4rga1te")
            MediaManager.init(this, config) } catch (_: Exception) {}

        // Configure Firestore Offline Caching
        val settings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
            .build()
        FirebaseFirestore.getInstance().firestoreSettings = settings

        // Attach App Lifecycle Observer
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)

        // Register FCM Token
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            val uid = FirebaseAuth.getInstance().currentUser?.uid
            if (uid != null) {
                FirebaseDatabase.getInstance().getReference("users/$uid/fcmToken").setValue(token)
            }
        }
        // Start listening for session changes as soon as the app starts
        val auth = FirebaseAuth.getInstance()
        if (auth.currentUser != null) {
            SessionManager.listenForSessionChanges(UserStore(this))
        }

        // Listen for authentication changes to instantly set status to online upon login
        auth.addAuthStateListener { firebaseAuth ->
            val uid = firebaseAuth.currentUser?.uid
            if (uid != null) {
                if (ProcessLifecycleOwner.get().lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                    registerOnlineStatusListener(uid)
                }
                // Save FCM Token immediately upon successful login / session recovery
                FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                    FirebaseDatabase.getInstance().getReference("users/$uid/fcmToken").setValue(token)
                }
            } else {
                unregisterOnlineStatusListener(null)
            }
        }
    }

    private fun registerOnlineStatusListener(uid: String) {
        val database = FirebaseDatabase.getInstance()
        val userStatusRef = database.getReference("status/$uid")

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

    private fun unregisterOnlineStatusListener(uid: String?) {
        connectedRef?.let { ref -> connectedListener?.let { ref.removeEventListener(it) } }
        connectedListener = null
        connectedRef = null
        if (uid != null) {
            FirebaseDatabase.getInstance().getReference("status/$uid").setValue(false)
        }
    }

    // This fires every time the app opens or closes
    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        when (event) {
            Lifecycle.Event.ON_START -> {
                if (uid != null) {
                    registerOnlineStatusListener(uid)
                }

                // Session listener only — no checkSessionNow needed anymore
                val auth = FirebaseAuth.getInstance()
                if (auth.currentUser != null) {
                    val userStore = UserStore(this@Coach360App)
                    SessionManager.listenForSessionChanges(userStore)
                }
            }

            Lifecycle.Event.ON_STOP -> {
                unregisterOnlineStatusListener(uid)
            }
            else -> {}
        }
    }
}