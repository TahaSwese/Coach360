package com.example.coach360.utils

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PresenceService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Keep the service alive as long as the app is alive
        return START_NOT_STICKY
    }

    // THIS is the magic function that triggers when the user swipes the app closed!
    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)

        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            // Forcefully update Firestore to Offline instantly
            FirebaseFirestore.getInstance().collection("Users").document(uid)
                .update("isOnline", false)
        }

        // Shut down the service
        stopSelf()
    }
}