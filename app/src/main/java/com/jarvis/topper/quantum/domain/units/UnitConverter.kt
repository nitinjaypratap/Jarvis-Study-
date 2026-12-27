package com.jarvis.topper.quantum.domain.units

import com.jarvis.topper.quantum.domain.validation.QuantumValidator
import com.jarvis.topper.quantum.domain.validation.ValidationResult
import java.util.Locale

/**
 * Dimension-safe Double-precision unit conversion engine.
 *
 * Always performs conversions through the dimension's SI base unit without rounding.
 * Use [formatForDisplay] strictly at the presentation boundary.
 */
object UnitConverter {

    fun convert(value: Double, from: QuantumUnit, to: QuantumUnit): ValidationResult<Double> {
        val valueCheck = QuantumValidator.validateFinite(value, "value")
        if (valueCheck is ValidationResult.Failure) return valueCheck

        val matchCheck = QuantumValidator.validateUnitMatch(from, to)
        if (matchCheck is ValidationResult.Failure) return matchCheck

        if (from == to) {
            return ValidationResult.Success(value)
        }

        val siValue = value * from.toSiFactor
        val siCheck = QuantumValidator.validateFiniteResult(siValue, "siValue")
        if (siCheck is ValidationResult.Failure) return siCheck

        val converted = siValue / to.toSiFactor
        return QuantumValidator.validateFiniteResult(converted, "convertedValue")
    }

    fun convertDistance(value: Double, from: DistanceUnit, to: DistanceUnit): ValidationResult<Double> =
        convert(value, from, to)

    fun convertArea(value: Double, from: AreaUnit, to: AreaUnit): ValidationResult<Double> =
        convert(value, from, to)

    fun convertVolume(value: Double, from: VolumeUnit, to: VolumeUnit): ValidationResult<Double> =
        convert(value, from, to)

    fun convertSpeed(value: Double, from: SpeedUnit, to: SpeedUnit): ValidationResult<Double> =
        convert(value, from, to)

    fun convertAngle(value: Double, from: AngleUnit, to: AngleUnit): ValidationResult<Double> =
        convert(value, from, to)

    fun toMeters(value: Double, from: DistanceUnit): ValidationResult<Double> =
        convertDistance(value, from, DistanceUnit.M)

    fun toSquareMeters(value: Double, from: AreaUnit): ValidationResult<Double> =
        convertArea(value, from, AreaUnit.M2)

    fun toCubicMeters(value: Double, from: VolumeUnit): ValidationResult<Double> =
        convertVolume(value, from, VolumeUnit.M3)

    fun toMetersPerSecond(value: Double, from: SpeedUnit): ValidationResult<Double> =
        convertSpeed(value, from, SpeedUnit.METERS_PER_SECOND)

    fun toRadians(value: Double, from: AngleUnit): ValidationResult<Double> =
        convertAngle(value, from, AngleUnit.RADIANS)

    /**
     * Rounds a value strictly for display text; never feed formatted output back into math.
     */
    fun formatForDisplay(value: Double, unit: QuantumUnit, decimalPlaces: Int = 2): String {
        require(value.isFinite()) { "Cannot format non-finite value: $value" }
        require(decimalPlaces in 0..10) { "decimalPlaces must be in 0..10, got $decimalPlaces" }
        return String.format(Locale.US, "%.${decimalPlaces}f %s", value, unit.symbol)
    }
}
