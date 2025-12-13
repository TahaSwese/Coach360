package com.example.coach360.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

// Updated Data Model with Consumed Macros
data class UserData(
    val username: String = "",
    val age: Int = 0,
    val weight: Double = 0.0,
    val height: Double = 0.0,
    val gender: String = "",
    val goal: String = "", // "Lose Weight", "Bulk Up", "Maintain Weight"
    val isSetupCompleted: Boolean = false,

    // Track Consumed Data (Today's totals)
    val consumedCalories: Int = 0,
    val consumedProtein: Double = 0.0,
    val consumedCarbs: Double = 0.0,
    val consumedFats: Double = 0.0
)

class UserStore(private val context: Context) {
    companion object {
        val USER_DATA_KEY = stringPreferencesKey("user_data_json")
    }

    private val gson = Gson()

    suspend fun updateUserData(updateBlock: (UserData) -> UserData) {
        context.dataStore.edit { preferences ->
            val currentJson = preferences[USER_DATA_KEY] ?: "{}"
            val currentUser = try {
                gson.fromJson(currentJson, UserData::class.java) ?: UserData()
            } catch (e: Exception) { UserData() }

            val newUser = updateBlock(currentUser)
            preferences[USER_DATA_KEY] = gson.toJson(newUser)
        }
    }

    // Function to add food values to existing total
    suspend fun addFoodIntake(calories: Double, protein: Double, carbs: Double, fats: Double) {
        updateUserData { current ->
            current.copy(
                consumedCalories = current.consumedCalories + calories.toInt(),
                consumedProtein = current.consumedProtein + protein,
                consumedCarbs = current.consumedCarbs + carbs,
                consumedFats = current.consumedFats + fats
            )
        }
    }

    // Optional: Reset for a new day
    suspend fun resetDailyStats() {
        updateUserData { it.copy(consumedCalories = 0, consumedProtein = 0.0, consumedCarbs = 0.0, consumedFats = 0.0) }
    }

    val userFlow: Flow<UserData> = context.dataStore.data
        .map { preferences ->
            val jsonString = preferences[USER_DATA_KEY] ?: "{}"
            try {
                gson.fromJson(jsonString, UserData::class.java) ?: UserData()
            } catch (e: Exception) { UserData() }
        }
}