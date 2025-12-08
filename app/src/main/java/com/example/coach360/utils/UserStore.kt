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

// 2. The User Data Model (What we want to save)
data class UserData(
    val username: String = "",
    val age: Int = 0,
    val weight: Double = 0.0,    val height: Double = 0.0,
    val gender: String = "",
    val goal: String = "",
    val isSetupCompleted: Boolean = false
)

// 3. The Manager Class
class UserStore(private val context: Context) {
    companion object {
        val USER_DATA_KEY = stringPreferencesKey("user_data_json")
    }

    private val gson = Gson()

    // Save or Update User Data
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

    // Read User Data
    val userFlow: Flow<UserData> = context.dataStore.data
        .map { preferences ->
            val jsonString = preferences[USER_DATA_KEY] ?: "{}"
            try {
                gson.fromJson(jsonString, UserData::class.java) ?: UserData()
            } catch (e: Exception) { UserData() }
        }
}