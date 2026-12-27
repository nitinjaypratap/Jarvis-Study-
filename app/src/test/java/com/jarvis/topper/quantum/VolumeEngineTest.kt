package com.jarvis.topper.quantum

import com.jarvis.topper.quantum.domain.geometry.VolumeEngine
import com.jarvis.topper.quantum.domain.validation.ValidationErrorCode
import com.jarvis.topper.quantum.domain.validation.ValidationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class VolumeEngineTest {

    private val eps = 1e-9

    @Test
    fun cubeVolume_exact() {
        val res = VolumeEngine.cubeVolume(3.0)
        assertTrue(res is ValidationResult.Success)
        val vol = (res as ValidationResult.Success).value
        assertEquals(27.0, vol.volumeCubicMeters, eps)
        assertEquals(54.0, vol.surfaceAreaSquareMeters!!, eps)
    }

    @Test
    fun cuboidVolume_exact() {
        val res = VolumeEngine.cuboidVolume(2.0, 3.0, 4.0)
        assertTrue(res is ValidationResult.Success)
        val vol = (res as ValidationResult.Success).value
        assertEquals(24.0, vol.volumeCubicMeters, eps)
        assertEquals(52.0, vol.surfaceAreaSquareMeters!!, eps)
    }

    @Test
    fun cylinderVolume_exact() {
        val r = 2.0
        val h = 5.0
        val res = VolumeEngine.cylinderVolume(r, h)
        assertTrue(res is ValidationResult.Success)
        val vol = (res as ValidationResult.Success).value
        assertEquals(PI * r * r * h, vol.volumeCubicMeters, eps)
        assertEquals(2.0 * PI * r * (r + h), vol.surfaceAreaSquareMeters!!, eps)
    }

    @Test
    fun sphereVolume_exact() {
        val r = 1.5
        val res = VolumeEngine.sphereVolume(r)
        assertTrue(res is ValidationResult.Success)
        val vol = (res as ValidationResult.Success).value
        assertEquals((4.0 / 3.0) * PI * r * r * r, vol.volumeCubicMeters, eps)
        assertEquals(4.0 * PI * r * r, vol.surfaceAreaSquareMeters!!, eps)
    }

    @Test
    fun sphereAndCylinder_rejectZeroRadius() {
        val s = VolumeEngine.sphereVolume(0.0)
        assertTrue(s is ValidationResult.Failure)
        assertEquals(
            ValidationErrorCode.INVALID_RADIUS,
            (s as ValidationResult.Failure).errors.first().code
        )

        val c = VolumeEngine.cylinderVolume(0.0, 2.0)
        assertTrue(c is ValidationResult.Failure)
        assertEquals(
            ValidationErrorCode.INVALID_RADIUS,
            (c as ValidationResult.Failure).errors.first().code
        )
    }

    @Test
    fun volumes_rejectNegativeDimensions() {
        assertEquals(
            ValidationErrorCode.NEGATIVE_DIMENSION,
            (VolumeEngine.cubeVolume(-2.0) as ValidationResult.Failure).errors.first().code
        )
        assertEquals(
            ValidationErrorCode.NEGATIVE_DIMENSION,
            (VolumeEngine.cuboidVolume(1.0, -3.0, 2.0) as ValidationResult.Failure).errors.first().code
        )
        assertEquals(
            ValidationErrorCode.INVALID_RADIUS,
            (VolumeEngine.sphereVolume(-1.0) as ValidationResult.Failure).errors.first().code
        )
    }

    @Test
    fun volumes_rejectLargeOverflowDimensions() {
        val cube = VolumeEngine.cubeVolume(1e120)
        assertTrue(cube is ValidationResult.Failure)
        assertEquals(
            ValidationErrorCode.OVERFLOW_RISK,
            (cube as ValidationResult.Failure).errors.first().code
        )

        val sphere = VolumeEngine.sphereVolume(1e150)
        assertTrue(sphere is ValidationResult.Failure)
        assertEquals(
            ValidationErrorCode.OVERFLOW_RISK,
            (sphere as ValidationResult.Failure).errors.first().code
        )
    }
}
