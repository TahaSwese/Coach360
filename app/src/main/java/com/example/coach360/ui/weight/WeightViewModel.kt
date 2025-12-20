package com.example.coach360.ui.weight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.coach360.data.weightlog.DailyLogDao
import com.example.coach360.data.weightlog.DailyLogEntity
import com.example.coach360.utils.UserData
import com.example.coach360.utils.UserStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.abs

class WeightViewModel(
    private val userStore: UserStore,
    private val dailyLogDao: DailyLogDao
) : ViewModel() {

    // 1. UI State (Current User Data)
    private val _userState = MutableStateFlow(UserData())
    val userState = _userState.asStateFlow()

    // 2. Events Channel (For Toasts and Celebrations)
    private val _uiEvent = Channel<WeightUiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        // Collect real-time updates from UserStore
        viewModelScope.launch {
            userStore.userFlow.collectLatest {
                _userState.value = it
            }
        }
    }

    // --- ACTIONS ---

    fun setGoalWeight(target: Double) {
        viewModelScope.launch {
            userStore.updateUserData { it.copy(goalWeight = target) }
            _uiEvent.send(WeightUiEvent.ShowToast("Weight Goal set"))
        }
    }

    fun updateCurrentWeight(newWeight: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            // A. Update Preferences (Updates UI immediately)
            userStore.updateUserData { it.copy(weight = newWeight) }

            // B. Log in Database (Save/Update today's history)
            val todayDate = LocalDate.now().toString()
            val existingLog = dailyLogDao.getLogByDate(todayDate)

            if (existingLog != null) {
                // If log exists, ONLY update weight. Keep existing calorie data untouched.
                dailyLogDao.updateLog(existingLog.copy(weight = newWeight))
            } else {
                // --- FIX: STOP DOUBLE COUNTING ---
                // If creating a log purely for weight, set calories/macros to 0.
                // DayCycleManager will handle the calorie summing when you click "End Day".
                val newLog = DailyLogEntity(
                    date = todayDate,
                    weight = newWeight,
                    calories = 0,    // Set to 0
                    protein = 0.0,   // Set to 0
                    carbs = 0.0,     // Set to 0
                    fats = 0.0       // Set to 0
                )
                dailyLogDao.insertLog(newLog)
            }

            // --- C. CORRECTED CELEBRATION LOGIC (Issue 3 Fix included here) ---
            val user = _userState.value
            val targetWeight = user.goalWeight
            val goalType = user.goal

            var isGoalReached = false

            // Ensure we have a valid target before checking
            if (targetWeight > 0.1 && newWeight > 0.1) {
                if (goalType.contains("Lose", ignoreCase = true)) {
                    // Success: Current is LESS than or EQUAL to Target
                    if (newWeight <= targetWeight) isGoalReached = true
                } else if (goalType.contains("Bulk", ignoreCase = true)) {
                    // Success: Current is GREATER than or EQUAL to Target
                    if (newWeight >= targetWeight) isGoalReached = true
                } else {
                    // Maintenance: Match within small margin (0.2kg)
                    if (abs(newWeight - targetWeight) <= 0.2) {
                        isGoalReached = true
                    }
                }
            }

            if (isGoalReached) {
                _uiEvent.send(WeightUiEvent.ShowCelebration)
            }

            _uiEvent.send(WeightUiEvent.ShowToast("Weight updated"))
        }
    }
}

// Sealed Class for Events
sealed class WeightUiEvent {
    data class ShowToast(val message: String) : WeightUiEvent()
    object ShowCelebration : WeightUiEvent()
}

// Boilerplate Factory
class WeightViewModelFactory(
    private val userStore: UserStore,
    private val dailyLogDao: DailyLogDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeightViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WeightViewModel(userStore, dailyLogDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}