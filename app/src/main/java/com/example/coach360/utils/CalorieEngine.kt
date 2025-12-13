package com.example.coach360.utils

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
            return DailyTargets(2000, 150, 250, 70) // Default fallback
        }

        // 1. Calculate BMR (Basal Metabolic Rate) - Mifflin-St Jeor Equation
        // Metric: (10 * weight_kg) + (6.25 * height_cm) - (5 * age_years) + s
        // s = +5 for male, -161 for female
        var bmr = (10 * userData.weight) + (6.25 * userData.height) - (5 * userData.age)

        bmr += if (userData.gender.equals("Male", ignoreCase = true)) 5.0 else -161.0

        // 2. TDEE (Total Daily Energy Expenditure)
        // We assume "Lightly Active" (x 1.375) as a safe baseline for app users
        val maintenanceCalories = bmr * 1.375

        // 3. Adjust for Goal
        val targetCalories = when (userData.goal) {
            "Lose Weight" -> maintenanceCalories - 500 // Deficit
            "Bulk Up" -> maintenanceCalories + 500     // Surplus
            else -> maintenanceCalories                // Maintenance
        }

        // 4. Macro Splits (Simplification)
        // Protein: 30% | Fats: 25% | Carbs: 45%
        val totalKcal = targetCalories.coerceAtLeast(1200.0) // Safety floor

        val proteinGrams = (totalKcal * 0.30) / 4 // 1g Protein = 4kcal
        val fatGrams = (totalKcal * 0.25) / 9     // 1g Fat = 9kcal
        val carbGrams = (totalKcal * 0.45) / 4    // 1g Carb = 4kcal

        return DailyTargets(
            calories = totalKcal.roundToInt(),
            protein = proteinGrams.roundToInt(),
            fats = fatGrams.roundToInt(),
            carbs = carbGrams.roundToInt()
        )
    }
}