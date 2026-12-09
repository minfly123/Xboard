package com.example.smartkeyboard

import android.content.Context
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GroqRepository(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    fun generateReply(
        prompt: String,
        model: String = "openai/gpt-oss-20b"
    ): String {
        val prefs = context.getSharedPreferences("piizx_keyboard_prefs", Context.MODE_PRIVATE)
        val apiKey = prefs.getString("groq_api_key", "")?.trim().orEmpty()

        if (apiKey.isEmpty()) {
            return "API Key Groq belum diisi. Buka menu Tema & Setelan -> Buka Pengaturan Groq API Key."
        }

        return try {
            val messages = JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", "Kamu asisten keyboard pintar bahasa Indonesia. Jawab langsung hasilnya saja secara ringkas dan siap ditempel tanpa basa-basi.")
                })
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            }

            val payload = JSONObject().apply {
                put("model", model)
                put("messages", messages)
                put("temperature", 0.5)
                put("max_tokens", 512)
            }

            val body = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url("https://api.groq.com/openai/v1/chat/completions")
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return "Gagal (${response.code}): ${raw.take(120)}"
                }
                val json = JSONObject(raw)
                json.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                    .trim()
            }
        } catch (e: Exception) {
            "Error koneksi AI: ${e.message ?: "Tidak diketahui"}"
        }
    }
}
