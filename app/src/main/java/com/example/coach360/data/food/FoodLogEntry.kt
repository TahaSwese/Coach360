package com.example.coach360.data.food

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_logs")
data class FoodLogEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,      // Format: "YYYY-MM-DD"
    val foodName: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val amount: Double,    // e.g. 1.5
    val unitType: String   // e.g. "Piece" or "Grams"
)