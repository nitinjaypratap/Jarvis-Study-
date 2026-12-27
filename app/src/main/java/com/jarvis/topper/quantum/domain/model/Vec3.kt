package com.jarvis.topper.quantum.domain.model

import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Immutable 3D vector in Double precision representing Cartesian coordinates in meters
 * (or unit direction vectors).
 *
 * Rejects NaN and Infinite components at construction time so invalid numbers never
 * propagate silently through geometry calculations.
 */
data class Vec3(
    val x: Double,
    val y: Double,
    val z: Double
) {
    init {
        require(x.isFinite() && y.isFinite() && z.isFinite()) {
            "Vec3 components must be finite numbers, got ($x, $y, $z)"
        }
    }

    operator fun plus(other: Vec3): Vec3 =
        Vec3(x + other.x, y + other.y, z + other.z)

    operator fun minus(other: Vec3): Vec3 =
        Vec3(x - other.x, y - other.y, z - other.z)

    operator fun unaryMinus(): Vec3 =
        Vec3(-x, -y, -z)

    operator fun times(scalar: Double): Vec3 {
        require(scalar.isFinite()) { "Scalar multiplier must be finite, got $scalar" }
        return Vec3(x * scalar, y * scalar, z * scalar)
    }

    operator fun div(scalar: Double): Vec3 {
        require(scalar.isFinite()) { "Scalar divisor must be finite, got $scalar" }
        require(abs(scalar) > ZERO_EPSILON) { "Cannot divide Vec3 by zero or near-zero scalar: $scalar" }
        return Vec3(x / scalar, y / scalar, z / scalar)
    }

    fun dot(other: Vec3): Double {
        val result = x * other.x + y * other.y + z * other.z
        require(result.isFinite()) { "Dot product overflowed to non-finite value" }
        return result
    }

    fun cross(other: Vec3): Vec3 = Vec3(
        x = y * other.z - z * other.y,
        y = z * other.x - x * other.z,
        z = x * other.y - y * other.x
    )

    fun magnitudeSquared(): Double {
        val result = x * x + y * y + z * z
        require(result.isFinite()) { "Magnitude squared overflowed to non-finite value" }
        return result
    }

    /**
     * Overflow-resistant Euclidean magnitude using scaling by the largest component.
     */
    fun magnitude(): Double {
        val ax = abs(x)
        val ay = abs(y)
        val az = abs(z)
        val maxComponent = maxOf(ax, ay, az)
        if (maxComponent == 0.0) return 0.0
        val nx = ax / maxComponent
        val ny = ay / maxComponent
        val nz = az / maxComponent
        val result = maxComponent * sqrt(nx * nx + ny * ny + nz * nz)
        require(result.isFinite()) { "Vector magnitude overflowed to non-finite value" }
        return result
    }

    /**
     * Returns a unit-length vector pointing in the same direction, or null if this
     * vector has zero (or near-zero) length.
     */
    fun normalizedOrNull(epsilon: Double = ZERO_EPSILON): Vec3? {
        val mag = magnitude()
        if (!mag.isFinite() || mag <= epsilon) return null
        return Vec3(x / mag, y / mag, z / mag)
    }

    fun normalized(epsilon: Double = ZERO_EPSILON): Vec3 {
        return normalizedOrNull(epsilon)
            ?: throw IllegalArgumentException("Cannot normalize zero or near-zero vector: $this")
    }

    fun distanceTo(other: Vec3): Double {
        val dx = other.x - x
        val dy = other.y - y
        val dz = other.z - z
        val maxComponent = maxOf(abs(dx), abs(dy), abs(dz))
        if (maxComponent == 0.0) return 0.0
        val nx = dx / maxComponent
        val ny = dy / maxComponent
        val nz = dz / maxComponent
        val dist = maxComponent * sqrt(nx * nx + ny * ny + nz * nz)
        require(dist.isFinite()) { "Distance overflowed to non-finite value" }
        return dist
    }

    fun isApproximatelyEqual(other: Vec3, tolerance: Double = DEFAULT_POSITION_TOLERANCE_METERS): Boolean {
        return distanceTo(other) <= tolerance
    }

    companion object {
        const val ZERO_EPSILON = 1e-12
        const val DEFAULT_POSITION_TOLERANCE_METERS = 1e-9

        val ZERO = Vec3(0.0, 0.0, 0.0)
        val UNIT_X = Vec3(1.0, 0.0, 0.0)
        val UNIT_Y = Vec3(0.0, 1.0, 0.0)
        val UNIT_Z = Vec3(0.0, 0.0, 1.0)

        /**
         * Safely builds a [Vec3] without throwing, returning null if any component is non-finite.
         */
        fun ofOrNull(x: Double, y: Double, z: Double): Vec3? {
            if (!x.isFinite() || !y.isFinite() || !z.isFinite()) return null
            return Vec3(x, y, z)
        }
    }
}
