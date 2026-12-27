package com.jarvis.topper.quantum.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.jarvis.topper.quantum.data.local.entity.MeasurementPointEntity
import com.jarvis.topper.quantum.data.local.entity.MeasurementSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MeasurementDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: MeasurementSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPoints(points: List<MeasurementPointEntity>)

    @Transaction
    suspend fun saveSessionWithPoints(
        session: MeasurementSessionEntity,
        points: List<MeasurementPointEntity>
    ) {
        upsertSession(session)
        upsertPoints(points)
    }

    @Query("SELECT * FROM quantum_measurement_sessions ORDER BY createdAtMillis DESC")
    fun observeAllSessions(): Flow<List<MeasurementSessionEntity>>

    @Query("SELECT * FROM quantum_measurement_sessions WHERE sessionId = :sessionId LIMIT 1")
    suspend fun getSessionById(sessionId: String): MeasurementSessionEntity?

    @Query(
        "SELECT * FROM quantum_measurement_points " +
            "WHERE sessionId = :sessionId ORDER BY orderIndex ASC"
    )
    fun observePointsForSession(sessionId: String): Flow<List<MeasurementPointEntity>>

    @Query(
        "SELECT * FROM quantum_measurement_points " +
            "WHERE sessionId = :sessionId ORDER BY orderIndex ASC"
    )
    suspend fun getPointsForSession(sessionId: String): List<MeasurementPointEntity>

    @Query(
        "UPDATE quantum_measurement_sessions " +
            "SET status = :status, updatedAtMillis = :updatedAtMillis " +
            "WHERE sessionId = :sessionId"
    )
    suspend fun updateSessionStatus(sessionId: String, status: String, updatedAtMillis: Long)

    @Query("DELETE FROM quantum_measurement_points WHERE pointId = :pointId")
    suspend fun deletePointById(pointId: String)

    @Query("DELETE FROM quantum_measurement_sessions WHERE sessionId = :sessionId")
    suspend fun deleteSessionById(sessionId: String)

    @Query("DELETE FROM quantum_measurement_sessions")
    suspend fun deleteAllSessions()
}
