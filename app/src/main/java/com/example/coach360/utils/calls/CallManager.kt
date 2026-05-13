package com.example.coach360.utils.calls

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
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
import kotlinx.coroutines.tasks.await

object CallManager {
    private val _incomingCall = MutableStateFlow<CallModel?>(null)
    val incomingCall = _incomingCall.asStateFlow()

    private val _activeCall = MutableStateFlow<CallModel?>(null)
    val activeCall = _activeCall.asStateFlow()

    var activeToken: String? = null
    private var isListening = false
    private var currentListenUid: String? = null
    private var callListener: ValueEventListener? = null
    private var ringingTimerJob: Job? = null

    fun isInternetAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val activeNetwork = cm.getNetworkCapabilities(network) ?: return false
        return activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
    }

    fun listenForCalls() {
        val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val rtdb = FirebaseDatabase.getInstance()

        // ALWAYS remove the old listener to ensure a flawless fresh connection!
        callListener?.let {
            currentListenUid?.let { oldUid -> rtdb.getReference("calls/$oldUid").removeEventListener(it) }
        }

        currentListenUid = currentUid
        val ref = rtdb.getReference("calls/$currentUid")

        callListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val call = snapshot.getValue(CallModel::class.java)
                if (call == null) {
                    Log.d("CallDebug", "RTDB: Call is NULL (Deleted)")
                    _incomingCall.value = null
                    _activeCall.value = null
                    ringingTimerJob?.cancel()
                    return
                } else {
                    Log.d("CallDebug", "RTDB Status Update: ${call.status}")
                }

                // GHOST CALL CLEANER
                val now = System.currentTimeMillis()
                if ((call.status == "ringing" || call.status == "calling") &&
                    (call.timestamp == 0L || now - call.timestamp > 45000)) {
                    Log.d("CallDebug", "Ghost call detected! Deleting automatically...")
                    rtdb.getReference("calls/${call.callerId}").removeValue()
                    rtdb.getReference("calls/${call.targetId}").removeValue()
                    return
                }

                when (call.status) {
                    "ringing" -> if (call.targetId == currentUid) _incomingCall.value = call
                    "calling" -> _activeCall.value = call
                    "answered", "declined", "no_response" -> {
                        ringingTimerJob?.cancel()
                        _incomingCall.value = null
                        _activeCall.value = call
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        ref.addValueEventListener(callListener!!)
        isListening = true
    }

    fun startCall(targetUid: String, targetName: String, myName: String, myImage: String = "", isVideoCall: Boolean = true) {
        val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val rtdb = FirebaseDatabase.getInstance()
        val roomName = "room_${if (myUid < targetUid) "${myUid}_$targetUid" else "${targetUid}_$myUid"}"

        val callData = CallModel(
            callerId = myUid,
            callerName = myName,
            callerImage = myImage,
            targetId = targetUid,
            targetName = targetName,
            roomName = roomName,
            status = "ringing",
            isVideoCall = isVideoCall,
            timestamp = System.currentTimeMillis()
        )
        rtdb.getReference("calls/$targetUid").setValue(callData)
        rtdb.getReference("calls/$myUid").setValue(callData.copy(status = "calling"))

        // Optimistically update local state immediately so timers NEVER fail!
        _activeCall.value = callData.copy(status = "calling")

        ringingTimerJob?.cancel()
        ringingTimerJob = CoroutineScope(Dispatchers.IO).launch {
            delay(15000)

            val currentStatus = _activeCall.value?.status ?: _incomingCall.value?.status
            if (currentStatus == "calling" || currentStatus == "ringing") {
                rtdb.getReference("calls/$myUid/status").setValue("no_response")
                rtdb.getReference("calls/$targetUid").removeValue()
                // Let the UI and endCall() automatically handle the missed call notification!
            }
        }

        rtdb.getReference("users/$targetUid/fcmToken").get().addOnSuccessListener { snapshot ->
            val targetFcmToken = snapshot.getValue(String::class.java)
            if (!targetFcmToken.isNullOrEmpty()) {
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val url = URL("https://coach360-livekit-api.vercel.app/api/notify")
                        val connection = url.openConnection() as HttpURLConnection
                        connection.requestMethod = "POST"
                        connection.setRequestProperty("Content-Type", "application/json")
                        connection.doOutput = true

                        val jsonPayload = """{"fcmToken":"$targetFcmToken", "callerName":"$myName", "callerImage":"$myImage", "roomName":"$roomName", "callerId":"$myUid", "isVideoCall":$isVideoCall}"""
                        connection.outputStream.write(jsonPayload.toByteArray())
                        connection.responseCode
                    } catch (e: Exception) {Log.e("CallDebug", "Vercel FCM Failed!", e)}
                }
            }
        }
    }

    fun acceptCall(callerId: String, targetId: String) {
        ringingTimerJob?.cancel()
        val rtdb = FirebaseDatabase.getInstance()
        val time = System.currentTimeMillis()
        // Bundle the updates together so Firebase only triggers the listener ONCE!
        val updates = mapOf(
            "status" to "answered",
            "startTime" to time
        )
        rtdb.getReference("calls/$callerId").updateChildren(updates)
        rtdb.getReference("calls/$targetId").updateChildren(updates)
    }

    fun declineCall(callerId: String, targetId: String) {
        ringingTimerJob?.cancel()
        val rtdb = FirebaseDatabase.getInstance()
        rtdb.getReference("calls/$callerId/status").setValue("declined")
        rtdb.getReference("calls/$targetId").removeValue()
        _incomingCall.value = null
    }

    fun endCall() {
        ringingTimerJob?.cancel()
        val call = _activeCall.value ?: _incomingCall.value
        val myUid = FirebaseAuth.getInstance().currentUser?.uid

        if (call != null && call.callerId == myUid && call.status != "answered") {
            sendCancelNotification(call.targetId, isMissedCall = true, callerName = call.callerName)
        } else if (call != null && call.callerId == myUid) {
            sendCancelNotification(call.targetId, isMissedCall = false, callerName = call.callerName)
        }

        _incomingCall.value = null
        _activeCall.value = null
        activeToken = null

        val rtdb = FirebaseDatabase.getInstance()
        if (call != null) {
            rtdb.getReference("calls/${call.callerId}").removeValue()
            rtdb.getReference("calls/${call.targetId}").removeValue()
        }

        // FIX: Fallback to absolutely guarantee the user's busy state is cleared!
        if (myUid != null) {
            rtdb.getReference("calls/$myUid").removeValue()
        }
    }

    suspend fun isUserBusy(targetUid: String): Boolean {
        return try {
            val snapshot = FirebaseDatabase.getInstance().getReference("calls/$targetUid").get().await()
            if (!snapshot.exists()) return false

            val call = snapshot.getValue(CallModel::class.java) ?: return false

            // ---> NEW: If we catch a Ghost Call while checking, delete it and report them as FREE!
            val now = System.currentTimeMillis()
            if ((call.status == "ringing" || call.status == "calling") &&
                (call.timestamp == 0L || now - call.timestamp > 45000)) {

                Log.d("CallDebug", "Cleared target's ghost call before ringing them!")
                val rtdb = FirebaseDatabase.getInstance()
                rtdb.getReference("calls/${call.callerId}").removeValue()
                rtdb.getReference("calls/${call.targetId}").removeValue()
                return false
            }

            true // They are actually busy
        } catch (_: Exception) {
            false
        }
    }

    private fun sendCancelNotification(targetUid: String, isMissedCall: Boolean, callerName: String) {
        val rtdb = FirebaseDatabase.getInstance()
        val typeStr = if (isMissedCall) "missed_call" else "cancel_call"
        rtdb.getReference("users/$targetUid/fcmToken").get().addOnSuccessListener { snapshot ->
            val token = snapshot.getValue(String::class.java)
            if (!token.isNullOrEmpty()) {
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val url = URL("https://coach360-livekit-api.vercel.app/api/notify")
                        val connection = url.openConnection() as HttpURLConnection
                        connection.requestMethod = "POST"
                        connection.setRequestProperty("Content-Type", "application/json")
                        connection.doOutput = true
                        val json = """{"fcmToken":"$token", "type":"$typeStr", "callerName":"$callerName"}"""
                        connection.outputStream.write(json.toByteArray())
                        connection.responseCode
                    } catch (_: Exception) {}
                }
            }
        }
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