package com.jarvis.topper.quantum.domain.geometry

import com.jarvis.topper.quantum.domain.accuracy.MeasurementConfidence
import com.jarvis.topper.quantum.domain.accuracy.MeasurementSource
import com.jarvis.topper.quantum.domain.accuracy.MeasurementStatus
import com.jarvis.topper.quantum.domain.accuracy.MeasurementUncertainty
import com.jarvis.topper.quantum.domain.model.VolumeResult
import com.jarvis.topper.quantum.domain.validation.QuantumValidator
import com.jarvis.topper.quantum.domain.validation.ValidationResult
import kotlin.math.PI

/**
 * Pure-Kotlin primitive volume calculation engine operating strictly in SI cubic meters (m^3).
 *
 * NOTE: Primitive geometric formulas (cube, cuboid, cylinder, sphere) do NOT represent
 * irregular 3D object scanning. Irregular volume estimation requires multi-view depth
 * reconstruction in a future sensing phase.
 */
object VolumeEngine {

    private const val PRIMITIVE_NOTE =
        "Computed from primitive geometric formula using supplied dimensions; not irregular 3D object scanning."

    fun cubeVolume(
        edgeMeters: Double,
        source: MeasurementSource = MeasurementSource.MANUAL_INPUT
    ): ValidationResult<VolumeResult> {
        val check = QuantumValidator.validatePositiveDimension(edgeMeters, "edgeMeters")
        if (check is ValidationResult.Failure) return check
        val overflowCheck = QuantumValidator.validateProductOverflow(
            edgeMeters, edgeMeters, edgeMeters,
            field = "cubeVolume"
        )
        if (overflowCheck is ValidationResult.Failure) return overflowCheck

        val volume = edgeMeters * edgeMeters * edgeMeters
        val surfaceArea = 6.0 * edgeMeters * edgeMeters
        return ValidationResult.Success(
            VolumeResult(
                shapeName = "Cube",
                volumeCubicMeters = volume,
                surfaceAreaSquareMeters = if (surfaceArea.isFinite()) surfaceArea else null,
                status = MeasurementStatus.VALID,
                confidence = confidenceFor(source),
                source = source,
                uncertainty = MeasurementUncertainty.unmeasured("m³"),
                note = PRIMITIVE_NOTE
            )
        )
    }

    fun cuboidVolume(
        lengthMeters: Double,
        widthMeters: Double,
        heightMeters: Double,
        source: MeasurementSource = MeasurementSource.MANUAL_INPUT
    ): ValidationResult<VolumeResult> {
        val lCheck = QuantumValidator.validatePositiveDimension(lengthMeters, "lengthMeters")
        if (lCheck is ValidationResult.Failure) return lCheck
        val wCheck = QuantumValidator.validatePositiveDimension(widthMeters, "widthMeters")
        if (wCheck is ValidationResult.Failure) return wCheck
        val hCheck = QuantumValidator.validatePositiveDimension(heightMeters, "heightMeters")
        if (hCheck is ValidationResult.Failure) return hCheck

        val overflowCheck = QuantumValidator.validateProductOverflow(
            lengthMeters, widthMeters, heightMeters,
            field = "cuboidVolume"
        )
        if (overflowCheck is ValidationResult.Failure) return overflowCheck

        val volume = lengthMeters * widthMeters * heightMeters
        val surfaceArea = 2.0 * (
            lengthMeters * widthMeters +
                widthMeters * heightMeters +
                heightMeters * lengthMeters
            )
        return ValidationResult.Success(
            VolumeResult(
                shapeName = "Cuboid",
                volumeCubicMeters = volume,
                surfaceAreaSquareMeters = if (surfaceArea.isFinite()) surfaceArea else null,
                status = MeasurementStatus.VALID,
                confidence = confidenceFor(source),
                source = source,
                uncertainty = MeasurementUncertainty.unmeasured("m³"),
                note = PRIMITIVE_NOTE
            )
        )
    }

    fun cylinderVolume(
        radiusMeters: Double,
        heightMeters: Double,
        source: MeasurementSource = MeasurementSource.MANUAL_INPUT
    ): ValidationResult<VolumeResult> {
        val rCheck = QuantumValidator.validateRadius(radiusMeters, "radiusMeters")
        if (rCheck is ValidationResult.Failure) return rCheck
        val hCheck = QuantumValidator.validatePositiveDimension(heightMeters, "heightMeters")
        if (hCheck is ValidationResult.Failure) return hCheck

        val overflowCheck = QuantumValidator.validateProductOverflow(
            PI, radiusMeters, radiusMeters, heightMeters,
            field = "cylinderVolume"
        )
        if (overflowCheck is ValidationResult.Failure) return overflowCheck

        val volume = PI * radiusMeters * radiusMeters * heightMeters
        val surfaceArea = 2.0 * PI * radiusMeters * (radiusMeters + heightMeters)
        return ValidationResult.Success(
            VolumeResult(
                shapeName = "Cylinder",
                volumeCubicMeters = volume,
                surfaceAreaSquareMeters = if (surfaceArea.isFinite()) surfaceArea else null,
                status = MeasurementStatus.VALID,
                confidence = confidenceFor(source),
                source = source,
                uncertainty = MeasurementUncertainty.unmeasured("m³"),
                note = PRIMITIVE_NOTE
            )
        )
    }

    fun sphereVolume(
        radiusMeters: Double,
        source: MeasurementSource = MeasurementSource.MANUAL_INPUT
    ): ValidationResult<VolumeResult> {
        val rCheck = QuantumValidator.validateRadius(radiusMeters, "radiusMeters")
        if (rCheck is ValidationResult.Failure) return rCheck

        val overflowCheck = QuantumValidator.validateProductOverflow(
            4.0 / 3.0, PI, radiusMeters, radiusMeters, radiusMeters,
            field = "sphereVolume"
        )
        if (overflowCheck is ValidationResult.Failure) return overflowCheck

        val volume = (4.0 / 3.0) * PI * radiusMeters * radiusMeters * radiusMeters
        val surfaceArea = 4.0 * PI * radiusMeters * radiusMeters
        return ValidationResult.Success(
            VolumeResult(
                shapeName = "Sphere",
                volumeCubicMeters = volume,
                surfaceAreaSquareMeters = if (surfaceArea.isFinite()) surfaceArea else null,
                status = MeasurementStatus.VALID,
                confidence = confidenceFor(source),
                source = source,
                uncertainty = MeasurementUncertainty.unmeasured("m³"),
                note = PRIMITIVE_NOTE
            )
        )
    }

    private fun confidenceFor(source: MeasurementSource): MeasurementConfidence =
        if (source == MeasurementSource.UNKNOWN) MeasurementConfidence.INVALID else MeasurementConfidence.HIGH
}
