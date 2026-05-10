package com.example.coach360.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.coach360.data.models.CallModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object CallManager {
    private val _incomingCall = MutableStateFlow<CallModel?>(null)
    val incomingCall = _incomingCall.asStateFlow()

    private val _activeCall = MutableStateFlow<CallModel?>(null)
    val activeCall = _activeCall.asStateFlow()

    var activeToken: String? = null
    private var isListening = false
    private var ringingTimerJob: Job? = null

    fun isInternetAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val activeNetwork = cm.getNetworkCapabilities(network) ?: return false
        return activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
    }

    fun listenForCalls() {
        if (isListening) return
        val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val rtdb = FirebaseDatabase.getInstance().getReference("calls/$currentUid")

        rtdb.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val call = snapshot.getValue(CallModel::class.java)
                if (call == null) {
                    _incomingCall.value = null
                    _activeCall.value = null
                    ringingTimerJob?.cancel()
                    return
                }

                when (call.status) {
                    "ringing" -> if (call.targetId == currentUid) _incomingCall.value = call
                    "calling", "answered", "declined" -> {
                        ringingTimerJob?.cancel() // Stop timeout
                        _incomingCall.value = null
                        _activeCall.value = call // Pass "declined" state to the UI!
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
        isListening = true
    }

    fun startCall(targetUid: String, targetName: String, myName: String, myImage: String = "") {
        val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val rtdb = FirebaseDatabase.getInstance()
        val roomName = "room_${if (myUid < targetUid) "${myUid}_$targetUid" else "${targetUid}_$myUid"}"

        val callData = CallModel(
            callerId = myUid,
            callerName = myName,
            callerImage = myImage, // Sends image to receiver
            targetId = targetUid,
            targetName = targetName,
            roomName = roomName,
            status = "ringing"
        )
        rtdb.getReference("calls/$targetUid").setValue(callData)
        rtdb.getReference("calls/$myUid").setValue(callData.copy(status = "calling"))

        ringingTimerJob?.cancel()
        ringingTimerJob = CoroutineScope(Dispatchers.IO).launch {
            delay(15000) // 15 Seconds auto hang up
            val currentStatus = _activeCall.value?.status ?: _incomingCall.value?.status
            if (currentStatus == "calling" || currentStatus == "ringing") endCall()
        }
    }

    fun acceptCall(call: CallModel) {
        ringingTimerJob?.cancel()
        val rtdb = FirebaseDatabase.getInstance()
        val answeredCall = call.copy(status = "answered", startTime = System.currentTimeMillis())
        rtdb.getReference("calls/${call.callerId}").setValue(answeredCall)
        rtdb.getReference("calls/${call.targetId}").setValue(answeredCall)
    }

    // NEW: Tells the caller we declined!
    fun declineCall(call: CallModel) {
        ringingTimerJob?.cancel()
        val rtdb = FirebaseDatabase.getInstance()
        rtdb.getReference("calls/${call.callerId}/status").setValue("declined")
        rtdb.getReference("calls/${call.targetId}").removeValue() // Remove from our end
        _incomingCall.value = null
    }

    fun endCall() {
        ringingTimerJob?.cancel()
        val call = _activeCall.value ?: _incomingCall.value
        _incomingCall.value = null
        _activeCall.value = null
        activeToken = null

        if (call == null) return
        val rtdb = FirebaseDatabase.getInstance()
        rtdb.getReference("calls/${call.callerId}").removeValue()
        rtdb.getReference("calls/${call.targetId}").removeValue()
    }

    suspend fun fetchLiveKitToken(roomName: String): String? {
        val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: return null
        return withContext(Dispatchers.IO) {
            try {
                val urlString = "https://coach360-livekit-api.vercel.app/api/token?roomName=$roomName&participantName=$currentUid"
                val connection = URL(urlString).openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 10000
                connection.readTimeout = 10000

                if (connection.responseCode == 200) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    JSONObject(response).getString("token")
                } else null
            } catch (_: Exception) { null }
        }
    }
}