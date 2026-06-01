package com.example.coach360.utils.api

import android.graphics.Bitmap
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ChefAiService(private val apiKey: String) {
    private val model = GenerativeModel(
        modelName = "gemini-3.1-flash-lite",
        apiKey = apiKey
    )

    suspend fun analyzeFoodImage(imageBitmap: Bitmap, language: String): String? {
        return withContext(Dispatchers.IO) {
            val prompt = """
                You are an expert Fitness Chef, And an expert Nutritionist.
                Identify this food/ingredients.
                Try to respond quickly.
                CRITICAL INSTRUCTION: You MUST answer entirely in the $language language. Use correct terminology, use spaces between each Recipe if possible.
                Provide: 1. The Food Name. 2. Estimated Calories/Macros. 3. Four Healthy Recipe Ideas/Variations  4.Use emojis if possible not everytime, and you must use an emoji after each header.
            """.trimIndent()

            val inputContent = content {
                image(imageBitmap)
                text(prompt)
            }

            try {
                val response = model.generateContent(inputContent)
                response.text
            } catch (_: Exception) {
                null
            }
        }
    }
}