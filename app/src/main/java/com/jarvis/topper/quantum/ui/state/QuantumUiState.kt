package com.jarvis.topper.quantum.ui.state

import com.jarvis.topper.quantum.data.repository.SavedMeasurementSession
import com.jarvis.topper.quantum.domain.accuracy.MeasurementConfidence
import com.jarvis.topper.quantum.domain.accuracy.MeasurementStatus
import com.jarvis.topper.quantum.domain.model.AreaResult
import com.jarvis.topper.quantum.domain.model.DistanceResult
import com.jarvis.topper.quantum.domain.model.MeasurementPoint
import com.jarvis.topper.quantum.domain.model.PolylineDistanceResult
import com.jarvis.topper.quantum.domain.model.VolumeResult
import com.jarvis.topper.quantum.domain.motion.CameraMotionState
import com.jarvis.topper.quantum.domain.motion.ObjectMotionEstimate
import com.jarvis.topper.quantum.domain.units.AreaUnit
import com.jarvis.topper.quantum.domain.units.DistanceUnit
import com.jarvis.topper.quantum.domain.units.SpeedUnit
import com.jarvis.topper.quantum.domain.units.VolumeUnit
import com.jarvis.topper.quantum.domain.validation.ValidationError
import com.jarvis.topper.quantum.sensing.interfaces.DeviceCapability

/**
 * Measurement modes planned for future Quantum Compose UI integration.
 */
enum class QuantumMode {
    DISTANCE,
    MULTI_POINT,
    AREA_POLYGON,
    AREA_PRIMITIVE,
    VOLUME_PRIMITIVE,
    SPEED_MOTION
}

/**
 * Immutable UI state model prepared for a future Quantum Compose screen.
 * No UI screens or navigation routes are modified in Phase 02.
 */
data class QuantumUiState(
    val activeMode: QuantumMode = QuantumMode.DISTANCE,
    val distanceUnit: DistanceUnit = DistanceUnit.M,
    val areaUnit: AreaUnit = AreaUnit.M2,
    val volumeUnit: VolumeUnit = VolumeUnit.M3,
    val speedUnit: SpeedUnit = SpeedUnit.METERS_PER_SECOND,
    val capability: DeviceCapability? = null,
    val points: List<MeasurementPoint> = emptyList(),
    val latestDistance: DistanceResult? = null,
    val latestPolyline: PolylineDistanceResult? = null,
    val latestArea: AreaResult? = null,
    val latestVolume: VolumeResult? = null,
    val cameraMotion: CameraMotionState? = null,
    val trackedObjects: List<ObjectMotionEstimate> = emptyList(),
    val savedSessions: List<SavedMeasurementSession> = emptyList(),
    val trackingStatus: MeasurementStatus = MeasurementStatus.TRACKING_UNAVAILABLE,
    val trackingConfidence: MeasurementConfidence = MeasurementConfidence.INVALID,
    val validationErrors: List<ValidationError> = emptyList(),
    val isBusy: Boolean = false
)

/**
 * Sealed events for future Quantum ViewModel handling.
 */
sealed class QuantumScreenEvent {
    data class SelectMode(val mode: QuantumMode) : QuantumScreenEvent()
    data class AddPoint(val point: MeasurementPoint) : QuantumScreenEvent()
    data object UndoLastPoint : QuantumScreenEvent()
    data object ClearPoints : QuantumScreenEvent()
    data class SelectDistanceUnit(val unit: DistanceUnit) : QuantumScreenEvent()
    data class SelectAreaUnit(val unit: AreaUnit) : QuantumScreenEvent()
    data class SelectVolumeUnit(val unit: VolumeUnit) : QuantumScreenEvent()
    data class SelectSpeedUnit(val unit: SpeedUnit) : QuantumScreenEvent()
    data class SaveCurrentSession(val name: String) : QuantumScreenEvent()
    data class DeleteSession(val sessionId: String) : QuantumScreenEvent()
}
