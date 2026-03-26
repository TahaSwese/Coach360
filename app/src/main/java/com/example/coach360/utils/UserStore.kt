package com.example.coach360.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

data class UserData(
    val username: String = "",
    val role: String = "user",
    val age: Int = 0,
    val weight: Double = 0.0,
    val height: Double = 0.0,
    val gender: String = "",
    val activityLevel: String = "Sedentary",
    val goal: String = "",
    val targetWeight: Double = 0.0,
    val isSetupCompleted: Boolean = false,
    val consumedCalories: Int = 0,
    val consumedProtein: Double = 0.0,
    val consumedCarbs: Double = 0.0,
    val consumedFats: Double = 0.0,
    val goalWeight: Double = 0.0,
    val lastLogDate: String = "",
    val profileImageUri: String = "",
    val chefDraft: String = "",
    val notificationsEnabled: Boolean = false,
    val weightReminderEnabled: Boolean = false,
    val weightReminderFreq: Int = 3
)

class UserStore(private val context: Context) {
    companion object {
        val USER_DATA_KEY = stringPreferencesKey("user_data_json")
        val HAS_SHOWN_FOOD_WELCOME_POPUP = booleanPreferencesKey("has_shown_food_welcome_popup")
    }
    private val gson = Gson()
    /**
     * Updates the UserData object stored in DataStore.
     * The updateBlock provides the current UserData and expects a modified one in return.
     */
    suspend fun updateUserData(updateBlock: (UserData) -> UserData) {
        context.dataStore.edit { preferences ->
            val currentJson = preferences[USER_DATA_KEY] ?: "{}"
            val currentUser = try {
                gson.fromJson(currentJson, UserData::class.java) ?: UserData()
            } catch (_: Exception) {
                UserData()
            }

            val newUser = updateBlock(currentUser)
            preferences[USER_DATA_KEY] = gson.toJson(newUser)
        }
    }
    /**
     * Flow to observe changes in the UserData.
     * Emits the latest UserData object whenever it changes.
     */
    val userFlow: Flow<UserData> = context.dataStore.data
        .map { preferences ->
            val jsonString = preferences[USER_DATA_KEY] ?: "{}"
            try {
                gson.fromJson(jsonString, UserData::class.java) ?: UserData()
            } catch (_: Exception) {
                UserData()
            }
        }
    /**
     * Flow to observe whether the food search welcome popup has been shown.
     * Emits true if shown, false otherwise (or if not set yet).
     */
    val hasShownFoodWelcomePopup: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[HAS_SHOWN_FOOD_WELCOME_POPUP] ?: false // Default to false if not set
        }
    /**
     * Sets the state of the food search welcome popup flag in DataStore.
     */
    suspend fun setHasShownFoodWelcomePopup(hasShown: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[HAS_SHOWN_FOOD_WELCOME_POPUP] = hasShown
        }
    }
}