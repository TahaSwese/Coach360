package com.example.coach360.data.body

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_exercises")
data class FavoriteExerciseEntity(
    @PrimaryKey val name: String, // We assume the exercise name is unique
    val description: String,
    val imageRes: Int? // We store the Resource ID (Int)
)