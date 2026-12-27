package com.jarvis.topper.quantum

import com.jarvis.topper.quantum.domain.accuracy.MeasurementConfidence
import com.jarvis.topper.quantum.domain.accuracy.MeasurementSource
import com.jarvis.topper.quantum.domain.accuracy.MeasurementStatus
import com.jarvis.topper.quantum.domain.accuracy.MeasurementUncertainty
import com.jarvis.topper.quantum.domain.accuracy.MeasurementValue
import com.jarvis.topper.quantum.domain.model.Vec3
import com.jarvis.topper.quantum.domain.motion.Pose6DoF
import com.jarvis.topper.quantum.domain.motion.Quaternion
import com.jarvis.topper.quantum.domain.units.DistanceUnit
import com.jarvis.topper.quantum.domain.units.SpeedUnit
import com.jarvis.topper.quantum.domain.units.UnitConverter
import com.jarvis.topper.quantum.domain.validation.QuantumValidator
import com.jarvis.topper.quantum.domain.validation.ValidationErrorCode
import com.jarvis.topper.quantum.domain.validation.ValidationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.cos
import kotlin.math.sin

class QuantumValidatorAndMotionTest {

    private val eps = 1e-9

    @Test
    fun validator_rejectsNaNAndInfinity() {
        assertEquals(
            ValidationErrorCode.NAN_VALUE,
            (QuantumValidator.validateFinite(Double.NaN, "x") as ValidationResult.Failure).errors.first().code
        )
        assertEquals(
            ValidationErrorCode.INFINITE_VALUE,
            (QuantumValidator.validateFinite(Double.POSITIVE_INFINITY, "x") as ValidationResult.Failure).errors.first().code
        )
        assertEquals(
            ValidationErrorCode.INFINITE_VALUE,
            (QuantumValidator.validateFinite(Double.NEGATIVE_INFINITY, "x") as ValidationResult.Failure).errors.first().code
        )
    }

    @Test
    fun validator_rejectsNegativeAndZeroDimensions() {
        assertEquals(
            ValidationErrorCode.NEGATIVE_DIMENSION,
            (QuantumValidator.validatePositiveDimension(-1.0, "length") as ValidationResult.Failure).errors.first().code
        )
        assertEquals(
            ValidationErrorCode.ZERO_DIMENSION,
            (QuantumValidator.validatePositiveDimension(0.0, "length") as ValidationResult.Failure).errors.first().code
        )
    }

    @Test
    fun validator_rejectsDegenerateTriangleInequality() {
        val res = QuantumValidator.validateTriangleSides(1.0, 2.0, 3.0)
        assertTrue(res is ValidationResult.Failure)
        assertEquals(
            ValidationErrorCode.DEGENERATE_TRIANGLE,
            (res as ValidationResult.Failure).errors.first().code
        )
    }

    @Test
    fun validator_rejectsMismatchedUnitConversion() {
        val res = UnitConverter.convert(5.0, DistanceUnit.M, SpeedUnit.METERS_PER_SECOND)
        assertTrue(res is ValidationResult.Failure)
        assertEquals(
            ValidationErrorCode.INVALID_UNIT_DIMENSION,
            (res as ValidationResult.Failure).errors.first().code
        )
    }

    @Test
    fun measurementValue_manualInputIsNotPhysicallyCalibrated() {
        val uncertainty = MeasurementUncertainty.unmeasured("m")
        assertNull(uncertainty.standardError)
        assertNull(uncertainty.expanded95Bound)

        val value = MeasurementValue(
            value = 2.5,
            unitSymbol = "m",
            status = MeasurementStatus.VALID,
            confidence = MeasurementConfidence.HIGH,
            source = MeasurementSource.MANUAL_INPUT,
            uncertainty = uncertainty
        )
        assertFalse(value.isPhysicallyCalibrated)
    }

    @Test
    fun pose6DoF_keepsStationaryObjectFixedUnderCameraTranslationAndRotation() {
        val stationaryWorldObject = Vec3(0.0, 0.0, 4.0)

        val poseAtT0 = Pose6DoF(
            positionMeters = Vec3(0.0, 0.0, 0.0),
            orientation = Quaternion.IDENTITY,
            timestampNanos = 1_000_000_000L
        )
        val halfAngle = Math.toRadians(30.0) / 2.0
        val poseAtT1 = Pose6DoF(
            positionMeters = Vec3(1.2, -0.3, 0.5),
            orientation = Quaternion(0.0, sin(halfAngle), 0.0, cos(halfAngle)),
            timestampNanos = 1_033_333_333L
        )

        val observedInCamT0 = poseAtT0.worldPointToCamera(stationaryWorldObject)
        val observedInCamT1 = poseAtT1.worldPointToCamera(stationaryWorldObject)

        val recoveredWorldT0 = poseAtT0.cameraPointToWorld(observedInCamT0)
        val recoveredWorldT1 = poseAtT1.cameraPointToWorld(observedInCamT1)

        assertEquals(0.0, recoveredWorldT0.distanceTo(recoveredWorldT1), eps)
    }
}
