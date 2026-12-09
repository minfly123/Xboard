package com.example.smartkeyboard.features.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GroqRepository(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
) {
    suspend fun generateReply(
        apiKey: String,
        model: String,
        promptText: String
    ): Result<String> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Groq API Key belum diisi di Pengaturan."))
        }
        if (promptText.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Ketik atau salin teks dulu sebelum memanggil AI."))
        }

        try {
            val messages = JSONArray().apply {
                put(
                    JSONObject()
                        .put("role", "system")
                        .put("content", "Kamu asisten ketik cepat di keyboard. Jawab singkat, jelas, langsung ke inti, tanpa basa-basi.")
                )
                put(
                    JSONObject()
                        .put("role", "user")
                        .put("content", promptText)
                )
            }

            val payload = JSONObject()
                .put("model", model.ifBlank { "llama-3.3-70b-versatile" })
                .put("messages", messages)
                .put("temperature", 0.6)

            val request = Request.Builder()
                .url("https://api.groq.com/openai/v1/chat/completions")
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val errMsg = runCatching {
                        JSONObject(bodyStr).optJSONObject("error")?.optString("message")
                    }.getOrNull()
                    return@withContext Result.failure(
                        Exception(errMsg ?: "HTTP ${response.code}: Gagal menghubungi Groq")
                    )
                }

                val content = JSONObject(bodyStr)
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                    .trim()

                Result.success(content)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
