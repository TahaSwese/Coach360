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
            val todayStr = LocalDate.now().toString()
            val todayDate = LocalDate.now()

            if (userData.lastLogDate.isNotEmpty()) {
                try {
                    val savedCloudDate = LocalDate.parse(userData.lastLogDate)

                    if (savedCloudDate.isBefore(todayDate)) {
                        // GENUINE NEW DAY! (Your local time has officially surpassed the Cloud time)
                        saveOrAccumulateStats(userData, dao, userData.lastLogDate)

                        userStore.updateUserData { current ->
                            current.copy(
                                consumedCalories = 0,
                                consumedProtein = 0.0,
                                consumedCarbs = 0.0,
                                consumedFats = 0.0,
                                lastLogDate = todayStr
                            )
                        }
                        syncDayResetToCloud(todayStr)

                    } else if (savedCloudDate.isAfter(todayDate)) {
                        // TIMEZONE DIFFERENCE! (e.g., Emulator is in the past, Phone/Cloud is in the future)
                        // DO ABSOLUTELY NOTHING.
                        // We trust the Cloud's future date over the emulator's past date.
                    }
                    // If savedCloudDate == todayDate, it also does nothing (Same day, keep eating!)

                } catch (_: Exception) { }
            } else {
                // First run initialization
                userStore.updateUserData { it.copy(lastLogDate = todayStr) }

                val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
                if (uid != null) {
                    com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        .collection("Users").document(uid).update("lastLogDate", todayStr)
                }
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
            syncDayResetToCloud(today)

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

        val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("Users").document(uid).collection("DailyLogs").document(dateString)
                .set(mergedLog, com.google.firebase.firestore.SetOptions.merge())
        }
    }
    /**
     * Saves Reset day to the cloud
     */

    private fun syncDayResetToCloud(today: String) {
        val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("Users").document(uid)
                .update(
                    mapOf(
                        "consumedCalories" to 0,
                        "consumedProtein" to 0.0,
                        "consumedCarbs" to 0.0,
                        "consumedFats" to 0.0,
                        "lastLogDate" to today
                    )
                )
        }
    }
}