package com.jarvis.topper.quantum.domain.geometry

import com.jarvis.topper.quantum.domain.accuracy.MeasurementConfidence
import com.jarvis.topper.quantum.domain.accuracy.MeasurementSource
import com.jarvis.topper.quantum.domain.accuracy.MeasurementStatus
import com.jarvis.topper.quantum.domain.accuracy.MeasurementUncertainty
import com.jarvis.topper.quantum.domain.model.DistanceResult
import com.jarvis.topper.quantum.domain.model.MeasurementPoint
import com.jarvis.topper.quantum.domain.model.MeasurementSegment
import com.jarvis.topper.quantum.domain.model.PolylineDistanceResult
import com.jarvis.topper.quantum.domain.model.Vec3
import com.jarvis.topper.quantum.domain.validation.QuantumValidator
import com.jarvis.topper.quantum.domain.validation.ValidationErrorCode
import com.jarvis.topper.quantum.domain.validation.ValidationResult

/**
 * Pure-Kotlin 3D distance engine operating strictly in SI meters (Double precision).
 */
object DistanceEngine {

    /**
     * Straight-line Euclidean 3D distance between raw coordinates A and B in meters.
     */
    fun distanceBetween(a: Vec3, b: Vec3): ValidationResult<Double> {
        return try {
            val d = a.distanceTo(b)
            QuantumValidator.validateFiniteResult(d, "distanceMeters")
        } catch (ex: IllegalArgumentException) {
            ValidationResult.failure(
                ValidationErrorCode.OVERFLOW_RISK,
                "distanceMeters",
                ex.message ?: "Distance calculation failed."
            )
        }
    }

    /**
     * Straight-line distance between two identified [MeasurementPoint] instances.
     */
    fun measureSegment(
        start: MeasurementPoint,
        end: MeasurementPoint,
        segmentId: String = "${start.id}->${end.id}"
    ): ValidationResult<DistanceResult> {
        val idCheck = QuantumValidator.validateNonBlankId(segmentId, "segmentId")
        if (idCheck is ValidationResult.Failure) return idCheck

        val distResult = distanceBetween(start.positionMeters, end.positionMeters)
        if (distResult is ValidationResult.Failure) return distResult
        val distanceMeters = (distResult as ValidationResult.Success).value

        val combinedConfidence = lowestConfidence(start.confidence, end.confidence)
        val combinedSource = if (start.source == end.source) start.source else MeasurementSource.UNKNOWN

        return ValidationResult.Success(
            DistanceResult(
                segmentId = segmentId,
                startPointId = start.id,
                endPointId = end.id,
                distanceMeters = distanceMeters,
                status = MeasurementStatus.VALID,
                confidence = combinedConfidence,
                source = combinedSource,
                uncertainty = MeasurementUncertainty.unmeasured("m")
            )
        )
    }

    /**
     * Multi-point connected path (A -> B -> C -> D).
     *
     * Computes:
     * - Individual segment lengths (AB, BC, CD)
     * - Total connected path distance (AB + BC + CD)
     * - Straight-line chord distance independently from first to final point (AD)
     */
    fun measurePolyline(points: List<MeasurementPoint>): ValidationResult<PolylineDistanceResult> {
        if (points.size < 2) {
            return ValidationResult.failure(
                ValidationErrorCode.INSUFFICIENT_POINTS,
                "points",
                "At least 2 points are required to measure a path distance (got ${points.size})."
            )
        }

        val segments = mutableListOf<DistanceResult>()
        var totalPath = 0.0
        var overallConfidence = points.first().confidence

        for (i in 0 until points.size - 1) {
            val segResult = measureSegment(points[i], points[i + 1])
            if (segResult is ValidationResult.Failure) return segResult
            val segment = (segResult as ValidationResult.Success).value
            segments += segment
            totalPath += segment.distanceMeters
            overallConfidence = lowestConfidence(overallConfidence, segment.confidence)
        }

        val totalCheck = QuantumValidator.validateFiniteResult(totalPath, "totalPathMeters")
        if (totalCheck is ValidationResult.Failure) return totalCheck

        val chordResult = distanceBetween(points.first().positionMeters, points.last().positionMeters)
        if (chordResult is ValidationResult.Failure) return chordResult
        val chordDistance = (chordResult as ValidationResult.Success).value

        return ValidationResult.Success(
            PolylineDistanceResult(
                segments = segments,
                totalPathMeters = totalPath,
                chordDistanceMeters = chordDistance,
                status = MeasurementStatus.VALID,
                confidence = overallConfidence
            )
        )
    }

    /**
     * Evaluates multiple independent segments (disjoint or connected).
     */
    fun measureIndependentSegments(segments: List<MeasurementSegment>): ValidationResult<List<DistanceResult>> {
        if (segments.isEmpty()) {
            return ValidationResult.failure(
                ValidationErrorCode.INSUFFICIENT_POINTS,
                "segments",
                "At least 1 segment is required."
            )
        }

        val results = mutableListOf<DistanceResult>()
        for (segment in segments) {
            val res = measureSegment(segment.start, segment.end, segment.id)
            if (res is ValidationResult.Failure) return res
            results += (res as ValidationResult.Success).value
        }
        return ValidationResult.Success(results)
    }

    private fun lowestConfidence(a: MeasurementConfidence, b: MeasurementConfidence): MeasurementConfidence {
        return when {
            a == MeasurementConfidence.INVALID || b == MeasurementConfidence.INVALID -> MeasurementConfidence.INVALID
            a == MeasurementConfidence.LOW || b == MeasurementConfidence.LOW -> MeasurementConfidence.LOW
            a == MeasurementConfidence.MEDIUM || b == MeasurementConfidence.MEDIUM -> MeasurementConfidence.MEDIUM
            else -> MeasurementConfidence.HIGH
        }
    }
}
