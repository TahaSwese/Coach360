package com.example.coach360.utils.app

import kotlin.math.roundToInt

data class DailyTargets(
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fats: Int
)

object CalorieEngine {

    fun calculateTargets(userData: UserData): DailyTargets {
        // Prevent crashes if data is missing
        if (userData.weight == 0.0 || userData.height == 0.0 || userData.age == 0) {
            return DailyTargets(2000, 150, 250, 70)
        }

        // 1. Calculate BMR (Mifflin-St Jeor)
        var bmr = (10 * userData.weight) + (6.25 * userData.height) - (5 * userData.age)
        bmr += if (userData.gender.equals("Male", ignoreCase = true)) 5.0 else -161.0

        // 2. Determine Activity Multiplier (TDEE)
        val activityMultiplier = when (userData.activityLevel) {
            "Sedentary" -> 1.2      // Little or no exercise
            "Light" -> 1.375        // Exercise 1-3 times/week
            "Moderate" -> 1.55      // Exercise 4-5 times/week
            "Very Active" -> 1.725  // Intense exercise 6-7 times/week
            "Extra Active" -> 1.9   // Very intense daily or physical job
            else -> 1.2             // Default fallback
        }

        val maintenanceCalories = bmr * activityMultiplier

        // 3. Adjust for Goal
        val targetCalories = when (userData.goal) {
            "Lose Weight" -> maintenanceCalories - 500
            "Bulk Up" -> maintenanceCalories + 500
            else -> maintenanceCalories
        }

        // 4. Macro Splits
        val totalKcal = targetCalories.coerceAtLeast(1200.0)

        val proteinGrams = (totalKcal * 0.30) / 4
        val fatGrams = (totalKcal * 0.25) / 9
        val carbGrams = (totalKcal * 0.45) / 4

        return DailyTargets(
            calories = totalKcal.roundToInt(),
            protein = proteinGrams.roundToInt(),
            fats = fatGrams.roundToInt(),
            carbs = carbGrams.roundToInt()
        )
    }
}