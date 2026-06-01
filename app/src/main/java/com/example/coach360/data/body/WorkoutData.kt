package com.example.coach360.data.body

import kotlinx.serialization.Serializable

@Serializable
data class WorkoutPlanResponse(
    val plan: List<WorkoutSession>
)

@Serializable
data class WorkoutSession(
    val day: String,         // e.g., "Saturday", "السبت"
    val muscleGroup: String, // e.g., "Chest & Triceps", "الصدر والترايسيبس"
    val exercises: List<PlannedExercise>
)

@Serializable
data class PlannedExercise(
    val name: String,  // e.g., "Incline Bench Press"
    val sets: Int,     // e.g., 4
    val reps: String   // e.g., "8-12" or "To Failure"
)