package com.jarvis.topper.quantum.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity storing metadata for a Quantum measurement session.
 * Coordinates live in child [MeasurementPointEntity] rows in SI meters.
 */
@Entity(
    tableName = "quantum_measurement_sessions",
    indices = [
        Index(value = ["createdAtMillis"])
    ]
)
data class MeasurementSessionEntity(
    @PrimaryKey
    val sessionId: String,
    val name: String,
    val measurementType: String,
    val unitPreference: String,
    val status: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)
