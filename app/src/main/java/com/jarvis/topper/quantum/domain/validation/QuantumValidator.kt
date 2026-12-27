package com.jarvis.topper.quantum.domain.validation

import com.jarvis.topper.quantum.domain.model.Vec3
import com.jarvis.topper.quantum.domain.units.QuantumUnit
import kotlin.math.abs

/**
 * Centralized validation engine for all Quantum inputs, coordinates, dimensions,
 * units, and polygons. Always returns structured [ValidationResult] errors.
 */
object QuantumValidator {

    const val DUPLICATE_POINT_TOLERANCE_METERS = 1e-6
    const val MIN_POLYGON_AREA_SQ_METERS = 1e-10
    const val MIN_TRIANGLE_AREA_SQ_METERS = 1e-10
    const val DEFAULT_MAX_SAFE_DIMENSION = 1e9

    fun validateFinite(value: Double, field: String): ValidationResult<Double> {
        if (value.isNaN()) {
            return ValidationResult.failure(
                ValidationErrorCode.NAN_VALUE,
                field,
                "$field must be a valid number (got NaN)."
            )
        }
        if (value.isInfinite()) {
            return ValidationResult.failure(
                ValidationErrorCode.INFINITE_VALUE,
                field,
                "$field must be finite (got $value)."
            )
        }
        return ValidationResult.Success(value)
    }

    fun validateNonNegative(value: Double, field: String): ValidationResult<Double> {
        val finite = validateFinite(value, field)
        if (finite is ValidationResult.Failure) return finite
        if (value < 0.0) {
            return ValidationResult.failure(
                ValidationErrorCode.NEGATIVE_DIMENSION,
                field,
                "$field cannot be negative (got $value)."
            )
        }
        return ValidationResult.Success(value)
    }

    fun validatePositiveDimension(
        value: Double,
        field: String,
        maxSafeValue: Double = DEFAULT_MAX_SAFE_DIMENSION
    ): ValidationResult<Double> {
        val finite = validateFinite(value, field)
        if (finite is ValidationResult.Failure) return finite
        if (value < 0.0) {
            return ValidationResult.failure(
                ValidationErrorCode.NEGATIVE_DIMENSION,
                field,
                "$field cannot be negative (got $value)."
            )
        }
        if (value == 0.0) {
            return ValidationResult.failure(
                ValidationErrorCode.ZERO_DIMENSION,
                field,
                "$field must be greater than zero."
            )
        }
        if (value > maxSafeValue) {
            return ValidationResult.failure(
                ValidationErrorCode.OVERFLOW_RISK,
                field,
                "$field exceeds safe computational limit ($maxSafeValue)."
            )
        }
        return ValidationResult.Success(value)
    }

    fun validateRadius(
        radius: Double,
        field: String = "radius",
        maxSafeRadius: Double = DEFAULT_MAX_SAFE_DIMENSION
    ): ValidationResult<Double> {
        val finite = validateFinite(radius, field)
        if (finite is ValidationResult.Failure) return finite
        if (radius <= 0.0) {
            return ValidationResult.failure(
                ValidationErrorCode.INVALID_RADIUS,
                field,
                "$field must be strictly positive (got $radius)."
            )
        }
        if (radius > maxSafeRadius) {
            return ValidationResult.failure(
                ValidationErrorCode.OVERFLOW_RISK,
                field,
                "$field exceeds safe computational limit ($maxSafeRadius)."
            )
        }
        return ValidationResult.Success(radius)
    }

    fun validateCoordinates(
        x: Double,
        y: Double,
        z: Double,
        field: String = "point"
    ): ValidationResult<Vec3> {
        val errors = mutableListOf<ValidationError>()
        (validateFinite(x, "$field.x") as? ValidationResult.Failure)?.let { errors += it.errors }
        (validateFinite(y, "$field.y") as? ValidationResult.Failure)?.let { errors += it.errors }
        (validateFinite(z, "$field.z") as? ValidationResult.Failure)?.let { errors += it.errors }
        return if (errors.isNotEmpty()) {
            ValidationResult.Failure(errors)
        } else {
            ValidationResult.Success(Vec3(x, y, z))
        }
    }

    fun validateNonBlankId(id: String, field: String = "id"): ValidationResult<String> {
        return if (id.isBlank()) {
            ValidationResult.failure(
                ValidationErrorCode.EMPTY_IDENTIFIER,
                field,
                "$field must not be blank."
            )
        } else {
            ValidationResult.Success(id)
        }
    }

