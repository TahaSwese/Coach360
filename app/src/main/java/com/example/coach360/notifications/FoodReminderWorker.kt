package com.example.coach360.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.coach360.R
import com.example.coach360.utils.app.UserStore
import kotlinx.coroutines.flow.first

class FoodReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val userStore = UserStore(applicationContext)
        val userData = userStore.userFlow.first()

        // 1. Check if enabled
        if (!userData.notificationsEnabled) return Result.success()

        val calories = userData.consumedCalories

        // 2. MESSAGE LOGIC
        val messageTemplates = listOf(
            "You have %d calories logged today. Come log some food!",
            "Fuel check! You're at %d kcal. Don't forget to track your latest meal.",
            "Stay on track! Total today: %d calories. Time to update your log!",
            "Hey! You've logged %d kcal so far. Keep your stats accurate!",
            "Goal Check: %d calories recorded. Did you miss a snack? Log it now!",
            "Coach 360 Reminder: Your current intake is %d kcal. Update your diary."
        )

        val randomMessage = messageTemplates.random().format(calories)

        sendNotification("Food Tracker 🍎", randomMessage)

        return Result.success()
    }

    private fun sendNotification(title: String, message: String) {
        val context = applicationContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        }

        val channelId = "food_channel"
        val manager = NotificationManagerCompat.from(context)

        val channel = NotificationChannel(channelId, "Food Reminders", NotificationManager.IMPORTANCE_DEFAULT)
        manager.createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .build()

        try { manager.notify(101, notification) } catch (e: Exception) { e.printStackTrace() }
    }
}