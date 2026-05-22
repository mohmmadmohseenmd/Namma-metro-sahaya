package com.nammametro.sahaya.data.local.db

import android.content.Context
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

private data class GraphJson(
    val stations: List<StationJson>,
    val edges: List<EdgeJson>,
    val exits: List<ExitJson>
)

private data class StationJson(
    val id: String, val nameEnglish: String, val nameKannada: String,
    val line: String, val seq: Int, val isInterchange: Boolean, val photoAsset: String
)

private data class EdgeJson(
    @SerializedName("from") val fromId: String,
    @SerializedName("to") val toId: String,
    val time: Int, val fare: Int
)

private data class ExitJson(
    val stationId: String, val gate: String,
    @SerializedName("landmarkKn") val landmarkKannada: String,
    @SerializedName("landmarkEn") val landmarkEnglish: String,
    val distance: Int, val category: String, val photo: String
)

class MetroGraphSeeder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: MetroDatabase
) {
    suspend fun seedIfEmpty() {
        val json = context.assets.open("metro_graph.json").bufferedReader().readText()
        val graph = Gson().fromJson(json, GraphJson::class.java)

        // Clear and re-seed to reflect JSON changes (dummy stations)
        db.stationDao().deleteAll()
        db.edgeDao().deleteAll()
        db.exitGateDao().deleteAll()

        db.stationDao().insertAll(graph.stations.map {
            StationEntity(it.id, it.nameEnglish, it.nameKannada, it.line, it.seq, it.isInterchange, it.photoAsset)
        })
        db.edgeDao().insertAll(graph.edges.map {
            EdgeEntity(fromId = it.fromId, toId = it.toId, travelTimeSeconds = it.time, fareRupees = it.fare)
        })
        db.exitGateDao().insertAll(graph.exits.map {
            ExitGateEntity(stationId = it.stationId, gateNumber = it.gate, landmarkKannada = it.landmarkKannada,
                landmarkEnglish = it.landmarkEnglish, walkingDistanceMeters = it.distance,
                category = it.category, photoAssetPath = it.photo)
        })
    }
}
