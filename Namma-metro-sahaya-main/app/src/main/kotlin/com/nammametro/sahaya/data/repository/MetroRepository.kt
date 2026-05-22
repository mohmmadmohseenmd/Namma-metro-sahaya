package com.nammametro.sahaya.data.repository

import com.google.gson.Gson
import com.nammametro.sahaya.BuildConfig
import com.nammametro.sahaya.data.local.db.*
import com.nammametro.sahaya.data.remote.*
import com.nammametro.sahaya.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MetroRepository @Inject constructor(
    private val stationDao: StationDao,
    private val edgeDao: EdgeDao,
    private val exitGateDao: ExitGateDao,
    private val groqService: GroqService
) {
    fun getAllStationsFlow(): Flow<List<Station>> =
        stationDao.getAllStations().map { list -> list.map { it.toDomain() } }

    suspend fun getAllStations(): List<Station> =
        stationDao.getAllStationsOnce().map { it.toDomain() }

    suspend fun getAllEdges(): List<Edge> =
        edgeDao.getAllEdges().map { it.toDomain() }

    suspend fun getExitsForStation(stationId: String): List<ExitGate> =
        exitGateDao.getExitsForStation(stationId).map { it.toDomain() }

    // ── Route extraction query (structured JSON response) ────────────────────
    suspend fun askGroq(userQuery: String, stationNames: List<String>): Result<AiQueryResult> {
        val stationList = stationNames.joinToString(", ")
        val systemPrompt = """
You are Namma Metro Sahaya, an expert Bengaluru Namma Metro assistant.
Extract origin and destination from the user's query (Kannada or English).

Reply ONLY with valid JSON — no markdown, no extra text:
{
  "from_station": "<exact station name or null>",
  "to_station": "<exact station name or null>",
  "user_intent": "route | exit | fare | general",
  "response_text": "<helpful reply in the same language the user used>"
}

Known stations: $stationList
        """.trimIndent()

        return callGroq(
            messages = listOf(
                GroqMessage("system", systemPrompt),
                GroqMessage("user", userQuery)
            ),
            parseJson = true
        )
    }

    // ── Free-form chat (returns plain text in response_text) ─────────────────
    suspend fun chatWithGroq(
        conversationHistory: List<GroqMessage>,
        stationNames: List<String>
    ): Result<String> {
        val stationList = stationNames.joinToString(", ")
        val systemPrompt = """
You are Namma Metro Sahaya, a friendly and knowledgeable Bengaluru Namma Metro guide.
Help first-time rural visitors navigate the metro confidently.

You know:
- Purple Line: Whitefield ↔ Mysuru Road (33 stations)
- Green Line: Nagasandra ↔ Silk Institute (27 stations)  
- Interchange: Majestic (Krantivira Sangolli Rayanna)
- Fares: ₹10–₹60 based on distance
- Tokens from counter, Smart Cards available
- Trains run 5 AM – 11 PM, every 5–10 minutes

Known stations: $stationList

Rules:
- Reply in the same language the user writes in (Kannada or English)
- Be warm, simple, and encouraging — the user may be using metro for the first time
- Keep replies concise (under 150 words)
- If asked about a route, mention the line color and whether interchange is needed
        """.trimIndent()

        val messages = listOf(GroqMessage("system", systemPrompt)) + conversationHistory
        return callGroq(messages = messages, parseJson = false).map { it.responseText ?: "" }
    }

    private suspend fun callGroq(
        messages: List<GroqMessage>,
        parseJson: Boolean
    ): Result<AiQueryResult> {
        val apiKey = BuildConfig.GROQ_API_KEY
        if (apiKey.isBlank()) {
            return Result.failure(Exception("API Key is missing in BuildConfig. Please check local.properties"))
        }
        
        return try {
            val response = groqService.chat(
                bearer = "Bearer $apiKey",
                request = GroqRequest(messages = messages)
            )
            val text = response.choices?.firstOrNull()?.message?.content
                ?: return Result.failure(Exception("Empty response from Groq"))

            if (parseJson) {
                val jsonStart = text.indexOf('{')
                val jsonEnd = text.lastIndexOf('}')
                if (jsonStart == -1 || jsonEnd == -1)
                    return Result.failure(Exception("No JSON in response"))
                val result = Gson().fromJson(text.substring(jsonStart, jsonEnd + 1), AiQueryResult::class.java)
                Result.success(result)
            } else {
                Result.success(AiQueryResult(null, null, "general", text))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

private fun StationEntity.toDomain() = Station(
    id = id, nameEnglish = nameEnglish, nameKannada = nameKannada,
    line = MetroLine.valueOf(line), sequenceNumber = sequenceNumber,
    isInterchange = isInterchange, photoAsset = photoAsset
)

private fun EdgeEntity.toDomain() = Edge(fromId, toId, travelTimeSeconds, fareRupees)

private fun ExitGateEntity.toDomain() = ExitGate(
    gateNumber = gateNumber, landmarkKannada = landmarkKannada,
    landmarkEnglish = landmarkEnglish, walkingDistanceMeters = walkingDistanceMeters,
    category = LandmarkCategory.valueOf(category), photoAssetPath = photoAssetPath
)
