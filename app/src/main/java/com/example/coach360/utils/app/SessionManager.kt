package com.example.coach360.utils.app

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

//يتحكم في تسجيل الدخول, لو خش شخص ثاني في نفس الحساب
object SessionManager {
    private val _isSessionExpired = MutableStateFlow(false)
    val isSessionExpired = _isSessionExpired.asStateFlow()

    private var sessionListener: ValueEventListener? = null
    private var sessionRef: DatabaseReference? = null

    fun listenForSessionChanges(userStore: UserStore) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        Log.d("SessionManager", "Starting listener for uid: $uid")

        sessionRef?.let { ref -> sessionListener?.let { ref.removeEventListener(it) } }

        sessionRef = FirebaseDatabase.getInstance().getReference("users/$uid/sessionId")
        sessionListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val cloudSessionId = snapshot.getValue(String::class.java) ?: return
                Log.d("SessionManager", "RTDB fired! cloudSessionId: $cloudSessionId")

                CoroutineScope(Dispatchers.IO).launch {
                    val localSessionId = userStore.userFlow.first().sessionId
                    Log.d("SessionManager", "localSessionId: $localSessionId")
                    Log.d("SessionManager", "Match: ${cloudSessionId == localSessionId}")

                    if (localSessionId.isNotEmpty() && cloudSessionId != localSessionId) {
                        Log.d("SessionManager", "MISMATCH DETECTED — triggering kick!")
                        _isSessionExpired.value = true
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {
                Log.e("SessionManager", "Listener cancelled: ${error.message}")
            }
        }
        sessionRef!!.addValueEventListener(sessionListener!!)
        Log.d("SessionManager", "Listener attached to: users/$uid/sessionId")
    }

    fun reset() {
        _isSessionExpired.value = false
        sessionRef?.let { ref -> sessionListener?.let { ref.removeEventListener(it) } }
        sessionListener = null
        sessionRef = null
    }
}
