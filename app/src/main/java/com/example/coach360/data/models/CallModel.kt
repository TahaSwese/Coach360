package com.example.coach360.data.models

data class CallModel(
    val callerId: String = "",
    val callerName: String = "",
    val callerImage: String = "",
    val targetId: String = "",
    val targetName: String = "",
    val roomName: String = "",
    val status: String = "",
    val startTime: Long = 0L,
    val isVideoCall: Boolean = true,
    val timestamp: Long = 0L
)