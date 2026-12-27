package com.jarvis.topper.quantum

import com.jarvis.topper.quantum.domain.accuracy.MeasurementConfidence
import com.jarvis.topper.quantum.domain.accuracy.MeasurementSource
import com.jarvis.topper.quantum.domain.geometry.DistanceEngine
import com.jarvis.topper.quantum.domain.model.MeasurementPoint
import com.jarvis.topper.quantum.domain.model.MeasurementSegment
import com.jarvis.topper.quantum.domain.model.Vec3
import com.jarvis.topper.quantum.domain.validation.ValidationErrorCode
import com.jarvis.topper.quantum.domain.validation.ValidationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

class Vec3AndDistanceEngineTest {

    private val eps = 1e-9

    @Test
    fun vec3_basicOperationsAndNormalization() {
        val a = Vec3(3.0, 4.0, 0.0)
        val b = Vec3(1.0, 2.0, 3.0)

        assertEquals(Vec3(4.0, 6.0, 3.0), a + b)
        assertEquals(Vec3(2.0, 2.0, -3.0), a - b)
        assertEquals(Vec3(6.0, 8.0, 0.0), a * 2.0)
        assertEquals(Vec3(1.5, 2.0, 0.0), a / 2.0)
        assertEquals(11.0, a.dot(b), eps)
        assertEquals(Vec3(12.0, -9.0, 2.0), a.cross(b))
        assertEquals(5.0, a.magnitude(), eps)
        assertEquals(1.0, a.normalized().magnitude(), eps)
        assertNull(Vec3.ZERO.normalizedOrNull())
    }

    @Test(expected = IllegalArgumentException::class)
    fun vec3_rejectsNaN() {
        Vec3(Double.NaN, 0.0, 0.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun vec3_rejectsInfinity() {
        Vec3(0.0, Double.POSITIVE_INFINITY, 0.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun vec3_rejectsDivisionByZero() {
        Vec3(1.0, 2.0, 3.0) / 0.0
    }

    @Test
    fun distance_345TriangleIn2D() {
        val a = Vec3(0.0, 0.0, 0.0)
        val b = Vec3(3.0, 4.0, 0.0)
        val res = DistanceEngine.distanceBetween(a, b)
        assertTrue(res is ValidationResult.Success)
        assertEquals(5.0, (res as ValidationResult.Success).value, eps)
    }

    @Test
    fun distance_3DPoints() {
        val a = Vec3(1.0, 2.0, 3.0)
        val b = Vec3(4.0, 6.0, 15.0) // delta = (3, 4, 12) => 13
        val res = DistanceEngine.distanceBetween(a, b)
        assertTrue(res is ValidationResult.Success)
        assertEquals(13.0, (res as ValidationResult.Success).value, eps)
    }

    @Test
    fun polyline_computesTotalPathAndChordIndependently() {
        val pts = listOf(
            MeasurementPoint("pA", Vec3(0.0, 0.0, 0.0), MeasurementConfidence.HIGH, MeasurementSource.MANUAL_INPUT),
            MeasurementPoint("pB", Vec3(3.0, 0.0, 0.0), MeasurementConfidence.HIGH, MeasurementSource.MANUAL_INPUT),
            MeasurementPoint("pC", Vec3(3.0, 4.0, 0.0), MeasurementConfidence.MEDIUM, MeasurementSource.MANUAL_INPUT),
            MeasurementPoint("pD", Vec3(0.0, 4.0, 0.0), MeasurementConfidence.HIGH, MeasurementSource.MANUAL_INPUT)
        )
        val res = DistanceEngine.measurePolyline(pts)
        assertTrue(res is ValidationResult.Success)
        val poly = (res as ValidationResult.Success).value
        assertEquals(3, poly.segments.size)
        assertEquals(10.0, poly.totalPathMeters, eps) // 3 + 4 + 3
        assertEquals(4.0, poly.chordDistanceMeters, eps) // A -> D
        assertEquals(MeasurementConfidence.MEDIUM, poly.confidence)
    }

    @Test
    fun independentSegments_returnsEachLength() {
        val s1 = MeasurementSegment(
            "s1",
            MeasurementPoint("a1", Vec3(0.0, 0.0, 0.0)),
            MeasurementPoint("a2", Vec3(1.0, 1.0, 1.0))
        )
        val s2 = MeasurementSegment(
            "s2",
            MeasurementPoint("b1", Vec3(10.0, 0.0, 0.0)),
            MeasurementPoint("b2", Vec3(10.0, 2.5, 0.0))
        )
        val res = DistanceEngine.measureIndependentSegments(listOf(s1, s2))
        assertTrue(res is ValidationResult.Success)
        val list = (res as ValidationResult.Success).value
        assertEquals(2, list.size)
        assertEquals(sqrt(3.0), list[0].distanceMeters, eps)
        assertEquals(2.5, list[1].distanceMeters, eps)
    }

    @Test
    fun distance_handlesLargeCoordinatesWithoutOverflow() {
        val a = Vec3(0.0, 0.0, 0.0)
        val b = Vec3(3e150, 4e150, 0.0) // naive dx*dx would overflow Double
        val res = DistanceEngine.distanceBetween(a, b)
        assertTrue(res is ValidationResult.Success)
        assertEquals(5e150, (res as ValidationResult.Success).value, 1e141)
    }

    @Test
    fun polyline_rejectsInsufficientPoints() {
        val res = DistanceEngine.measurePolyline(
            listOf(MeasurementPoint("only", Vec3.ZERO))
        )
        assertTrue(res is ValidationResult.Failure)
        assertEquals(
            ValidationErrorCode.INSUFFICIENT_POINTS,
            (res as ValidationResult.Failure).errors.first().code
        )
    }

    @Test
    fun vec3_ofOrNullReturnsNullOnInvalidCoordinates() {
        assertNull(Vec3.ofOrNull(Double.NaN, 1.0, 2.0))
        assertNull(Vec3.ofOrNull(1.0, Double.NEGATIVE_INFINITY, 2.0))
    }
}
