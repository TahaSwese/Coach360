package com.example.coach360.ui.weight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.coach360.data.weightlog.DailyLogDao
import com.example.coach360.data.weightlog.DailyLogEntity
import com.example.coach360.utils.app.UserData
import com.example.coach360.utils.app.UserStore
import com.example.coach360.language.appstrings
import com.example.coach360.language.LanguageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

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
        viewModelScope.launch(Dispatchers.IO) {
            userStore.updateUserData { it.copy(goalWeight = target) }

            // NEW: Push to Firestore!
            val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
            if (uid != null) {
                com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    .collection("Users").document(uid).update("goalWeight", target)
            }
            val msg = appstrings.getWeightGoalSetMsg(LanguageManager.isArabic)
            _uiEvent.send(WeightUiEvent.ShowToast(msg))
        }
    }

    fun updateCurrentWeight(newWeight: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            userStore.updateUserData { it.copy(weight = newWeight) }

            val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
            val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()

            if (uid != null) {
                // 1. Update Profile Weight
                firestore.collection("Users").document(uid).update("weight", newWeight)
            }

            val todayDate = LocalDate.now().toString()
            val existingLog = dailyLogDao.getLogByDate(todayDate)

            // 2. Update Local DB for the Chart
            val logToSave = if (existingLog != null) {
                val updatedLog = existingLog.copy(weight = newWeight)
                dailyLogDao.updateLog(updatedLog)
                updatedLog
            } else {
                val newLog = DailyLogEntity(date = todayDate, weight = newWeight, calories = 0, protein = 0.0, carbs = 0.0, fats = 0.0)
                dailyLogDao.insertLog(newLog)
                newLog
            }

            // --- 3. NEW: REAL-TIME CLOUD SYNC FOR THE WEIGHT CHART ---
            if (uid != null) {
                firestore.collection("Users").document(uid).collection("DailyLogs").document(todayDate)
                    .set(logToSave, com.google.firebase.firestore.SetOptions.merge())
            }

            val user = _userState.value
            val oldWeight = user.weight
            val targetWeight = user.goalWeight
            var isGoalReached = false

            // Ensure we have valid weights before calculating
            if (targetWeight > 0.1 && newWeight > 0.1 && oldWeight > 0.1) {

                // Scenario 1: They are gaining weight (Bulk)
                if (oldWeight < targetWeight) {
                    if (newWeight >= targetWeight) isGoalReached = true
                }
                // Scenario 2: They are losing weight (Cut)
                else if (oldWeight > targetWeight) {
                    if (newWeight <= targetWeight) isGoalReached = true
                }

            }
            if (isGoalReached) _uiEvent.send(WeightUiEvent.ShowCelebration)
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