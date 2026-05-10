package com.example.coach360.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object NotificationScheduler {

    fun scheduleFoodReminder(context: Context, isEnabled: Boolean) {
        val workManager = WorkManager.getInstance(context)
        if (isEnabled) {
            val request = PeriodicWorkRequestBuilder<FoodReminderWorker>(4, TimeUnit.HOURS)
                .setInitialDelay(4, TimeUnit.HOURS) // Notification Timer here
                .build()

            workManager.enqueueUniquePeriodicWork("food_work", ExistingPeriodicWorkPolicy.KEEP, request)
        } else {
            workManager.cancelUniqueWork("food_work")
        }
    }

    fun scheduleWeightReminder(context: Context, isEnabled: Boolean, days: Int) {
        val workManager = WorkManager.getInstance(context)
        if (isEnabled && days > 0) {
            val request = PeriodicWorkRequestBuilder<WeightReminderWorker>(days.toLong(), TimeUnit.DAYS)
                .setInitialDelay(days.toLong(), TimeUnit.DAYS)
                .build()

            workManager.enqueueUniquePeriodicWork("weight_work", ExistingPeriodicWorkPolicy.UPDATE, request)
        } else {
            workManager.cancelUniqueWork("weight_work")
        }
    }
                //TEST ONLY FUNCTION--
    fun triggerTestNotification(context: Context, type: String) {
        val workManager = WorkManager.getInstance(context)

        val request = if (type == "FOOD") {
            androidx.work.OneTimeWorkRequestBuilder<FoodReminderWorker>().build()
        } else {
            androidx.work.OneTimeWorkRequestBuilder<WeightReminderWorker>().build()
        }

        workManager.enqueue(request)
    }
}
