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
     * Checks if the day has changed since the last app open.
     * If yes, saves yesterday's pending stats and resets counters for today.
     */
    fun checkAutomaticNewDay(context: Context, userStore: UserStore, dao: DailyLogDao) {
        CoroutineScope(Dispatchers.IO).launch {
            val userData = userStore.userFlow.first()
            val today = LocalDate.now().toString()

            // If we have a log date, and it is NOT today (meaning it's yesterday or older)
            if (userData.lastLogDate.isNotEmpty() && userData.lastLogDate != today) {
                // 1. Archive the pending data to the Old Date
                saveOrAccumulateStats(userData, dao, userData.lastLogDate)

                // 2. Reset Counters for the new day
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
     * Manual "End Day".
     * Saves current numbers to DB (Merging with existing) and resets to 0.
     */
    fun manualEndDay(context: Context, userStore: UserStore, dao: DailyLogDao) {
        CoroutineScope(Dispatchers.IO).launch {
            val userData = userStore.userFlow.first()
            val today = LocalDate.now().toString()

            // 1. Save (Merge) to DB
            saveOrAccumulateStats(userData, dao, today)

            // 2. Reset Counters
            userStore.updateUserData { current ->
                current.copy(
                    consumedCalories = 0,
                    consumedProtein = 0.0,
                    consumedCarbs = 0.0,
                    consumedFats = 0.0,
                    lastLogDate = today
                )
            }

            // 3. BACKUP TO CLOUD IMMEDIATELY
            CloudSyncManager.syncAll(context, userStore)

            CoroutineScope(Dispatchers.Main).launch {
                Toast.makeText(context, "Day Ended. History Saved & Synced!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * Core Logic: Fetches existing log for the specific date and adds current UI stats to it.
     */
    private suspend fun saveOrAccumulateStats(userData: UserData, dao: DailyLogDao, dateString: String) {
        // 1. Fetch what is already in the database
        val existingLog = dao.getLogByDate(dateString)

        // 2. Calculate Totals (Existing DB Value + Current UI Value)
        val newCalories = (existingLog?.calories ?: 0) + userData.consumedCalories
        val newProtein = (existingLog?.protein ?: 0.0) + userData.consumedProtein
        val newCarbs = (existingLog?.carbs ?: 0.0) + userData.consumedCarbs
        val newFats = (existingLog?.fats ?: 0.0) + userData.consumedFats

        // Note: For weight, we typically just take the latest reading (User's current profile weight)
        // instead of summing it.
        val finalWeight = userData.weight

        val mergedLog = DailyLogEntity(
            date = dateString,
            weight = finalWeight,
            calories = newCalories,
            protein = newProtein,
            carbs = newCarbs,
            fats = newFats
        )

        // 3. Upsert
        dao.insertLog(mergedLog)
    }
}