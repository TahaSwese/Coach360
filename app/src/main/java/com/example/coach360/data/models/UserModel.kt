package com.example.coach360.data.models

data class UserModel(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "",
    val specialty: String = "",
    val experience: String = "",
    val bio: String = "",
    val profileImageUrl: String = "",
    val isOnline: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val age: Int = 0,
    val weight: Double = 0.0,
    val height: Double = 0.0,
    val gender: String = "",
    val goal: String = "",
    val activityLevel: String = "",
    val rating: Double = 0.0,
    val reviewCount: Int = 0
)