package com.example.coach360.utils.calls

import android.util.Log
import com.example.coach360.notifications.CallNotificationManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class CallMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d("CallDebug", "FCM Message Received! Data: ${message.data}")

        if (FirebaseAuth.getInstance().currentUser == null) {
            Log.d("CallDebug", "User is logged out! Ignoring call.")
            return
        }

        val type = message.data["type"]
        val callerName = message.data["callerName"] ?: "Someone"
        val callerImage = message.data["callerImage"] ?: ""
        val roomName = message.data["roomName"] ?: ""
        val callerId = message.data["callerId"] ?: ""
        val isVideoCall = message.data["isVideoCall"]?.toBoolean() ?: true

        when (type) {
            "incoming_call" -> {
                CallNotificationManager.showIncomingCallNotification(
                    this, callerName, callerImage, roomName, callerId, isVideoCall
                )
            }
            "missed_call", "cancel_call" -> {
                // 1. Cancel the ringing tray
                CallNotificationManager.cancelCallNotification(this)

                // 2. Show missed call if applicable
                if (type == "missed_call") {
                    CallNotificationManager.showMissedCallNotification(this, callerName)
                }

                // 3. ADD THIS: Broadcast a powerful signal to kill the CallActivity instantly
                sendBroadcast(android.content.Intent("ACTION_KILL_CALL_ACTIVITY"))
            }
        }
    }

    override fun onNewToken(token: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            FirebaseDatabase.getInstance().getReference("users/$uid/fcmToken").setValue(token)
        }
    }
}