    fun validateTimestampNanos(timestampNanos: Long, field: String = "timestampNanos"): ValidationResult<Long> {
        return if (timestampNanos < 0L) {
            ValidationResult.failure(
                ValidationErrorCode.INVALID_TIMESTAMP,
                field,
                "$field must be non-negative (got $timestampNanos)."
            )
        } else {
            ValidationResult.Success(timestampNanos)
        }
    }

    fun validateUnitMatch(from: QuantumUnit, to: QuantumUnit): ValidationResult<Unit> {
        return if (from.dimension != to.dimension) {
            ValidationResult.failure(
                ValidationErrorCode.INVALID_UNIT_DIMENSION,
                "unit",
                "Cannot convert ${from.symbol} (${from.dimension}) to ${to.symbol} (${to.dimension})."
            )
        } else {
            ValidationResult.Success(Unit)
        }
    }

    fun validateFiniteResult(value: Double, field: String = "result"): ValidationResult<Double> {
        if (value.isNaN() || value.isInfinite()) {
            return ValidationResult.failure(
                ValidationErrorCode.OVERFLOW_RISK,
                field,
                "$field overflowed to non-finite value ($value)."
            )
        }
        return ValidationResult.Success(value)
    }

    /**
     * Checks that consecutive vertices (and optionally closing vertex vs first vertex)
     * are not identical within [toleranceMeters].
     */
    fun validateNoDuplicateConsecutivePoints(
        vertices: List<Vec3>,
        closed: Boolean,
        toleranceMeters: Double = DUPLICATE_POINT_TOLERANCE_METERS
    ): ValidationResult<List<Vec3>> {
        if (vertices.size < 2) return ValidationResult.Success(vertices)
        for (i in 0 until vertices.size - 1) {
            if (vertices[i].distanceTo(vertices[i + 1]) <= toleranceMeters) {
                return ValidationResult.failure(
                    ValidationErrorCode.DUPLICATE_CONSECUTIVE_POINTS,
                    "vertices[$i..${i + 1}]",
                    "Consecutive polygon vertices $i and ${i + 1} are identical or closer than $toleranceMeters m."
                )
            }
        }
        if (closed && vertices.size >= 3 && vertices.last().distanceTo(vertices.first()) <= toleranceMeters) {
            return ValidationResult.failure(
                ValidationErrorCode.DUPLICATE_CONSECUTIVE_POINTS,
                "vertices[${vertices.lastIndex}, 0]",
                "Closing vertex duplicates the starting vertex. Pass unique ordered vertices."
            )
        }
        return ValidationResult.Success(vertices)
    }

    /**
     * Checks the triangle inequality and non-zero degeneracy margin for three edge lengths.
     */
    fun validateTriangleSides(a: Double, b: Double, c: Double): ValidationResult<Triple<Double, Double, Double>> {
        val errors = mutableListOf<ValidationError>()
        (validatePositiveDimension(a, "sideA") as? ValidationResult.Failure)?.let { errors += it.errors }
        (validatePositiveDimension(b, "sideB") as? ValidationResult.Failure)?.let { errors += it.errors }
        (validatePositiveDimension(c, "sideC") as? ValidationResult.Failure)?.let { errors += it.errors }
        if (errors.isNotEmpty()) return ValidationResult.Failure(errors)

        val eps = 1e-12 * maxOf(a, b, c)
        if (a + b <= c + eps || a + c <= b + eps || b + c <= a + eps) {
            return ValidationResult.failure(
                ValidationErrorCode.DEGENERATE_TRIANGLE,
                "sides",
                "Sides ($a, $b, $c) do not satisfy the strict triangle inequality."
            )
        }
        return ValidationResult.Success(Triple(a, b, c))
    }

    /**
     * Safe overflow check for multiplying positive finite numbers before execution.
     */
    fun validateProductOverflow(vararg values: Double, field: String = "dimensions"): ValidationResult<Double> {
        var product = 1.0
        for (v in values) {
            val check = validateFinite(v, field)
            if (check is ValidationResult.Failure) return check
            if (v != 0.0 && abs(product) > Double.MAX_VALUE / abs(v)) {
                return ValidationResult.failure(
                    ValidationErrorCode.OVERFLOW_RISK,
                    field,
                    "Calculation on $field would overflow Double precision."
                )
            }
            product *= v
        }
        return validateFiniteResult(product, field)
    }
}
