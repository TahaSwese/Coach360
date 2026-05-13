package com.example.coach360.utils.calls

import android.util.Log
import com.example.coach360.notifications.CallNotificationManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class CallMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d("CallDebug", "FCM Message Received! Data: ${message.data}")

        if (FirebaseAuth.getInstance().currentUser == null) return

        val type = message.data["type"] ?: "incoming_call"
        val callerNameFallback = message.data["callerName"] ?: "Someone"

        // Handle cancel instantly
        if (type == "cancel_call") {
            CallNotificationManager.cancelCallNotification(this)
            sendBroadcast(android.content.Intent("ACTION_KILL_CALL_ACTIVITY"))
            return
        }

        val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        // BYPASS VERCEL: Fetch the absolute truth directly from Firebase RTDB!
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                val snapshot = FirebaseDatabase.getInstance().getReference("calls/$myUid").get().await()
                val call = snapshot.getValue(com.example.coach360.data.models.CallModel::class.java)

                if (type == "incoming_call") {
                    if (call != null && call.status == "ringing") {
                        Log.d("CallDebug", "RTDB Fetched in Background! isVideoCall: ${call.isVideoCall}")
                        CallNotificationManager.showIncomingCallNotification(
                            this@CallMessagingService, call.callerName, call.callerImage, call.roomName, call.callerId, call.isVideoCall // <--- 100% ACCURATE TRUTH
                        )
                    } else {
                        // Extreme fallback just in case network is dead
                        val isVideoCall = message.data["isVideoCall"]?.toBoolean() ?: true
                        CallNotificationManager.showIncomingCallNotification(
                            this@CallMessagingService, callerNameFallback, "", message.data["roomName"] ?: "", message.data["callerId"] ?: "", isVideoCall
                        )
                    }
                } else if (type == "missed_call") {
                    CallNotificationManager.cancelCallNotification(this@CallMessagingService)
                    CallNotificationManager.showMissedCallNotification(this@CallMessagingService, callerNameFallback)
                    sendBroadcast(android.content.Intent("ACTION_KILL_CALL_ACTIVITY"))
                }
            } catch (e: Exception) {
                Log.e("CallDebug", "Failed to fetch from RTDB in background", e)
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