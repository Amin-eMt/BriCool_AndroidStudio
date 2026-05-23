package com.example.moutia_presapp.data.repository

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaType
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit

data class OllamaRequest(
    val model: String,
    val prompt: String,
    val stream: Boolean = false
)

data class OllamaResponse(
    val response: String
)

class OllamaRepository(
    private val baseUrl: String = "http://10.0.2.2:11434"
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    suspend fun chatWithImage(prompt: String, imageBase64: String, model: String = "llava"): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val json = JsonObject()
                json.addProperty("model", model)
                json.addProperty("prompt", prompt)
                json.addProperty("stream", false)
                val images = JsonArray()
                images.add(imageBase64)
                json.add("images", images)

                val requestBody = json.toString()
                    .toRequestBody("application/json".toMediaType())

                val request = Request.Builder()
                    .url("$baseUrl/api/generate")
                    .post(requestBody)
                    .build()

                val response = client.newCall(request).execute()
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string() ?: "Unknown error"
                    return@withContext Result.failure(
                        Exception("Server error ${response.code}: $errorBody")
                    )
                }

                val body = response.body?.string()
                if (body.isNullOrBlank()) {
                    return@withContext Result.failure(Exception("Empty response from server"))
                }

                val parsed = gson.fromJson(body, OllamaResponse::class.java)
                    ?: return@withContext Result.failure(Exception("Failed to parse server response"))

                Result.success(parsed.response)
            } catch (e: ConnectException) {
                Result.failure(Exception("Cannot connect to Ollama. Make sure Ollama is running (run 'ollama serve' on your computer)"))
            } catch (e: SocketTimeoutException) {
                Result.failure(Exception("Connection timed out. Check that Ollama is running and accessible at $baseUrl"))
            } catch (e: Exception) {
                Result.failure(Exception("Error: ${e.message}"))
            }
        }
    }

    suspend fun chat(prompt: String, model: String = "llama3"): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val requestBody = gson.toJson(OllamaRequest(model, prompt))
                    .toRequestBody("application/json".toMediaType())

                val request = Request.Builder()
                    .url("$baseUrl/api/generate")
                    .post(requestBody)
                    .build()

                val response = client.newCall(request).execute()
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string() ?: "Unknown error"
                    return@withContext Result.failure(
                        Exception("Server error ${response.code}: $errorBody")
                    )
                }

                val body = response.body?.string()
                if (body.isNullOrBlank()) {
                    return@withContext Result.failure(Exception("Empty response from server"))
                }

                val parsed = gson.fromJson(body, OllamaResponse::class.java)
                    ?: return@withContext Result.failure(Exception("Failed to parse server response"))

                Result.success(parsed.response)
            } catch (e: ConnectException) {
                Result.failure(Exception("Cannot connect to Ollama. Make sure Ollama is running (run 'ollama serve' on your computer)"))
            } catch (e: SocketTimeoutException) {
                Result.failure(Exception("Connection timed out. Check that Ollama is running and accessible at $baseUrl"))
            } catch (e: Exception) {
                Result.failure(Exception("Error: ${e.message}"))
            }
        }
    }
}