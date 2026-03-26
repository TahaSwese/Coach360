package com.example.coach360.data.models

// This represents the "Inbox" row (The Chat Room)
data class ChatRoom(
    val chatId: String = "",
    val participants: List<String> = emptyList(), // e.g. ["User_UID", "Coach_UID"]
    val participantNames: List<String> = emptyList(), // e.g. ["Taha", "Sarah Mitchell"]
    val lastMessage: String = "",
    val lastMessageTime: Long = 0L,
    val unreadCounts: Map<String, Int> = emptyMap()
)

// This represents a single text bubble inside a Chat Room
data class ChatMessage(
    val messageId: String = "",
    val senderId: String = "",
    val text: String = "",
    val timestamp: Long = 0L,
    val status: Int = 0 // 0=sent, 1=delivered(online), 2=read
)