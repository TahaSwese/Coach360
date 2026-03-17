package com.example.coach360.utils

data class UserModel(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "", // Will be "user" or "coach"
    val specialty: String = "",
    val experience: String = "",
    val bio: String = "",
    val profileImageUrl: String = "",
    val isOnline: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)