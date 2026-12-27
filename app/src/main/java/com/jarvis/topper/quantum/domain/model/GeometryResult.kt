package com.jarvis.topper.quantum.domain.model

import com.jarvis.topper.quantum.domain.accuracy.MeasurementConfidence
import com.jarvis.topper.quantum.domain.accuracy.MeasurementSource
import com.jarvis.topper.quantum.domain.accuracy.MeasurementStatus
import com.jarvis.topper.quantum.domain.accuracy.MeasurementUncertainty

/**
 * Single segment distance result in SI meters.
 */
data class DistanceResult(
    val segmentId: String,
    val startPointId: String,
    val endPointId: String,
    val distanceMeters: Double,
    val status: MeasurementStatus,
    val confidence: MeasurementConfidence,
    val source: MeasurementSource,
    val uncertainty: MeasurementUncertainty? = null
)

/**
 * Multi-point connected path result (A -> B -> C -> ...).
 * Separates cumulative [totalPathMeters] from straight-line [chordDistanceMeters] (first -> last).
 */
data class PolylineDistanceResult(
    val segments: List<DistanceResult>,
    val totalPathMeters: Double,
    val chordDistanceMeters: Double,
    val status: MeasurementStatus,
    val confidence: MeasurementConfidence
)

/**
 * Area computation result strictly in SI square meters (m^2).
 */
data class AreaResult(
    val shapeName: String,
    val areaSquareMeters: Double,
    val perimeterMeters: Double? = null,
    val planarityResidualMaxMeters: Double = 0.0,
    val planarityResidualRmsMeters: Double = 0.0,
    val planeNormal: Vec3? = null,
    val isConcave: Boolean = false,
    val status: MeasurementStatus,
    val confidence: MeasurementConfidence,
    val source: MeasurementSource,
    val uncertainty: MeasurementUncertainty? = null,
    val note: String? = null
)

/**
 * Primitive volume computation result strictly in SI cubic meters (m^3).
 *
 * NOTE: Primitive geometric formulas do NOT constitute irregular 3D object scanning.
 */
data class VolumeResult(
    val shapeName: String,
    val volumeCubicMeters: Double,
    val surfaceAreaSquareMeters: Double? = null,
    val status: MeasurementStatus,
    val confidence: MeasurementConfidence,
    val source: MeasurementSource,
    val uncertainty: MeasurementUncertainty? = null,
    val note: String = "Calculated from primitive geometric formula; not irregular 3D object scanning."
)
