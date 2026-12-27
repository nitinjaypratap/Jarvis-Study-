package com.jarvis.topper.quantum.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity storing an ordered 3D measurement vertex in SI meters.
 * Cascading delete removes child points cleanly when the parent session is erased.
 */
@Entity(
    tableName = "quantum_measurement_points",
    foreignKeys = [
        ForeignKey(
            entity = MeasurementSessionEntity::class,
            parentColumns = ["sessionId"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["sessionId"]),
        Index(value = ["sessionId", "orderIndex"])
    ]
)
data class MeasurementPointEntity(
    @PrimaryKey
    val pointId: String,
    val sessionId: String,
    val orderIndex: Int,
    val xMeters: Double,
    val yMeters: Double,
    val zMeters: Double,
    val confidence: String,
    val source: String,
    val timestampNanos: Long,
    val createdAtMillis: Long
)
