package com.nammametro.sahaya.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "stations")
data class StationEntity(
    @PrimaryKey val id: String,
    val nameEnglish: String,
    val nameKannada: String,
    val line: String,
    val sequenceNumber: Int,
    val isInterchange: Boolean,
    val photoAsset: String
)

@Entity(tableName = "edges")
data class EdgeEntity(
    @PrimaryKey(autoGenerate = true) val edgeId: Int = 0,
    val fromId: String,
    val toId: String,
    val travelTimeSeconds: Int,
    val fareRupees: Int
)

@Entity(tableName = "exit_gates")
data class ExitGateEntity(
    @PrimaryKey(autoGenerate = true) val exitId: Int = 0,
    val stationId: String,
    val gateNumber: String,
    val landmarkKannada: String,
    val landmarkEnglish: String,
    val walkingDistanceMeters: Int,
    val category: String,
    val photoAssetPath: String
)

@Dao
interface StationDao {
    @Query("SELECT * FROM stations")
    fun getAllStations(): Flow<List<StationEntity>>

    @Query("SELECT * FROM stations")
    suspend fun getAllStationsOnce(): List<StationEntity>

    @Query("SELECT * FROM stations WHERE id = :id")
    suspend fun getStationById(id: String): StationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stations: List<StationEntity>)

    @Query("DELETE FROM stations")
    suspend fun deleteAll()
}

@Dao
interface EdgeDao {
    @Query("SELECT * FROM edges")
    suspend fun getAllEdges(): List<EdgeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(edges: List<EdgeEntity>)

    @Query("DELETE FROM edges")
    suspend fun deleteAll()
}

@Dao
interface ExitGateDao {
    @Query("SELECT * FROM exit_gates WHERE stationId = :stationId")
    suspend fun getExitsForStation(stationId: String): List<ExitGateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(exits: List<ExitGateEntity>)

    @Query("DELETE FROM exit_gates")
    suspend fun deleteAll()
}

@Database(
    entities = [StationEntity::class, EdgeEntity::class, ExitGateEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MetroDatabase : RoomDatabase() {
    abstract fun stationDao(): StationDao
    abstract fun edgeDao(): EdgeDao
    abstract fun exitGateDao(): ExitGateDao
}
