package com.example.coach360.notifications

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory.decodeStream
import android.media.AudioAttributes
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import androidx.core.graphics.drawable.IconCompat
import androidx.core.graphics.drawable.IconCompat.createWithBitmap
import com.example.coach360.R
import com.example.coach360.language.LanguageManager
import com.example.coach360.ui.chat.CallActivity
import com.example.coach360.ui.chat.ChatScreen
import com.example.coach360.utils.calls.CallActionReceiver
import java.net.URL

object CallNotificationManager {
    const val CHANNEL_ID = "incoming_calls_channel"
    const val MISSED_CHANNEL_ID = "missed_calls_channel"
    const val CHAT_CHANNEL_ID = "chat_messages_channel"
    const val NOTIFICATION_ID = 1001

    fun getOptimizedImageUrl(url: String): String {
        if (url.contains("cloudinary.com") && url.contains("/image/upload/")) {
            return url.replace("/image/upload/", "/image/upload/w_120,h_120,c_fill,q_auto:low/")
        }
        return url
    }

    @SuppressLint("FullScreenIntentPolicy")
    fun showIncomingCallNotification(
        context: Context, callerName: String, callerImage: String, roomName: String, callerId: String, isVideoCall: Boolean
    ) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // 1. Set up the High Importance Channel (Required for Heads-up notification)
        val ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        val channel = NotificationChannel(CHANNEL_ID, "Incoming Calls", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Rings for incoming calls"
            setSound(ringtoneUri, AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
            enableVibration(true)
        }
        notificationManager.createNotificationChannel(channel)

        val reqCode = System.currentTimeMillis().toInt()

        // Full Screen Intent
        val fullScreenIntent = Intent(context, CallActivity::class.java).apply {
            putExtra("CALLER_NAME", callerName)
            putExtra("CALLER_IMAGE", callerImage)
            putExtra("ROOM_NAME", roomName)
            putExtra("CALLER_ID", callerId)
            putExtra("ACTION", "INCOMING")
            putExtra("IS_VIDEO_CALL", isVideoCall)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(context, reqCode, fullScreenIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        // Answer PendingIntent
        val answerIntent = Intent(context, CallActivity::class.java).apply {
            putExtras(fullScreenIntent)
            putExtra("ACTION", "ANSWER")
        }
        val answerPendingIntent = PendingIntent.getActivity(context, reqCode + 1, answerIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        // Decline PendingIntent
        val declineIntent = Intent(context, CallActionReceiver::class.java).apply {
            putExtra("CALLER_ID", callerId)
            action = "DECLINE_CALL"
        }
        val declinePendingIntent = PendingIntent.getBroadcast(context, reqCode + 2, declineIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        // 2. Download the Image and Use CallStyle for WhatsApp-like UI
        var iconCompat: IconCompat? = null
        if (callerImage.isNotEmpty()) {
            try {
                val optimizedUrl = getOptimizedImageUrl(callerImage)
                val url = URL(optimizedUrl)
                val connection = url.openConnection()
                connection.doInput = true
                connection.connect()
                val bitmap = decodeStream(connection.inputStream)
                if (bitmap != null) {
                    iconCompat = createWithBitmap(bitmap)
                }
            } catch (e: Exception) { e.printStackTrace() }
        }

        val personBuilder = Person.Builder().setName(callerName)
        if (iconCompat != null) {
            personBuilder.setIcon(iconCompat)
        }
        val person = personBuilder.build()
        val callStyle = NotificationCompat.CallStyle.forIncomingCall(person, declinePendingIntent, answerPendingIntent)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_call)
            .setContentTitle(callerName)
            .setContentText(if (isVideoCall) "Incoming video call" else "Incoming voice call")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setStyle(callStyle)
            .setAutoCancel(false)
            .setOngoing(true)
            .setTimeoutAfter(20500L) // OS physically removes the notification after 20.5s

        val notification = builder.build()
        notification.flags = notification.flags or Notification.FLAG_NO_CLEAR or Notification.FLAG_ONGOING_EVENT

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    fun showMissedCallNotification(context: Context, callerName: String, callerId: String = "", callerImage: String = "") {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(MISSED_CHANNEL_ID, "Missed Calls", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "Notifications for missed calls"
        }
        manager.createNotificationChannel(channel)

        val intent = Intent(context, ChatScreen::class.java).apply {
            putExtra("OTHER_USER_UID", callerId)
            putExtra("OTHER_USER_NAME", callerName)
            putExtra("OTHER_USER_IMAGE", callerImage)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val reqCode = System.currentTimeMillis().toInt()
        val pendingIntent = PendingIntent.getActivity(context, reqCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val isAr = LanguageManager.isArabic
        val builder = NotificationCompat.Builder(context, MISSED_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_foreground)
            .setContentTitle(if (isAr) "مكالمة فائتة" else "Missed Call")
            .setContentText(if (isAr) "لديك مكالمة فائتة من $callerName" else "You missed a call from $callerName")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        val notificationId = if (callerId.isNotEmpty()) callerId.hashCode() else System.currentTimeMillis().toInt()

        // 1. Show notification instantly
        manager.notify(notificationId, builder.build())

        // 2. Fetch and set avatar asynchronously in background thread
        if (callerImage.isNotEmpty()) {
            val optimizedUrl = getOptimizedImageUrl(callerImage)
            Thread {
                try {
                    val url = URL(optimizedUrl)
                    val connection = url.openConnection()
                    connection.doInput = true
                    connection.connect()
                    val largeIcon = decodeStream(connection.inputStream)
                    if (largeIcon != null) {
                        builder.setLargeIcon(largeIcon)
                        manager.notify(notificationId, builder.build())
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }.start()
        }
    }

    fun showChatMessageNotification(
        context: Context,
        senderName: String,
        senderImage: String,
        senderId: String,
        messageText: String
    ) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(CHAT_CHANNEL_ID, "Chat Messages", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Notifications for new chat messages"
        }
        manager.createNotificationChannel(channel)

        val intent = Intent(context, ChatScreen::class.java).apply {
            putExtra("OTHER_USER_UID", senderId)
            putExtra("OTHER_USER_NAME", senderName)
            putExtra("OTHER_USER_IMAGE", senderImage)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val reqCode = System.currentTimeMillis().toInt()
        val pendingIntent = PendingIntent.getActivity(context, reqCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val notificationBuilder = NotificationCompat.Builder(context, CHAT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_chat)
            .setContentTitle(senderName)
            .setContentText(messageText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        val notificationId = senderId.hashCode()

        // 1. Show notification instantly
        manager.notify(notificationId, notificationBuilder.build())

        // 2. Fetch and set avatar asynchronously in background thread
        if (senderImage.isNotEmpty()) {
            val optimizedUrl = getOptimizedImageUrl(senderImage)
            Thread {
                try {
                    val url = URL(optimizedUrl)
                    val connection = url.openConnection()
                    connection.doInput = true
                    connection.connect()
                    val largeIcon = decodeStream(connection.inputStream)
                    if (largeIcon != null) {
                        notificationBuilder.setLargeIcon(largeIcon)
                        manager.notify(notificationId, notificationBuilder.build())
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }.start()
        }
    }

    fun cancelCallNotification(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(NOTIFICATION_ID)
    }
}