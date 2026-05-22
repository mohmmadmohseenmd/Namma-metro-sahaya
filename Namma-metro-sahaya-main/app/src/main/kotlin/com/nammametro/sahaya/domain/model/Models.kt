package com.nammametro.sahaya.domain.model

enum class MetroLine { PURPLE, GREEN }

enum class LandmarkCategory { BUS, HOSPITAL, MARKET, RAILWAY, TEMPLE, GENERAL }

data class ExitGate(
    val gateNumber: String,
    val landmarkKannada: String,
    val landmarkEnglish: String,
    val walkingDistanceMeters: Int,
    val category: LandmarkCategory,
    val photoAssetPath: String
)

data class Station(
    val id: String,
    val nameEnglish: String,
    val nameKannada: String,
    val line: MetroLine,
    val sequenceNumber: Int,
    val isInterchange: Boolean,
    val photoAsset: String,
    val exits: List<ExitGate> = emptyList()
)

data class Edge(
    val fromId: String,
    val toId: String,
    val travelTimeSeconds: Int,
    val fareRupees: Int
)

data class JourneyStep(
    val stepNumber: Int,
    val stationName: String,
    val stationNameKannada: String,
    val instruction: String,
    val instructionKannada: String,
    val photoAssetPath: String,
    val lineColor: MetroLine,
    val isInterchange: Boolean,
    val interchangeInstruction: String? = null
)

data class PathResult(
    val stations: List<Station>,
    val totalTimeSeconds: Int,
    val totalFareRupees: Int,
    val hasInterchange: Boolean,
    val interchangeStations: List<Station>
)
