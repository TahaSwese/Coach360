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

class WeightReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val userStore = UserStore(applicationContext)
        val userData = userStore.userFlow.first()

        if (!userData.weightReminderEnabled) return Result.success()

        sendNotification("Weight Check ⚖️💪", "The Weighing day has arrived! Come weigh yourself.")
        return Result.success()
    }

    private fun sendNotification(title: String, message: String) {
        val context = applicationContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        }

        val channelId = "weight_channel"
        val manager = NotificationManagerCompat.from(context)
        val channel = NotificationChannel(channelId, "Weight Reminders", NotificationManager.IMPORTANCE_DEFAULT)
        manager.createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(message)
            .build()

        try { manager.notify(202, notification) } catch (_: Exception) {}
    }
}