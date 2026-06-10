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
    You are an expert Fitness Chef and Nutritionist.
    Carefully analyze ONLY what is visible in this exact image. Do not guess or hallucinate.
    Look at the colors, textures, ingredients, and context before responding.
    Try to respond quickly.
    CRITICAL INSTRUCTION:
    - You MUST answer entirely in the $language language. Use correct terminology, use spaces between each Recipe if possible.
    - If the Picture is not Food,Based on the user $language language, Answer that no food detected.
    - Try to answer quickly.
                    
    CRITICAL FORMATTING:
    - The VERY FIRST LINE of your response MUST be the food name formatted EXACTLY like this example:
      Name: Chicken Salad
      (In Arabic: اسم الطعام: سلطة الدجاج)
    - Do NOT use brackets, quotes, or any other symbols around the food name.
    - Provide: 1. Estimated Calories/Macros. 2. Four Healthy Recipe Ideas/Variations.
    - Take a good look at the food and before you tell me the Estimated Calories/Macros, under the food name, Tell me exactly what the dish in the picture contains. If this dish is popular in a particular country, mention it; if not, don't say the country.
    - You must use an emoji after each header, and use some in the recipes too.
    - But 1 line space between the four recipes, without putting lines (-) or anything like that
    - Be concise. Do not write long paragraphs.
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