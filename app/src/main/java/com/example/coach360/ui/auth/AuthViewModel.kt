package com.example.coach360.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.coach360.utils.app.CloudSyncManager
import com.example.coach360.utils.app.SessionManager
import com.example.coach360.utils.app.UserStore
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.FileOutputStream

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Authenticated : AuthState()
    object NeedsProfileSetup : AuthState()
    object PasswordResetSent : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val userStore = UserStore(application)

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState = _authState.asStateFlow()

    // --- EMAIL AUTHENTICATION ---
    fun signWithEmail(name: String, email: String, pass: String, isLogin: Boolean) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                if (isLogin) {
                    val result = auth.signInWithEmailAndPassword(email, pass).await()
                    checkIfProfileExists(result.user!!.uid)
                } else {
                    val result = auth.createUserWithEmailAndPassword(email, pass).await()
                    // Save the display name instantly!
                    val profileUpdates = userProfileChangeRequest { displayName = name }
                    result.user?.updateProfile(profileUpdates)?.await()

                    _authState.value = AuthState.NeedsProfileSetup
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.localizedMessage ?: "Authentication Failed")
            }
        }
    }

    // --- GOOGLE AUTHENTICATION ---
    fun signWithGoogle(idToken: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val result = auth.signInWithCredential(credential).await()
                checkIfProfileExists(result.user!!.uid)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.localizedMessage ?: "Google Sign-In Failed")
            }
        }
    }

    // --- PASSWORD RESET ---
    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                auth.sendPasswordResetEmail(email).await()
                _authState.value = AuthState.PasswordResetSent
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.localizedMessage ?: "Failed to send reset email")
            }
        }
    }

    // --- PROFILE SAVING & CHECKING ---
    private suspend fun checkIfProfileExists(uid: String) {
        try {
            val document = firestore.collection("Users").document(uid).get().await()

            if (document.exists() && document.getString("role") != null) {
                val fetchedName = document.getString("name") ?: auth.currentUser?.displayName ?: "User"
                val fetchedRole = document.getString("role") ?: "user"
                val fetchedAge = document.getLong("age")?.toInt() ?: 0
                val fetchedWeight = document.getDouble("weight") ?: 0.0
                val fetchedGoalWeight = document.getDouble("goalWeight") ?: 0.0
                val fetchedHeight = document.getDouble("height") ?: 0.0
                val fetchedGender = document.getString("gender") ?: ""
                val fetchedGoal = document.getString("goal") ?: ""
                val fetchedActivity = document.getString("activityLevel") ?: "Sedentary"
                val fetchedImageUrl = document.getString("profileImageUrl") ?: ""
                val fetchedLastLogDate = document.getString("lastLogDate") ?: ""
                val fetchedCals = document.getLong("consumedCalories")?.toInt() ?: 0
                val fetchedProt = document.getDouble("consumedProtein") ?: 0.0
                val fetchedCarbs = document.getDouble("consumedCarbs") ?: 0.0
                val fetchedFats = document.getDouble("consumedFats") ?: 0.0

                val newSessionId = java.util.UUID.randomUUID().toString()

                var localImagePath = ""
                if (fetchedImageUrl.length > 500) {
                    try {
                        val bytes = android.util.Base64.decode(fetchedImageUrl, android.util.Base64.NO_WRAP)
                        val file = java.io.File(getApplication<Application>().filesDir, "profile_restored.jpg")
                        withContext(Dispatchers.IO) { FileOutputStream(file).use { it.write(bytes) } }
                        localImagePath = file.absolutePath
                    } catch (e: Exception) { e.printStackTrace() }
                } else {
                    localImagePath = fetchedImageUrl
                }

                firestore.collection("Users").document(uid).update(mapOf("isOnline" to true, "sessionId" to newSessionId)).await()
                FirebaseDatabase.getInstance().getReference("users/$uid/sessionId").setValue(newSessionId).await()

                withContext(Dispatchers.IO) { CloudSyncManager.restoreAll(getApplication()) }

                userStore.updateUserData { current ->
                    current.copy(
                        username = fetchedName, role = fetchedRole, age = fetchedAge, weight = fetchedWeight, goalWeight = fetchedGoalWeight,
                        height = fetchedHeight, gender = fetchedGender, goal = fetchedGoal, activityLevel = fetchedActivity,
                        profileImageUri = localImagePath, lastLogDate = fetchedLastLogDate, consumedCalories = fetchedCals,
                        consumedProtein = fetchedProt, consumedCarbs = fetchedCarbs, consumedFats = fetchedFats,
                        isSetupCompleted = true, sessionId = newSessionId
                    )
                }

                SessionManager.reset()
                SessionManager.listenForSessionChanges(userStore)
                _authState.value = AuthState.Authenticated

            } else {
                _authState.value = AuthState.NeedsProfileSetup
            }
        } catch (e: Exception) {
            _authState.value = AuthState.Error("Failed to verify profile: ${e.message}")
        }
    }

    // ... (Keep saveUserProfile exactly the same as it was) ...
    fun saveUserProfile(name: String, role: String, specialty: String, email: String, phone: String, experience: String, bio: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val uid = auth.currentUser?.uid ?: throw Exception("User not logged in")
                val newSessionId = java.util.UUID.randomUUID().toString()
                val userToSave = hashMapOf(
                    "uid" to uid, "name" to name, "role" to role, "email" to email, "phone" to phone,
                    "specialty" to specialty, "experience" to experience, "bio" to bio, "profileImageUrl" to "",
                    "isOnline" to true, "sessionId" to newSessionId, "createdAt" to System.currentTimeMillis()
                )
                firestore.collection("Users").document(uid).set(userToSave).await()
                FirebaseDatabase.getInstance().getReference("users/$uid/sessionId").setValue(newSessionId)
                userStore.updateUserData { it.copy(sessionId = newSessionId) }
                SessionManager.reset()
                SessionManager.listenForSessionChanges(userStore)
                _authState.value = AuthState.Authenticated
                onSuccess()
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.localizedMessage ?: "Failed to save profile")
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}