package com.example.coach360

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import kotlinx.coroutines.*

class Coach360App : Application(), LifecycleEventObserver {

    private var isAppInForeground = false
    private var isNetworkAvailable = true

    // The heartbeat loop
    private var heartbeatJob: Job? = null
    private val appScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onCreate() {
        super.onCreate()

        val settings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
            .build()
        FirebaseFirestore.getInstance().firestoreSettings = settings

        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
        setupNetworkListener()
    }

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        when (event) {
            Lifecycle.Event.ON_START -> {
                isAppInForeground = true
                startHeartbeat()
            }
            Lifecycle.Event.ON_STOP -> {
                isAppInForeground = false
                stopHeartbeat()
            }
            else -> {}
        }
    }

    private fun setupNetworkListener() {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(request, object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                isNetworkAvailable = true
                startHeartbeat()
            }
            override fun onLost(network: Network) {
                isNetworkAvailable = false
                stopHeartbeat()
            }
        })
    }

    private fun startHeartbeat() {
        heartbeatJob?.cancel()

        // Only beat if the app is open AND internet is on
        if (isAppInForeground && isNetworkAvailable) {
            heartbeatJob = appScope.launch {
                while (isActive) {
                    updateOnlineStatus(true)
                    delay(15000) // Send a pulse every 15 seconds
                }
            }
        }
    }

    private fun stopHeartbeat() {
        heartbeatJob?.cancel()
        updateOnlineStatus(false)
    }

    private fun updateOnlineStatus(isOnline: Boolean) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        // Update both the flag AND the exact time of the heartbeat
        val updateData = mapOf(
            "isOnline" to isOnline,
            "lastActive" to System.currentTimeMillis()
        )

        FirebaseFirestore.getInstance().collection("Users").document(uid).update(updateData)
    }
}