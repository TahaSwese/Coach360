package com.example.coach360.utils.calls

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
        //Log.d("CallDebug", "FCM Message Received! Data: ${message.data}")

        if (FirebaseAuth.getInstance().currentUser == null) return

        val type = message.data["type"] ?: "incoming_call"
        val callerNameFallback = message.data["callerName"] ?: "Someone"

        // 1. Handle Chat Messages
        if (type == "chat_message") {
            val chatId = message.data["roomName"] ?: ""
            if (com.example.coach360.ui.chat.ChatScreen.activeChatId == chatId) {
                return
            }
            val senderName = message.data["callerName"] ?: "Someone"
            val senderImage = message.data["callerImage"] ?: ""
            val senderId = message.data["callerId"] ?: ""
            val messageText = message.data["messageText"] ?: ""
            CallNotificationManager.showChatMessageNotification(
                context = this,
                senderName = senderName,
                senderImage = senderImage,
                senderId = senderId,
                messageText = messageText
            )
            return
        }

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
                    val isAppInForeground = androidx.lifecycle.ProcessLifecycleOwner.get().lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.STARTED)
                    if (!isAppInForeground) {
                        if (call != null && call.status == "ringing") {
                            //Log.d("CallDebug", "RTDB Fetched in Background! isVideoCall: ${call.isVideoCall}")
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
                    }
                } else if (type == "missed_call") {
                    val callerId = message.data["callerId"] ?: ""
                    val callerImage = message.data["callerImage"] ?: ""
                    CallNotificationManager.cancelCallNotification(this@CallMessagingService)
                    CallNotificationManager.showMissedCallNotification(this@CallMessagingService, callerNameFallback, callerId, callerImage)
                    sendBroadcast(android.content.Intent("ACTION_KILL_CALL_ACTIVITY"))
                }
            } catch (_: Exception) {
                //Log.e("CallDebug", "Failed to fetch from RTDB in background", e)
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