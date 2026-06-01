package com.example.coach360.utils.api

import android.graphics.Bitmap
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InBodyAiService(private val apiKey: String) {
    private val model = GenerativeModel(
        modelName = "gemini-3.1-flash-lite",
        apiKey = apiKey
    )

    suspend fun analyzeInBody(imageBitmap: Bitmap, language: String): String? {
        return withContext(Dispatchers.IO) {
            val prompt = """
                You are an expert fitness coach and nutritionist. Analyze this image. 
                First, verify if it is an InBody scan or a body composition paper. 
                If it is NOT, reply EXACTLY with "NOT_INBODY" and absolutely nothing else.
                
                If it IS an InBody paper, extract the key metrics and provide a professional, highly-readable report with 4 clear sections:
                1. Summary
                2. Strengths & Weaknesses
                3. Actionable Diet Plan
                4. Actionable Workout Advice
                
                CRITICAL LANGUAGE RULES:
                - You MUST write the ENTIRE report purely in the $language language.
                - If $language is English, DO NOT include ANY Arabic text or translations.
                - If $language is Arabic, DO NOT include ANY English text (except for unavoidable medical acronyms wrapped in brackets, e.g., (BMI) or (InBody)).
                
                FORMATTING RULES:
                - You MUST wrap all 4 section headers in double asterisks (like **Summary:** or **الخلاصة:**).
                - You MUST add a line break (blank line) before every new section header to create empty space between sections.
                - You MUST use relevant emojis throughout the report (especially next to headers and bullet points) to make it visually engaging, REGARDLESS of the language chosen.
                - Keep the report clean and concise.
            """.trimIndent()

            try {
                val response = model.generateContent(content {
                    image(imageBitmap)
                    text(prompt)
                })
                response.text
            } catch (_: Exception) {
                null
            }
        }
    }
}