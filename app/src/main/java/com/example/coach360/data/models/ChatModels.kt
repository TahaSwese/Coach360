package com.example.coach360.data.models

import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

    data class ChatRoom(
        val chatId: String = "",
        val participants: List<String> = emptyList(), // e.g. ["User_UID", "Coach_UID"]
        val participantNames: List<String> = emptyList(), // e.g. ["Taha", "Sarah Mitchell"]
        val lastMessage: String = "",
        val lastMessageTime: Long = 0L,
        val lastMessageSenderId: String = "",
        val unreadCounts: Map<String, Int> = emptyMap()
)
    data class ChatMessage(
    val messageId: String = "",
    val senderId: String = "",
    val text: String = "",
    val mediaUrls: List<String> = emptyList(),
    val mediaTypes: List<String> = emptyList(),
    val timestamp: Long = 0L,
    @ServerTimestamp val createdAt: Date? = null,
    val status: Int = 0,
    @get:PropertyName("isEdited")
    @set:PropertyName("isEdited")
    var isEdited: Boolean = false,
    val type: String = "text", // "text" or "call"
    val callDuration: Int = 0, // In seconds
    @get:PropertyName("isVideoCall")
    @set:PropertyName("isVideoCall")
    var isVideoCall: Boolean = false,
    val callStatus: String = "" // "answered", "declined", "no_response"
)

    data class UploadingMessage(
        val id: String = "",
        val filePaths: List<String> = emptyList(),
        val mediaType: String = "image",
        val progress: Float = 0f,
        val transferredBytes: Long = 0L,
        val totalBytes: Long = 0L
    )