package com.example.coach360.data.weightlog
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_logs")
data class DailyLogEntity(
    @PrimaryKey val date: String,
    val weight: Double,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fats: Double
)