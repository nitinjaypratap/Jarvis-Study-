package com.jarvis.topper.quantum.domain.accuracy

/**
 * Qualitative confidence level tied to physical sensing/tracking quality.
 * Deliberately discrete — arbitrary percentage scores are not permitted.
 */
enum class MeasurementConfidence {
    HIGH,
    MEDIUM,
    LOW,
    INVALID
}

/**
 * Explicit lifecycle and validity status of a measurement or calculation.
 */
enum class MeasurementStatus {
    VALID,
    INSUFFICIENT_DATA,
    TRACKING_UNAVAILABLE,
    OUT_OF_RANGE,
    INVALID_GEOMETRY,
    UNSUPPORTED_DEVICE,
    REQUIRES_CALIBRATION
}

/**
 * Origin of the coordinate or dimension inputs used to produce a result.
 * Separates pure math / manual inputs from future real-world AR/sensor pipelines.
 */
enum class MeasurementSource {
    UNKNOWN,
    MANUAL_INPUT,
    REFERENCE_CALIBRATED_2D,
    ARCORE_PLANE_HIT,
    ARCORE_DEPTH_API,
    SENSOR_FUSION
}

/**
 * Physical sensor/tracking uncertainty estimate expressed in SI units.
 *
 * A value of [standardError] == null explicitly indicates that physical sensor
 * uncertainty has not been measured yet (for example, in pure mathematical
 * calculations or manual-input mode). Never invent a fake error margin.
 */
data class MeasurementUncertainty(
    val standardError: Double? = null,
    val unitSymbol: String,
    val basis: String
) {
    init {
        if (standardError != null) {
            require(standardError.isFinite() && standardError >= 0.0) {
                "standardError must be finite and non-negative, got $standardError"
            }
        }
        require(unitSymbol.isNotBlank()) { "unitSymbol must not be blank" }
        require(basis.isNotBlank()) { "basis must not be blank" }
    }

    /**
     * Approximate 95% symmetric bound (~1.96 * sigma) when a Gaussian standard
     * error estimate is actually available. Returns null if unmeasured.
     */
    val expanded95Bound: Double?
        get() = standardError?.let { it * 1.959963984540054 }

    companion object {
        fun unmeasured(unitSymbol: String, reason: String = "Mathematical calculation only; no sensor uncertainty model attached."): MeasurementUncertainty =
            MeasurementUncertainty(
                standardError = null,
                unitSymbol = unitSymbol,
                basis = reason
            )
    }
}

/**
 * Container separating:
 * 1. Mathematical result ([value] in SI base unit),
 * 2. Physical measurement [uncertainty] (null when not sensor-derived),
 * 3. Tracking [confidence],
 * 4. Overall validity [status],
 * 5. Input [source].
 */
data class MeasurementValue<out T>(
    val value: T,
    val unitSymbol: String,
    val status: MeasurementStatus,
    val confidence: MeasurementConfidence,
    val source: MeasurementSource,
    val uncertainty: MeasurementUncertainty? = null,
    val note: String? = null
) {
    val isPhysicallyCalibrated: Boolean
        get() = source != MeasurementSource.UNKNOWN &&
            source != MeasurementSource.MANUAL_INPUT &&
            status == MeasurementStatus.VALID &&
            confidence != MeasurementConfidence.INVALID &&
            uncertainty?.standardError != null
}
