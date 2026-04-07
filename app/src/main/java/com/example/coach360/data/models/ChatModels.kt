package com.example.coach360.data.models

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
    val timestamp: Long = 0L,
    @ServerTimestamp val createdAt: Date? = null,
    val status: Int = 0
)