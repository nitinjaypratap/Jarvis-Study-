package com.jarvis.topper.quantum.domain.motion

import com.jarvis.topper.quantum.domain.accuracy.MeasurementConfidence
import com.jarvis.topper.quantum.domain.accuracy.MeasurementStatus
import com.jarvis.topper.quantum.domain.accuracy.MeasurementUncertainty
import com.jarvis.topper.quantum.domain.model.Vec3
import kotlin.math.sqrt

/**
 * Unit quaternion representing 3D orientation (camera-to-world rotation R_WC).
 */
data class Quaternion(
    val x: Double,
    val y: Double,
    val z: Double,
    val w: Double
) {
    init {
        require(x.isFinite() && y.isFinite() && z.isFinite() && w.isFinite()) {
            "Quaternion components must be finite"
        }
    }

    fun normalized(): Quaternion {
        val norm = sqrt(x * x + y * y + z * z + w * w)
        require(norm.isFinite() && norm > 1e-12) { "Cannot normalize zero quaternion" }
        return Quaternion(x / norm, y / norm, z / norm, w / norm)
    }

    /**
     * Rotates vector [v] using Hamilton product q * (0, v) * q^-1.
     */
    fun rotate(v: Vec3): Vec3 {
        val q = normalized()
        val u = Vec3(q.x, q.y, q.z)
        val t = u.cross(v) * 2.0
        return v + (t * q.w) + u.cross(t)
    }

    fun conjugate(): Quaternion = Quaternion(-x, -y, -z, w)

    companion object {
        val IDENTITY = Quaternion(0.0, 0.0, 0.0, 1.0)
    }
}

/**
 * 6-DoF rigid body pose transforming camera-frame points into world-frame meters:
 * P_world = R_WC * P_camera + t_WC
 */
data class Pose6DoF(
    val positionMeters: Vec3,
    val orientation: Quaternion,
    val timestampNanos: Long
) {
    init {
        require(timestampNanos >= 0L) { "timestampNanos must be non-negative" }
    }

    fun cameraPointToWorld(pointInCameraMeters: Vec3): Vec3 =
        orientation.rotate(pointInCameraMeters) + positionMeters

    fun worldPointToCamera(pointInWorldMeters: Vec3): Vec3 =
        orientation.conjugate().rotate(pointInWorldMeters - positionMeters)
}

/**
 * Separated camera ego-motion state so pure rotation (angular speed) is never
 * confused with linear camera translation or moving-object speed.
 */
data class CameraMotionState(
    val linearSpeedMetersPerSecond: Double,
    val linearVelocityWorld: Vec3,
    val angularSpeedRadiansPerSecond: Double,
    val angularVelocityBody: Vec3,
    val timestampNanos: Long,
    val status: MeasurementStatus,
    val confidence: MeasurementConfidence
)

/**
 * World-space object velocity estimate after camera ego-motion compensation.
 */
data class ObjectMotionEstimate(
    val trackId: String,
    val worldPositionMeters: Vec3,
    val worldVelocityMetersPerSecond: Vec3,
    val worldSpeedMetersPerSecond: Double,
    val isCameraMotionCompensated: Boolean,
    val timestampNanos: Long,
    val status: MeasurementStatus,
    val confidence: MeasurementConfidence,
    val uncertainty: MeasurementUncertainty? = null
)
