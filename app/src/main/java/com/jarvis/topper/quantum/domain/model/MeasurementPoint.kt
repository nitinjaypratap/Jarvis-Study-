package com.jarvis.topper.quantum.domain.model

import com.jarvis.topper.quantum.domain.accuracy.MeasurementConfidence
import com.jarvis.topper.quantum.domain.accuracy.MeasurementSource

/**
 * Type of measurement session represented in Quantum.
 */
enum class MeasurementType {
    DISTANCE,
    MULTI_POINT,
    POLYGON_AREA,
    AREA_PRIMITIVE,
    VOLUME_PRIMITIVE,
    SPEED,
    ANGLE
}

/**
 * Immutable 3D measurement point with stable identifier and coordinates in meters.
 *
 * [timestampNanos] should come from a monotonic hardware clock (e.g., ARCore Frame
 * or SensorEvent timestamp) when supplied by future sensing modules.
 */
data class MeasurementPoint(
    val id: String,
    val positionMeters: Vec3,
    val confidence: MeasurementConfidence = MeasurementConfidence.INVALID,
    val source: MeasurementSource = MeasurementSource.MANUAL_INPUT,
    val timestampNanos: Long = 0L,
    val label: String = ""
) {
    init {
        require(id.isNotBlank()) { "MeasurementPoint id must not be blank" }
        require(timestampNanos >= 0L) { "timestampNanos must be non-negative, got $timestampNanos" }
    }
}

/**
 * Immutable independent measurement segment connecting two identified 3D points.
 */
data class MeasurementSegment(
    val id: String,
    val start: MeasurementPoint,
    val end: MeasurementPoint
) {
    init {
        require(id.isNotBlank()) { "MeasurementSegment id must not be blank" }
    }
}
