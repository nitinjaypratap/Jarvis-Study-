package com.jarvis.topper.quantum.domain.units

/**
 * Physical quantity dimensions. Conversions are strictly forbidden across dimensions.
 */
enum class UnitDimension {
    DISTANCE,
    AREA,
    VOLUME,
    SPEED,
    ANGLE
}

/**
 * Common interface for all SI-anchored Quantum units.
 *
 * Every unit stores its exact conversion factor to its dimension's SI base unit:
 * - DISTANCE -> meter (m)
 * - AREA     -> square meter (m^2)
 * - VOLUME   -> cubic meter (m^3)
 * - SPEED    -> meter per second (m/s)
 * - ANGLE    -> radian (rad)
 */
sealed interface QuantumUnit {
    val symbol: String
    val dimension: UnitDimension
    val toSiFactor: Double
}

enum class DistanceUnit(
    override val symbol: String,
    override val toSiFactor: Double
) : QuantumUnit {
    MM("mm", 1e-3),
    CM("cm", 1e-2),
    M("m", 1.0),
    KM("km", 1e3),
    INCH("in", 0.0254),
    FOOT("ft", 0.3048),
    YARD("yd", 0.9144);

    override val dimension: UnitDimension = UnitDimension.DISTANCE
}

enum class AreaUnit(
    override val symbol: String,
    override val toSiFactor: Double
) : QuantumUnit {
    MM2("mm²", 1e-6),
    CM2("cm²", 1e-4),
    M2("m²", 1.0),
    KM2("km²", 1e6),
    FT2("ft²", 0.3048 * 0.3048),
    ACRE("acre", 43560.0 * 0.3048 * 0.3048);

    override val dimension: UnitDimension = UnitDimension.AREA
}

enum class VolumeUnit(
    override val symbol: String,
    override val toSiFactor: Double
) : QuantumUnit {
    MM3("mm³", 1e-9),
    CM3("cm³", 1e-6),
    M3("m³", 1.0),
    ML("mL", 1e-6),
    L("L", 1e-3),
    FT3("ft³", 0.3048 * 0.3048 * 0.3048);

    override val dimension: UnitDimension = UnitDimension.VOLUME
}

enum class SpeedUnit(
    override val symbol: String,
    override val toSiFactor: Double
) : QuantumUnit {
    METERS_PER_SECOND("m/s", 1.0),
    KM_PER_HOUR("km/h", 1000.0 / 3600.0),
    MILES_PER_HOUR("mph", 1609.344 / 3600.0);

    override val dimension: UnitDimension = UnitDimension.SPEED
}

enum class AngleUnit(
    override val symbol: String,
    override val toSiFactor: Double
) : QuantumUnit {
    DEGREES("°", Math.PI / 180.0),
    RADIANS("rad", 1.0);

    override val dimension: UnitDimension = UnitDimension.ANGLE
}
