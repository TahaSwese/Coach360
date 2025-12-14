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
                dailyLogDao.updateLog(existingLog.copy(weight = newWeight))
            } else {
                // If this is the first weigh-in of the day, sync macros too
                val newLog = DailyLogEntity(
                    date = todayDate,
                    weight = newWeight,
                    calories = _userState.value.consumedCalories,
                    protein = _userState.value.consumedProtein,
                    carbs = _userState.value.consumedCarbs,
                    fats = _userState.value.consumedFats
                )
                dailyLogDao.insertLog(newLog)
            }

            // --- C. CORRECTED CELEBRATION LOGIC ---
            // Get values from the current state (before the update, we just want the Goal info)
            val targetWeight = _userState.value.goalWeight
            // Safely get goal type, default to maintenance if empty
            val goalType = _userState.value.goal

            var isGoalReached = false

            // Only check logic if a goal is actually set (greater than 0)
            if (targetWeight > 0.1) {
                if (goalType.contains("Lose", ignoreCase = true)) {
                    // Success: Current <= Target
                    if (newWeight <= targetWeight) {
                        isGoalReached = true
                    }
                } else if (goalType.contains("Bulk", ignoreCase = true)) {
                    // Success: Current >= Target
                    if (newWeight >= targetWeight) {
                        isGoalReached = true
                    }
                } else {
                    // Maintenance/Other: Exact Match (+/- 0.1 tolerance)
                    if (abs(newWeight - targetWeight) < 0.1) {
                        isGoalReached = true
                    }
                }
            }

            // 1. If Reached, Trigger Fireworks
            if (isGoalReached) {
                _uiEvent.send(WeightUiEvent.ShowCelebration)
            }

            // 2. Always show Confirmation Toast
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