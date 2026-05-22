package com.nammametro.sahaya.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

// ── Groq  (OpenAI-compatible) ──────────────────────────────────────────────

data class GroqMessage(
    val role: String,          // "system" | "user" | "assistant"
    val content: String
)

data class GroqRequest(
    val model: String = "llama-3.3-70b-versatile",
    val messages: List<GroqMessage>,
    val temperature: Float = 0.2f,
    @SerializedName("max_tokens") val maxTokens: Int = 1024,
    val stream: Boolean = false
)

data class GroqResponse(
    val choices: List<GroqChoice>?
)

data class GroqChoice(
    val message: GroqMessage?
)

// ── Parsed result returned to the domain layer ────────────────────────────────

data class AiQueryResult(
    @SerializedName("from_station") val fromStation: String?,
    @SerializedName("to_station")   val toStation: String?,
    @SerializedName("user_intent")  val userIntent: String?,
    @SerializedName("response_text") val responseText: String?
)

// ── Retrofit interface ────────────────────────────────────────────────────────

interface GroqService {
    @POST("chat/completions")
    suspend fun chat(
        @Header("Authorization") bearer: String,
        @Body request: GroqRequest
    ): GroqResponse
}
