package com.example.coach360.utils

import android.content.Context
import android.widget.Toast
import com.example.coach360.data.weightlog.DailyLogDao
import com.example.coach360.data.weightlog.DailyLogEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

object DayCycleManager {

    /**
     * Call this when the app starts (MainActivity).
     * Checks if the date has changed. If "Auto Reset" is implied/wanted,
     * it archives yesterday's data and resets counters.
     */
    fun checkAutomaticNewDay(context: Context, userStore: UserStore, dao: DailyLogDao) {
        CoroutineScope(Dispatchers.IO).launch {
            val userData = userStore.userFlow.first()
            val today = LocalDate.now().toString()

            // If we have a last log date, and it's not today, we might need to archive
            if (userData.lastLogDate.isNotEmpty() && userData.lastLogDate != today) {
                // Archive the previous session (Yesterday)
                // Note: This logic assumes we save the "State" of the app as it was left
                archiveCurrentStats(userData, dao, userData.lastLogDate)

                // Reset counters for today
                userStore.updateUserData { current ->
                    current.copy(
                        consumedCalories = 0,
                        consumedProtein = 0.0,
                        consumedCarbs = 0.0,
                        consumedFats = 0.0,
                        lastLogDate = today
                    )
                }
            } else if (userData.lastLogDate.isEmpty()) {
                // First run initialization
                userStore.updateUserData { it.copy(lastLogDate = today) }
            }
        }
    }

    /**
     * Manual "End Day". Saves current numbers to DB and resets to 0.
     */
    fun manualEndDay(context: Context, userStore: UserStore, dao: DailyLogDao) {
        CoroutineScope(Dispatchers.IO).launch {
            val userData = userStore.userFlow.first()
            val today = LocalDate.now().toString()

            // 1. Save to DB
            archiveCurrentStats(userData, dao, today)

            // 2. Reset Counters
            userStore.updateUserData { current ->
                current.copy(
                    consumedCalories = 0,
                    consumedProtein = 0.0,
                    consumedCarbs = 0.0,
                    consumedFats = 0.0,
                    lastLogDate = today // Ensure date is synced
                )
            }

            CoroutineScope(Dispatchers.Main).launch {
                Toast.makeText(context, "Day Ended. Counters Reset!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun archiveCurrentStats(userData: UserData, dao: DailyLogDao, dateString: String) {
        // Create Log Entity
        val log = DailyLogEntity(
            date = dateString,
            weight = userData.weight,
            calories = userData.consumedCalories,
            protein = userData.consumedProtein,
            carbs = userData.consumedCarbs,
            fats = userData.consumedFats
        )
        // Upsert (Insert or Update if exists)
        dao.insertLog(log)
    }
}