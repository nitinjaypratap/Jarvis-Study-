package com.jarvis.topper.quantum.sensing.interfaces

import com.jarvis.topper.quantum.domain.accuracy.MeasurementConfidence
import com.jarvis.topper.quantum.domain.accuracy.MeasurementSource
import com.jarvis.topper.quantum.domain.accuracy.MeasurementStatus
import com.jarvis.topper.quantum.domain.accuracy.MeasurementUncertainty
import com.jarvis.topper.quantum.domain.model.MeasurementPoint
import com.jarvis.topper.quantum.domain.model.Vec3
import com.jarvis.topper.quantum.domain.motion.CameraMotionState
import com.jarvis.topper.quantum.domain.motion.Pose6DoF
import kotlinx.coroutines.flow.Flow

/**
 * Device capability classification for future Phase 03+ Android hardware probing.
 */
enum class DeviceCapabilityTier {
    TIER_1_ARCORE_DEPTH,
    TIER_2_ARCORE_NO_DEPTH,
    TIER_3_CAMERA2_GYRO,
    TIER_4_STATIC_CAMERA,
    UNSUPPORTED
}

/**
 * Hardware capability report produced by a native Android capability probe.
 */
data class DeviceCapability(
    val tier: DeviceCapabilityTier,
    val arCoreAvailable: Boolean,
    val depthApiSupported: Boolean,
    val hasGyroscope: Boolean,
    val hasAccelerometer: Boolean,
    val hasCameraIntrinsics: Boolean,
    val notes: List<String> = emptyList()
)

/**
 * Snapshot from a future ARCore/Camera/IMU tracking source.
 */
data class TrackingFrame(
    val timestampNanos: Long,
    val cameraPose: Pose6DoF?,
    val cameraMotion: CameraMotionState?,
    val status: MeasurementStatus,
    val confidence: MeasurementConfidence,
    val source: MeasurementSource
)

/**
 * Depth reading and confidence from a future ARCore Depth API source.
 */
data class DepthSample(
    val depthMeters: Double,
    val confidence: MeasurementConfidence,
    val timestampNanos: Long
)

/**
 * Contract for probing native Android AR/camera/sensor capabilities.
 * Implementations belong in future sensing phases (no fake defaults).
 */
interface DeviceCapabilityProvider {
    suspend fun inspectCapabilities(): DeviceCapability
}

/**
 * Contract for future real-world tracking sources (ARCore, Camera2/CameraX + IMU).
 * Geometry engines consume [MeasurementPoint] coordinates independently of the provider.
 */
interface TrackingSource {
    val trackingFrames: Flow<TrackingFrame>
    suspend fun resolveWorldPoint(normalizedX: Double, normalizedY: Double): MeasurementPoint?
    suspend fun start()
    suspend fun stop()
}

/**
 * Contract for future sensor-derived uncertainty propagation.
 */
interface UncertaintyEstimator {
    fun estimateDistanceUncertainty(
        start: MeasurementPoint,
        end: MeasurementPoint,
        cameraBaselineMeters: Double?,
        unitSymbol: String
    ): MeasurementUncertainty

    fun estimatePointUncertainty(
        point: Vec3,
        depthSample: DepthSample?,
        unitSymbol: String
    ): MeasurementUncertainty
}
