package com.example.coach360.data.body

import androidx.annotation.DrawableRes

data class Exercise(
    val name: String,
    val description: String,
    @DrawableRes val imageRes: Int? = null
)

data class MuscleGroup(
    val id: String, // e.g., "biceps", "chest"
    val name: String,
    val type: BodyViewType, // FRONT or BACK
    val exercises: List<Exercise>
)

enum class BodyViewType {
    FRONT, BACK
}