package com.jarvis.topper.quantum

import com.jarvis.topper.quantum.domain.units.AngleUnit
import com.jarvis.topper.quantum.domain.units.AreaUnit
import com.jarvis.topper.quantum.domain.units.DistanceUnit
import com.jarvis.topper.quantum.domain.units.SpeedUnit
import com.jarvis.topper.quantum.domain.units.UnitConverter
import com.jarvis.topper.quantum.domain.units.VolumeUnit
import com.jarvis.topper.quantum.domain.validation.ValidationErrorCode
import com.jarvis.topper.quantum.domain.validation.ValidationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class UnitConverterTest {

    private val eps = 1e-9

    @Test
    fun meterToCentimeter_exact() {
        val res = UnitConverter.convertDistance(2.35, DistanceUnit.M, DistanceUnit.CM)
        assertTrue(res is ValidationResult.Success)
        assertEquals(235.0, (res as ValidationResult.Success).value, eps)
    }

    @Test
    fun kilometerToMeter_exact() {
        val res = UnitConverter.convertDistance(1.75, DistanceUnit.KM, DistanceUnit.M)
        assertTrue(res is ValidationResult.Success)
        assertEquals(1750.0, (res as ValidationResult.Success).value, eps)
    }

    @Test
    fun squareMeterToSquareFoot_exact() {
        val res = UnitConverter.convertArea(1.0, AreaUnit.M2, AreaUnit.FT2)
        assertTrue(res is ValidationResult.Success)
        assertEquals(10.763910416709722, (res as ValidationResult.Success).value, 1e-7)
    }

    @Test
    fun cubicMeterToLiter_exact() {
        val res = UnitConverter.convertVolume(1.5, VolumeUnit.M3, VolumeUnit.L)
        assertTrue(res is ValidationResult.Success)
        assertEquals(1500.0, (res as ValidationResult.Success).value, eps)
    }

    @Test
    fun metersPerSecondToKmPerHour_exact() {
        val res = UnitConverter.convertSpeed(10.0, SpeedUnit.METERS_PER_SECOND, SpeedUnit.KM_PER_HOUR)
        assertTrue(res is ValidationResult.Success)
        assertEquals(36.0, (res as ValidationResult.Success).value, eps)
    }

    @Test
    fun degreesToRadians_exact() {
        val res = UnitConverter.convertAngle(180.0, AngleUnit.DEGREES, AngleUnit.RADIANS)
        assertTrue(res is ValidationResult.Success)
        assertEquals(PI, (res as ValidationResult.Success).value, eps)
    }

    @Test
    fun roundTripConversions_preservePrecision() {
        val original = 42.195

        DistanceUnit.entries.forEach { unit ->
            val forward = (UnitConverter.convertDistance(original, DistanceUnit.M, unit) as ValidationResult.Success).value
            val back = (UnitConverter.convertDistance(forward, unit, DistanceUnit.M) as ValidationResult.Success).value
            assertEquals(original, back, 1e-9)
        }
        AreaUnit.entries.forEach { unit ->
            val forward = (UnitConverter.convertArea(original, AreaUnit.M2, unit) as ValidationResult.Success).value
            val back = (UnitConverter.convertArea(forward, unit, AreaUnit.M2) as ValidationResult.Success).value
            assertEquals(original, back, 1e-9)
        }
        VolumeUnit.entries.forEach { unit ->
            val forward = (UnitConverter.convertVolume(original, VolumeUnit.M3, unit) as ValidationResult.Success).value
            val back = (UnitConverter.convertVolume(forward, unit, VolumeUnit.M3) as ValidationResult.Success).value
            assertEquals(original, back, 1e-8)
        }
        SpeedUnit.entries.forEach { unit ->
            val forward = (UnitConverter.convertSpeed(original, SpeedUnit.METERS_PER_SECOND, unit) as ValidationResult.Success).value
            val back = (UnitConverter.convertSpeed(forward, unit, SpeedUnit.METERS_PER_SECOND) as ValidationResult.Success).value
            assertEquals(original, back, 1e-9)
        }
        AngleUnit.entries.forEach { unit ->
            val forward = (UnitConverter.convertAngle(original, AngleUnit.DEGREES, unit) as ValidationResult.Success).value
            val back = (UnitConverter.convertAngle(forward, unit, AngleUnit.DEGREES) as ValidationResult.Success).value
            assertEquals(original, back, 1e-9)
        }
    }

    @Test
    fun crossDimensionConversion_isRejected() {
        val res = UnitConverter.convert(10.0, AreaUnit.M2, DistanceUnit.M)
        assertTrue(res is ValidationResult.Failure)
        assertEquals(
            ValidationErrorCode.INVALID_UNIT_DIMENSION,
            (res as ValidationResult.Failure).errors.first().code
        )
    }
}
