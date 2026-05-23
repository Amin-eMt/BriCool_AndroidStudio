package com.example.bricool.data.repository

import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ChatRepository(apiKey: String) {
    private val generativeModel = GenerativeModel(
        modelName = "gemini-pro",
        apiKey = apiKey
    )

    suspend fun getAiResponse(userMessage: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                val prompt = """
                    You are a service assistant for Bricool.
                    The user says: "$userMessage"
                    Identify the service type needed (Plumber, Electrician, Cleaning, or Other).
                    Return your response in this format:
                    Service: [Service Type]
                    Message: [Your helpful response to the user]
                """.trimIndent()
                
                val response = generativeModel.generateContent(prompt)
                response.text
            } catch (e: Exception) {
                null
            }
        }
    }
}
