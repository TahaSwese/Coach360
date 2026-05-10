package com.example.coach360.data.models

data class CallModel(
    val callerId: String = "",
    val callerName: String = "",
    val callerImage: String = "", // Shows image in notification
    val targetId: String = "",
    val targetName: String = "",
    val roomName: String = "",
    val status: String = "", // "ringing", "calling", "answered", "declined"
    val startTime: Long = 0L,
)