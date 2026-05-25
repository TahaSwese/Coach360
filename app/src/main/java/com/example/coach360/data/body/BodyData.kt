package com.example.coach360.data.body

import androidx.annotation.RawRes

data class Exercise(
    val name: String,
    val description: String,
    @RawRes val imageRes: Int? = null
)

data class MuscleGroup(
    val id: String, // e.g., "biceps", "chest"
    val name: String,
    val exercises: List<Exercise>
)