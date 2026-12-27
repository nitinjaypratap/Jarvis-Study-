package com.jarvis.topper.quantum.data.repository

import com.jarvis.topper.quantum.data.local.dao.MeasurementDao
import com.jarvis.topper.quantum.data.local.entity.MeasurementPointEntity
import com.jarvis.topper.quantum.data.local.entity.MeasurementSessionEntity
import com.jarvis.topper.quantum.domain.accuracy.MeasurementConfidence
import com.jarvis.topper.quantum.domain.accuracy.MeasurementSource
import com.jarvis.topper.quantum.domain.accuracy.MeasurementStatus
import com.jarvis.topper.quantum.domain.model.MeasurementPoint
import com.jarvis.topper.quantum.domain.model.MeasurementType
import com.jarvis.topper.quantum.domain.model.Vec3
import com.jarvis.topper.quantum.domain.validation.QuantumValidator
import com.jarvis.topper.quantum.domain.validation.ValidationErrorCode
import com.jarvis.topper.quantum.domain.validation.ValidationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Domain-facing immutable view of a saved measurement session.
 */
data class SavedMeasurementSession(
    val sessionId: String,
    val name: String,
    val measurementType: MeasurementType,
    val unitPreference: String,
    val status: MeasurementStatus,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

interface MeasurementRepository {
    fun observeSessions(): Flow<List<SavedMeasurementSession>>
    fun observePoints(sessionId: String): Flow<List<MeasurementPoint>>
    suspend fun saveSession(
        session: SavedMeasurementSession,
        points: List<MeasurementPoint>
    ): ValidationResult<Unit>
    suspend fun getPoints(sessionId: String): List<MeasurementPoint>
    suspend fun deletePoint(pointId: String)
    suspend fun deleteSession(sessionId: String)
    suspend fun deleteAllSessions()
}

class RoomMeasurementRepository(
    private val measurementDao: MeasurementDao
) : MeasurementRepository {

    override fun observeSessions(): Flow<List<SavedMeasurementSession>> =
        measurementDao.observeAllSessions().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun observePoints(sessionId: String): Flow<List<MeasurementPoint>> =
        measurementDao.observePointsForSession(sessionId).map { entities ->
            entities.mapNotNull { it.toDomainOrNull() }
        }

    override suspend fun saveSession(
        session: SavedMeasurementSession,
        points: List<MeasurementPoint>
    ): ValidationResult<Unit> {
        val idCheck = QuantumValidator.validateNonBlankId(session.sessionId, "sessionId")
        if (idCheck is ValidationResult.Failure) return idCheck

        val nameCheck = QuantumValidator.validateNonBlankId(session.name, "sessionName")
        if (nameCheck is ValidationResult.Failure) return nameCheck

        for ((index, pt) in points.withIndex()) {
            val ptCheck = QuantumValidator.validateCoordinates(
                pt.positionMeters.x,
                pt.positionMeters.y,
                pt.positionMeters.z,
                field = "points[$index]"
            )
            if (ptCheck is ValidationResult.Failure) return ptCheck
            val tsCheck = QuantumValidator.validateTimestampNanos(pt.timestampNanos, "points[$index].timestampNanos")
            if (tsCheck is ValidationResult.Failure) return tsCheck
        }

        val sessionEntity = MeasurementSessionEntity(
            sessionId = session.sessionId,
            name = session.name.trim(),
            measurementType = session.measurementType.name,
            unitPreference = session.unitPreference,
            status = session.status.name,
            createdAtMillis = session.createdAtMillis,
            updatedAtMillis = session.updatedAtMillis
        )

        val nowMillis = session.updatedAtMillis
        val pointEntities = points.mapIndexed { index, point ->
            MeasurementPointEntity(
                pointId = point.id,
                sessionId = session.sessionId,
                orderIndex = index,
                xMeters = point.positionMeters.x,
                yMeters = point.positionMeters.y,
                zMeters = point.positionMeters.z,
                confidence = point.confidence.name,
                source = point.source.name,
                timestampNanos = point.timestampNanos,
                createdAtMillis = nowMillis
            )
        }

        return try {
            measurementDao.saveSessionWithPoints(sessionEntity, pointEntities)
            ValidationResult.Success(Unit)
        } catch (ex: Exception) {
            ValidationResult.failure(
                ValidationErrorCode.UNSUPPORTED_GEOMETRY,
                "storage",
                ex.message ?: "Failed to persist measurement session."
            )
        }
    }

    override suspend fun getPoints(sessionId: String): List<MeasurementPoint> =
        measurementDao.getPointsForSession(sessionId).mapNotNull { it.toDomainOrNull() }

    override suspend fun deletePoint(pointId: String) {
        measurementDao.deletePointById(pointId)
    }

    override suspend fun deleteSession(sessionId: String) {
        measurementDao.deleteSessionById(sessionId)
    }

    override suspend fun deleteAllSessions() {
        measurementDao.deleteAllSessions()
    }

    private fun MeasurementSessionEntity.toDomain(): SavedMeasurementSession =
        SavedMeasurementSession(
            sessionId = sessionId,
            name = name,
            measurementType = MeasurementType.entries.find { it.name == measurementType }
                ?: MeasurementType.DISTANCE,
            unitPreference = unitPreference,
            status = MeasurementStatus.entries.find { it.name == status }
                ?: MeasurementStatus.INVALID_GEOMETRY,
            createdAtMillis = createdAtMillis,
            updatedAtMillis = updatedAtMillis
        )

    private fun MeasurementPointEntity.toDomainOrNull(): MeasurementPoint? {
        val vec = Vec3.ofOrNull(xMeters, yMeters, zMeters) ?: return null
        val conf = MeasurementConfidence.entries.find { it.name == confidence }
            ?: MeasurementConfidence.INVALID
        val src = MeasurementSource.entries.find { it.name == source }
            ?: MeasurementSource.UNKNOWN
        return MeasurementPoint(
            id = pointId,
            positionMeters = vec,
            confidence = conf,
            source = src,
            timestampNanos = timestampNanos.coerceAtLeast(0L)
        )
    }
}
