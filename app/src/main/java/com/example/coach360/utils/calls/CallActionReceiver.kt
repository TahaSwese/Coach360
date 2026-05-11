package com.example.coach360.utils.calls

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.coach360.notifications.CallNotificationManager
import com.google.firebase.auth.FirebaseAuth

class CallActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "DECLINE_CALL") {
            val callerId = intent.getStringExtra("CALLER_ID") ?: return
            val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: return

            // Use the newly updated declineCall function
            CallManager.declineCall(callerId = callerId, targetId = myUid)

            // Remove the notification from the screen
            CallNotificationManager.cancelCallNotification(context)
        }
    }
}