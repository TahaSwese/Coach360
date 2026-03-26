package com.example.coach360.data.food

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "foods")
data class FoodEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val calories: Double,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val servingUnit: String? = "100g",
    val unitWeight: Double? = null,
    val unitType: String? = "piece", // "Piece" is default
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false
)