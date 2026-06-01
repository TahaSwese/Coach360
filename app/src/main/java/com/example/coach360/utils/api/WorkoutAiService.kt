package com.example.coach360.utils.api

import com.example.coach360.data.body.WorkoutPlanResponse
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class WorkoutAiService(private val apiKey: String) {
    private val model = GenerativeModel(
        modelName = "gemini-3.1-flash-lite",
        apiKey = apiKey,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
        }
    )

    private val jsonParser = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    suspend fun generateWorkoutPlan(daysCount: Int, routineType: String, exercisesPerDay: Int, language: String): WorkoutPlanResponse? {
        return withContext(Dispatchers.IO) {
            val prompt = """
                You are an expert fitness coach. Generate a detailed, highly effective workout plan.
                User constraints:
                - Number of training days: $daysCount days per week.
                - Workout split routine: $routineType.
                
                CRITICAL INSTRUCTION: You MUST write the values (day names, muscle groups, exercise names) entirely in the $language language.
                
                You must output a single JSON object strictly matching this schema:
                {
                  "plan": [
                    {
                      "day": "Day Name",
                      "muscleGroup": "Target Muscle Group",
                      "exercises": [
                        {
                          "name": "Exercise Name",
                          "sets": 4,
                          "reps": "8-12"
                        }
                      ]
                    }
                  ]
                }
                
                Guidelines:
                - Keep the exercises highly targeted and optimal for the chosen split.
                - Each day must have exactly $exercisesPerDay exercises.
            """.trimIndent()

            try {
                val response = model.generateContent(prompt)
                val responseText = response.text ?: return@withContext null

                val cleanJsonText = responseText
                    .replace("```json", "", ignoreCase = true)
                    .replace("```", "")
                    .trim()
                jsonParser.decodeFromString<WorkoutPlanResponse>(cleanJsonText)
            } catch (_: Exception) {
                null
            }
        }
    }
}