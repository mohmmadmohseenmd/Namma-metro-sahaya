package com.nammametro.sahaya.domain.usecase

import com.nammametro.sahaya.data.remote.GroqMessage
import com.nammametro.sahaya.data.repository.MetroRepository
import com.nammametro.sahaya.domain.graph.PathFinder
import com.nammametro.sahaya.domain.model.*
import javax.inject.Inject

class FindRouteUseCase @Inject constructor(
    private val repository: MetroRepository,
    private val pathFinder: PathFinder
) {
    suspend operator fun invoke(fromId: String, toId: String): Result<PathResult> {
        val edges = repository.getAllEdges()
        val stations = repository.getAllStations()
        val stationMap = stations.associateBy { it.id }

        val graph = mutableMapOf<String, MutableList<Edge>>()
        edges.forEach { edge ->
            graph.getOrPut(edge.fromId) { mutableListOf() }.add(edge)
            graph.getOrPut(edge.toId) { mutableListOf() }.add(
                Edge(edge.toId, edge.fromId, edge.travelTimeSeconds, edge.fareRupees)
            )
        }

        val result = pathFinder.findShortestPath(graph, stationMap, fromId, toId)
            ?: return Result.failure(Exception("No route found between selected stations"))
        return Result.success(result)
    }
}

class GetVisualGuideUseCase @Inject constructor() {
    operator fun invoke(pathResult: PathResult): List<JourneyStep> {
        return pathResult.stations.mapIndexed { index, station ->
            val isLast = index == pathResult.stations.lastIndex
            val nextStation = if (!isLast) pathResult.stations[index + 1] else null
            val lineChanged = nextStation != null && nextStation.line != station.line

            JourneyStep(
                stepNumber = index + 1,
                stationName = station.nameEnglish,
                stationNameKannada = station.nameKannada,
                instruction = when {
                    index == 0 -> "Board the ${station.line.name.lowercase().replaceFirstChar { it.uppercase() }} Line train"
                    station.isInterchange && lineChanged -> "Change line here"
                    isLast -> "You have arrived at your destination"
                    else -> "Continue on ${station.line.name.lowercase().replaceFirstChar { it.uppercase() }} Line"
                },
                instructionKannada = when {
                    index == 0 -> "ರೈಲು ಹತ್ತಿರಿ"
                    station.isInterchange && lineChanged -> "ಇಲ್ಲಿ ಲೈನ್ ಬದಲಿಸಿ"
                    isLast -> "ನಿಮ್ಮ ಗಮ್ಯಸ್ಥಾನ ತಲುಪಿದ್ದೀರಿ"
                    else -> "ಮುಂದುವರಿಯಿರಿ"
                },
                photoAssetPath = station.photoAsset,
                lineColor = station.line,
                isInterchange = station.isInterchange && lineChanged,
                interchangeInstruction = if (station.isInterchange && lineChanged)
                    "ಮೇಲ್ಗಡೆ ಮೆಟ್ಟಿಲು ಹತ್ತಿ ಹಸಿರು ಮಾರ್ಗ ಫಲಕ ನೋಡಿ" else null
            )
        }
    }
}

class GetExitsUseCase @Inject constructor(private val repository: MetroRepository) {
    suspend operator fun invoke(stationId: String): List<ExitGate> =
        repository.getExitsForStation(stationId)
}

// Route extraction from natural language
class AskAiUseCase @Inject constructor(private val repository: MetroRepository) {
    suspend operator fun invoke(query: String): Result<com.nammametro.sahaya.data.remote.AiQueryResult> {
        val names = repository.getAllStations().map { it.nameEnglish }
        return repository.askGroq(query, names)
    }
}

// Full conversational chat
class ChatUseCase @Inject constructor(private val repository: MetroRepository) {
    suspend operator fun invoke(history: List<GroqMessage>): Result<String> {
        val names = repository.getAllStations().map { it.nameEnglish }
        return repository.chatWithGroq(history, names)
    }
}
